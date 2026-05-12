from __future__ import annotations

from dataclasses import dataclass, field
from datetime import date, timedelta
from typing import Optional, List

from django.db.models import Sum
from django.utils import timezone

from tracking.models import Transaction
from users.models import User
from progress.models import XPLog, HPLog, Streak

LEVELS_PER_ZONE = 25
MAX_ZONE = 4
MAX_LEVEL = LEVELS_PER_ZONE * MAX_ZONE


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
    zone_unlock: bool = False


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


def zone_level_range(zone: int) -> tuple[int, int]:
    safe_zone = min(MAX_ZONE, max(1, int(zone)))
    start = ((safe_zone - 1) * LEVELS_PER_ZONE) + 1
    end = min(MAX_LEVEL, safe_zone * LEVELS_PER_ZONE)
    return start, end


def current_saved_amount(user: User, today: Optional[date] = None) -> int:
    if today is None:
        today = timezone.localdate()
    month_start = today.replace(day=1)
    income = (
        Transaction.objects.filter(
            user=user,
            type=Transaction.TxType.CREDIT,
            date__gte=month_start,
            date__lte=today,
        ).aggregate(s=Sum("amount")).get("s") or 0
    )
    spent = (
        Transaction.objects.filter(
            user=user,
            type=Transaction.TxType.DEBIT,
            date__gte=month_start,
            date__lte=today,
        ).aggregate(s=Sum("amount")).get("s") or 0
    )
    return max(0, income - spent)


def current_streak_days(user: User) -> int:
    streak_state = getattr(user, "streak_state", None)
    return getattr(streak_state, "current_streak", 0)


def current_level_cap(user: User) -> int:
    _, zone_end = zone_level_range(user.zone)
    return zone_end


def zone_gate_level(zone: int) -> int:
    _, zone_end = zone_level_range(zone)
    return zone_end


def is_zone_gate_complete(user: User, zone: Optional[int] = None) -> bool:
    from levels.models import LevelProgress

    current_zone = zone or user.zone
    gate_level = zone_gate_level(current_zone)
    if user.zone > current_zone or user.level > gate_level:
        return True
    return LevelProgress.objects.filter(
        user=user,
        level__level_number=gate_level,
        status=LevelProgress.Status.COMPLETE,
    ).exists()


def next_zone_status(user: User, today: Optional[date] = None) -> dict:
    if today is None:
        today = timezone.localdate()

    if user.zone >= MAX_ZONE:
        return {
            "has_next_zone": False,
            "next_zone": None,
            "gate_level": MAX_LEVEL,
            "gate_completed": True,
            "saved_amount": current_saved_amount(user, today=today),
            "save_target": int(user.unlock_target or 0),
            "save_met": True,
            "save_progress_percent": 100,
            "streak_days": current_streak_days(user),
            "streak_required": int(user.consistency_days or 0),
            "streak_met": True,
            "streak_progress_percent": 100,
            "gate_progress_percent": 100,
            "progress_percent": 100,
        }

    zone_start, gate_level = zone_level_range(user.zone)
    saved_amount = current_saved_amount(user, today=today)
    save_target = int(user.unlock_target or 0)
    streak_days = current_streak_days(user)
    streak_required = int(user.consistency_days or 0)
    gate_completed = is_zone_gate_complete(user, zone=user.zone)

    save_progress = 100 if save_target <= 0 else min(100, int((saved_amount / save_target) * 100))
    streak_progress = 100 if streak_required <= 0 else min(100, int((streak_days / streak_required) * 100))
    level_span = max(1, gate_level - zone_start + 1)
    zone_position = max(0, min(user.level, gate_level) - zone_start + 1)
    gate_progress = 100 if gate_completed else min(99, int((zone_position / level_span) * 100))

    return {
        "has_next_zone": True,
        "next_zone": user.zone + 1,
        "gate_level": gate_level,
        "gate_completed": gate_completed,
        "saved_amount": saved_amount,
        "save_target": save_target,
        "save_met": saved_amount >= save_target if save_target > 0 else True,
        "save_progress_percent": save_progress,
        "streak_days": streak_days,
        "streak_required": streak_required,
        "streak_met": streak_days >= streak_required if streak_required > 0 else True,
        "streak_progress_percent": streak_progress,
        "gate_progress_percent": gate_progress,
        "progress_percent": int((gate_progress + save_progress + streak_progress) / 3),
    }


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


def sync_level_progress(user: User) -> None:
    from levels.models import Level, LevelProgress

    LevelProgress.objects.filter(user=user).exclude(
        status=LevelProgress.Status.COMPLETE
    ).update(status=LevelProgress.Status.LOCKED)

    try:
        current_level = Level.objects.get(level_number=user.level)
    except Level.DoesNotExist:
        return

    progress, _ = LevelProgress.objects.get_or_create(user=user, level=current_level)
    if progress.status != LevelProgress.Status.COMPLETE:
        progress.status = LevelProgress.Status.ACTIVE
        progress.save(update_fields=["status"])


def _apply_level_progress_from_xp(user: User) -> ActionResult:
    result = ActionResult(new_level=user.level)
    level_cap = current_level_cap(user)

    while user.xp >= user.xp_to_next and user.level < level_cap:
        user.xp -= user.xp_to_next
        user.level += 1
        result.level_up = True
        result.new_level = user.level
        result.toast = f"Level Up! reached Lv {user.level}"

    return result


def advance_level_from_content(user: User, completed_level_number: int) -> ActionResult:
    result = ActionResult(new_level=user.level)
    if completed_level_number >= MAX_LEVEL:
        return result

    next_level = min(completed_level_number + 1, current_level_cap(user))
    if next_level > user.level:
        user.level = next_level
        user.save(update_fields=["level"])
        sync_level_progress(user)
        result.level_up = True
        result.new_level = user.level
        result.toast = f"Level Up! reached Lv {user.level}"
    return result


def refresh_user_progress(user: User, today: Optional[date] = None) -> ActionResult:
    if today is None:
        today = timezone.localdate()

    result = ActionResult(new_level=user.level)
    recompute_user_phase_and_target(user, today=today)
    status = next_zone_status(user, today=today)

    if status["has_next_zone"] and status["gate_completed"] and status["save_met"] and status["streak_met"]:
        user.zone = min(MAX_ZONE, user.zone + 1)
        next_zone_start, _ = zone_level_range(user.zone)
        if user.level < next_zone_start:
            user.level = next_zone_start
        user.save(update_fields=["zone", "level"])
        result.zone_unlock = True
        result.level_up = True
        result.new_level = user.level
        result.toast = f"Zone {user.zone} unlocked!"

    xp_result = _apply_level_progress_from_xp(user)
    if xp_result.level_up:
        result.level_up = True
        result.new_level = xp_result.new_level
        result.toast = xp_result.toast

    user.save(update_fields=["xp", "level"])
    sync_level_progress(user)
    return result


def grant_xp(user: User, amount: int, source: str) -> ActionResult:
    res = ActionResult(xp_earned=amount, new_level=user.level)
    if amount <= 0:
        return res

    XPLog.objects.create(user=user, amount=amount, source=source)
    user.xp += amount
    level_progress = _apply_level_progress_from_xp(user)
    if level_progress.level_up:
        res.level_up = True
        res.new_level = level_progress.new_level
        res.toast = level_progress.toast
    else:
        res.new_level = user.level

    user.save(update_fields=["xp", "level"])
    sync_level_progress(user)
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
