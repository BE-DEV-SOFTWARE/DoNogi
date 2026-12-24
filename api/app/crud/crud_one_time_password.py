import secrets
from datetime import timedelta
from typing import Optional

from sqlalchemy.orm import Session

from app.core.config import settings
from app.db.base_class import now
from app.models import OneTimePassword

from .base import CRUDBase, apply_changes


class CRUDOneTimePassword(CRUDBase[OneTimePassword]):
    def get_by_email(self, db: Session, *, email: str) -> Optional[OneTimePassword]:
        return db.query(OneTimePassword).filter(OneTimePassword.email == email).first()

    def was_just_sent(self, db: Session, *, email: str) -> bool:
        otp = self.get_by_email(db, email=email)
        delay = timedelta(seconds=settings.VERIFICATION_CODE_RESEND_SECONDS)
        return otp is not None and otp.created_at + delay > now()

    def create_for_email(self, db: Session, *, email: str) -> OneTimePassword:
        """A new code replaces the previous one."""
        db.query(OneTimePassword).filter(OneTimePassword.email == email).delete()
        otp = OneTimePassword(
            email=email,
            verification_code=f"{secrets.randbelow(1_000_000):06d}",
            expires_at=now()
            + timedelta(minutes=settings.VERIFICATION_CODE_EXPIRATION_MINUTES),
        )
        apply_changes(db, otp)
        return otp

    def consume(self, db: Session, *, email: str, code: str) -> bool:
        """Check a code. It works once, and dies after too many wrong attempts."""
        otp = (
            db.query(OneTimePassword)
            .filter(OneTimePassword.email == email)
            .with_for_update()
            .first()
        )
        if otp is None:
            return False
        valid = (
            otp.expires_at > now()
            and otp.attempts < settings.VERIFICATION_CODE_MAX_ATTEMPTS
            and secrets.compare_digest(otp.verification_code, code)
        )
        if valid:
            db.delete(otp)
        else:
            otp.attempts += 1
        db.commit()
        return valid


one_time_password = CRUDOneTimePassword(OneTimePassword)
