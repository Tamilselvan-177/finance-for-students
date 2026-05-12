import json
import os
from urllib import error as urllib_error
from urllib import request as urllib_request

from django.db.models import Sum
from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response

from tracking.models import Transaction
from .models import CoachMessage
from .serializers import CoachChatRequestSerializer, CoachMessageSerializer


def _quick_chips_for(user) -> list[str]:
    chips_by_zone = {
        1: [
            "How can I cut daily food spending?",
            "Show me one saving habit for this week",
            "How do I track expenses better?",
        ],
        2: [
            "How can I earn from my skills?",
            "What should I put on my resume?",
            "How do I find internships faster?",
        ],
        3: [
            "Explain SIP in simple words",
            "How do I start investing safely?",
            "What is a good first investment habit?",
        ],
        4: [
            "How should I think about FIRE?",
            "Explain tax planning simply",
            "What is a smart long-term plan for me?",
        ],
    }
    return chips_by_zone.get(user.zone, chips_by_zone[1])


def _focus_area_for(user) -> str:
    focus_by_zone = {
        1: "Zone 1 · Expense awareness and savings habits",
        2: "Zone 2 · Earning skills and career launch",
        3: "Zone 3 · Investing basics and consistency",
        4: "Zone 4 · Wealth building and financial freedom",
    }
    return focus_by_zone.get(user.zone, focus_by_zone[1])


def _recent_finance_context(user) -> dict:
    income = (
        Transaction.objects.filter(user=user, type=Transaction.TxType.CREDIT)
        .aggregate(total=Sum("amount"))
        .get("total")
        or 0
    )
    spent = (
        Transaction.objects.filter(user=user, type=Transaction.TxType.DEBIT)
        .aggregate(total=Sum("amount"))
        .get("total")
        or 0
    )
    recent_transactions = list(
        Transaction.objects.filter(user=user)
        .order_by("-created_at")[:5]
        .values("amount", "category", "type", "merchant", "note")
    )
    return {
        "income": income,
        "spent": spent,
        "saved": max(0, income - spent),
        "recent_transactions": recent_transactions,
    }


def _application_knowledge() -> str:
    return """
Application overview:
- FinanceForStudent is a gamified student personal finance app.
- The user starts with Signup or Login.
- After login, the main app has 4 tabs: Home, Track, Levels, and Coach.

App flow from start to end:
1. Signup/Login:
   - The user creates an account with name, email, password, phone, course duration, current year, and monthly income.
   - JWT auth is used for login sessions.
2. Home:
   - Shows level, zone, XP, HP, streak, income, spending, savings, budget left, quest progress, missions, and coach message.
   - Home is the summary dashboard of the student's progress.
3. Track:
   - The user can log debit or credit manually.
   - The app can parse typed/speech expense text.
   - The app can detect finance-style SMS and prepare transactions for confirmation.
   - Tracking updates spending, savings, streak behavior, and XP-related progress.
4. Levels:
   - The app has 100 levels split across 4 zones.
   - Zone 1: Money Awareness
   - Zone 2: Career Launchpad
   - Zone 3: Investing Basics
   - Zone 4: Financial Freedom
   - Each level contains a lesson, example, and quiz.
   - Completing a level gives XP and can move the user to the next level.
5. Coach:
   - The coach explains app features, finance concepts, user progress, savings habits, earning ideas, and investing basics.
   - The coach should answer both finance questions and app-usage questions.
6. Zone unlock / long-term progression:
   - Users move through zones by improving saving behavior, consistency, and level progress.
   - The app combines finance tracking with gamified growth.

Important concepts:
- XP = progress points earned by actions like tracking and quizzes.
- HP = health/discipline score for the user journey.
- Zone = stage of financial growth.
- Level = lesson number inside a zone.
- Streak = consistency of daily logging behavior.

How to explain the app:
- If the user asks what the app does, explain it as a finance learning + tracking + gamification system.
- If the user asks start-to-end flow, explain signup -> home -> track -> levels -> coach -> zone progress.
- If the user asks about a specific tab, explain that tab clearly and simply.
""".strip()


