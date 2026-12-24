import uuid
from datetime import UTC, datetime
from typing import Optional

from sqlalchemy import DateTime
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import DeclarativeBase, Mapped, declared_attr, mapped_column

from app.utils import to_snake_case


def now() -> datetime:
    return datetime.now(UTC)


class Base(DeclarativeBase):
    id: Mapped[uuid.UUID] = mapped_column(
        UUID(as_uuid=True), primary_key=True, default=uuid.uuid4
    )
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), default=now)
    updated_at: Mapped[Optional[datetime]] = mapped_column(
        DateTime(timezone=True), default=now, onupdate=now
    )

    @declared_attr.directive
    def __tablename__(cls) -> str:
        return to_snake_case(cls.__name__)
