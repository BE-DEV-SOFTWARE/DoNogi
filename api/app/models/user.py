from datetime import datetime
from enum import Enum
from typing import Optional

from sqlalchemy import DateTime, String
from sqlalchemy.orm import Mapped, mapped_column

from app.db.base_class import Base

from .archivable import Archivable


class Language(str, Enum):
    EN = "EN"
    PL = "PL"


DEFAULT_LANGUAGE = Language.PL


class Role(str, Enum):
    ADMIN = "admin"
    MODERATOR = "moderator"
    USER = "user"


class User(Base, Archivable):
    # "user" is a reserved word in SQL
    __tablename__ = "person"

    email: Mapped[str] = mapped_column(String, unique=True, index=True)
    username: Mapped[str] = mapped_column(String)
    role: Mapped[Role] = mapped_column(String, default=Role.USER)
    language: Mapped[Language] = mapped_column(String, default=DEFAULT_LANGUAGE)
    banned: Mapped[bool] = mapped_column(default=False)
    last_login_at: Mapped[Optional[datetime]] = mapped_column(DateTime(timezone=True))
    stripe_customer_id: Mapped[Optional[str]]

    @property
    def is_staff(self) -> bool:
        return self.role in (Role.ADMIN, Role.MODERATOR)
