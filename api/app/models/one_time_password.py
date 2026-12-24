from datetime import datetime

from sqlalchemy import DateTime, String
from sqlalchemy.orm import Mapped, mapped_column

from app.db.base_class import Base


class OneTimePassword(Base):
    email: Mapped[str] = mapped_column(String, unique=True, index=True)
    verification_code: Mapped[str] = mapped_column(String(6))
    attempts: Mapped[int] = mapped_column(default=0)
    expires_at: Mapped[datetime] = mapped_column(DateTime(timezone=True))
