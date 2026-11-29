# Build

## Requirements

- JDK 17
- Android Studio (Rabbit / Stingray or newer recommended) or command-line SDK
- minSdk 26, compileSdk / targetSdk as pinned in `gradle/libs.versions.toml`

## First-time setup

```bash
# Generate the Gradle wrapper (once the Android SDK is available)
gradle wrapper --gradle-version 9.6.0

# Build both flavours
./gradlew assembleGithubDebug assemblePlayDebug
```

## Flavours (SPEC 12.0)

| Flavour | Billing | Models | Notes |
|---------|---------|--------|-------|
| `github` | none | HTTPS from GitHub Releases later | Supporter extras unlocked (honour system) |
| `play`   | Play Billing | Play Asset Delivery | Production Play build |

Both share the same `applicationId` so they can upgrade each other when signed with the same key.

## Licence gate (ENG-09)

Every dependency must have an entry in `docs/licences.md` before merge. Allowed: Apache-2.0, MIT, BSD, ISC, CC-BY. Banned: GPL/AGPL in the app binary (the *repository* licence is a separate decision).
