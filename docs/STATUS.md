# Project status

Refreshed weekly (Friday rhythm, SPEC 17.1 rule 8).

## Current milestone

**M0 Foundations** — largely complete (2026-11-28)

- Repo layout and multi-module skeleton created (all modules from SPEC 15.1)
- Gradle version catalog (AGP 9.5, Compose BOM 2026.11.01, Kotlin 2.2.10)
- Root + app build files with github/play flavours
- core:designsystem brand palette + Material 3 theme
- Empty-state Home (S02) so the app launches to content
- README landing page (no progress markers) + CI README lint
- docs/SPEC.md, DECISIONS, CHANGELOG, HUMAN_TODO, STATUS, ARCHITECTURE, BUILD, CONTRIBUTING, licences
- Remaining for M0 exit criteria: generate Gradle wrapper, Room skeleton + DeviceProfile, basic Hilt modules, smoke test once an Android SDK is available on the build machine

## Milestone board (high level)

| Milestone | Status |
| --- | --- |
| M0 Foundations | Largely complete |
| M1 Player core | Not started |
| M2 Library | Not started |
| M3 Core smart | Not started |
| M4 Polish and closed test | Not started |
| M5 GitHub launch | Not started |
| M6 Enhanced (v1.1) | Not started |
| M7 Studio (v1.2) | Not started |

## Risks (top 3 this week)

1. Name clearance and GitHub/Play accounts still open (HUMAN_TODO 1–3, 7).
2. No physical Low/Mid test devices yet (HUMAN_TODO 13) — blocks accuracy and budget gates later.
3. Android SDK not present in the current builder environment; source skeleton is written for later local/Android Studio or CI builds.
