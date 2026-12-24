from typing import Annotated, Optional

from pydantic import UUID4, StringConstraints

from app.models.user import Language, Role

from .base import Schema, UTCDateTime

Username = Annotated[
    str, StringConstraints(strip_whitespace=True, min_length=3, max_length=40)
]


class UserUpdate(Schema):
    username: Optional[Username] = None
    language: Optional[Language] = None


class AdminUserUpdate(UserUpdate):
    role: Optional[Role] = None
    banned: Optional[bool] = None


class PublicUser(Schema):
    id: UUID4
    username: str


class User(PublicUser):
    email: str
    role: Role
    language: Language
    banned: bool
    created_at: UTCDateTime
    updated_at: Optional[UTCDateTime]
    last_login_at: Optional[UTCDateTime]
    archived_at: Optional[UTCDateTime]
