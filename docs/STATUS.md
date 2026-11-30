# Klangyu status

**Version:** 0.5.0+ (main)  
**Repo:** https://github.com/ar-shenoy/KlangYu

## Shipped

- M0 Foundations — modules, Hilt, theme, flavours
- M1 Player core — two-deck ExoPlayer, MediaLibraryService, mini-player, Now Playing, crossfade, sleep timer, queue persist
- M2 Library — MediaStore scan, Room, browse, search, favourites, play-from-library
- M3 Core smart — analysis pipeline, Smart Queue, Automix styles, EQ/vocal/loudness classes
- M4 surfaces — Home, Onboarding, Settings (persisted), Queue UI, Playlists repo, Pro unlock, widget, Auto root

## Recent

- AutomixController (BPM/key/energy/outro→intro planning)
- Immersive Now Playing + mini-player progress
- PlaybackSettings DataStore wired Settings → engine

## Still open (device / NDK / Play Console)

- Native STFT analysis + accuracy gate
- Media3 AudioProcessor registration for EQ/vocal/loudness
- Play BillingClient
- Coil album art + palette
- Wear / Cast / full Auto tree
- 8-hour soak
