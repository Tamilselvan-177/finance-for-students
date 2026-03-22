from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from django.utils import timezone

from .models import Transaction, SMSPending
from .serializers import TransactionSerializer, SMSPendingSerializer
from progress.services import grant_xp, update_streak

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def receive_sms(request):
    """
    POST /api/track/sms/
    Receive raw SMS -> Extract (STUBBED) -> Save as Pending
    """
    raw_text = request.data.get("text", "")
    if not raw_text:
        return Response({"error": "No text provided"}, status=status.HTTP_400_BAD_REQUEST)

    # STUB: In future, this would call Gemini.
    parsed_data = {
        "amount": 180,
        "merchant": "Swiggy",
        "category": "Food",
        "type": "debit"
    }

    pending = SMSPending.objects.create(
        user=request.user,
        raw_sms=raw_text,
        parsed_json=parsed_data
    )

    return Response(SMSPendingSerializer(pending).data, status=status.HTTP_201_CREATED)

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

    return Response({
        "transaction": TransactionSerializer(tx).data,
        "xp_earned": xp_res.xp_earned,
        "level_up": xp_res.level_up,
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

        return Response({
            "transaction": TransactionSerializer(tx).data,
            "xp_earned": xp_res.xp_earned,
            "level_up": xp_res.level_up,
            "streak_message": streak_res.message
        }, status=status.HTTP_201_CREATED)

    return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def parse_voice_text(request):
    """
    POST /api/track/parse/
    STUBBED: In future calls Gemini to parse natural language.
    """
    text = request.data.get("text", "")
    # Simulating Gemini returning a list of parsed transactions
    parsed_results = [
        {"amount": 150, "category": "Food", "note": "lunch", "type": "debit"},
        {"amount": 80, "category": "Transport", "note": "auto", "type": "debit"}
    ]

    return Response({"results": parsed_results})

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def list_transactions(request):
    txs = Transaction.objects.filter(user=request.user).order_by('-date', '-created_at')
    return Response(TransactionSerializer(txs, many=True).data)
