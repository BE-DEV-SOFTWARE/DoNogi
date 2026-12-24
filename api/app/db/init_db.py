from sqlalchemy.orm import Session

from app import crud
from app.core.config import settings
from app.models import Role


def init_db(db: Session) -> None:
    # Tables are created with Alembic migrations
    email = settings.FIRST_SUPERUSER.lower()
    if crud.user.get_by_email(db, email=email, with_archived=True) is None:
        crud.user.create(db, email=email, role=Role.ADMIN)
