import json
import os
import re
from urllib import error as urllib_error
from urllib import request as urllib_request

from django.utils import timezone
from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response

from badges.services import sync_user_badges
from progress.services import grant_xp, refresh_user_progress, update_streak
from .models import SMSPending, Transaction
from .serializers import SMSPendingSerializer, TransactionSerializer


CATEGORY_KEYWORDS = {
    "Food": ["food", "lunch", "dinner", "breakfast", "snack", "swiggy", "zomato", "restaurant", "chai", "coffee"],
    "Transport": ["uber", "ola", "auto", "bus", "train", "metro", "petrol", "fuel", "cab", "transport"],
    "Shopping": ["amazon", "flipkart", "shopping", "store", "mall", "myntra"],
    "Study": ["book", "books", "fees", "course", "exam", "college", "study", "notes"],
    "Health": ["doctor", "hospital", "medicine", "pharmacy", "health"],
    "Income": ["salary", "credit", "credited", "receive", "received", "refund", "friend", "stipend", "income", "cashback", "earned", "deposit", "deposited", "got"],
}

CREDIT_KEYWORDS = [
    "credit",
    "credited",
    "receive",
    "received",
    "got",
    "refund",
    "deposited",
    "deposit",
    "income",
    "salary",
    "stipend",
    "cashback",
    "earned",
    "earning",
    "incoming",
]

DEBIT_KEYWORDS = [
    "debit",
    "debited",
    "spent",
    "spend",
    "paid",
    "pay",
    "purchase",
    "bought",
    "buy",
    "txn",
    "sent",
    "withdraw",
    "withdrew",
]


def _clean_amount(value):
    if value is None:
        return 0
    try:
        if isinstance(value, str):
            value = value.replace(",", "").replace("₹", "").replace("rs.", "").replace("rs", "").strip()
        return max(0, int(float(value)))
    except (TypeError, ValueError):
        return 0


def _infer_type(text: str, default_type: str | None = None) -> str:
    lowered = text.lower()
    if any(word in lowered for word in CREDIT_KEYWORDS):
        return "credit"
    if any(word in lowered for word in DEBIT_KEYWORDS):
        return "debit"
    return default_type or "debit"


def _infer_category(text: str, tx_type: str) -> str:
    lowered = text.lower()
    if tx_type == "credit":
        return "Income"
    for category, words in CATEGORY_KEYWORDS.items():
        if any(word in lowered for word in words):
            return category
    return "Shopping" if "shop" in lowered else "Food"


def _extract_amount(text: str) -> int:
    patterns = [
        r"(?:rs\.?|inr|₹)\s*([0-9,]+(?:\.[0-9]{1,2})?)",
        r"([0-9,]+(?:\.[0-9]{1,2})?)\s*(?:rs\.?|inr|rupees)",
        r"\b([0-9]{2,6})\b",
    ]
    for pattern in patterns:
        match = re.search(pattern, text, flags=re.IGNORECASE)
        if match:
            return _clean_amount(match.group(1))
    return 0


def _extract_merchant(text: str, tx_type: str) -> str:
    patterns = [
        r"\bat\s+([A-Za-z0-9&.\- ]+)",
        r"\bfrom\s+([A-Za-z0-9&.\- ]+)",
        r"\bto\s+([A-Za-z0-9&.\- ]+)",
    ]
    for pattern in patterns:
        match = re.search(pattern, text, flags=re.IGNORECASE)
        if match:
            candidate = re.split(
                r"\s+(?:on|via|ref|avl|bal|utr)\b",
                match.group(1),
                maxsplit=1,
                flags=re.IGNORECASE,
            )[0].strip(" .,-")
            if candidate:
                return candidate[:128]
    return "Incoming transfer" if tx_type == "credit" else "Detected transaction"


