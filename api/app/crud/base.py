from typing import Generic, List, Optional, Type, TypeVar

from pydantic import UUID4
from sqlalchemy.orm import Query, Session

from app.db.base_class import Base, now
from app.models.archivable import Archivable

ModelType = TypeVar("ModelType", bound=Base)


def apply_changes(db: Session, db_item: Base) -> None:
    db.add(db_item)
    db.commit()
    db.refresh(db_item)


def paginate(query: Query, page: int, limit: int) -> tuple[List, bool]:
    """Read one row more than needed to know if there is a next page."""
    rows = query.offset((page - 1) * limit).limit(limit + 1).all()
    return rows[:limit], len(rows) > limit


class CRUDBase(Generic[ModelType]):
    def __init__(self, model: Type[ModelType]):
        self.model = model

    def query(self, db: Session, with_archived: bool = False) -> Query:
        query = db.query(self.model)
        if issubclass(self.model, Archivable) and not with_archived:
            query = query.filter(self.model.archived_at.is_(None))
        return query

    def get(
        self, db: Session, id: UUID4, with_archived: bool = False
    ) -> Optional[ModelType]:
        return self.query(db, with_archived).filter(self.model.id == id).first()

    def update(self, db: Session, *, db_obj: ModelType, values: dict) -> ModelType:
        for field, value in values.items():
            setattr(db_obj, field, value)
        apply_changes(db, db_obj)
        return db_obj

    def archive(self, db: Session, obj: ModelType) -> ModelType:
        return self.update(db, db_obj=obj, values={"archived_at": now()})

    def unarchive(self, db: Session, obj: ModelType) -> ModelType:
        return self.update(db, db_obj=obj, values={"archived_at": None})

    def remove(self, db: Session, obj: ModelType) -> None:
        db.delete(obj)
        db.commit()
