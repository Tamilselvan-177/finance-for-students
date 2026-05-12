from rest_framework import serializers
from rest_framework_simplejwt.serializers import TokenObtainPairSerializer

from progress.services import recompute_user_phase_and_target
from users.models import User


class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True, min_length=6)
    name = serializers.CharField(write_only=True)

    class Meta:
        model = User
        fields = ("email", "password", "name", "phone", "course_years", "current_year", "monthly_income")

    def create(self, validated_data):
        name = validated_data.pop("name", "")
        password = validated_data.pop("password")
        user = User(**validated_data)
        user.username = user.email  # keep username populated
        user.first_name = name
        user.set_password(password)
        user.save()
        recompute_user_phase_and_target(user)
        return user


class LoginSerializer(TokenObtainPairSerializer):
    username_field = User.EMAIL_FIELD

    def validate(self, attrs):
        # Allow login via email even if DRF default is username
        attrs["username"] = attrs.get("email") or attrs.get("username")
        return super().validate(attrs)
