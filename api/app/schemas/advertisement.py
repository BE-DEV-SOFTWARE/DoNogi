from datetime import datetime
from typing import Any, List, Optional

from pydantic import UUID4, Field, field_validator

from app.models.enums import AdStatus, AdType, Breed, Color, Gender, PetSize, PetType

from .base import Page, Schema, UTCDateTime
from .user import PublicUser


class Coordinates(Schema):
    lat: float
    lng: float


class AdvertisementCreate(Schema):
    ad_type: AdType
    pet_type: PetType
    breed: Breed = Breed.NO_BREED
    gender: Gender
    pet_size: PetSize
    colors: List[Color] = Field(min_length=1)
    coordinates: Coordinates
    date: datetime
    description: str = Field(max_length=1000)
    address: str = Field(max_length=255)
    external_ad_link: Optional[str] = None

    @field_validator("breed", mode="before")
    @classmethod
    def default_breed(cls, value: Any) -> Any:
        return value or Breed.NO_BREED


class AdvertisementUpdate(Schema):
    ad_type: Optional[AdType] = None
    pet_type: Optional[PetType] = None
    breed: Optional[Breed] = None
    gender: Optional[Gender] = None
    pet_size: Optional[PetSize] = None
    colors: Optional[List[Color]] = Field(default=None, min_length=1)
    coordinates: Optional[Coordinates] = None
    date: Optional[datetime] = None
    description: Optional[str] = Field(default=None, max_length=1000)
    address: Optional[str] = Field(default=None, max_length=255)
    external_ad_link: Optional[str] = None


class Advertisement(Schema):
    id: UUID4
    author: PublicUser
    ad_type: AdType
    status: AdStatus
    is_verified: bool
    pet_type: PetType
    breed: Breed
    gender: Gender
    pet_size: PetSize
    colors: List[Color]
    pictures: List[str]
    coordinates: Coordinates
    date: UTCDateTime
    description: str
    address: str
    external_ad_link: Optional[str]
    created_at: UTCDateTime
    updated_at: Optional[UTCDateTime]
    archived_at: Optional[UTCDateTime]


class StaffAuthor(PublicUser):
    email: str


class StaffAdvertisement(Advertisement):
    """What moderators see: the author comes with their email."""

    author: StaffAuthor


class AdvertisementPage(Page[Advertisement]):
    # null when no matching criteria was given
    perfect_match: Optional[List[Advertisement]]


class StaffAdvertisementPage(Page[StaffAdvertisement]):
    perfect_match: Optional[List[StaffAdvertisement]]


class DeletePicture(Schema):
    url: str


class NotifiedAd(Schema):
    id: UUID4
    advertisement: Advertisement = Field(validation_alias="matching")
    is_read: bool
