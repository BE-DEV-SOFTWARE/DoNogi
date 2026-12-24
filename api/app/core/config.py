from enum import Enum
from typing import List, Optional

from pydantic import EmailStr, model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class EnvTag(str, Enum):
    DEV = "dev"
    STAG = "staging"
    PROD = "prod"
    TEST = "test"


class Settings(BaseSettings):
    model_config = SettingsConfigDict(case_sensitive=True, extra="ignore")

    PROJECT_NAME: str = "DoNogi"
    API_V1_STR: str = "/api/v1"
    TAG: EnvTag = EnvTag.DEV
    SERVER_HOST: str = "http://localhost"
    # JSON-formatted list of origins, e.g. ["https://admin.donogi.app"]
    BACKEND_CORS_ORIGINS: List[str] = []

    # Signs the tokens and encrypts the chat messages. Changing it logs everyone
    # out and makes the existing messages unreadable.
    SECRET_KEY: str
    ACCESS_TOKEN_EXPIRES_SECONDS: int = 60 * 60 * 24
    REFRESH_TOKEN_EXPIRES_SECONDS: int = 60 * 60 * 24 * 60

    POSTGRES_SERVER: str = "db"
    POSTGRES_USER: str = "postgres"
    POSTGRES_PASSWORD: str = ""
    POSTGRES_DB: str = "app"
    POSTGRES_URL: Optional[str] = None
    SQLALCHEMY_DATABASE_URI: str = ""

    # First administrator, created at startup. Logs in with an email code.
    FIRST_SUPERUSER: EmailStr

    # Email login
    VERIFICATION_CODE_EXPIRATION_MINUTES: int = 10
    VERIFICATION_CODE_MAX_ATTEMPTS: int = 5
    VERIFICATION_CODE_RESEND_SECONDS: int = 30
    # Code accepted for every email. Ignored in production.
    PERSISTENT_OTP: Optional[str] = None
    # Fixed login for the App Store and Google Play review teams
    REVIEW_EMAIL: Optional[EmailStr] = None
    REVIEW_OTP: Optional[str] = None

    # MailerSend. Without an API key, the API returns the codes (not in production).
    MAILERSEND_API_KEY: Optional[str] = None
    EMAILS_FROM_EMAIL: Optional[EmailStr] = None
    EMAILS_FROM_NAME: str = "DoNogi"

    # Pictures: S3 compatible storage, or the local disk when it is not set
    S3_BUCKET: Optional[str] = None
    S3_ENDPOINT: Optional[str] = None
    S3_REGION: Optional[str] = None
    S3_ACCESS_KEY_ID: Optional[str] = None
    S3_SECRET_ACCESS_KEY: Optional[str] = None
    S3_PUBLIC_URL: Optional[str] = None
    FILE_PATH: str = "/app/files"

    # Donations
    STRIPE_SECRET_KEY: Optional[str] = None
    STRIPE_PUBLISHABLE_KEY: Optional[str] = None

    @property
    def IS_PRODUCTION(self) -> bool:
        return self.TAG == EnvTag.PROD

    @property
    def EMAILS_ENABLED(self) -> bool:
        return bool(self.MAILERSEND_API_KEY and self.EMAILS_FROM_EMAIL)

    @model_validator(mode="after")
    def set_db_url(self) -> "Settings":
        self.SQLALCHEMY_DATABASE_URI = self.POSTGRES_URL or (
            f"postgresql://{self.POSTGRES_USER}:{self.POSTGRES_PASSWORD}"
            f"@{self.POSTGRES_SERVER}/{self.POSTGRES_DB}"
        )
        return self


settings = Settings()  # type: ignore
