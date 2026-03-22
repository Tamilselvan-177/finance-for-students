from django.urls import path
from . import views

urlpatterns = [
    path('home/', views.home_data, name='home-data'),
    path('zone/', views.zone_progress, name='zone-progress'),
]
