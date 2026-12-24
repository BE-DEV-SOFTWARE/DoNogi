from typing import Optional

from sqlalchemy.orm import Session

from app.db.base_class import now
from app.models import DEFAULT_LANGUAGE, Advertisement, Language, Role, User
from app.services.usernames import random_username

from .base import CRUDBase, apply_changes


class CRUDUser(CRUDBase[User]):
    def get_by_email(
        self, db: Session, *, email: str, with_archived: bool = False
    ) -> Optional[User]:
        return self.query(db, with_archived).filter(User.email == email).first()

    def create(
        self,
        db: Session,
        *,
        email: str,
        language: Optional[Language] = None,
        role: Role = Role.USER,
    ) -> User:
        user = User(
            email=email,
            username=random_username(),
            language=language or DEFAULT_LANGUAGE,
            role=role,
        )
        apply_changes(db, user)
        return user

    def delete_account(self, db: Session, user: User) -> None:
        """
        Remove the personal data and hide the ads. The email is freed, so the same
        person can register again later.
        """
        db.query(Advertisement).filter(
            Advertisement.author_id == user.id, Advertisement.archived_at.is_(None)
        ).update({"archived_at": now()})
        user.email = f"{user.id}@deleted.invalid"
        user.username = "DoNogi"
        user.stripe_customer_id = None
        user.archived_at = now()
        apply_changes(db, user)


user = CRUDUser(User)
