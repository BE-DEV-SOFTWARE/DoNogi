from typing import Optional

import stripe
from sqlalchemy.orm import Session

from app import crud, schemas
from app.core.config import settings
from app.models import User

STRIPE_VERSION = "2023-10-16"


def is_enabled() -> bool:
    return bool(settings.STRIPE_SECRET_KEY and settings.STRIPE_PUBLISHABLE_KEY)


def create_donation(
    db: Session, *, amount: int, user: Optional[User]
) -> schemas.DonationCheckout:
    client = stripe.StripeClient(
        settings.STRIPE_SECRET_KEY or "", stripe_version=STRIPE_VERSION
    )
    params: dict = {
        "amount": amount,
        "currency": "pln",
        "automatic_payment_methods": {"enabled": True},
    }
    ephemeral_key: Optional[str] = None
    if user:
        if not user.stripe_customer_id:
            customer = client.v1.customers.create(
                {"name": str(user.id), "email": user.email}
            )
            crud.user.update(
                db, db_obj=user, values={"stripe_customer_id": customer.id}
            )
        params["customer"] = user.stripe_customer_id
        ephemeral_key = client.v1.ephemeral_keys.create(
            {"customer": params["customer"]},
            {"stripe_version": STRIPE_VERSION},
        ).secret
    intent = client.v1.payment_intents.create(params)  # type: ignore
    return schemas.DonationCheckout(
        publishable_key=settings.STRIPE_PUBLISHABLE_KEY,
        payment_intent=intent.client_secret,
        customer=params.get("customer"),
        ephemeral_key=ephemeral_key,
    )