def _is_app_question(user_message: str) -> bool:
    lower = user_message.lower()
    app_keywords = [
        "application", "app", "project", "start to end", "whole app",
        "how this app works", "how application works", "flow", "from start",
        "end to end", "what is this app", "why this application",
        "home tab", "track tab", "levels tab", "coach tab",
        "signup", "login", "screen", "page", "zone", "level system",
    ]
    return any(keyword in lower for keyword in app_keywords)


def _build_prompt(user, user_message: str) -> str:
    finance = _recent_finance_context(user)
    recent_text = "\n".join(
        f"- {tx['type']} ₹{tx['amount']} on {tx['category']} ({tx['merchant'] or tx['note'] or 'no note'})"
        for tx in finance["recent_transactions"][:3]
    ) or "- No recent transactions yet"
    app_context = _application_knowledge() if _is_app_question(user_message) else ""

    return f"""
You are FinanceForStudent Coach, a friendly AI mentor for college students in India.
Keep responses practical, encouraging, and short: 3 to 6 sentences max.
Use simple language. Focus on actionable advice, not theory-heavy lectures.
Only explain the full app flow when the user is clearly asking about the app or a screen.
If the user asks a finance question, answer that finance question directly.
Avoid repeating the same generic explanation across different questions.
Keep the answer under 120 words.

Student context:
- Name: {user.first_name or user.username}
- Zone: {user.zone}
- Level: {user.level}
- Phase: {user.phase}
- XP: {user.xp}/{user.xp_to_next}
- HP: {user.hp}
- Monthly income: ₹{user.monthly_income}
- Total tracked income: ₹{finance['income']}
- Total tracked spend: ₹{finance['spent']}
- Estimated saved: ₹{finance['saved']}

Product knowledge:
{app_context}

Recent transactions:
{recent_text}

User message:
{user_message}
""".strip()


def _build_home_prompt(user) -> str:
    finance = _recent_finance_context(user)
    return f"""
You are FinanceForStudent Coach.
Write exactly 1 short motivational coaching message for the Home screen.
Keep it under 28 words.
Be practical, warm, and specific to the student's current finance situation.
Do not use bullet points.

Student context:
- Name: {user.first_name or user.username}
- Zone: {user.zone}
- Level: {user.level}
- XP: {user.xp}/{user.xp_to_next}
- HP: {user.hp}
- Monthly income: ₹{user.monthly_income}
- Total tracked income: ₹{finance['income']}
- Total tracked spend: ₹{finance['spent']}
- Estimated saved: ₹{finance['saved']}
""".strip()


