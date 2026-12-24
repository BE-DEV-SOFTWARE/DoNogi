from datetime import datetime
from typing import Optional

from sqlalchemy import ColumnElement, DateTime
from sqlalchemy.ext.hybrid import hybrid_property
from sqlalchemy.orm import Mapped, mapped_column


class Archivable:
    archived_at: Mapped[Optional[datetime]] = mapped_column(DateTime(timezone=True))

    @hybrid_property
    def archived(self) -> bool:
        return self.archived_at is not None

    @archived.inplace.expression
    @classmethod
    def _archived_expression(cls) -> ColumnElement[bool]:
        return cls.archived_at.is_not(None)
