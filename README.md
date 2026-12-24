# DoNogi

Lost and found pets in Warsaw. This monorepo holds the whole project:

| Folder | What it is | Stack |
| --- | --- | --- |
| `website/` | Public marketing site | Next.js |
| `admin/` | Moderation dashboard | React, Vite |
| `api/` | Backend | FastAPI, PostgreSQL |
| `android/` | Android app | Kotlin, Jetpack Compose |
| `ios/` | iOS app | SwiftUI |

## Local config

- **Android:** put `MAPS_API_KEY` and `STRIPE_API_KEY` in `android/secrets.properties`.
- **API:** copy `api/env-example` to `api/.env`.
