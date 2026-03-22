from rest_framework import serializers
from .models import XPLog, HPLog, Streak, PhaseProgress

class XPLogSerializer(serializers.ModelSerializer):
    class Meta:
        model = XPLog
        fields = '__all__'

class HPLogSerializer(serializers.ModelSerializer):
    class Meta:
        model = HPLog
        fields = '__all__'

class StreakSerializer(serializers.ModelSerializer):
    class Meta:
        model = Streak
        fields = '__all__'

class PhaseProgressSerializer(serializers.ModelSerializer):
    class Meta:
        model = PhaseProgress
        fields = '__all__'
