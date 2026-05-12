from django.urls import path

from .views import coach_chat, coach_data


urlpatterns = [
    path("", coach_data, name="coach-data"),
    path("chat/", coach_chat, name="coach-chat"),
]
