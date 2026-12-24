from io import BytesIO
from typing import Callable, Generator
from uuid import uuid4

import pytest
from fastapi.testclient import TestClient
from PIL import Image
from sqlalchemy.orm import Session

from app import crud
from app.api.api_v1.endpoints.auth import create_login_response
from app.core.config import EnvTag, settings
from app.db.base import Base
from app.db.session import SessionLocal
from app.main import app
from app.models import Role

API = settings.API_V1_STR
Headers = dict[str, str]

DOG = {
    "adType": "lostMyPet",
    "petType": "dog",
    "breed": "dogBeagle",
    "gender": "male",
    "petSize": "medium",
    "colors": ["brown", "white"],
    "coordinates": {"lat": 52.23, "lng": 21.01},
    "date": "2026-12-20T10:00:00.000Z",
    "description": "Answers to Reksio",
    "address": "Marszałkowska 1",
}


@pytest.fixture(autouse=True)
def db() -> Generator[Session, None, None]:
    with SessionLocal() as session:
        for table in reversed(Base.metadata.sorted_tables):
            session.execute(table.delete())
        session.commit()
        yield session


@pytest.fixture
def client() -> Generator[TestClient, None, None]:
    with TestClient(app) as test_client:
        yield test_client


@pytest.fixture
def login(db: Session) -> Callable[..., Headers]:
    def _login(role: Role = Role.USER, email: str | None = None) -> Headers:
        user = crud.user.create(db, email=email or f"{uuid4()}@example.com", role=role)
        return {"Authorization": f"Bearer {create_login_response(user).access_token}"}

    return _login


@pytest.fixture
def user(login: Callable) -> Headers:
    return login()


@pytest.fixture
def moderator(login: Callable) -> Headers:
    return login(Role.MODERATOR)


@pytest.fixture
def admin(login: Callable) -> Headers:
    return login(Role.ADMIN)


def picture(size: tuple[int, int] = (60, 40), format: str = "JPEG") -> bytes:
    output = BytesIO()
    Image.new("RGB", size, "brown").save(output, format)
    return output.getvalue()


@pytest.fixture
def publish(client: TestClient, moderator: Headers) -> Callable[..., dict]:
    """Create an ad with a picture and verify it."""

    def _publish(author: Headers, verify: bool = True, **values) -> dict:
        r = client.post(f"{API}/advertisements", json=DOG | values, headers=author)
        assert r.status_code == 201, r.text
        url = f"{API}/advertisements/{r.json()['id']}"
        r = client.post(
            f"{url}/picture", files={"file": ("a.jpg", picture())}, headers=author
        )
        assert r.status_code == 200, r.text
        if verify:
            r = client.put(f"{url}/verify", headers=moderator)
            assert r.status_code == 200, r.text
        return r.json()

    return _publish


def pytest_configure() -> None:
    # The tests empty every table
    if settings.TAG != EnvTag.TEST:
        pytest.exit("Set TAG=test and use a database made for the tests")
