from rest_framework import serializers
from .models import Transaction, SMSPending

class TransactionSerializer(serializers.ModelSerializer):
    class Meta:
        model = Transaction
        fields = '__all__'
        extra_kwargs = {
            'user': {'required': False},
            'source': {'required': False},
            'date': {'required': False},
            'confirmed': {'required': False},
        }

class SMSPendingSerializer(serializers.ModelSerializer):
    class Meta:
        model = SMSPending
        fields = '__all__'
