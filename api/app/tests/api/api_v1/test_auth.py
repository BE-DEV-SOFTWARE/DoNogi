import json
from datetime import timedelta

import httpx
import pytest

from app import crud
from app.core.config import EnvTag, settings
from app.db.base_class import now
from app.services import email as email_service
from app.tests.conftest import API

EMAIL = "ania@example.com"


def request_code(client, email=EMAIL):
    r = client.post(f"{API}/auth/otp/request", json={"email": email})
    assert r.status_code == 200, r.text
    return r.json()["msg"].split()[-1]


def verify(client, code, email=EMAIL, **extra):
    body = {"email": email, "code": code, **extra}
    return client.post(f"{API}/auth/otp/verify", json=body)


def wrong(code):
    return f"{(int(code) + 1) % 1_000_000:06d}"


def test_register_then_log_in(client, db):
    r = verify(client, request_code(client), language="EN")
    assert r.status_code == 200
    user = r.json()["user"]
    assert (user["email"], user["role"], user["language"]) == (EMAIL, "user", "EN")
    assert user["username"]

    headers = {"Authorization": f"Bearer {r.json()['accessToken']}"}
    assert client.get(f"{API}/users/me", headers=headers).json()["id"] == user["id"]

    # Same person, with another way to write the email
    r = verify(client, request_code(client, "Ania@Example.com"), "ANIA@example.com")
    assert r.json()["user"]["id"] == user["id"]


def test_wrong_code_never_creates_an_account(client, db):
    assert verify(client, "111111", "nobody@example.com").status_code == 401
    code = request_code(client)
    assert verify(client, wrong(code)).status_code == 401
    assert crud.user.get_by_email(db, email=EMAIL) is None
    assert crud.user.get_by_email(db, email="nobody@example.com") is None


def test_code_of_someone_else(client):
    code = request_code(client)
    assert verify(client, code, "other@example.com").status_code == 401


def test_code_works_once(client):
    code = request_code(client)
    assert verify(client, code).status_code == 200
    assert verify(client, code).status_code == 401


def test_code_dies_after_too_many_attempts(client):
    code = request_code(client)
    for _ in range(settings.VERIFICATION_CODE_MAX_ATTEMPTS):
        assert verify(client, wrong(code)).status_code == 401
    assert verify(client, code).status_code == 401


def test_expired_code(client, db):
    code = request_code(client)
    otp = crud.one_time_password.get_by_email(db, email=EMAIL)
    otp.expires_at = now() - timedelta(seconds=1)
    db.commit()
    assert verify(client, code).status_code == 401


def test_resend_delay(client):
    request_code(client)
    r = client.post(f"{API}/auth/otp/request", json={"email": EMAIL, "language": "PL"})
    assert r.status_code == 429
    assert r.json()["detail"].startswith("Odczekaj")


def test_refresh(client):
    tokens = verify(client, request_code(client)).json()
    r = client.post(
        f"{API}/auth/refresh", json={"refreshToken": tokens["refreshToken"]}
    )
    assert r.status_code == 200
    # An access token is not a refresh token, and the other way around
    r = client.post(f"{API}/auth/refresh", json={"refreshToken": tokens["accessToken"]})
    assert r.status_code == 401
    headers = {"Authorization": f"Bearer {tokens['refreshToken']}"}
    assert client.get(f"{API}/users/me", headers=headers).status_code == 401


def test_banned_user(client, db):
    headers = {
        "Authorization": "Bearer "
        + verify(client, request_code(client)).json()["accessToken"]
    }
    user = crud.user.get_by_email(db, email=EMAIL)
    crud.user.update(db, db_obj=user, values={"banned": True})
    assert client.get(f"{API}/users/me", headers=headers).status_code == 403
    assert verify(client, request_code(client)).status_code == 403


def test_review_and_persistent_codes(client, monkeypatch):
    monkeypatch.setattr(settings, "REVIEW_EMAIL", "review@example.com")
    monkeypatch.setattr(settings, "REVIEW_OTP", "424242")
    monkeypatch.setattr(settings, "PERSISTENT_OTP", "123456")
    assert verify(client, "123456").status_code == 200
    monkeypatch.setattr(settings, "TAG", EnvTag.PROD)
    assert verify(client, "123456").status_code == 401
    assert verify(client, "424242").status_code == 401
    assert verify(client, "424242", "review@example.com").status_code == 200


@pytest.fixture
def mailersend(monkeypatch):
    monkeypatch.setattr(settings, "MAILERSEND_API_KEY", "key")
    monkeypatch.setattr(settings, "EMAILS_FROM_EMAIL", "hello@donogi.app")
    sent: list = []
    status = {"code": 202}

    def post(url, **kwargs):
        sent.append((url, kwargs))
        return httpx.Response(status["code"], request=httpx.Request("POST", url))

    monkeypatch.setattr(email_service.httpx, "post", post)
    return sent, status


def test_code_is_sent_with_mailersend(client, db, mailersend):
    sent, _ = mailersend
    r = client.post(f"{API}/auth/otp/request", json={"email": EMAIL, "language": "PL"})
    code = crud.one_time_password.get_by_email(db, email=EMAIL).verification_code
    assert r.status_code == 200 and code not in r.text
    url, request = sent[0]
    assert url == "https://api.mailersend.com/v1/email"
    assert request["headers"]["Authorization"] == "Bearer key"
    body = request["json"]
    assert body["to"] == [{"email": EMAIL}]
    assert code in body["html"] and code in body["text"]
    assert "Twój kod" in body["subject"]
    json.dumps(body)


def test_mailersend_failure_can_be_retried(client, mailersend):
    _, status = mailersend
    status["code"] = 500
    body = {"email": EMAIL}
    assert client.post(f"{API}/auth/otp/request", json=body).status_code == 502
    status["code"] = 202
    assert client.post(f"{API}/auth/otp/request", json=body).status_code == 200
