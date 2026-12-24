import json
from pathlib import Path

import fastapi
from fastapi import status

from app.models import Language

# English messages are the keys
POLISH = json.loads(Path("translations/pl.json").read_text("utf-8"))


class HTTPException(fastapi.HTTPException):
    def __init__(self, status_code: int, detail: str, locale: str = Language.EN):
        if locale == Language.PL:
            detail = POLISH.get(detail, detail)
        super().__init__(status_code=status_code, detail=detail)


class HTTPNotEnoughPermissions(HTTPException):
    def __init__(self, locale: str = Language.EN):
        super().__init__(
            status.HTTP_403_FORBIDDEN, "You are not allowed to do this", locale
        )


class HTTPNotFound(HTTPException):
    def __init__(self, name: str, locale: str = Language.EN):
        super().__init__(status.HTTP_404_NOT_FOUND, f"{name} not found", locale)
