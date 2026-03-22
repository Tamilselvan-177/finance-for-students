from django.contrib import admin
from .models import Level, LevelProgress

@admin.register(Level)
class LevelAdmin(admin.ModelAdmin):
    list_display = ("level_number", "zone", "title", "xp_reward")
    list_filter = ("zone",)
    search_fields = ("title", "lesson_text")
    ordering = ("level_number",)

@admin.register(LevelProgress)
class LevelProgressAdmin(admin.ModelAdmin):
    list_display = ("user", "level", "status", "completed_at")
    list_filter = ("status", "level__zone")
    search_fields = ("user__email", "level__title")
