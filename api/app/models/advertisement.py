import uuid
from datetime import datetime
from typing import List, Optional

from sqlalchemy import DateTime, ForeignKey, String, Text, UniqueConstraint
from sqlalchemy.dialects.postgresql import ARRAY
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.base_class import Base

from .archivable import Archivable
from .enums import AdStatus, AdType, Breed, Gender, PetSize, PetType
from .user import User


class Advertisement(Base, Archivable):
    author_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("person.id", ondelete="CASCADE"), index=True
    )
    author: Mapped[User] = relationship(lazy="joined")

    ad_type: Mapped[AdType] = mapped_column(String, index=True)
    status: Mapped[AdStatus] = mapped_column(String, default=AdStatus.LOST)
    is_verified: Mapped[bool] = mapped_column(default=False, index=True)

    pet_type: Mapped[PetType] = mapped_column(String)
    breed: Mapped[Breed] = mapped_column(String, default=Breed.NO_BREED)
    gender: Mapped[Gender] = mapped_column(String)
    pet_size: Mapped[PetSize] = mapped_column(String)
    colors: Mapped[List[str]] = mapped_column(ARRAY(String))
    pictures: Mapped[List[str]] = mapped_column(ARRAY(String), default=list)

    date: Mapped[datetime] = mapped_column(DateTime(timezone=True))
    description: Mapped[str] = mapped_column(Text)
    address: Mapped[str] = mapped_column(Text)
    lat: Mapped[float]
    lng: Mapped[float]
    external_ad_link: Mapped[Optional[str]] = mapped_column(Text)

    @property
    def coordinates(self) -> dict:
        return {"lat": self.lat, "lng": self.lng}


class NotifiedAd(Base):
    """Tells the author of `target` that `matching` looks like their pet."""

    __table_args__ = (UniqueConstraint("target_id", "matching_id"),)

    target_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("advertisement.id", ondelete="CASCADE"), index=True
    )
    matching_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("advertisement.id", ondelete="CASCADE")
    )
    is_read: Mapped[bool] = mapped_column(default=False)

    target: Mapped[Advertisement] = relationship(foreign_keys=[target_id])
    matching: Mapped[Advertisement] = relationship(
        foreign_keys=[matching_id], lazy="joined"
    )
