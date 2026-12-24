from pathlib import Path

import pytest
from PIL import Image

from app.core.config import settings
from app.tests.conftest import API, DOG, picture

ADS = f"{API}/advertisements"


def found(**values):
    return {"adType": "foundAPet", **values}


def test_browsing_is_public(client, user, publish):
    ad = publish(user)
    page = client.get(ADS).json()
    assert [item["id"] for item in page["data"]] == [ad["id"]]
    assert page["perfectMatch"] is None and page["hasNextPage"] is False
    assert "email" not in page["data"][0]["author"]
    detail = client.get(f"{ADS}/{ad['id']}").json()
    assert detail["coordinates"] == {"lat": 52.23, "lng": 21.01}
    assert detail["date"] == "2026-12-20T10:00:00.000Z"


def test_publishing_needs_an_account(client):
    assert client.post(ADS, json=DOG).status_code == 401
    assert client.get(f"{ADS}/me").status_code == 401


def test_unverified_ads_are_hidden(client, user, login, moderator, publish):
    ad = publish(user, verify=False)
    url = f"{ADS}/{ad['id']}"
    for headers in ({}, login()):
        params = {"withUnverified": True}
        assert client.get(ADS, params=params, headers=headers).json()["data"] == []
        assert client.get(url, headers=headers).status_code == 404
    assert client.get(url, headers=user).status_code == 200
    assert len(client.get(f"{ADS}/me", headers=user).json()) == 1

    waiting = client.get(f"{ADS}/unverified", headers=moderator).json()
    assert waiting[0]["author"]["email"]
    page = client.get(ADS, params={"withUnverified": True}, headers=moderator).json()
    assert page["data"][0]["author"]["email"]
    assert client.get(f"{ADS}/unverified", headers=user).status_code == 403
    assert client.put(f"{url}/verify", headers=user).status_code == 403


def test_ad_without_picture_cannot_be_verified(client, user, moderator):
    ad = client.post(ADS, json=DOG, headers=user).json()
    assert client.put(f"{ADS}/{ad['id']}/verify", headers=moderator).status_code == 422


@pytest.mark.parametrize(
    "values, status",
    [
        ({"coordinates": {"lat": 50.06, "lng": 19.94}}, 400),  # Kraków
        ({"breed": "catBengal"}, 400),
        ({"petType": "parrot"}, 400),  # with a dog breed
        ({"petType": "parrot", "breed": None}, 201),
        ({"colors": []}, 422),
        ({"description": "a" * 1001}, 422),
    ],
)
def test_validation(client, user, values, status):
    assert client.post(ADS, json=DOG | values, headers=user).status_code == status


def test_update_checks_breed_against_saved_type(client, user, login):
    ad = client.post(ADS, json=DOG, headers=user).json()
    url = f"{ADS}/{ad['id']}"
    r = client.put(url, json={"breed": "catBengal"}, headers=user)
    assert r.status_code == 400
    r = client.put(url, json={"petType": "cat", "breed": "catBengal"}, headers=user)
    assert r.json()["breed"] == "catBengal"
    assert client.put(url, json={}, headers=login()).status_code == 404


def test_pagination(client, user, publish):
    ids = [publish(user)["id"] for _ in range(3)]
    first = client.get(ADS, params={"limit": 2}).json()
    second = client.get(ADS, params={"limit": 2, "page": 2}).json()
    assert first["hasNextPage"] and not second["hasNextPage"]
    assert [ad["id"] for ad in first["data"] + second["data"]] == ids[::-1]
    assert client.get(ADS, params={"page": 0}).status_code == 422


