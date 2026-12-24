import secrets

from fastapi import APIRouter, status
from sqlalchemy.orm import Session

from app import crud, schemas
from app.api.deps import DB, get_user_from_token
from app.api.exceptions import HTTPException
from app.core import security
from app.core.config import settings
from app.db.base_class import now
from app.models import DEFAULT_LANGUAGE, User
from app.schemas import TokenContext
from app.services.email import EmailError, send_verification_code

router = APIRouter()


def create_login_response(user: User) -> schemas.AuthResponse:
    access_expires = security.expiration(settings.ACCESS_TOKEN_EXPIRES_SECONDS)
    refresh_expires = security.expiration(settings.REFRESH_TOKEN_EXPIRES_SECONDS)
    return schemas.AuthResponse(
        access_token=security.create_token(
            user.id, TokenContext.ACCESS_TOKEN, access_expires
        ),
        refresh_token=security.create_token(
            user.id, TokenContext.REFRESH_TOKEN, refresh_expires
        ),
        access_token_expires_at=access_expires,
        refresh_token_expires_at=refresh_expires,
        user=schemas.User.model_validate(user),
    )


def is_review_login(email: str, code: str) -> bool:
    if not (settings.REVIEW_EMAIL and settings.REVIEW_OTP):
        return False
    return email == settings.REVIEW_EMAIL.lower() and secrets.compare_digest(
        code, settings.REVIEW_OTP
    )


def is_code_valid(db: Session, email: str, code: str) -> bool:
    if is_review_login(email, code):
        return True
    if not settings.IS_PRODUCTION and code == settings.PERSISTENT_OTP:
        return True
    return crud.one_time_password.consume(db, email=email, code=code)


@router.post("/otp/request")
def request_otp(db: DB, otp_request: schemas.OTPRequest) -> schemas.Msg:
    """
    Send a 6 digit code by email. The same call is used to register and to log in.
    """
    email = otp_request.email
    user = crud.user.get_by_email(db, email=email)
    language = otp_request.language or (user.language if user else DEFAULT_LANGUAGE)

    if crud.one_time_password.was_just_sent(db, email=email):
        raise HTTPException(
            status.HTTP_429_TOO_MANY_REQUESTS,
            "Wait a moment before asking for a new code",
            language,
        )
    if not settings.EMAILS_ENABLED and settings.IS_PRODUCTION:
        raise RuntimeError("MAILERSEND_API_KEY and EMAILS_FROM_EMAIL are required")

    otp = crud.one_time_password.create_for_email(db, email=email)
    code = otp.verification_code
    if not settings.EMAILS_ENABLED:
        return schemas.Msg(msg=f"Development mode: your code is {code}")
    try:
        send_verification_code(to=email, code=code, language=language)
    except EmailError:
        crud.one_time_password.remove(db, otp)  # Allow to retry immediately
        raise HTTPException(
            status.HTTP_502_BAD_GATEWAY,
            "The email could not be sent, try again later",
            language,
        )
    return schemas.Msg(msg="Verification code sent")


@router.post("/otp/verify")
def verify_otp(db: DB, body: schemas.VerifyOTPRequest) -> schemas.AuthResponse:
    """
    Log in with the code received by email. The account is created the first time.
    """
    if not is_code_valid(db, body.email, body.code):
        raise HTTPException(
            status.HTTP_401_UNAUTHORIZED,
            "Invalid or expired code",
            body.language or DEFAULT_LANGUAGE,
        )
    user = crud.user.get_by_email(db, email=body.email, with_archived=True)
    if user is None:
        user = crud.user.create(db, email=body.email, language=body.language)
    if user.banned or user.archived:
        raise HTTPException(
            status.HTTP_403_FORBIDDEN, "This account is blocked", user.language
        )
    user = crud.user.update(db, db_obj=user, values={"last_login_at": now()})
    return create_login_response(user)


@router.post("/refresh")
def refresh(db: DB, body: schemas.RefreshRequest) -> schemas.AuthResponse:
    """Trade a refresh token for new tokens."""
    return create_login_response(
        get_user_from_token(db, body.refresh_token, TokenContext.REFRESH_TOKEN)
    )
