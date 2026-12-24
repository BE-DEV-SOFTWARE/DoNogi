from fastapi import APIRouter, status

from app import models, schemas
from app.api.deps import DB, OptionalUser
from app.api.exceptions import HTTPException
from app.services import payments

router = APIRouter()


@router.post("/checkout")
def checkout(
    db: DB, user: OptionalUser, body: schemas.DonationCreate
) -> schemas.DonationCheckout:
    """PUBLIC: start a donation with Stripe."""
    if not payments.is_enabled():
        raise HTTPException(
            status.HTTP_503_SERVICE_UNAVAILABLE,
            "Donations are not available",
            user.language if user else models.DEFAULT_LANGUAGE,
        )
    return payments.create_donation(db, amount=body.amount, user=user)
