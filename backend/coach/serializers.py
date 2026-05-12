from rest_framework import serializers

from .models import CoachMessage


class CoachMessageSerializer(serializers.ModelSerializer):
    id = serializers.SerializerMethodField()
    xpEarned = serializers.IntegerField(source="xp_earned", read_only=True)

    class Meta:
        model = CoachMessage
        fields = ("id", "role", "text", "xpEarned")

    def get_id(self, obj):
        return str(obj.pk)


class CoachChatRequestSerializer(serializers.Serializer):
    message = serializers.CharField(max_length=1000)