def _normalize_result(item: dict | None, source_text: str, default_type: str | None = None) -> dict | None:
    item = item or {}
    note = (item.get("note") or source_text).strip()
    combined_text = " ".join(part for part in [source_text, note] if part).strip()
    parsed_type = str(item.get("type") or "").strip().lower()
    if parsed_type not in {"credit", "debit"}:
        parsed_type = ""
    tx_type = parsed_type or _infer_type(combined_text, default_type=default_type)
    amount = _clean_amount(item.get("amount")) or _extract_amount(note) or _extract_amount(source_text)
    if amount <= 0:
        return None

    return {
        "amount": amount,
        "category": item.get("category") or _infer_category(combined_text, tx_type),
        "type": tx_type,
        "note": note[:255],
        "merchant": (item.get("merchant") or _extract_merchant(combined_text, tx_type))[:128],
    }


def _extract_json_candidate(raw_text: str) -> str | None:
    raw_text = raw_text.strip()
    if not raw_text:
        return None
    if raw_text.startswith("{") or raw_text.startswith("["):
        return raw_text
    match = re.search(r"(\{.*\}|\[.*\])", raw_text, flags=re.DOTALL)
    return match.group(1) if match else None


def _parse_with_ollama(text: str, expect_many: bool) -> list[dict] | None:
    ollama_url = os.getenv("OLLAMA_URL", "http://127.0.0.1:11434/api/generate")
    ollama_model = os.getenv("OLLAMA_MODEL", "phi:latest")
    prompt = f"""
Extract transaction data from this text.
Return ONLY JSON in this schema:
{{
  "results": [
    {{
      "amount": 150,
      "category": "Food",
      "type": "debit",
      "note": "lunch",
      "merchant": "Swiggy"
    }}
  ]
}}

Rules:
- categories must be one of Food, Transport, Shopping, Study, Fun, Health, Income
- type must be debit or credit
- amount must be integer
- if there is one transaction, still return one item in results
- if there are multiple transactions, return all of them

Text:
{text}
""".strip()

    payload = json.dumps(
        {
            "model": ollama_model,
            "prompt": prompt,
            "stream": False,
            "format": "json",
        }
    ).encode("utf-8")
    request = urllib_request.Request(
        ollama_url,
        data=payload,
        headers={"Content-Type": "application/json"},
        method="POST",
    )

    try:
        with urllib_request.urlopen(request, timeout=8) as response:
            body = json.loads(response.read().decode("utf-8"))
    except (urllib_error.URLError, TimeoutError, json.JSONDecodeError):
        return None

    response_text = body.get("response", "")
    candidate = _extract_json_candidate(response_text)
    if not candidate:
        return None

    try:
        parsed = json.loads(candidate)
    except json.JSONDecodeError:
        return None

    raw_results = parsed.get("results") if isinstance(parsed, dict) else parsed
    if not isinstance(raw_results, list):
        raw_results = [raw_results]

    normalized = [_normalize_result(item if isinstance(item, dict) else {}, text) for item in raw_results]
    results = [item for item in normalized if item]
    if not expect_many and results:
        return [results[0]]
    return results or None


def _heuristic_parse_many(text: str) -> list[dict]:
    base_type = _infer_type(text)
    segments = [segment.strip() for segment in re.split(r",| and | then ", text) if segment.strip()]
    parsed = []
    current_type = base_type

    for segment in segments:
        current_type = _infer_type(segment, default_type=current_type)
        item = _normalize_result({}, segment, default_type=current_type)
        if item:
            parsed.append(item)

    if parsed:
        return parsed

    fallback = _normalize_result({}, text, default_type=base_type)
    return [fallback] if fallback else []


