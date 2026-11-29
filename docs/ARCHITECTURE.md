# Architecture

See the full specification: [SPEC.md](SPEC.md) sections 4–8.

## High-level

- Single-activity, Jetpack Compose, unidirectional data flow.
- Feature modules depend only on `:core:*` and audio **interfaces**.
- `:audio:ml` is reached only through interfaces with no-op Core implementations (ENG-06).
- One foreground `MediaLibraryService` owns ExoPlayer + DSP.
- Analysis runs in WorkManager, never in the player process.
- Room + DataStore are the single source of truth.

## Module dependency rules (enforced in CI)

1. Feature → core + audio interfaces only.
2. No feature-to-feature dependencies.
3. Domain (use cases) is pure Kotlin, no Android imports.
