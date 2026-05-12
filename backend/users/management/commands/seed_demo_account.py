from django.core.management.base import BaseCommand
from django.utils import timezone

from progress.models import Streak
from progress.services import recompute_user_phase_and_target
from users.models import User


class Command(BaseCommand):
    help = (
        "Create or update a demo login aligned with app MockData "
        "(zone 1, level 12, XP streak-ready)."
    )

    def add_arguments(self, parser):
        parser.add_argument(
            "--email",
            default="demo@student.local",
            help="Demo account email (also username)",
        )
        parser.add_argument(
            "--password",
            default="demo1234",
            help="Password (only applied when the account is first created)",
        )

    def handle(self, *args, **options):
        email = options["email"]
        password = options["password"]

        user, created = User.objects.get_or_create(
            email=email,
            defaults={
                "username": email,
                "first_name": "Arun",
                "phone": "",
                "course_years": 4,
                "current_year": 2,
                "monthly_income": 8400,
            },
        )
        if created:
            user.set_password(password)
            self.stdout.write(self.style.SUCCESS(f"Created demo user {email}"))
        else:
            self.stdout.write(f"Updating existing user {email}")

        user.username = user.email
        user.zone = 1
        user.level = 12
        user.xp = 620
        user.xp_to_next = 1000
        user.hp = 82
        if user.monthly_income == 0:
            user.monthly_income = 8400
        user.save()
        recompute_user_phase_and_target(user)

        Streak.objects.update_or_create(
            user=user,
            defaults={
                "current_streak": 7,
                "longest_streak": 7,
                "last_log_date": timezone.localdate(),
            },
        )

        self.stdout.write(
            self.style.SUCCESS(
                "Demo profile ready — matches Kotlin MockData.homeData.user: "
                "zone=1, level=12, xp=620/1000, hp=82, monthlyIncome=8400."
            )
        )
        if created:
            self.stdout.write(f"Login password: {password}")
