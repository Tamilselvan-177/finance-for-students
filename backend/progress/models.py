from django.conf import settings
from django.db import models


class XPLog(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="xp_logs")
    source = models.CharField(max_length=32)  # lesson/quiz/practical/mission/sms/voice/manual/streak
    amount = models.IntegerField()
    earned_at = models.DateTimeField(auto_now_add=True)


class HPLog(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="hp_logs")
    change_amount = models.IntegerField()
    reason = models.CharField(max_length=128)
    changed_at = models.DateTimeField(auto_now_add=True)


class Streak(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="streak_state")
    current_streak = models.PositiveIntegerField(default=0)
    longest_streak = models.PositiveIntegerField(default=0)
    last_log_date = models.DateField(null=True, blank=True)
    streak_freeze_available = models.BooleanField(default=False)


class PhaseProgress(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="phase_progress")
    current_phase = models.PositiveSmallIntegerField(default=1)
    avg_income = models.PositiveIntegerField(default=0)
    save_rate = models.FloatField(default=0.10)
    consistency_days = models.PositiveSmallIntegerField(default=30)
    unlock_target = models.PositiveIntegerField(default=0)
    current_saved = models.PositiveIntegerField(default=0)
    streak_days = models.PositiveIntegerField(default=0)
    zone_unlocked = models.PositiveSmallIntegerField(default=1)
    updated_at = models.DateTimeField(auto_now=True)
