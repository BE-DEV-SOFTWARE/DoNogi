import base64
import hashlib
import secrets
from datetime import UTC, datetime, timedelta

import jwt
from cryptography.fernet import Fernet
from pydantic import UUID4

from app.core.config import settings
from app.schemas.auth import TokenContext, TokenPayload

fernet = Fernet(
    base64.urlsafe_b64encode(
        hashlib.sha256(b"messages:" + settings.SECRET_KEY.encode()).digest()
    )
)


def create_token(user_id: UUID4, context: TokenContext, expires_at: datetime) -> str:
    return jwt.encode(
        {
            "user_id": str(user_id),
            "context": context.value,
            "iat": datetime.now(UTC),
            "exp": expires_at,
            "jti": secrets.token_hex(8),
        },
        settings.SECRET_KEY,
        algorithm="HS256",
    )


def expiration(seconds: int) -> datetime:
    return datetime.now(UTC) + timedelta(seconds=seconds)


def decode_token(token: str, context: TokenContext) -> TokenPayload:
    payload = TokenPayload(
        **jwt.decode(token, settings.SECRET_KEY, algorithms=["HS256"])
    )
    if payload.context != context:
        raise jwt.InvalidTokenError("Unexpected token context")
    return payload


def encrypt(text: str) -> str:
    return fernet.encrypt(text.encode()).decode()


def decrypt(text: str) -> str:
    return fernet.decrypt(text.encode()).decode()
