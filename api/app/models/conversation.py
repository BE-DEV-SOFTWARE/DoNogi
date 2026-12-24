import uuid
from typing import List

from sqlalchemy import ForeignKey, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.core.security import decrypt, encrypt
from app.db.base_class import Base

from .advertisement import Advertisement
from .user import User


class Conversation(Base):
    __table_args__ = (UniqueConstraint("advertisement_id", "author_id"),)

    advertisement_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("advertisement.id", ondelete="CASCADE")
    )
    # The person contacting the author of the ad
    author_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("person.id", ondelete="CASCADE"), index=True
    )
    # The author of the ad
    receiver_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("person.id", ondelete="CASCADE"), index=True
    )

    advertisement: Mapped[Advertisement] = relationship()
    author: Mapped[User] = relationship(foreign_keys=[author_id])
    receiver: Mapped[User] = relationship(foreign_keys=[receiver_id])
    messages: Mapped[List["Message"]] = relationship(
        order_by="Message.created_at", passive_deletes=True
    )

    def contact_of(self, user: User) -> User:
        return self.receiver if self.author_id == user.id else self.author


class Message(Base):
    conversation_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("conversation.id", ondelete="CASCADE"), index=True
    )
    sender_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("person.id", ondelete="CASCADE")
    )
    receiver_id: Mapped[uuid.UUID] = mapped_column(
        ForeignKey("person.id", ondelete="CASCADE")
    )
    encrypted_content: Mapped[str] = mapped_column(Text)
    is_read: Mapped[bool] = mapped_column(default=False)

    @property
    def content(self) -> str:
        return decrypt(self.encrypted_content)

    @content.setter
    def content(self, value: str) -> None:
        self.encrypted_content = encrypt(value)
