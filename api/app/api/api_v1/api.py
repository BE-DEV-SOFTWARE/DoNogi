from fastapi import APIRouter

from app.api.api_v1.endpoints import (
    advertisements,
    auth,
    conversations,
    notified_ads,
    payment,
    users,
)

api_router = APIRouter()
api_router.include_router(auth.router, prefix="/auth", tags=["Authentication"])
api_router.include_router(users.router, prefix="/users", tags=["Users"])
api_router.include_router(
    advertisements.router, prefix="/advertisements", tags=["Advertisements"]
)
api_router.include_router(
    conversations.router, prefix="/conversations", tags=["Conversations"]
)
api_router.include_router(
    notified_ads.router, prefix="/notified-ads", tags=["Notified ads"]
)
api_router.include_router(payment.router, prefix="/payment", tags=["Donations"])
