import re


def to_snake_case(class_name: str) -> str:
    # OneTimePassword -> one_time_password
    return re.sub(r"(?<=[a-z0-9])(?=[A-Z])", "_", class_name).lower()
