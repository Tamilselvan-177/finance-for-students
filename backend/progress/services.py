from __future__ import annotations

from dataclasses import dataclass, field
from datetime import date, timedelta
from typing import Optional, List

from django.db import transaction
from django.db.models import Sum
from django.utils import timezone

from tracking.models import Transaction
from users.models import User
from progress.models import XPLog, HPLog, Streak


@dataclass(frozen=True)
class PhaseConfig:
    phase: int
    save_rate: float
    consistency_days: int


PHASES_4Y = {
    1: PhaseConfig(phase=1, save_rate=0.10, consistency_days=30),
    2: PhaseConfig(phase=2, save_rate=0.15, consistency_days=30),
    3: PhaseConfig(phase=3, save_rate=0.20, consistency_days=30),
    4: PhaseConfig(phase=4, save_rate=0.25, consistency_days=60),
}

# 3-year path skips Phase 2
PHASES_3Y = {
    1: PhaseConfig(phase=1, save_rate=0.10, consistency_days=30),
    3: PhaseConfig(phase=3, save_rate=0.20, consistency_days=30),
    4: PhaseConfig(phase=4, save_rate=0.25, consistency_days=60),
}


@dataclass
class ActionResult:
    xp_earned: int = 0
    hp_changed: int = 0
    level_up: bool = False
    new_level: int = 1
    message: str = ""
    toast: str = ""
    success: bool = True
    badges_earned: List[str] = field(default_factory=list)


def determine_phase(course_years: int, current_year: int) -> int:
    if course_years == 3:
        if current_year <= 1: return 1
        if current_year == 2: return 3
        return 4
    if current_year <= 1: return 1
    if current_year == 2: return 2
    if current_year == 3: return 3
    return 4


def phase_config_for(user: User) -> PhaseConfig:
    phase = determine_phase(user.course_years, user.current_year)
    return (PHASES_3Y if user.course_years == 3 else PHASES_4Y).get(phase, PHASES_4Y[1])


def rolling_income_average(user: User, months: int = 3, today: Optional[date] = None) -> int:
    if today is None:
        today = timezone.localdate()
    start = today - timedelta(days=30 * months)
    total = (
        Transaction.objects.filter(
            user=user,
            type=Transaction.TxType.CREDIT,
            date__gte=start,
            date__lte=today,
            category__iexact="Income"
        )
        .aggregate(s=Sum("amount"))
        .get("s") or 0
    )
    if total <= 0:
        return int(user.monthly_income or 0)
    return int(total / max(1, months))


def compute_unlock_target(avg_income: int, save_rate: float, consistency_days: int) -> int:
    return int(round(avg_income * save_rate * consistency_days))


def recompute_user_phase_and_target(user: User, today: Optional[date] = None) -> User:
    cfg = phase_config_for(user)
    user.phase = cfg.phase
    user.save_rate = cfg.save_rate
    user.consistency_days = cfg.consistency_days

    if user.phase == 3:
        avg_income = rolling_income_average(user=user, months=3, today=today)
    else:
        avg_income = int(user.monthly_income or 0)

    user.avg_monthly_income = avg_income
    user.unlock_target = compute_unlock_target(
        avg_income=avg_income,
        save_rate=float(user.save_rate),
        consistency_days=cfg.consistency_days,
    )
    user.save(update_fields=["phase", "save_rate", "consistency_days", "avg_monthly_income", "unlock_target"])
    return user


def grant_xp(user: User, amount: int, source: str) -> ActionResult:
    res = ActionResult(xp_earned=amount)
    if amount <= 0:
        return res

    XPLog.objects.create(user=user, amount=amount, source=source)
    user.xp += amount

    # Simple level up logic: fixed 1000 XP per level for now
    while user.xp >= user.xp_to_next:
        user.xp -= user.xp_to_next
        user.level += 1
        res.level_up = True
        res.new_level = user.level
        res.toast = f"Level Up! reached Lv {user.level}"

    user.save(update_fields=["xp", "level"])
    return res


def apply_hp_change(user: User, delta: int, reason: str) -> ActionResult:
    HPLog.objects.create(user=user, change_amount=delta, reason=reason)
    user.hp = max(0, min(100, user.hp + delta))
    user.save(update_fields=["hp"])
    return ActionResult(hp_changed=delta)


def update_streak(user: User, today: Optional[date] = None) -> ActionResult:
    if today is None:
        today = timezone.localdate()

    streak, _ = Streak.objects.get_or_create(user=user)

    if streak.last_log_date == today:
        return ActionResult()

    if streak.last_log_date == today - timedelta(days=1):
        streak.current_streak += 1
        streak.longest_streak = max(streak.longest_streak, streak.current_streak)
        xp_res = grant_xp(user, 10, "streak") # +10 XP for continuing streak
        xp_res.message = f"Streak continued! Day {streak.current_streak}"
    else:
        # Streak broken
        if streak.streak_freeze_available:
            streak.streak_freeze_available = False
            xp_res = ActionResult(message="Streak Freeze used! Your streak is safe.")
        else:
            streak.current_streak = 1
            xp_res = ActionResult(message="New streak started!")

    streak.last_log_date = today
    streak.save()
    return xp_res
