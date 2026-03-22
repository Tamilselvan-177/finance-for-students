from django.contrib.auth.models import AbstractUser
from django.db import models
class User(AbstractUser):
    """
    Custom user model aligned to product doc.
    Username is kept for Django compatibility; we treat email as unique login identifier.
    """

    email = models.EmailField(unique=True)
    phone = models.CharField(max_length=32, blank=True)

    # Signup inputs
    course_years = models.PositiveSmallIntegerField(default=4)  # 3 or 4
    current_year = models.PositiveSmallIntegerField(default=1)  # 1..4
    monthly_income = models.PositiveIntegerField(default=0)

    # Game state
    phase = models.PositiveSmallIntegerField(default=1)  # 1..4
    zone = models.PositiveSmallIntegerField(default=1)  # 1..4
    level = models.PositiveSmallIntegerField(default=1)  # 1..100
    xp = models.PositiveIntegerField(default=0)
    xp_to_next = models.PositiveIntegerField(default=1000)
    hp = models.PositiveSmallIntegerField(default=100)

    # Adaptive unlock
    avg_monthly_income = models.PositiveIntegerField(default=0)
    save_rate = models.FloatField(default=0.10)  # 0.10 = 10%
    consistency_days = models.PositiveSmallIntegerField(default=30)
    unlock_target = models.PositiveIntegerField(default=0)

    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    USERNAME_FIELD = "email"
    REQUIRED_FIELDS = ["username"]
