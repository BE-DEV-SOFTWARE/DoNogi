from typing import Optional

from pydantic import Field

from .base import Schema


class DonationCreate(Schema):
    # In grosz. Stripe refuses payments under 2 PLN.
    amount: int = Field(ge=200, le=1_000_000)


class DonationCheckout(Schema):
    publishable_key: str
    payment_intent: str
    # Only for signed in users, so Stripe can remember their card
    customer: Optional[str] = None
    ephemeral_key: Optional[str] = None
