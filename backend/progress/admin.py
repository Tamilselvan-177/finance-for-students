from django.contrib import admin
from .models import XPLog, HPLog, Streak, PhaseProgress

@admin.register(XPLog)
class XPLogAdmin(admin.ModelAdmin):
    list_display = ("user", "source", "amount", "earned_at")
    list_filter = ("source", "earned_at")
    search_fields = ("user__email",)

@admin.register(HPLog)
class HPLogAdmin(admin.ModelAdmin):
    list_display = ("user", "change_amount", "reason", "changed_at")
    list_filter = ("changed_at",)
    search_fields = ("user__email", "reason")

@admin.register(Streak)
class StreakAdmin(admin.ModelAdmin):
    list_display = ("user", "current_streak", "longest_streak", "last_log_date")
    search_fields = ("user__email",)

@admin.register(PhaseProgress)
class PhaseProgressAdmin(admin.ModelAdmin):
    list_display = ("user", "current_phase", "unlock_target", "current_saved", "zone_unlocked")
    list_filter = ("current_phase", "zone_unlocked")
    search_fields = ("user__email",)
