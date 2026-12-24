from pathlib import Path

from fastapi import FastAPI
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles
from starlette.middleware.cors import CORSMiddleware

from app.api.api_v1.api import api_router
from app.core.config import settings

app = FastAPI(
    title=settings.PROJECT_NAME, openapi_url=f"{settings.API_V1_STR}/openapi.json"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.BACKEND_CORS_ORIGINS if settings.IS_PRODUCTION else ["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(api_router, prefix=settings.API_V1_STR)

if not settings.S3_BUCKET:
    Path(settings.FILE_PATH).mkdir(parents=True, exist_ok=True)
    app.mount("/files", StaticFiles(directory=settings.FILE_PATH), name="files")


@app.get("/", tags=["Default"])
def health_check() -> str:
    return "OK"


APPLE_PAY_FILE = "apple-developer-merchantid-domain-association"


@app.get(f"/.well-known/{APPLE_PAY_FILE}", include_in_schema=False)
def apple_pay_domain() -> FileResponse:
    return FileResponse(Path(__file__).parent / "static" / APPLE_PAY_FILE)
