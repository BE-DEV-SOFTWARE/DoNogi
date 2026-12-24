# DoNogi API

FastAPI and PostgreSQL backend, based on the BE-DEV FastAPI template.

## Run it

```bash
cp env-example .env
docker compose up -d
```

The documentation of the endpoints is on <http://localhost/docs>. To deploy, follow [DEPLOY.md](./DEPLOY.md).

## Login

There are no passwords and no device accounts. Browsing ads and donating are public. To publish or chat:

1. `POST /api/v1/auth/otp/request` sends a 6 digit code with MailerSend.
2. `POST /api/v1/auth/otp/verify` returns the tokens. The account is created the first time.
3. `POST /api/v1/auth/refresh` renews the tokens.

A code lasts 10 minutes, works once, and stops working after 5 wrong attempts. In development, `123456` works for
every email.

`FIRST_SUPERUSER` is created as an administrator at startup. Administrators choose the moderators.

## Life of an ad

1. The author creates the ad and adds up to 5 pictures.
2. A moderator verifies it, and it becomes public.
3. Similar ads of the other type (lost or found) are searched, and both authors get an alert.
4. The author marks the pet as found, or archives the ad.

The scoring of the matches is in `app/crud/crud_advertisement.py`. Ads are limited to the areas listed in
`app/api/api_v1/endpoints/advertisements.py`.

## Tests

The tests empty the database they run on. Use a separate one:

```bash
docker run -d --name donogi-test -p 5433:5432 -e POSTGRES_HOST_AUTH_METHOD=trust -e POSTGRES_DB=donogi postgres:17
export POSTGRES_URL=postgresql://postgres@localhost:5433/donogi TAG=test FILE_PATH=/tmp/donogi-files
export SECRET_KEY=test-secret-key-that-is-long-enough-1234 FIRST_SUPERUSER=admin@example.com
uv run alembic upgrade head
uv run python -m pytest
```

After changing a model: `uv run alembic revision --autogenerate -m "what changed"`.
