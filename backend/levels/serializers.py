from rest_framework import serializers

from .models import Level, LevelProgress


def _android_level_status(level: Level, user) -> str:
    """
    Android expects: complete | current | unlocked | locked.
    DB stores: complete | active | locked — map active -> current.
    When there is no LevelProgress row, derive from user.zone + user.level.
    """
    progress = LevelProgress.objects.filter(user=user, level=level).first()
    if progress:
        if progress.status == LevelProgress.Status.ACTIVE:
            return "current"
        return progress.status

    if level.zone > user.zone:
        return "locked"

    ul = max(1, int(user.level))
    ln = int(level.level_number)

    if ln < ul:
        return "complete"
    if ln == ul:
        return "current"

    user_zone = min(4, (ul - 1) // 25 + 1)
    if level.zone == user_zone:
        return "unlocked"
    if level.zone < user_zone:
        return "complete"
    return "locked"


class LevelSerializer(serializers.ModelSerializer):
    status = serializers.SerializerMethodField()

    class Meta:
        model = Level
        fields = ('id', 'level_number', 'zone', 'title', 'xp_reward', 'status')

    def get_status(self, obj):
        user = self.context.get('request').user
        return _android_level_status(obj, user)


class LevelDetailSerializer(serializers.ModelSerializer):
    status = serializers.SerializerMethodField()

    class Meta:
        model = Level
        fields = '__all__'

    def get_status(self, obj):
        user = self.context.get('request').user
        return _android_level_status(obj, user)


class LevelProgressSerializer(serializers.ModelSerializer):
    class Meta:
        model = LevelProgress
        fields = '__all__'
