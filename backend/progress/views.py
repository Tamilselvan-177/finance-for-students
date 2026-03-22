from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from django.db.models import Sum
from datetime import timedelta
from django.utils import timezone

from tracking.models import Transaction
from users.models import User
from .models import XPLog, HPLog, Streak, PhaseProgress

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def home_data(request):
    """
    GET /api/home/
    Returns data matching the Android HomeData model structure exactly.
    """
    user = request.user
    today = timezone.localdate()
    month_start = today.replace(day=1)

    income = Transaction.objects.filter(
        user=user, type=Transaction.TxType.CREDIT, date__gte=month_start
    ).aggregate(s=Sum('amount'))['s'] or 0

    spent = Transaction.objects.filter(
        user=user, type=Transaction.TxType.DEBIT, date__gte=month_start
    ).aggregate(s=Sum('amount'))['s'] or 0

    saved = income - spent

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
            "xp": user.xp,
            "xpToNext": user.xp_to_next,
            "hp": user.hp,
            "streak": getattr(user, 'streak_state', None).current_streak if hasattr(user, 'streak_state') else 0,
            "phase": user.phase,
            "monthlySaved": max(0, saved),
            "monthlyIncome": user.monthly_income,
            "monthlySpent": spent,
            "budgetLeft": max(0, user.monthly_income - spent)
        },
        "streakDays": streak_days,
        "coachMessage": f"You've saved ₹{max(0, saved)} this month. Keep it up!",
        "stats": stats_list,
        "zoneQuest": {
            "title": f"Unlock Zone {user.zone + 1}",
            "description": "Maintain your streak and savings target",
            "progressPercent": min(100, int((max(0, saved) / user.unlock_target * 100) if user.unlock_target > 0 else 0)),
            "condition1Label": f"Save ₹{user.unlock_target}",
            "condition1Done": saved >= user.unlock_target,
            "condition2Label": f"{user.consistency_days} Day Streak",
            "condition2Done": False
        },
        "missions": [
            {"id": "1", "title": "Log 3 expenses", "xpReward": 50, "progressPercent": 33, "icon": "📝", "accentZone": "plum", "completed": False}
        ],
        "badges": []
    })

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def zone_progress(request):
    user = request.user
    return Response({
        "currentPhase": user.phase,
        "targetAmount": user.unlock_target,
        "consistencyRequired": user.consistency_days,
        "saveRate": user.save_rate
    })
