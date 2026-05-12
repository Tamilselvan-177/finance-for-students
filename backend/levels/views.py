from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from django.utils import timezone

from badges.services import sync_user_badges
from .models import Level, LevelProgress
from .serializers import LevelSerializer, LevelDetailSerializer, LevelProgressSerializer
from progress.services import advance_level_from_content, apply_hp_change, grant_xp, refresh_user_progress

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def list_levels(request):
    """
    GET /api/levels/
    """
    refresh_user_progress(request.user)
    levels = Level.objects.all().order_by('level_number')
    serializer = LevelSerializer(levels, many=True, context={'request': request})
    return Response(serializer.data)

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def level_detail(request, level_number):
    """
    GET /api/levels/{level_number}/
    """
    try:
        level = Level.objects.get(level_number=level_number)
    except Level.DoesNotExist:
        return Response({"error": "Level not found"}, status=status.HTTP_404_NOT_FOUND)

    refresh_user_progress(request.user)
    serializer = LevelDetailSerializer(level, context={'request': request})
    return Response(serializer.data)

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def submit_quiz(request, level_number):
    """
    POST /api/levels/{level_number}/quiz/
    """
    try:
        level = Level.objects.get(level_number=level_number)
    except Level.DoesNotExist:
        return Response({"error": "Level not found"}, status=status.HTTP_404_NOT_FOUND)

    answers = request.data.get("answers", []) # list of indices
    # Simple validation: compare against quiz_questions correctIndex
    correct_count = 0
    total = len(level.quiz_questions)

    for i, q in enumerate(level.quiz_questions):
        if i < len(answers) and answers[i] == q.get('correctIndex'):
            correct_count += 1

    score_pct = (correct_count / total * 100) if total > 0 else 0
    passed = score_pct >= 100 # Requirement: Must answer all 3 correctly for bonus

    progress, _ = LevelProgress.objects.get_or_create(user=request.user, level=level)
    progress.quiz_score = correct_count
    progress.attempts += 1

    xp_res = None
    hp_res = None
    content_res = None
    promotion_res = None

    if passed:
        xp_res = grant_xp(request.user, 120, "quiz") # High reward for perfection
        if progress.status != LevelProgress.Status.COMPLETE:
            progress.status = LevelProgress.Status.COMPLETE
            progress.completed_at = timezone.now()
        content_res = advance_level_from_content(request.user, level.level_number)
        promotion_res = refresh_user_progress(request.user)
        sync_user_badges(request.user)
    else:
        # Penalize HP if they fail evaluation levels (multiples of 5)
        if level.level_number % 5 == 0 and score_pct < 70:
            hp_res = apply_hp_change(request.user, -level.hp_penalty_fail or -20, "Failed evaluation gate")

    progress.save()

    return Response({
        "score": correct_count,
        "total": total,
        "passed": passed,
        "xp_earned": xp_res.xp_earned if xp_res else 0,
        "hp_changed": hp_res.hp_changed if hp_res else 0,
        "level_up": any(
            result.level_up for result in (xp_res, content_res, promotion_res) if result is not None
        ),
        "zone_unlock": any(
            result.zone_unlock for result in (xp_res, content_res, promotion_res) if result is not None
        ),
        "new_level": max(
            [request.user.level] + [result.new_level for result in (xp_res, content_res, promotion_res) if result is not None]
        ),
        "message": "Excellent!" if passed else "Try again to get full marks!"
    })

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def submit_practical(request, level_number):
    """
    POST /api/levels/{level_number}/practical/
    STUBBED: Gemini evaluation
    """
    # Simulate high pass
    return Response({
        "score": 85,
        "passed": True,
        "xp_earned": 200,
        "feedback": "Your budget plan is solid and realistic."
    })
