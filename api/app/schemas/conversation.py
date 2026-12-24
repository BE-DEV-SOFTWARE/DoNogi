from typing import Annotated, List

from pydantic import UUID4, StringConstraints

from .advertisement import Advertisement
from .base import Schema, UTCDateTime
from .user import PublicUser


class MessageCreate(Schema):
    content: Annotated[
        str, StringConstraints(strip_whitespace=True, min_length=1, max_length=2000)
    ]


class Message(Schema):
    id: UUID4
    sender_id: UUID4
    receiver_id: UUID4
    content: str
    is_read: bool
    created_at: UTCDateTime


class ConversationCreated(Schema):
    id: UUID4
    advertisement_id: UUID4
    created_at: UTCDateTime


class ConversationListItem(Schema):
    id: UUID4
    contact_username: str
    last_message: Message
    is_read: bool
    created_at: UTCDateTime


class Conversation(Schema):
    id: UUID4
    contact_username: str
    advertisement: Advertisement
    conversation_author: PublicUser
    conversation_receiver: PublicUser
    messages: List[Message]
    created_at: UTCDateTime
