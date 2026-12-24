from app.core.config import settings
from app.services import payments
from app.tests.conftest import API

URL = f"{API}/users"


def test_update_me(client, user):
    body = {"username": "Ania", "language": "EN", "role": "admin", "banned": True}
    me = client.put(f"{URL}/me", json=body, headers=user).json()
    assert (me["username"], me["language"]) == ("Ania", "EN")
    assert (me["role"], me["banned"]) == ("user", False)


def test_delete_my_account(client, login, publish):
    headers = login(email="ania@example.com")
    ad = publish(headers)
    assert client.delete(f"{URL}/me", headers=headers).status_code == 204
    assert client.get(f"{URL}/me", headers=headers).status_code == 401
    assert client.get(f"{API}/advertisements/{ad['id']}").status_code == 404
    # The email is free again
    code = client.post(
        f"{API}/auth/otp/request", json={"email": "ania@example.com"}
    ).json()["msg"][-6:]
    r = client.post(
        f"{API}/auth/otp/verify", json={"email": "ania@example.com", "code": code}
    )
    assert r.status_code == 200


def test_administration(client, user, moderator, admin, publish):
    ad = publish(user)
    for headers in (user, moderator):
        assert client.get(URL, headers=headers).status_code == 403
    page = client.get(URL, params={"limit": 2}, headers=admin).json()
    assert len(page["data"]) == 2 and page["hasNextPage"]

    url = f"{URL}/{ad['author']['id']}"
    r = client.put(url, json={"role": "moderator"}, headers=admin)
    assert r.json()["role"] == "moderator"
    client.put(url, json={"role": "user", "banned": True}, headers=admin)
    assert client.get(f"{API}/advertisements").json()["data"] == []
    client.put(url, json={"banned": False}, headers=admin)
    assert client.delete(f"{url}/archive", headers=admin).json()["archivedAt"]
    assert client.put(f"{url}/unarchive", headers=admin).json()["archivedAt"] is None
    assert client.delete(url, headers=admin).status_code == 204
    assert client.get(url, headers=admin).status_code == 404

    me = client.get(f"{URL}/me", headers=admin).json()["id"]
    assert client.delete(f"{URL}/{me}", headers=admin).status_code == 403


def test_donation(client, user, monkeypatch):
    url = f"{API}/payment/checkout"
    assert client.post(url, json={"amount": 900}).status_code == 503

    calls = []

    class Service:
        def __init__(self, name):
            self.name = name

        def create(self, params, options=None):
            calls.append((self.name, params))
            fields = {"id": "cus_1", "secret": "ek_1", "client_secret": "pi_1"}
            return type("Result", (), fields)

    class Stripe:
        def __init__(self, *_, **__):
            self.v1 = self
            self.customers = Service("customer")
            self.ephemeral_keys = Service("key")
            self.payment_intents = Service("intent")

    monkeypatch.setattr(payments.stripe, "StripeClient", Stripe)
    monkeypatch.setattr(settings, "STRIPE_SECRET_KEY", "sk")
    monkeypatch.setattr(settings, "STRIPE_PUBLISHABLE_KEY", "pk")
    guest = client.post(url, json={"amount": 900}).json()
    assert guest["paymentIntent"] == "pi_1" and guest["customer"] is None
    for _ in range(2):
        mine = client.post(url, json={"amount": 900}, headers=user).json()
        assert (mine["customer"], mine["ephemeralKey"]) == ("cus_1", "ek_1")
    assert [name for name, _ in calls].count("customer") == 1
    assert calls[0][1]["currency"] == "pln"
    assert client.post(url, json={"amount": 100}).status_code == 422


def test_health(client):
    assert client.get("/").json() == "OK"
