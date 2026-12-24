from typing import List

from fastapi import APIRouter, status
from pydantic import UUID4

from app import crud, models, schemas
from app.api.deps import DB, CurrentUser
from app.api.exceptions import HTTPNotFound

router = APIRouter()


def get_conversation(
    db: DB, conversation_id: UUID4, user: models.User
) -> models.Conversation:
    conversation = crud.conversation.get_for_user(db, id=conversation_id, user=user)
    if conversation is None:
        raise HTTPNotFound("Conversation", user.language)
    return conversation


@router.get("")
def read_conversations(db: DB, user: CurrentUser) -> List[schemas.ConversationListItem]:
    """The conversations of the current user that have at least one message."""
    return [
        schemas.ConversationListItem(
            id=conversation.id,
            contact_username=conversation.contact_of(user).username,
            last_message=schemas.Message.model_validate(message),
            is_read=message.is_read or message.sender_id == user.id,
            created_at=conversation.created_at,
        )
        for conversation, message in crud.conversation.list_for_user(db, user=user)
    ]


@router.get("/{conversation_id}")
def read_conversation(
    db: DB, user: CurrentUser, conversation_id: UUID4
) -> schemas.Conversation:
    conversation = get_conversation(db, conversation_id, user)
    return schemas.Conversation(
        id=conversation.id,
        contact_username=conversation.contact_of(user).username,
        advertisement=schemas.Advertisement.model_validate(conversation.advertisement),
        conversation_author=schemas.PublicUser.model_validate(conversation.author),
        conversation_receiver=schemas.PublicUser.model_validate(conversation.receiver),
        messages=[schemas.Message.model_validate(m) for m in conversation.messages],
        created_at=conversation.created_at,
    )


@router.post("/{conversation_id}", status_code=status.HTTP_201_CREATED)
def send_message(
    db: DB, user: CurrentUser, conversation_id: UUID4, body: schemas.MessageCreate
) -> schemas.Message:
    return crud.conversation.add_message(  # type: ignore
        db,
        conversation=get_conversation(db, conversation_id, user),
        sender=user,
        content=body.content,
    )


@router.post("/{conversation_id}/read", status_code=status.HTTP_204_NO_CONTENT)
def mark_conversation_read(db: DB, user: CurrentUser, conversation_id: UUID4) -> None:
    conversation = get_conversation(db, conversation_id, user)
    crud.conversation.mark_read(db, conversation=conversation, user=user)
