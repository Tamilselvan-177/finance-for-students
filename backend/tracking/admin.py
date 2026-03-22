from django.contrib import admin
from .models import Transaction, SMSPending

@admin.register(Transaction)
class TransactionAdmin(admin.ModelAdmin):
    list_display = ("user", "amount", "category", "type", "merchant", "date", "confirmed")
    list_filter = ("type", "source", "category", "confirmed", "date")
    search_fields = ("user__email", "merchant", "note")
    date_hierarchy = "date"

@admin.register(SMSPending)
class SMSPendingAdmin(admin.ModelAdmin):
    list_display = ("user", "status", "received_at")
    list_filter = ("status", "received_at")
    search_fields = ("user__email", "raw_sms")
