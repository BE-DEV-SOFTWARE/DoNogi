from typing import Annotated, List, Optional, TypeVar, Union

from fastapi import APIRouter, File, Query, UploadFile, status
from pydantic import UUID4, BeforeValidator

from app import crud, models, schemas
from app.api.deps import DB, CurrentUser, OptionalUser, Staff
from app.api.exceptions import HTTPException, HTTPNotFound
from app.models import AdStatus, AdType, Breed, Color, Gender, PetSize, PetType
from app.services import storage

router = APIRouter()

T = TypeVar("T")
# The mobile apps send the filters that are not used as empty values
Filter = Annotated[Optional[T], BeforeValidator(lambda value: value or None)]

MAX_PICTURES = 5
# (min lat, max lat, min lng, max lng)
AREAS = {"Warsaw": (52.0951, 52.3731, 20.8421, 21.2747)}


def check_values(values: dict, language: str) -> dict:
    """Validate what depends on several fields and flatten the coordinates."""
    breed, pet_type = values.get("breed"), values.get("pet_type")
    if (
        breed
        and breed != Breed.NO_BREED
        # Breeds start with the type of pet: dogBeagle, catBengal...
        and not Breed(breed).value.startswith(PetType(pet_type).value)
    ):
        raise HTTPException(
            status.HTTP_400_BAD_REQUEST,
            "This breed does not match the type of pet",
            language,
        )
    if coordinates := values.pop("coordinates", None):
        lat, lng = coordinates["lat"], coordinates["lng"]
        if not any(
            min_lat <= lat <= max_lat and min_lng <= lng <= max_lng
            for min_lat, max_lat, min_lng, max_lng in AREAS.values()
        ):
            raise HTTPException(
                status.HTTP_400_BAD_REQUEST,
                "DoNogi is only available in Warsaw for now",
                language,
            )
        values.update(lat=lat, lng=lng)
    return values


def get_ad(
    db: DB, ad_id: UUID4, language: str, with_archived: bool = False
) -> models.Advertisement:
    ad = crud.advertisement.get(db, id=ad_id, with_archived=with_archived)
    if ad is None:
        raise HTTPNotFound("Advertisement", language)
    return ad


def get_editable_ad(db: DB, ad_id: UUID4, user: models.User) -> models.Advertisement:
    ad = get_ad(db, ad_id, user.language)
    if ad.author_id != user.id and not user.is_staff:
        raise HTTPNotFound("Advertisement", user.language)
    return ad


@router.get("")
def read_advertisements(
    db: DB,
    user: OptionalUser,
    page: Annotated[int, Query(ge=1)] = 1,
    limit: Annotated[int, Query(ge=1, le=50)] = 10,
    ad_type: Annotated[Filter[AdType], Query(alias="adType")] = None,
    pet_type: Annotated[Filter[PetType], Query(alias="petType")] = None,
    pet_size: Annotated[Filter[PetSize], Query(alias="petSize")] = None,
    gender: Filter[Gender] = None,
    breed: Filter[Breed] = None,
    colors: Annotated[Optional[List[Color]], Query()] = None,
    lat: Filter[float] = None,
    lng: Filter[float] = None,
    with_found_pets: Annotated[bool, Query(alias="withFoundPets")] = False,
    with_unverified: Annotated[bool, Query(alias="withUnverified")] = False,
    archived: bool = False,
) -> Union[schemas.StaffAdvertisementPage, schemas.AdvertisementPage]:
    """
    PUBLIC: list the ads. With gender, size, breed, colors or coordinates, the ads
    are ranked and the best ones are returned in `perfectMatch`.

    `withUnverified` and `archived` only work for moderators and administrators.
    """
    is_staff = user is not None and user.is_staff
    perfect_match, ads, has_next_page = crud.advertisement.search(
        db,
        crud.AdFilters(
            ad_type=ad_type,
            pet_type=pet_type,
            pet_size=pet_size,
            gender=gender,
            breed=breed,
            colors=colors or [],
            lat=lat,
            lng=lng,
            only_verified=not (is_staff and with_unverified),
            with_found_pets=with_found_pets,
            with_archived=is_staff and archived,
        ),
        page=page,
        limit=limit,
    )
    schema = schemas.StaffAdvertisementPage if is_staff else schemas.AdvertisementPage
    return schema(
        perfect_match=perfect_match,  # type: ignore
        data=ads,  # type: ignore
        has_next_page=has_next_page,
    )


@router.get("/me")
def read_my_advertisements(db: DB, user: CurrentUser) -> List[schemas.Advertisement]:
    return crud.advertisement.get_by_author(db, author=user)  # type: ignore


@router.get("/unverified")
def read_unverified_advertisements(
    db: DB, _: Staff
) -> List[schemas.StaffAdvertisement]:
    """STAFF: ads waiting to be verified."""
    return crud.advertisement.get_unverified(db)  # type: ignore


@router.get("/{ad_id}")
def read_advertisement(
    db: DB, user: OptionalUser, ad_id: UUID4
) -> schemas.Advertisement:
    """PUBLIC: one ad. Unpublished ads are only shown to their author and the staff."""
    language = user.language if user else models.DEFAULT_LANGUAGE
    is_staff = user is not None and user.is_staff
    ad = get_ad(db, ad_id, language, with_archived=is_staff)
    is_mine = user is not None and ad.author_id == user.id
    is_public = ad.is_verified and not ad.author.banned
    if not (is_public or is_mine or is_staff):
        raise HTTPNotFound("Advertisement", language)
    return ad  # type: ignore


