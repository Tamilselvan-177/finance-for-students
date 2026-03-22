from rest_framework import serializers
from .models import Level, LevelProgress

class LevelSerializer(serializers.ModelSerializer):
    status = serializers.SerializerMethodField()

    class Meta:
        model = Level
        fields = ('id', 'level_number', 'zone', 'title', 'xp_reward', 'status')

    def get_status(self, obj):
        user = self.context.get('request').user
        progress = LevelProgress.objects.filter(user=user, level=obj).first()
        return progress.status if progress else "locked"

class LevelDetailSerializer(serializers.ModelSerializer):
    status = serializers.SerializerMethodField()

    class Meta:
        model = Level
        fields = '__all__'

    def get_status(self, obj):
        user = self.context.get('request').user
        progress = LevelProgress.objects.filter(user=user, level=obj).first()
        return progress.status if progress else "locked"

class LevelProgressSerializer(serializers.ModelSerializer):
    class Meta:
        model = LevelProgress
        fields = '__all__'
