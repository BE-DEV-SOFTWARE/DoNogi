from dataclasses import dataclass, field
from typing import Any, List, Optional, Sequence

from sqlalchemy import Integer, and_, any_, case, cast, func, literal
from sqlalchemy.dialects.postgresql import insert
from sqlalchemy.orm import Query, Session

from app.models import (
    AdStatus,
    AdType,
    Advertisement,
    Breed,
    Color,
    Gender,
    NotifiedAd,
    PetSize,
    PetType,
    User,
)

from .base import CRUDBase, apply_changes, paginate

GENDER_POINTS = 3
SIZE_POINTS = 6
BREED_POINTS = 10
COLOR_POINTS = 8
DISTANCE_POINTS = 2
NEARBY_DEGREES = 0.018  # about 2 km
PERFECT_MATCH_RATIO = 0.8


@dataclass
class AdFilters:
    ad_type: Optional[AdType] = None
    pet_type: Optional[PetType] = None
    # The criteria below do not exclude ads, they rank them
    gender: Optional[Gender] = None
    pet_size: Optional[PetSize] = None
    breed: Optional[Breed] = None
    colors: Sequence[Color] = field(default_factory=list)
    lat: Optional[float] = None
    lng: Optional[float] = None
    # Visibility
    only_verified: bool = True
    with_found_pets: bool = False
    with_archived: bool = False


class CRUDAdvertisement(CRUDBase[Advertisement]):
    def create(self, db: Session, *, author: User, values: dict) -> Advertisement:
        ad = Advertisement(author_id=author.id, pictures=[], **values)
        apply_changes(db, ad)
        return ad

    def get_by_author(self, db: Session, *, author: User) -> List[Advertisement]:
        return (
            self.query(db)
            .filter(Advertisement.author_id == author.id)
            .order_by(Advertisement.created_at.desc())
            .all()
        )

    def get_unverified(self, db: Session) -> List[Advertisement]:
        """Ads waiting for a moderator. An ad without picture is not finished yet."""
        return (
            self.query(db)
            .filter(
                Advertisement.is_verified.is_(False),
                func.cardinality(Advertisement.pictures) > 0,
            )
            .order_by(Advertisement.created_at.desc())
            .all()
        )

    def _filtered(self, db: Session, filters: AdFilters) -> Query:
        query = self.query(db, filters.with_archived)
        if filters.only_verified:
            query = query.filter(
                Advertisement.is_verified,
                func.cardinality(Advertisement.pictures) > 0,
                Advertisement.author.has(User.banned.is_(False)),
            )
        if not filters.with_found_pets:
            query = query.filter(Advertisement.status == AdStatus.LOST)
        if filters.ad_type:
            query = query.filter(Advertisement.ad_type == filters.ad_type)
        if filters.pet_type:
            query = query.filter(Advertisement.pet_type == filters.pet_type)
        # Owners misjudge sizes: small also finds medium, big also finds medium
        if filters.pet_size in (PetSize.SMALL, PetSize.BIG):
            query = query.filter(
                Advertisement.pet_size.in_([filters.pet_size, PetSize.MEDIUM])
            )
        return query

    def _score(self, filters: AdFilters) -> tuple[Any, int]:
        """SQL expression of the score of an ad, and the best possible score."""
        parts: List[Any] = []
        best = 0

        def add(condition: Any, points: int) -> None:
            nonlocal best
            best += points
            parts.append(case((condition, points), else_=0))

        if filters.gender:
            add(Advertisement.gender == filters.gender, GENDER_POINTS)
        if filters.pet_size:
            add(Advertisement.pet_size == filters.pet_size, SIZE_POINTS)
        if filters.breed and filters.breed != Breed.NO_BREED:
            add(Advertisement.breed == filters.breed, BREED_POINTS)
        if filters.lat is not None and filters.lng is not None:
            add(
                and_(
                    func.abs(Advertisement.lat - filters.lat) <= NEARBY_DEGREES,
                    func.abs(Advertisement.lng - filters.lng) <= NEARBY_DEGREES,
                ),
                DISTANCE_POINTS,
            )
        if colors := set(filters.colors):
            best += COLOR_POINTS
            common = sum(
                cast(literal(color.value) == any_(Advertisement.colors), Integer)
                for color in colors
            )
            parts.append(
                (common * 1.0 / func.cardinality(Advertisement.colors))
                * (common * 1.0 / len(colors))
                * COLOR_POINTS
            )
        return sum(parts), best

    def search(
        self, db: Session, filters: AdFilters, *, page: int = 1, limit: int = 10
    ) -> tuple[Optional[List[Advertisement]], List[Advertisement], bool]:
        """
        Returns the perfect matches, the other ads and if there is a next page.
        Perfect matches are None when there is no criteria to rank the ads.
        """
        query = self._filtered(db, filters)
        score, best = self._score(filters)
        newest = (Advertisement.created_at.desc(), Advertisement.id)
        if not best:
            ads, has_next = paginate(query.order_by(*newest), page, limit)
            return None, ads, has_next

        rows, has_next = paginate(
            query.add_columns(score.label("score")).order_by(score.desc(), *newest),
            page,
            limit,
        )
        wanted_breed = filters.breed if filters.breed != Breed.NO_BREED else None
        perfect: List[Advertisement] = []
        others: List[Advertisement] = []
        for ad, ad_score in rows:
            is_perfect = float(ad_score) >= PERFECT_MATCH_RATIO * best and (
                not wanted_breed or ad.breed == wanted_breed
            )
            (perfect if is_perfect else others).append(ad)
        return perfect, others, has_next

    def verify(self, db: Session, *, ad: Advertisement) -> List[Advertisement]:
        """Publish an ad, and tell both sides about the perfect matches."""
        ad.is_verified = True
        apply_changes(db, ad)
        if ad.status == AdStatus.FOUND:
            return []
        opposite = (
            AdType.FOUND_A_PET
            if ad.ad_type == AdType.LOST_MY_PET
            else AdType.LOST_MY_PET
        )
        matches, _, _ = self.search(
            db,
            AdFilters(
                ad_type=opposite,
                pet_type=PetType(ad.pet_type),
                gender=Gender(ad.gender),
                pet_size=PetSize(ad.pet_size),
                breed=Breed(ad.breed),
                colors=[Color(color) for color in ad.colors],
                lat=ad.lat,
                lng=ad.lng,
            ),
            limit=50,
        )
        # Nobody needs an alert about their own ads
        matches = [match for match in matches or [] if match.author_id != ad.author_id]
        for match in matches:
            for target, matching in ((ad, match), (match, ad)):
                db.execute(
                    insert(NotifiedAd)
                    .values(target_id=target.id, matching_id=matching.id)
                    .on_conflict_do_nothing()
                )
        db.commit()
        return matches


class CRUDNotifiedAd(CRUDBase[NotifiedAd]):
    def of_user(self, db: Session, *, user: User) -> Query:
        return (
            db.query(NotifiedAd)
            .join(NotifiedAd.target)
            .filter(
                Advertisement.author_id == user.id,
                Advertisement.archived_at.is_(None),
                NotifiedAd.matching.has(Advertisement.archived_at.is_(None)),
            )
        )


advertisement = CRUDAdvertisement(Advertisement)
notified_ad = CRUDNotifiedAd(NotifiedAd)
