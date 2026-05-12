from django.urls import path
from . import views

urlpatterns = [
    path('', views.list_transactions, name='transaction-list'),
    path('history/', views.transaction_history, name='transaction-history'),
    path('sms/', views.receive_sms, name='track-sms'),
    path('confirm/<int:pk>/', views.confirm_transaction, name='track-confirm'),
    path('manual/', views.manual_entry, name='track-manual'),
    path('parse/', views.parse_voice_text, name='track-parse'),
]
