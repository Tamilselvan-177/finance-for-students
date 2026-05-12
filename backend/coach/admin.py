from django.contrib import admin

from .models import CoachMessage


@admin.register(CoachMessage)
class CoachMessageAdmin(admin.ModelAdmin):
    list_display = ("user", "role", "xp_earned", "created_at")
    list_filter = ("role", "created_at")
    search_fields = ("user__email", "user__username", "text")
