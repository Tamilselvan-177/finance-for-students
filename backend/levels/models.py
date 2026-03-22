from django.conf import settings
from django.db import models


class Level(models.Model):
    level_number = models.PositiveSmallIntegerField(unique=True)  # 1..100
    zone = models.PositiveSmallIntegerField()  # 1..4
    title = models.CharField(max_length=200)

    lesson_text = models.TextField(default="")
    example_template = models.TextField(default="")

    quiz_questions = models.JSONField(default=list)  # list of {id,question,options,correctIndex,explanation}
    practical_prompt = models.TextField(blank=True, default="")
    practical_rubric = models.TextField(blank=True, default="")
    practical_schema = models.JSONField(default=dict)  # {prompt,scenarioText,inputFields:[{id,label,placeholder,type}],rubric}

    xp_reward = models.PositiveIntegerField(default=80)
    hp_penalty_fail = models.PositiveSmallIntegerField(default=0)

    def __str__(self) -> str:
        return f"Lv {self.level_number}: {self.title}"


class LevelProgress(models.Model):
    class Status(models.TextChoices):
        LOCKED = "locked", "locked"
        ACTIVE = "active", "active"
        COMPLETE = "complete", "complete"

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="level_progress")
    level = models.ForeignKey(Level, on_delete=models.CASCADE, related_name="progress_rows")
    status = models.CharField(max_length=16, choices=Status.choices, default=Status.LOCKED)

    quiz_score = models.PositiveSmallIntegerField(default=0)
    practical_score = models.PositiveSmallIntegerField(default=0)
    attempts = models.PositiveSmallIntegerField(default=0)
    mission_completed = models.BooleanField(default=False)
    completed_at = models.DateTimeField(null=True, blank=True)

    class Meta:
        unique_together = ("user", "level")
        indexes = [
            models.Index(fields=["user", "status"]),
            models.Index(fields=["user", "level"]),
        ]

