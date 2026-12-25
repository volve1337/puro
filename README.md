<div align="center">

<img src="assets/puro_logo.png" width="220" height="220" alt="puro logo" />

# puro

**An open-source Android music player combining YouTube Music, Spotify discovery, lossless FLAC playback, synced lyrics, and smart automix — now with a festive puro brand refresh.**

[Features](#-features) · [Flavors](#-flavors) · [Download](#-download) · [Building](#-building-from-source) · [Credits](#-credits) · [License](#-license)

</div>

---

## About

**puro** is a rebranded, independently maintained fork of [YumaPlayer](https://github.com/MuwMx/YumaPlayer) by MuwMix (which itself builds on [ArchiveTune](https://github.com/rukamori/ArchiveTune)). It keeps the full playback engine, integrations, and GPL-3.0 freedoms of the original while shipping its own identity, look, and faster defaults.

What is new in puro 1.3.2:

- **New brand identity** - holiday pixel-art puro wordmark and app icon with transparent background and cut-out P/O letter counters across splash, onboarding, About, and top bars.
- **Crisp splash intro** - the transparent puro wordmark lands directly over the particle constellation (no cream card), then fades into the burst.
- **Cleaner top bar** - the tiny 34 dp tile and alternating title are replaced by a clean transparent puro wordmark (no pill) with a steady greeting.
- **Focused defaults** - dev news feed disabled (`PuroEnableDevNews = false`), 60 fps scroll optimizations (removed live search-card blur, cached home background gradients, respected disabled blur in morphing headers), and a **Live Alerts** settings shortcut for realme UI / ColorOS users.
- **Evergreen brand theme on by default** — brand seed `#156B3B`, dynamic wallpaper colours opt-in, and headings use clean Poppins instead of the pixel accent font.
- **Faster defaults** — static tonal home backdrop, no nav-bar or transition blur, and lighter idle particle animation.
- **Fresh-install defaults with a safe migration** — existing installs only move settings that were never customised; explicit choices are preserved.
- **Foreground-only app** — package `com.puro.player` (debug suffix `.debug`), arm64-v8a release and debug APKs, internal updater disabled for this release.

---

## Features

### Audio engine and transitions
- True gapless and overlapping playback running on two synced audio decks.
- Three transition modes: regular Crossfade, beat-aware Crossmix, and Smart Automix with automatic intro/outro cue points, BPM matching, and bass-swap filtering.
- Built-in system equalizer plus a 20-band Parametric EQ, loudness normalization, pitch/tempo controls, and a sleep timer.
- Persistent audio session ID across tracks so external equalizers stay hooked during transitions.
- 24-bit PCM pipeline, custom Opus decoding fallback, native FLAC duration handling, stall recovery, and prefetching for the next track.

### Spotify and YouTube Music
- Browse Spotify albums, Daily Mixes, Discover Weekly, and playlists with deduplicated results and localized metadata.
- Full YouTube Music search, charts, moods, genres, radio stations, and fast channel switching.
- Optional SponsorBlock support covering 9 categories, off by default, with a custom API URL option.

### Lossless and local files
- Streams and caches FLAC tracks through Monochrome by default, with custom relay URL support; QBDLX is also supported if you supply your own token.
- When a track is not available in lossless, playback falls back to YouTube Music Opus or AAC.
- Local file playback for FLAC, MP3, AAC, OGG, and WAV.

### Video and visuals
- YouTube video mode with fullscreen playback, inline video in the player sheet, and optional auto-play.
- Prefers Official Music Videos over Canvas loops when available, with cached loops up to 4K.
- Adaptive artwork glow around the active album cover.

### Lyrics and translation
- Three-tier live lyrics showing original script, romanization, and translation at the same time.
- Word-by-word and line-by-line sync pulled from LRCLIB, Kugou, BetterLyrics, SimpMusic, Unison, and YouLyPlus.
- On-the-fly AI translation inside the player and shareable quote cards.

### Discovery, social, and setup
- Built-in ShazamKit song recognition with saved history.
- Last.fm and ListenBrainz scrobbling, plus Discord Rich Presence (enabled by default).
- Together mode for synced listening sessions with friends when enabled.
- Guided first-run setup with backup restore.

### UI and customization
- 14 home background presets — puro defaults to a static tonal evergreen backdrop with the particle intro and opt-in particles.
- Draggable floating navigation dock that hides on scroll, paired with a gesture-driven player sheet and quick swipe tutorial.
- Spoiler particle veil for hiding API keys and tokens on screen, plus dynamic colours from album art when enabled.

---

## Flavors

Requires **Android 8.0+ (`minSdk 26`)**.

| Variant | Notes |
| :--- | :--- |
| **`gms`** | Includes Google Play Services and Google Cast / Chromecast support |
| **`foss`** | No proprietary Google Play Services or Cast dependencies |
| **Form factors** | Phones and tablets, Android Auto, and Glance home screen widgets |
| **ABIs** | `universal`, `arm64`, `armeabi`, `x86`, `x86_64` |

This release ships **`gms` + `mobile` + `arm64`** builds:
- `puro-apk/puro-1.3.2-arm64-release.apk` — recommend for testing (smaller, R8-optimised)
- `puro-apk/puro-1.3.2-arm64-debug.apk` — debug build with LeakCanary/Timber (larger, slower)

The release APK is signed with a debug/test certificate so it installs directly on any device, but it is **not Play Store publishable** and will be re-signed with a private release keystore if the project later publishes to a store.

---

## Download

Grab the latest APK from the **Releases** page of this repository once published:

- `puro-1.3.2-arm64-release.apk` — recommended
- `puro-1.3.2-arm64-debug.apk` — diagnostics
- `puro-test-kit-1.3.2.exe` — Windows companion preview + ADB test kit (not a player; see below)

> **Windows `.exe` note:** puro's music player is an Android app. The Windows executable shipped alongside the APK is a lightweight **puro Desktop Test Kit** — a native WinForms companion that previews the new splash/home design, verifies APK SHA-256 hashes, and drives `adb` to install the APK, launch the app, cold-start-time it, dump `gfxinfo` frame stats, and reset app data. It is not a port of the Android player.

### Account Setup

You can use puro without logging in. Sign in only if you want your playlists, likes, and recommendations synced.

**Spotify:** Open **Settings → Account → Spotify → Log In**, then sign in with Email + OTP, Password, or Google.

**YouTube Music:** Open **Settings → Account → YouTube** and sign in through the in-app sheet, or paste cookies via **Settings → Account → Token Editor**.

---

## Building from Source

Needs Android Studio with AGP 9.x support, JDK 21, and Android SDK 37 (`compileSdk` / `targetSdk` 37, `minSdk` 26).

```bash
./gradlew :app:assembleGmsMobileArm64Release   # release arm64 APK (R8, ~30 min on a laptop)
./gradlew :app:assembleGmsMobileArm64Debug     # debug arm64 APK (fast)
./gradlew assembleGmsMobileUniversalRelease    # GMS universal APK
./gradlew assembleFossMobileUniversalRelease   # FOSS universal APK
# Output: app/build/outputs/apk/<flavor>/<buildType>/
```

If you are digging into the codebase, it is split into 22 modules using Jetpack Compose, Media3/ExoPlayer, Ktor/OkHttp with SOCKS5 proxy support, Room, and DataStore. Internal documentation lives in `docs/`:

- [Architecture overview](docs/architecture/ARCHITECTURE.md)
- [Module catalog](docs/architecture/MODULES.md)
- [Decision records](docs/architecture/DECISIONS.md)
- [Design system](docs/design/YDS.md) and [component guide](docs/design/COMPONENT_GUIDE.md)
- [Coding rules](docs/development/YUMA_RULES.md)
- [Privacy policy](PRIVACY.md)

> For puro, the user-visible branding was changed (label, application icons, splash, wordmark, package `com.puro.player`, deep links) while internal Kotlin namespaces (`re.muwmix.yuma`), resource identifiers, and integration protocol IDs were kept intact for compatibility. See [PURO_RELEASE_NOTES.md](PURO_RELEASE_NOTES.md) for the full change list.

---

## Contributing

Bug reports, PRs, translations, and design tweaks are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a PR.

---

## Credits

puro stands on the shoulders of a lot of good open-source work. Huge thanks to:

- [MuwMix / YumaPlayer](https://github.com/MuwMx/YumaPlayer) — the upstream project this fork is based on.
- [ArchiveTune](https://github.com/rukamori/ArchiveTune) — playback foundation, settings base, and core layout.
- [Meld](https://github.com/FrancescoGrazioso/Meld) — Spotify hybrid integration.
- [Mochy Music](https://github.com/realidkroo/Mochy-Music) — UI themes and visual components.
- [Stash](https://github.com/rawnaldclark/Stash) — lossless FLAC streaming and download ideas.
- [Metrolist](https://github.com/mostafaalagamy/Metrolist) and [SimpMusic](https://github.com/maxrave-dev/SimpMusic) — early lyrics parsing and UI ideas.
- [PixelPlayer](https://github.com/theovilardo/PixelPlayer) — swipe mechanics and queue design.
- [QBDLX](https://github.com/ImAiiR/QobuzDownloaderX) — lossless streaming backend references.
- [LRCLIB](https://lrclib.net/) and [BetterLyrics](https://better-lyrics.boidu.dev/) — open synced lyrics databases.

Original copyright and license notices are retained throughout the source tree.

---

## License

Licensed under **GNU General Public License v3.0 (GPLv3)**. You can copy, modify, and redistribute the code as long as you keep copyright notices and release derivatives under the same license. See [LICENSE](LICENSE).

puro is an independent third-party client and is **not affiliated with, endorsed by, or sponsored by Google LLC, YouTube Music, Spotify AB, or the YumaPlayer authors**.
