# Fast Player

<p align="center">
	<a href="https://github.com/sergiocunduri/FastPlayer/releases/latest/download/FastPlayer.apk"><img src="https://img.shields.io/badge/Download-FastPlayer.apk-2ea44f?style=for-the-badge&logo=android" alt="Download Fast Player APK" /></a>
	<a href="https://github.com/sergiocunduri/FastPlayer/releases/latest"><img src="https://img.shields.io/github/v/release/sergiocunduri/FastPlayer?display_name=tag&style=for-the-badge&color=0f766e" alt="Latest Fast Player release" /></a>
	<a href="https://github.com/sergiocunduri/FastPlayer/releases"><img src="https://img.shields.io/github/downloads/sergiocunduri/FastPlayer/total?style=for-the-badge&color=8b5cf6" alt="Total Downloads" /></a>
	<a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-0284c7?style=for-the-badge" alt="MIT License" /></a>
	<a href="https://ko-fi.com/sergiocunduri"><img src="https://img.shields.io/badge/Support-Ko--fi-ff5e5b?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support on Ko-fi" /></a>
</p>

**Fast Player** is a TV-first media player for Android TV built with Kotlin, Jetpack Compose, Room, Hilt, and Media3.

Developed by **Sergio Cunduri**, it is designed for large playlists, remote-friendly D-pad navigation, user-configured TMDB metadata enrichment, Trakt.tv progress sync, 4K/HDR playback stability, and a clean living-room experience. Fast Player is currently focused on `Xtream Codes` providers, with dedicated flows for `Live TV`, `Platforms`, `Movies`, and `Series`.

## Highlights

- Android TV-first interface with D-pad-friendly focus, contextual Back navigation, and full-screen last-played hero headers
- `Xtream Codes` provider support with quick QR-based LAN onboarding from your phone
- Optional TMDB metadata enrichment (posters, backdrops, synopsis, ratings, cast, episodes) using your own API key (BYOK), cached locally in Room
- Trakt.tv Device Code Flow sync for Continue Watching, history, and watchlists across devices
- `Platforms` view organizing Movies and Series by streaming source
- Fast Live TV browsing with debounced preview mode, favorites, recent channels, custom groups, and EPG guide overlay
- Hardware-accelerated 4K/HDR/HEVC playback with automatic `SurfaceView` switching, codec fallback, and external-player option
- Local and Google Drive backups, parental controls, and in-app updates via GitHub Releases (`sergiocunduri/FastPlayer`)

## Download & Updates

- Official releases: [https://github.com/sergiocunduri/FastPlayer/releases](https://github.com/sergiocunduri/FastPlayer/releases)
- Latest APK: [FastPlayer.apk](https://github.com/sergiocunduri/FastPlayer/releases/latest/download/FastPlayer.apk)
- Fast Player automatically checks `https://api.github.com/repos/sergiocunduri/FastPlayer/releases/latest` (and `releases?per_page=20` for beta builds) and notifies you in-app when a newer version is available.

## Build

Requirements:
- Android Studio
- Android SDK
- JDK 17+

```bash
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew testDebugUnitTest
```

## Notes

- Fast Player is a media player client, not a content provider.
- Use only playlists, streams, and guide sources you are authorized to access.
- TMDB metadata requires your own API key/token (no shared key is bundled in the app).
- Local API keys and signing files (`local.properties`, `keystore.properties`) are excluded from version control.

## License

MIT License — Copyright (c) 2026 Sergio Cunduri. See [LICENSE](LICENSE) for full details.

## Créditos
Este proyecto se inspiró y tomó como referencia el trabajo original de **StreamVault** y su desarrollador **Davidona**.