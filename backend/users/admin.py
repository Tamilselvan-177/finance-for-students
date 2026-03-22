from django.contrib import admin
from django.contrib.auth.admin import UserAdmin
from .models import User

@admin.register(User)
class CustomUserAdmin(UserAdmin):
    fieldsets = UserAdmin.fieldsets + (
        ("Signup Info", {"fields": ("phone", "course_years", "current_year", "monthly_income")}),
        ("Game State", {"fields": ("phase", "zone", "level", "xp", "xp_to_next", "hp")}),
        ("Adaptive Targets", {"fields": ("avg_monthly_income", "save_rate", "consistency_days", "unlock_target")}),
    )
    list_display = ("email", "username", "level", "zone", "hp", "is_staff")
    list_filter = ("zone", "phase", "is_staff", "is_superuser")
    search_fields = ("email", "username", "first_name", "last_name")