def _ollama_reply(prompt: str) -> str | None:
    ollama_url = os.getenv("OLLAMA_URL", "http://127.0.0.1:11434/api/generate")
    ollama_model = os.getenv("OLLAMA_MODEL", "phi:latest")
    payload = json.dumps(
        {
            "model": ollama_model,
            "prompt": prompt,
            "stream": False,
            "options": {
                "temperature": 0.3,
                "num_predict": 160,
            },
        }
    ).encode("utf-8")
    request = urllib_request.Request(
        ollama_url,
        data=payload,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    try:
        with urllib_request.urlopen(request, timeout=45) as response:
            body = json.loads(response.read().decode("utf-8"))
    except (urllib_error.URLError, TimeoutError, json.JSONDecodeError):
        return None

    text = (body.get("response") or "").strip()
    return text or None


def home_coach_message_for(user) -> str:
    reply = _ollama_reply(_build_home_prompt(user))
    if reply:
        return " ".join(reply.split())[:220]

    finance = _recent_finance_context(user)
    if finance["spent"] > finance["saved"] and finance["spent"] > 0:
        return (
            f"You have spent ₹{finance['spent']} so far. Cut one repeat expense this week and protect your budget with a simple daily spending cap."
        )
    if finance["saved"] > 0:
        return (
            f"You have already saved about ₹{finance['saved']}. Keep the streak alive and turn that into one repeat saving habit this week."
        )
    return (
        f"Start with one tiny win today: log every expense for the next 3 days so I can guide you with sharper advice."
    )


def _fallback_reply(user, user_message: str) -> str:
    lower = user_message.lower()
    finance = _recent_finance_context(user)
    if any(keyword in lower for keyword in [
        "application", "app", "project", "start to end", "whole app", "how this app works",
        "how application works", "flow", "from start", "end to end", "what is this app",
        "why this application", "home", "track", "level", "levels", "coach", "signup", "login", "zone"
    ]):
        return (
            "This app starts with signup or login, then takes the student into four main tabs: Home, Track, Levels, and Coach. "
            "Home shows progress, savings, XP, HP, streak, and goals. Track logs debit and credit using manual entry, voice text, or SMS detection. "
            "Levels teaches 100 finance lessons across 4 zones with quizzes and XP rewards. Coach explains both finance topics and how to use the app from start to end."
        )
    if any(keyword in lower for keyword in ["save", "saving", "spent", "spending", "expense", "budget", "food", "transport", "reduce", "cut"]):
        return (
            f"You have tracked about ₹{finance['spent']} in spending and saved around ₹{finance['saved']}. "
            "Pick one small category to cut this week, like food or transport, and set a simple daily limit. "
            "Log every spend for 3 days and we can review the pattern together."
        )
    if any(keyword in lower for keyword in ["earn", "job", "intern", "resume", "skill"]):
        return (
            "Start with one skill you can show quickly, then create one proof-of-work sample and one clean resume bullet. "
            "Apply consistently instead of randomly, and track how many applications or outreach messages you send each week."
        )
    if any(keyword in lower for keyword in ["invest", "sip", "mutual fund", "stock"]):
        return (
            "Start simple: first build a stable saving habit, then learn SIP and index funds before chasing returns. "
            "Consistency matters more than timing for most beginners."
        )
    return (
        f"You are in Zone {user.zone} at Level {user.level}, so the best next step is one small action you can repeat this week. "
        "Ask me about saving, spending, earning, or investing and I will guide you with a practical plan."
    )


def _ensure_welcome_message(user) -> None:
    if CoachMessage.objects.filter(user=user).exists():
        return
    CoachMessage.objects.create(
        user=user,
        role=CoachMessage.Role.AI,
        text=(
            f"Hey {user.first_name or 'there'}! I am your finance coach. "
            f"You are in Zone {user.zone}, Level {user.level}. "
            "Ask me about saving, spending, income, or investing and I will guide you with practical next steps."
        ),
    )


def _coach_payload(user) -> dict:
    _ensure_welcome_message(user)
    messages = CoachMessage.objects.filter(user=user).order_by("-created_at", "-id")[:20]
    ordered_messages = list(reversed(list(messages)))
    return {
        "zone": user.zone,
        "focusArea": _focus_area_for(user),
        "chatHistory": CoachMessageSerializer(ordered_messages, many=True).data,
        "quickChips": _quick_chips_for(user),
    }


@api_view(["GET"])
@permission_classes([IsAuthenticated])
def coach_data(request):
    return Response(_coach_payload(request.user))


@api_view(["POST"])
@permission_classes([IsAuthenticated])
def coach_chat(request):
    serializer = CoachChatRequestSerializer(data=request.data)
    serializer.is_valid(raise_exception=True)
    message = serializer.validated_data["message"].strip()
    if not message:
        return Response({"error": "Message is required"}, status=status.HTTP_400_BAD_REQUEST)

    user = request.user
    CoachMessage.objects.create(
        user=user,
        role=CoachMessage.Role.USER,
        text=message,
    )
    reply = _ollama_reply(_build_prompt(user, message)) or _fallback_reply(user, message)
    CoachMessage.objects.create(
        user=user,
        role=CoachMessage.Role.AI,
        text=reply,
    )
    return Response(_coach_payload(user), status=status.HTTP_201_CREATED)
