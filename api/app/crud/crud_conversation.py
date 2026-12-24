from typing import List, Optional, Tuple

from pydantic import UUID4
from sqlalchemy import or_
from sqlalchemy.orm import Query, Session

from app.models import Advertisement, Conversation, Message, User

from .base import CRUDBase, apply_changes


class CRUDConversation(CRUDBase[Conversation]):
    def get_or_create(
        self, db: Session, *, ad: Advertisement, author: User
    ) -> Conversation:
        conversation = (
            db.query(Conversation)
            .filter_by(advertisement_id=ad.id, author_id=author.id)
            .first()
        )
        if conversation is None:
            conversation = Conversation(
                advertisement_id=ad.id, author_id=author.id, receiver_id=ad.author_id
            )
            apply_changes(db, conversation)
        return conversation

    def _of_user(self, db: Session, user: User) -> Query:
        return db.query(Conversation).filter(
            or_(Conversation.author_id == user.id, Conversation.receiver_id == user.id)
        )

    def get_for_user(
        self, db: Session, *, id: UUID4, user: User
    ) -> Optional[Conversation]:
        return self._of_user(db, user).filter(Conversation.id == id).first()

    def list_for_user(
        self, db: Session, *, user: User
    ) -> List[Tuple[Conversation, Message]]:
        """Conversations that have messages with their last one, newest first."""
        last_message = (
            db.query(Message)
            .distinct(Message.conversation_id)
            .order_by(Message.conversation_id, Message.created_at.desc())
            .subquery()
        )
        return (
            self._of_user(db, user)
            .join(last_message, last_message.c.conversation_id == Conversation.id)
            .join(Message, Message.id == last_message.c.id)
            .add_entity(Message)
            .order_by(Message.created_at.desc())
            .all()
        )

    def add_message(
        self, db: Session, *, conversation: Conversation, sender: User, content: str
    ) -> Message:
        message = Message(
            conversation_id=conversation.id,
            sender_id=sender.id,
            receiver_id=conversation.contact_of(sender).id,
            content=content,
        )
        apply_changes(db, message)
        return message

    def mark_read(self, db: Session, *, conversation: Conversation, user: User) -> None:
        db.query(Message).filter(
            Message.conversation_id == conversation.id,
            Message.receiver_id == user.id,
        ).update({"is_read": True})
        db.commit()


conversation = CRUDConversation(Conversation)