@router.post("", status_code=status.HTTP_201_CREATED)
def create_advertisement(
    db: DB, user: CurrentUser, body: schemas.AdvertisementCreate
) -> schemas.Advertisement:
    """Create an ad. It is published once it has a picture and is verified."""
    values = check_values(body.model_dump(), user.language)
    return crud.advertisement.create(db, author=user, values=values)  # type: ignore


@router.put("/{ad_id}")
def update_advertisement(
    db: DB, user: CurrentUser, ad_id: UUID4, body: schemas.AdvertisementUpdate
) -> schemas.Advertisement:
    ad = get_editable_ad(db, ad_id, user)
    values = body.model_dump(exclude_none=True)
    if "breed" in values or "pet_type" in values:
        # Check the ad as it will be, not only the fields that were sent
        values = {"breed": ad.breed, "pet_type": ad.pet_type, **values}
    values = check_values(values, user.language)
    return crud.advertisement.update(db, db_obj=ad, values=values)  # type: ignore


@router.put("/{ad_id}/pet-found")
def mark_pet_found(db: DB, user: CurrentUser, ad_id: UUID4) -> schemas.Advertisement:
    """The pet is back home."""
    ad = get_editable_ad(db, ad_id, user)
    return crud.advertisement.update(  # type: ignore
        db, db_obj=ad, values={"status": AdStatus.FOUND}
    )


@router.put("/{ad_id}/verify")
def verify_advertisement(db: DB, user: Staff, ad_id: UUID4) -> schemas.Advertisement:
    """STAFF: publish an ad and notify the authors of matching ads."""
    ad = get_ad(db, ad_id, user.language)
    if not ad.pictures:
        raise HTTPException(
            status.HTTP_422_UNPROCESSABLE_CONTENT,
            "An advertisement needs a picture to be verified",
            user.language,
        )
    crud.advertisement.verify(db, ad=ad)
    return ad  # type: ignore


@router.post("/{ad_id}/picture")
def upload_pictures(
    db: DB, user: CurrentUser, ad_id: UUID4, file: Annotated[List[UploadFile], File()]
) -> schemas.Advertisement:
    """Add pictures to an ad, 5 at most."""
    ad = get_editable_ad(db, ad_id, user)
    if len(ad.pictures) + len(file) > MAX_PICTURES:
        raise HTTPException(
            status.HTTP_400_BAD_REQUEST,
            "An advertisement can have 5 pictures at most",
            user.language,
        )
    try:
        # Check them all before storing the first one
        images = [
            storage.prepare_image(upload.file.read(storage.MAX_BYTES + 1))
            for upload in file
        ]
    except storage.InvalidImage:
        raise HTTPException(
            status.HTTP_400_BAD_REQUEST,
            "Pictures must be JPEG, PNG or WebP files under 10 MB",
            user.language,
        )
    urls = [storage.save_picture(image, str(ad.id)) for image in images]
    return crud.advertisement.update(  # type: ignore
        db, db_obj=ad, values={"pictures": ad.pictures + urls}
    )


@router.post("/{ad_id}/conversation", status_code=status.HTTP_201_CREATED)
def start_conversation(
    db: DB, user: CurrentUser, ad_id: UUID4
) -> schemas.ConversationCreated:
    """Contact the author of an ad. Returns the existing conversation if any."""
    ad = get_ad(db, ad_id, user.language)
    if ad.author_id == user.id:
        raise HTTPException(
            status.HTTP_400_BAD_REQUEST, "You cannot contact yourself", user.language
        )
    if not ad.is_verified:
        raise HTTPNotFound("Advertisement", user.language)
    return crud.conversation.get_or_create(db, ad=ad, author=user)  # type: ignore


@router.delete("/{ad_id}/picture")
def delete_picture(
    db: DB, user: CurrentUser, ad_id: UUID4, body: schemas.DeletePicture
) -> schemas.Advertisement:
    ad = get_editable_ad(db, ad_id, user)
    if body.url not in ad.pictures:
        raise HTTPNotFound("Picture", user.language)
    pictures = [url for url in ad.pictures if url != body.url]
    ad = crud.advertisement.update(db, db_obj=ad, values={"pictures": pictures})
    storage.delete_picture(body.url)
    return ad  # type: ignore


@router.delete("/{ad_id}/archive")
def archive_advertisement(
    db: DB, user: CurrentUser, ad_id: UUID4
) -> schemas.Advertisement:
    return crud.advertisement.archive(  # type: ignore
        db, get_editable_ad(db, ad_id, user)
    )


@router.delete("/{ad_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_advertisement(db: DB, user: Staff, ad_id: UUID4) -> None:
    """STAFF: delete an ad and its pictures for good."""
    ad = get_ad(db, ad_id, user.language, with_archived=True)
    pictures = ad.pictures
    crud.advertisement.remove(db, ad)
    for url in pictures:
        storage.delete_picture(url)
