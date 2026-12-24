import uuid
from functools import lru_cache
from io import BytesIO
from pathlib import Path
from typing import Any

import boto3
from PIL import Image, ImageOps, UnidentifiedImageError

from app.core.config import settings

MAX_BYTES = 10 * 1024 * 1024
MAX_SIDE_PX = 2000
FORMATS = ("JPEG", "PNG", "WEBP")


class InvalidImage(Exception):
    pass


def prepare_image(content: bytes) -> bytes:
    """Upright JPEG of a reasonable size, without the metadata of the camera."""
    if len(content) > MAX_BYTES:
        raise InvalidImage
    try:
        image: Any = Image.open(BytesIO(content), formats=FORMATS)
        image = ImageOps.exif_transpose(image).convert("RGB")
    except (UnidentifiedImageError, OSError, Image.DecompressionBombError) as error:
        raise InvalidImage from error
    image.thumbnail((MAX_SIDE_PX, MAX_SIDE_PX))
    output = BytesIO()
    image.save(output, "JPEG", quality=85)
    return output.getvalue()


@lru_cache
def s3_client() -> Any:
    return boto3.client(
        "s3",
        endpoint_url=settings.S3_ENDPOINT,
        region_name=settings.S3_REGION,
        aws_access_key_id=settings.S3_ACCESS_KEY_ID,
        aws_secret_access_key=settings.S3_SECRET_ACCESS_KEY,
    )


def base_url() -> str:
    url = settings.S3_PUBLIC_URL if settings.S3_BUCKET else None
    return (url or f"{settings.SERVER_HOST.rstrip('/')}/files").rstrip("/")


def save_picture(content: bytes, folder: str) -> str:
    """Store a prepared picture and return its public URL."""
    key = f"{folder}/{uuid.uuid4()}.jpeg"
    if settings.S3_BUCKET:
        s3_client().put_object(
            Bucket=settings.S3_BUCKET,
            Key=key,
            Body=content,
            ContentType="image/jpeg",
            ACL="public-read",
        )
    else:
        path = Path(settings.FILE_PATH) / key
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(content)
    return f"{base_url()}/{key}"


def delete_picture(url: str) -> None:
    key = url.removeprefix(f"{base_url()}/")
    if settings.S3_BUCKET:
        s3_client().delete_object(Bucket=settings.S3_BUCKET, Key=key)
    else:
        (Path(settings.FILE_PATH) / key).unlink(missing_ok=True)
