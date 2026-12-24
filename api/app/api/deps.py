from typing import Annotated, Callable, Generator, Optional

import jwt
from fastapi import Depends, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from pydantic import ValidationError
from sqlalchemy.orm import Session

from app import crud
from app.api.exceptions import HTTPException, HTTPNotEnoughPermissions
from app.core import security
from app.db.session import SessionLocal
from app.models import Role, User
from app.schemas import TokenContext

bearer = HTTPBearer(auto_error=False)


def get_db() -> Generator[Session, None, None]:
    with SessionLocal() as db:
        yield db


DB = Annotated[Session, Depends(get_db)]


def get_user_from_token(db: Session, token: str, context: TokenContext) -> User:
    try:
        payload = security.decode_token(token, context)
    except (jwt.PyJWTError, ValidationError):
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Invalid or expired token")
    user = crud.user.get(db, id=payload.user_id)
    if user is None:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Invalid or expired token")
    if user.banned:
        raise HTTPException(
            status.HTTP_403_FORBIDDEN, "This account is blocked", user.language
        )
    return user


def get_optional_user(
    db: DB,
    credentials: Annotated[Optional[HTTPAuthorizationCredentials], Depends(bearer)],
) -> Optional[User]:
    """For public endpoints that show more to signed in users."""
    if credentials is None:
        return None
    return get_user_from_token(db, credentials.credentials, TokenContext.ACCESS_TOKEN)


OptionalUser = Annotated[Optional[User], Depends(get_optional_user)]


def get_current_user(user: OptionalUser) -> User:
    if user is None:
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "Not authenticated")
    return user


CurrentUser = Annotated[User, Depends(get_current_user)]


def require_role(*roles: Role) -> Callable:
    def check_role(user: CurrentUser) -> User:
        if user.role not in roles:
            raise HTTPNotEnoughPermissions(user.language)
        return user

    return check_role


Staff = Annotated[User, Depends(require_role(Role.ADMIN, Role.MODERATOR))]
Admin = Annotated[User, Depends(require_role(Role.ADMIN))]
