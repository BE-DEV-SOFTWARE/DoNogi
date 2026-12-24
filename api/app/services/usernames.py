import json
import random
from pathlib import Path

DICTIONARY = json.loads(
    (Path(__file__).parent.parent / "static" / "usernames.json").read_text("utf-8")
)


def random_username() -> str:
    """For example SzybkiPies042."""
    words = random.choice(DICTIONARY)
    adjective = random.choice(words["adjective"]).capitalize()
    noun = random.choice(words["noun"]).capitalize()
    return f"{adjective}{noun}{random.randrange(1000):03d}"
