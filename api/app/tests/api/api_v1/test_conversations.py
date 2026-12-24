from sqlalchemy import text

from app.tests.conftest import API

URL = f"{API}/conversations"


def test_chat(client, db, user, login, publish):
    ad = publish(user)
    finder, stranger = login(), login()
    start = f"{API}/advertisements/{ad['id']}/conversation"
    conversation = client.post(start, headers=finder).json()["id"]
    assert client.post(start, headers=finder).json()["id"] == conversation
    assert client.post(start, headers=user).status_code == 400
    # Empty conversations are not listed
    assert client.get(URL, headers=user).json() == []

    chat = f"{URL}/{conversation}"
    client.post(chat, json={"content": "I found your dog"}, headers=finder)
    r = client.post(chat, json={"content": "Really?!"}, headers=user)
    assert r.status_code == 201
    client.post(chat, json={"content": "Yes, in the park"}, headers=finder)

    [item] = client.get(URL, headers=user).json()
    assert item["lastMessage"]["content"] == "Yes, in the park"
    assert item["isRead"] is False
    assert client.get(URL, headers=finder).json()[0]["isRead"] is True

    detail = client.get(chat, headers=user).json()
    assert [m["content"] for m in detail["messages"]] == [
        "I found your dog",
        "Really?!",
        "Yes, in the park",
    ]
    assert detail["conversationReceiver"]["id"] == ad["author"]["id"]
    assert detail["contactUsername"] == detail["conversationAuthor"]["username"]

    assert client.post(f"{chat}/read", headers=user).status_code == 204
    assert client.get(URL, headers=user).json()[0]["isRead"] is True

    for method, url in (("GET", chat), ("POST", f"{chat}/read")):
        assert client.request(method, url, headers=stranger).status_code == 404
    r = client.post(chat, json={"content": "Hello"}, headers=stranger)
    assert r.status_code == 404

    stored = db.execute(text("select encrypted_content from message")).scalars().all()
    assert len(stored) == 3 and not any("park" in content for content in stored)


def test_empty_message(client, user, login, publish):
    ad = publish(user)
    headers = login()
    conversation = client.post(
        f"{API}/advertisements/{ad['id']}/conversation", headers=headers
    ).json()["id"]
    r = client.post(f"{URL}/{conversation}", json={"content": "  "}, headers=headers)
    assert r.status_code == 422
