from __future__ import annotations

from dataclasses import dataclass
from datetime import date
from typing import Callable

from django.utils import timezone

from badges.models import Badge, UserBadge
from levels.models import LevelProgress
from progress.models import Streak
from progress.services import current_saved_amount
from tracking.models import Transaction
from users.models import User


@dataclass(frozen=True)
class BadgeDefinition:
    key: str
    name: str
    icon: str
    subtitle: str
    description: str
    unlock_condition: dict
    earned_when: Callable[[dict], bool]


BADGE_DEFINITIONS = [
    BadgeDefinition(
        key="first_entry",
        name="First Entry",
        icon="📝",
        subtitle="Log 1 transaction",
        description="Add your first income or expense entry.",
        unlock_condition={"type": "transaction_count", "value": 1},
        earned_when=lambda stats: stats["tx_count"] >= 1,
    ),
    BadgeDefinition(
        key="credit_tracker",
        name="Income Tracker",
        icon="⬆️",
        subtitle="Record 3 credits",
        description="Track at least three credit transactions.",
        unlock_condition={"type": "credit_count", "value": 3},
        earned_when=lambda stats: stats["credit_count"] >= 3,
    ),
    BadgeDefinition(
        key="debit_tracker",
        name="Expense Tracker",
        icon="⬇️",
        subtitle="Record 5 debits",
        description="Track at least five debit transactions.",
        unlock_condition={"type": "debit_count", "value": 5},
        earned_when=lambda stats: stats["debit_count"] >= 5,
    ),
    BadgeDefinition(
        key="streak_keeper",
        name="Streak Keeper",
        icon="🔥",
        subtitle="Reach 7-day streak",
        description="Maintain a seven day finance tracking streak.",
        unlock_condition={"type": "streak_days", "value": 7},
        earned_when=lambda stats: stats["streak_days"] >= 7,
    ),
    BadgeDefinition(
        key="first_save",
        name="First Save",
        icon="💰",
        subtitle="Save ₹1,000",
        description="Build up at least ₹1,000 saved this month.",
        unlock_condition={"type": "saved_amount", "value": 1000},
        earned_when=lambda stats: stats["saved_amount"] >= 1000,
    ),
    BadgeDefinition(
        key="budget_boss",
        name="Budget Boss",
        icon="🎯",
        subtitle="Save ₹3,000",
        description="Keep your spending under control and save ₹3,000 this month.",
        unlock_condition={"type": "saved_amount", "value": 3000},
        earned_when=lambda stats: stats["saved_amount"] >= 3000,
    ),
    BadgeDefinition(
        key="zone_2_hero",
        name="Zone 2 Hero",
        icon="⚔️",
        subtitle="Unlock Zone 2",
        description="Reach Career Launchpad.",
        unlock_condition={"type": "zone", "value": 2},
        earned_when=lambda stats: stats["zone"] >= 2,
    ),
    BadgeDefinition(
        key="investor",
        name="Investor",
        icon="📈",
        subtitle="Unlock Zone 3",
        description="Reach Investing Basics.",
        unlock_condition={"type": "zone", "value": 3},
        earned_when=lambda stats: stats["zone"] >= 3,
    ),
    BadgeDefinition(
        key="freedom_seeker",
        name="Freedom Seeker",
        icon="👑",
        subtitle="Unlock Zone 4",
        description="Reach Financial Freedom.",
        unlock_condition={"type": "zone", "value": 4},
        earned_when=lambda stats: stats["zone"] >= 4,
    ),
    BadgeDefinition(
        key="quiz_master",
        name="Quiz Master",
        icon="🧠",
        subtitle="Complete 5 levels",
        description="Pass five level quizzes.",
        unlock_condition={"type": "completed_levels", "value": 5},
        earned_when=lambda stats: stats["completed_levels"] >= 5,
    ),
]


def _badge_stats_for(user: User, today: date | None = None) -> dict:
    if today is None:
        today = timezone.localdate()

    streak_state = Streak.objects.filter(user=user).first()
    txs = Transaction.objects.filter(user=user)
    return {
        "zone": int(user.zone or 1),
        "saved_amount": current_saved_amount(user, today=today),
        "streak_days": streak_state.current_streak if streak_state else 0,
        "tx_count": txs.count(),
        "credit_count": txs.filter(type=Transaction.TxType.CREDIT).count(),
        "debit_count": txs.filter(type=Transaction.TxType.DEBIT).count(),
        "completed_levels": LevelProgress.objects.filter(
            user=user,
            status=LevelProgress.Status.COMPLETE,
        ).count(),
    }


def _ensure_badges_seeded() -> dict[str, Badge]:
    badges: dict[str, Badge] = {}
    for definition in BADGE_DEFINITIONS:
        badge, _ = Badge.objects.update_or_create(
            name=definition.name,
            defaults={
                "description": definition.description,
                "icon": definition.icon,
                "unlock_condition": {
                    "key": definition.key,
                    **definition.unlock_condition,
                },
            },
        )
        badges[definition.key] = badge
    return badges


def sync_user_badges(user: User, today: date | None = None) -> list[dict]:
    stats = _badge_stats_for(user, today=today)
    badges_by_key = _ensure_badges_seeded()
    earned_badge_ids: set[int] = set()

    for definition in BADGE_DEFINITIONS:
        badge = badges_by_key[definition.key]
        if definition.earned_when(stats):
            UserBadge.objects.get_or_create(user=user, badge=badge)
            earned_badge_ids.add(badge.id)

    earned_badge_ids.update(
        UserBadge.objects.filter(user=user, badge_id__in=[badge.id for badge in badges_by_key.values()])
        .values_list("badge_id", flat=True)
    )

    return [
        {
            "id": definition.key,
            "name": definition.name,
            "icon": definition.icon,
            "subtitle": definition.subtitle,
            "earned": badges_by_key[definition.key].id in earned_badge_ids,
        }
        for definition in BADGE_DEFINITIONS
    ]