def _parse_transactions(text: str, expect_many: bool = True) -> list[dict]:
    parsed = _parse_with_ollama(text, expect_many=expect_many)
    if parsed:
        return parsed
    fallback = _heuristic_parse_many(text)
    return fallback if expect_many else fallback[:1]

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def receive_sms(request):
    """
    POST /api/track/sms/
    Receive raw SMS -> Detect transaction -> Save as Pending
    """
    raw_text = request.data.get("text", "")
    if not raw_text:
        return Response({"error": "No text provided"}, status=status.HTTP_400_BAD_REQUEST)

    parsed_results = _parse_transactions(raw_text, expect_many=False)
    if not parsed_results:
        return Response({"error": "Could not detect a transaction from the SMS"}, status=status.HTTP_400_BAD_REQUEST)

    parsed_data = parsed_results[0]

    pending = SMSPending.objects.create(
        user=request.user,
        raw_sms=raw_text,
        parsed_json=parsed_data
    )

    return Response(
        {
            "id": str(pending.id),
            "raw_sms": pending.raw_sms,
            "amount": parsed_data["amount"],
            "merchant": parsed_data["merchant"],
            "category": parsed_data["category"],
            "type": parsed_data["type"],
        },
        status=status.HTTP_201_CREATED
    )

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def confirm_transaction(request, pk):
    """
    POST /api/track/confirm/{id}/
    Confirm pending SMS -> Save as Transaction -> Award XP
    """
    try:
        pending = SMSPending.objects.get(pk=pk, user=request.user, status=SMSPending.Status.PENDING)
    except SMSPending.DoesNotExist:
        return Response({"error": "Pending transaction not found"}, status=status.HTTP_404_NOT_FOUND)

    data = pending.parsed_json
    tx = Transaction.objects.create(
        user=request.user,
        amount=data['amount'],
        merchant=data['merchant'],
        category=data['category'],
        type=data['type'],
        source=Transaction.Source.SMS,
        date=timezone.localdate(),
        confirmed=True
    )

    pending.status = SMSPending.Status.CONFIRMED
    pending.save()

    # Award XP for SMS confirmation
    xp_res = grant_xp(request.user, 80, "sms")
    streak_res = update_streak(request.user)
    promotion_res = refresh_user_progress(request.user)
    sync_user_badges(request.user)

    return Response({
        "transaction": TransactionSerializer(tx).data,
        "xp_earned": xp_res.xp_earned,
        "level_up": any(
            result.level_up for result in (xp_res, streak_res, promotion_res) if result is not None
        ),
        "zone_unlock": promotion_res.zone_unlock,
        "streak_message": streak_res.message
    })

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def manual_entry(request):
    """
    POST /api/track/manual/
    """
    # Create a copy of the data to add required fields
    data = request.data.copy()

    serializer = TransactionSerializer(data=data)
    if serializer.is_valid():
        # Pass required model fields during save
        tx = serializer.save(
            user=request.user,
            source=Transaction.Source.MANUAL,
            confirmed=True,
            date=timezone.localdate()
        )

        # Award XP for manual entry
        xp_res = grant_xp(request.user, 40, "manual")
        streak_res = update_streak(request.user)
        promotion_res = refresh_user_progress(request.user)
        sync_user_badges(request.user)

        return Response({
            "transaction": TransactionSerializer(tx).data,
            "xp_earned": xp_res.xp_earned,
            "level_up": any(
                result.level_up for result in (xp_res, streak_res, promotion_res) if result is not None
            ),
            "zone_unlock": promotion_res.zone_unlock,
            "streak_message": streak_res.message
        }, status=status.HTTP_201_CREATED)

    return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def parse_voice_text(request):
    """
    POST /api/track/parse/
    Parse natural language into one or more transactions.
    """
    text = request.data.get("text", "")
    if not text:
        return Response({"error": "No text provided"}, status=status.HTTP_400_BAD_REQUEST)

    parsed_results = _parse_transactions(text, expect_many=True)
    if not parsed_results:
        return Response({"error": "Could not parse any transactions"}, status=status.HTTP_400_BAD_REQUEST)

    return Response({"results": parsed_results})

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def list_transactions(request):
    txs = Transaction.objects.filter(user=request.user).order_by('-date', '-created_at')
    return Response(TransactionSerializer(txs, many=True).data)


@api_view(['GET'])
@permission_classes([IsAuthenticated])
def transaction_history(request):
    page = max(1, int(request.query_params.get("page", 1) or 1))
    page_size = min(30, max(10, int(request.query_params.get("page_size", 20) or 20)))

    txs = Transaction.objects.filter(user=request.user).order_by('-date', '-created_at')
    total_count = txs.count()
    start = (page - 1) * page_size
    end = start + page_size
    page_items = txs[start:end]

    return Response({
        "results": TransactionSerializer(page_items, many=True).data,
        "page": page,
        "pageSize": page_size,
        "hasMore": end < total_count,
    })
