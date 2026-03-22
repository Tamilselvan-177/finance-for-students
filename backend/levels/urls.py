from django.urls import path
from . import views

urlpatterns = [
    path('', views.list_levels, name='level-list'),
    path('<int:level_number>/', views.level_detail, name='level-detail'),
    path('<int:level_number>/quiz/', views.submit_quiz, name='level-quiz'),
    path('<int:level_number>/practical/', views.submit_practical, name='level-practical'),
]
