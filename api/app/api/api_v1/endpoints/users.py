from typing import Annotated

from fastapi import APIRouter, Query, status
from pydantic import UUID4

from app import crud, models, schemas
from app.api.deps import DB, Admin, CurrentUser
from app.api.exceptions import HTTPNotEnoughPermissions, HTTPNotFound
from app.crud.base import paginate

router = APIRouter()


@router.get("/me")
def read_me(user: CurrentUser) -> schemas.User:
    return user  # type: ignore


@router.put("/me")
def update_me(db: DB, user: CurrentUser, body: schemas.UserUpdate) -> schemas.User:
    values = body.model_dump(exclude_none=True)
    return crud.user.update(db, db_obj=user, values=values)  # type: ignore


@router.delete("/me", status_code=status.HTTP_204_NO_CONTENT)
def delete_me(db: DB, user: CurrentUser) -> None:
    """Delete the account of the current user and hide their ads."""
    crud.user.delete_account(db, user)


@router.get("")
def read_users(
    db: DB,
    _: Admin,
    page: Annotated[int, Query(ge=1)] = 1,
    limit: Annotated[int, Query(ge=1, le=50)] = 10,
    archived: bool = False,
) -> schemas.Page[schemas.User]:
    """ADMIN: list the users, newest first."""
    query = crud.user.query(db, with_archived=archived).order_by(
        models.User.created_at.desc(), models.User.id
    )
    users, has_next_page = paginate(query, page, limit)
    return schemas.Page(data=users, has_next_page=has_next_page)


def get_user_or_404(db: DB, user_id: UUID4, admin: models.User) -> models.User:
    user = crud.user.get(db, id=user_id, with_archived=True)
    if user is None:
        raise HTTPNotFound("User", admin.language)
    return user


def get_other_user(db: DB, user_id: UUID4, admin: models.User) -> models.User:
    """Admins cannot lock themselves out."""
    if user_id == admin.id:
        raise HTTPNotEnoughPermissions(admin.language)
    return get_user_or_404(db, user_id, admin)


@router.get("/{user_id}")
def read_user(db: DB, admin: Admin, user_id: UUID4) -> schemas.User:
    """ADMIN"""
    return get_user_or_404(db, user_id, admin)  # type: ignore


@router.put("/{user_id}")
def update_user(
    db: DB, admin: Admin, user_id: UUID4, body: schemas.AdminUserUpdate
) -> schemas.User:
    """ADMIN: update a user, change their role or ban them."""
    user = get_other_user(db, user_id, admin)
    values = body.model_dump(exclude_none=True)
    return crud.user.update(db, db_obj=user, values=values)  # type: ignore


@router.delete("/{user_id}/archive")
def archive_user(db: DB, admin: Admin, user_id: UUID4) -> schemas.User:
    """ADMIN"""
    return crud.user.archive(db, get_other_user(db, user_id, admin))  # type: ignore


@router.put("/{user_id}/unarchive")
def unarchive_user(db: DB, admin: Admin, user_id: UUID4) -> schemas.User:
    """ADMIN"""
    return crud.user.unarchive(db, get_other_user(db, user_id, admin))  # type: ignore


@router.delete("/{user_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_user(db: DB, admin: Admin, user_id: UUID4) -> None:
    """ADMIN: delete a user, their ads and their conversations for good."""
    crud.user.remove(db, get_other_user(db, user_id, admin))
