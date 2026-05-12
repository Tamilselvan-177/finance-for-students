from django.contrib import admin
from django.urls import path, include

urlpatterns = [
    path('admin/', admin.site.urls),
    path('api/auth/', include('users.urls')),
    path('api/track/', include('tracking.urls')),
    path('api/levels/', include('levels.urls')),
    path('api/coach/', include('coach.urls')),
    path('api/', include('progress.urls')), # This includes /api/home/ and /api/zone/
]