def test_ranking(client, user, publish):
    same = publish(user)
    other_breed = publish(user, breed="dogPug")
    other_colors = publish(user, colors=["black"])
    publish(user, petSize="big")
    publish(user, petType="cat", breed="catBengal")
    page = client.get(
        ADS,
        params={
            "petType": "dog",
            "breed": "dogBeagle",
            "petSize": "small",
            "colors": ["brown", "white"],
        },
    ).json()
    # Size is not the same: 18 points out of 24 is not perfect
    assert page["perfectMatch"] == []
    ranked = [ad["id"] for ad in page["data"]]
    assert ranked == [same["id"], other_colors["id"], other_breed["id"]]

    page = client.get(
        ADS, params={"breed": "dogBeagle", "petSize": "medium", "colors": "brown"}
    ).json()
    # 6 + 10 + 8 * (1/2 * 1) = 20 out of 24
    assert [ad["id"] for ad in page["perfectMatch"]] == [same["id"]]


def test_matching_ads_notify_both_authors(client, user, login, publish):
    finder = login()
    lost = publish(user)
    publish(user, **found())  # Own ad: no alert
    publish(login(), **found(breed="dogPug"))
    match = publish(finder, **found(coordinates={"lat": 52.24, "lng": 21.02}))

    alerts = client.get(f"{API}/notified-ads", headers=user).json()
    assert [alert["advertisement"]["id"] for alert in alerts] == [match["id"]]
    theirs = client.get(f"{API}/notified-ads", headers=finder).json()
    assert lost["id"] in [alert["advertisement"]["id"] for alert in theirs]

    url = f"{API}/notified-ads"
    assert client.get(f"{url}/badge", headers=user).json() == 1
    read = f"{url}/{alerts[0]['id']}/read"
    assert client.put(read, headers=finder).status_code == 404
    assert client.put(read, headers=user).status_code == 204
    assert client.get(f"{url}/badge", headers=user).json() == 0


def test_verifying_twice_does_not_repeat_alerts(
    client, user, login, moderator, publish
):
    publish(user)
    ad = publish(login(), **found())
    url = f"{ADS}/{ad['id']}/verify"
    assert client.put(url, headers=moderator).status_code == 200
    assert client.get(f"{API}/notified-ads/badge", headers=user).json() == 1


def test_pet_found_and_archive(client, user, publish):
    back_home, removed = publish(user), publish(user)
    r = client.put(f"{ADS}/{back_home['id']}/pet-found", headers=user)
    assert r.json()["status"] == "found"
    r = client.delete(f"{ADS}/{removed['id']}/archive", headers=user)
    assert r.json()["archivedAt"]
    assert client.get(ADS).json()["data"] == []
    page = client.get(ADS, params={"withFoundPets": True}).json()
    assert [ad["id"] for ad in page["data"]] == [back_home["id"]]


def test_pictures(client, user):
    ad = client.post(ADS, json=DOG, headers=user).json()
    url = f"{ADS}/{ad['id']}/picture"

    def upload(*contents):
        files = [("file", ("a.jpg", content)) for content in contents]
        return client.post(url, files=files, headers=user)

    assert upload(b"not a picture").status_code == 400
    pictures = upload(picture((4000, 1000)), picture(format="PNG")).json()["pictures"]
    assert len(pictures) == 2
    path = Path(settings.FILE_PATH) / pictures[0].split("/files/")[1]
    with Image.open(path) as image:
        assert image.format == "JPEG" and image.size == (2000, 500)
    assert client.get("/files/" + pictures[0].split("/files/")[1]).status_code == 200
    assert upload(*[picture()] * 4).status_code == 400

    r = client.request("DELETE", url, json={"url": pictures[0]}, headers=user)
    assert r.json()["pictures"] == pictures[1:]
    assert not path.exists()


def test_hard_delete(client, user, moderator, publish):
    ad = publish(user)
    url = f"{ADS}/{ad['id']}"
    assert client.delete(url, headers=user).status_code == 403
    assert client.delete(url, headers=moderator).status_code == 204
    assert client.get(url, headers=moderator).status_code == 404


def test_empty_filters_are_ignored(client, user, publish):
    publish(user)
    query = "gender&petSize&petType=&adType=lostMyPet&lat&lng=&breed="
    page = client.get(f"{ADS}?{query}").json()
    assert len(page["data"]) == 1 and page["perfectMatch"] is None
    assert client.get(f"{ADS}?gender=robot").status_code == 422
