from datetime import UTC, datetime
from typing import Annotated, Generic, List, TypeVar

from pydantic import BaseModel, ConfigDict, PlainSerializer
from pydantic.alias_generators import to_camel

T = TypeVar("T")


def _iso(value: datetime) -> str:
    # Always UTC with milliseconds, the format the mobile apps parse
    if value.tzinfo is None:
        value = value.replace(tzinfo=UTC)
    value = value.astimezone(UTC)
    return value.isoformat(timespec="milliseconds").replace("+00:00", "Z")


UTCDateTime = Annotated[datetime, PlainSerializer(_iso, return_type=str)]


class Schema(BaseModel):
    """snake_case in Python, camelCase in JSON."""

    model_config = ConfigDict(
        alias_generator=to_camel, populate_by_name=True, from_attributes=True
    )


class Msg(Schema):
    msg: str


class Page(Schema, Generic[T]):
    data: List[T]
    has_next_page: bool
