from typing import List

from fastapi import APIRouter, status
from pydantic import UUID4

from app import crud, models, schemas
from app.api.deps import DB, CurrentUser
from app.api.exceptions import HTTPNotFound

router = APIRouter()


@router.get("")
def read_notified_ads(db: DB, user: CurrentUser) -> List[schemas.NotifiedAd]:
    """Ads that look like the pets of the current user, newest first."""
    return (  # type: ignore
        crud.notified_ad.of_user(db, user=user)
        .order_by(models.NotifiedAd.created_at.desc())
        .all()
    )


@router.get("/badge")
def read_badge(db: DB, user: CurrentUser) -> int:
    """How many of them are unread."""
    return (
        crud.notified_ad.of_user(db, user=user)
        .filter(models.NotifiedAd.is_read.is_(False))
        .count()
    )


@router.put("/{notified_ad_id}/read", status_code=status.HTTP_204_NO_CONTENT)
def mark_notified_ad_read(db: DB, user: CurrentUser, notified_ad_id: UUID4) -> None:
    notified_ad = (
        crud.notified_ad.of_user(db, user=user)
        .filter(models.NotifiedAd.id == notified_ad_id)
        .first()
    )
    if notified_ad is None:
        raise HTTPNotFound("Notification", user.language)
    crud.notified_ad.update(db, db_obj=notified_ad, values={"is_read": True})
