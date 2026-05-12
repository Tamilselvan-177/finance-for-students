from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from django.db.models import IntegerField, Sum, Value
from django.db.models.functions import Coalesce
from datetime import timedelta
from django.utils import timezone

from badges.services import sync_user_badges
from coach.views import home_coach_message_for
from tracking.models import Transaction
from users.models import User
from .models import XPLog, HPLog, Streak, PhaseProgress
from .services import current_streak_days, next_zone_status, refresh_user_progress


def leaderboard_for(user, limit=10):
    rows = []
    current_user_row = None

    ranked_users = User.objects.annotate(
        total_xp=Coalesce(Sum('xp_logs__amount'), Value(0), output_field=IntegerField())
    ).order_by('-total_xp', 'id')

    for rank, other_user in enumerate(ranked_users, start=1):
        entry = {
            "rank": rank,
            "name": other_user.first_name or other_user.username,
            "xp": int(other_user.total_xp or 0),
            "isCurrentUser": other_user.id == user.id,
        }
        if other_user.id == user.id:
            current_user_row = entry
        if rank <= limit:
            rows.append(entry)

    if current_user_row and not any(item["isCurrentUser"] for item in rows):
        rows.append(current_user_row)

    return rows

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def home_data(request):
    """
    GET /api/home/
    Returns data matching the Android HomeData model structure exactly.
    """
    user = request.user
    today = timezone.localdate()
    refresh_user_progress(user, today=today)
    month_start = today.replace(day=1)

    income = Transaction.objects.filter(
        user=user, type=Transaction.TxType.CREDIT, date__gte=month_start
    ).aggregate(s=Sum('amount'))['s'] or 0

    spent = Transaction.objects.filter(
        user=user, type=Transaction.TxType.DEBIT, date__gte=month_start
    ).aggregate(s=Sum('amount'))['s'] or 0

    saved = max(0, income - spent)
    streak_count = current_streak_days(user)
    zone_status = next_zone_status(user, today=today)
    xp_display = min(user.xp, user.xp_to_next)
    badges = sync_user_badges(user, today=today)
    leaderboard = leaderboard_for(user)

    # Streak days (last 7 days)
    streak_days = []
    for i in range(6, -1, -1):
        d = today - timedelta(days=i)
        has_log = Transaction.objects.filter(user=user, date=d).exists()
        streak_days.append({
            "dayLabel": d.strftime('%a')[0], # M, T, W...
            "status": "done" if has_log else ("today" if d == today else "missed")
        })

    # Prepare stats as a LIST of StatCard objects
    stats_list = [
        {"label": "Income", "value": f"₹{income}", "icon": "💰", "accentZone": "teal"},
        {"label": "Spent", "value": f"₹{spent}", "icon": "🛒", "accentZone": "rose"},
        {"label": "Saved", "value": f"₹{max(0, saved)}", "icon": "📈", "accentZone": "gold"},
        {"label": "Budget Left", "value": f"₹{max(0, user.monthly_income - spent)}", "icon": "🛡️", "accentZone": "plum"}
    ]

    return Response({
        "user": {
            "id": str(user.id),
            "name": user.first_name or user.username,
            "level": user.level,
            "zone": user.zone,
            "xp": xp_display,
            "xpToNext": user.xp_to_next,
            "hp": user.hp,
            "streak": streak_count,
            "phase": user.phase,
            "monthlySaved": saved,
            "monthlyIncome": user.monthly_income,
            "monthlySpent": spent,
            "budgetLeft": max(0, user.monthly_income - spent)
        },
        "streakDays": streak_days,
        "coachMessage": home_coach_message_for(user),
        "stats": stats_list,
        "zoneQuest": {
            "title": "All zones unlocked" if not zone_status["has_next_zone"] else f"Unlock Zone {zone_status['next_zone']}",
            "description": (
                "You have completed the full journey."
                if not zone_status["has_next_zone"]
                else f"Finish Level {zone_status['gate_level']} and meet both unlock targets."
            ),
            "progressPercent": zone_status["progress_percent"],
            "condition1Label": (
                "Final zone complete"
                if not zone_status["has_next_zone"]
                else f"₹{zone_status['saved_amount']} / ₹{zone_status['save_target']} saved"
            ),
            "condition1Done": zone_status["save_met"],
            "condition2Label": (
                "Streak complete"
                if not zone_status["has_next_zone"]
                else f"{zone_status['streak_days']} / {zone_status['streak_required']} streak days"
            ),
            "condition2Done": zone_status["streak_met"]
        },
        "missions": [
            {"id": "1", "title": "Log 3 expenses", "xpReward": 50, "progressPercent": 33, "icon": "📝", "accentZone": "plum", "completed": False}
        ],
        "badges": badges,
        "leaderboard": leaderboard,
    })

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def zone_progress(request):
    user = request.user
    refresh_user_progress(user)
    return Response({
        "currentPhase": user.phase,
        "targetAmount": user.unlock_target,
        "consistencyRequired": user.consistency_days,
        "saveRate": user.save_rate
    })
