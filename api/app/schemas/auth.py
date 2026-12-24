from enum import Enum
from typing import Optional

from pydantic import UUID4, BaseModel, EmailStr, Field, field_validator

from app.models.user import Language

from .base import Schema, UTCDateTime
from .user import User


class TokenContext(str, Enum):
    ACCESS_TOKEN = "access_token"
    REFRESH_TOKEN = "refresh_token"


class TokenPayload(BaseModel):
    user_id: UUID4
    context: TokenContext


class EmailSchema(Schema):
    email: EmailStr
    language: Optional[Language] = None

    @field_validator("email")
    @classmethod
    def lower(cls, value: str) -> str:
        return value.lower()


class OTPRequest(EmailSchema):
    pass


class VerifyOTPRequest(EmailSchema):
    code: str = Field(pattern=r"^\d{6}$")


class RefreshRequest(Schema):
    refresh_token: str


class AuthResponse(Schema):
    access_token: str
    refresh_token: str
    access_token_expires_at: UTCDateTime
    refresh_token_expires_at: UTCDateTime
    user: User
