import logging
from pathlib import Path

import httpx
from jinja2 import Environment, FileSystemLoader

from app.core.config import settings
from app.models import Language

logger = logging.getLogger(__name__)

MAILERSEND_URL = "https://api.mailersend.com/v1/email"

templates = Environment(
    loader=FileSystemLoader(Path(__file__).parent.parent / "templates"),
    autoescape=True,
)

VERIFICATION_CODE = {
    Language.EN: {
        "subject": "{code} is your DoNogi code",
        "title": "Your login code",
        "text": "Enter this code in the app. It works for {minutes} minutes.",
        "ignore": "If you did not ask for this code, you can ignore this email.",
    },
    Language.PL: {
        "subject": "{code} to Twój kod DoNogi",
        "title": "Twój kod logowania",
        "text": "Wpisz ten kod w aplikacji. Jest ważny przez {minutes} minut.",
        "ignore": "Jeśli to nie Ty prosisz o kod, zignoruj tę wiadomość.",
    },
}


class EmailError(Exception):
    pass


def send_email(*, to: str, subject: str, html: str, text: str) -> None:
    try:
        response = httpx.post(
            MAILERSEND_URL,
            headers={"Authorization": f"Bearer {settings.MAILERSEND_API_KEY}"},
            json={
                "from": {
                    "email": settings.EMAILS_FROM_EMAIL,
                    "name": settings.EMAILS_FROM_NAME,
                },
                "to": [{"email": to}],
                "subject": subject,
                "html": html,
                "text": text,
            },
            timeout=10,
        )
        response.raise_for_status()
    except httpx.HTTPStatusError as error:
        logger.error("MailerSend refused the email: %s", error.response.text)
        raise EmailError from error
    except httpx.HTTPError as error:
        logger.error("MailerSend is unreachable: %s", error)
        raise EmailError from error


def send_verification_code(*, to: str, code: str, language: Language) -> None:
    texts = {
        key: value.format(
            code=code, minutes=settings.VERIFICATION_CODE_EXPIRATION_MINUTES
        )
        for key, value in VERIFICATION_CODE[Language(language)].items()
    }
    send_email(
        to=to,
        subject=texts["subject"],
        html=templates.get_template("verification_code.html").render(
            code=code, language=Language(language).value.lower(), **texts
        ),
        text=f"{texts['title']}: {code}\n\n{texts['text']}\n{texts['ignore']}",
    )
