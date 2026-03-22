from django.conf import settings
from django.db import models


class Transaction(models.Model):
    class TxType(models.TextChoices):
        DEBIT = "debit", "debit"
        CREDIT = "credit", "credit"

    class Source(models.TextChoices):
        SMS = "sms", "sms"
        VOICE = "voice", "voice"
        MANUAL = "manual", "manual"

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="transactions")
    amount = models.PositiveIntegerField()
    category = models.CharField(max_length=32)
    type = models.CharField(max_length=8, choices=TxType.choices)
    source = models.CharField(max_length=16, choices=Source.choices)

    merchant = models.CharField(max_length=128, blank=True, default="")
    note = models.CharField(max_length=255, blank=True, default="")

    date = models.DateField()
    confirmed = models.BooleanField(default=True)

    created_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        indexes = [
            models.Index(fields=["user", "date"]),
            models.Index(fields=["user", "category", "date"]),
        ]


class SMSPending(models.Model):
    class Status(models.TextChoices):
        PENDING = "pending", "pending"
        CONFIRMED = "confirmed", "confirmed"
        REJECTED = "rejected", "rejected"

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="sms_pending")
    raw_sms = models.TextField()
    parsed_json = models.JSONField(null=True, blank=True)
    status = models.CharField(max_length=16, choices=Status.choices, default=Status.PENDING)
    received_at = models.DateTimeField(auto_now_add=True)

