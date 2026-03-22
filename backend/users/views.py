from rest_framework import generics, permissions
from rest_framework_simplejwt.views import TokenObtainPairView

from users.serializers import LoginSerializer, RegisterSerializer


class RegisterView(generics.CreateAPIView):
    permission_classes = [permissions.AllowAny]
    serializer_class = RegisterSerializer


class LoginView(TokenObtainPairView):
    permission_classes = [permissions.AllowAny]
    serializer_class = LoginSerializer

from django.shortcuts import render

# Create your views here.
