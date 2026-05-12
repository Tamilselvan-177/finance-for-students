from django.conf import settings
from django.db import models


class CoachMessage(models.Model):
    class Role(models.TextChoices):
        AI = "ai", "ai"
        USER = "user", "user"

    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name="coach_messages",
    )
    role = models.CharField(max_length=8, choices=Role.choices)
    text = models.TextField()
    xp_earned = models.PositiveIntegerField(default=0)
    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ["created_at", "id"]

    def __str__(self) -> str:
        return f"{self.user_id}:{self.role}:{self.text[:32]}"
