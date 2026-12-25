# puro 1.3.2 — release notes

**Android 8.0+ (`minSdk 26`) · arm64-v8a · GMS flavor · labels: `puro` · packages: `com.puro.player` (release), `com.puro.player.debug` (debug)**

This release is the first polished, GitHub-ready build of **puro**, a festive rebrand of YumaPlayer (GPL-3.0). It keeps every integration and playback feature of the upstream app while replacing the branding and tightening the default look and performance.

## What's new

### Brand and UI
- **Transparent puro wordmark and icons everywhere** — the opaque white fills inside the letters **P** and **O** are now cut out cleanly (preserving the white snow clouds, Santa hat trim, and candy-cane stripes), and all cream/white background containers (pills, cards, circles, glass blobs) were removed from the splash intro, top bar, onboarding Welcome page, and About identity card. Old Yuma artwork URLs are blanked; Discord Rich Presence uses the local puro icon. Old deep links still resolve, and new `puro://` links are accepted.
- **Clean splash intro** — the splash particle constellation gathers and reveals the transparent full-colour **puro wordmark** directly over the particles (no cream card), then fades out as the particles burst. In static TONAL mode, the one-shot splash still plays so the content reveal works.
- **Top bar redesigned** — the tiny 34 dp tile with the rotating `puro` / greeting crossfade is gone. A clean transparent full-colour puro wordmark, a steady greeting, and the avatar now sit in the top bar (home and morphing search bar). Search still morphs cleanly into the top bar.
- **Onboarding and About** — the Welcome page and About identity card show the transparent full-colour puro wordmark directly on the surface (no rotating blob, glass container, or cream circle).
- **Dev news feed disabled** — news menu row, unread dot badge, background GitHub fetch (`NewsViewModel`), and news routes are disabled behind `PuroEnableDevNews = false` (source code retained for future re-enabling).
- **Live Alerts shortcut (realme UI / ColorOS prep)** — added a **Live Alerts** entry under **Settings** that checks for system Live Alerts intents safely and falls back cleanly to Android's app notification settings for puro so users can configure playback capsule / dynamic island alerts if supported by their ROM.

### Faster defaults and 60 fps scroll tuning
- **Static tonal home background** (`TONAL`) instead of animated snow particles; the particle intro still plays once on launch, and particles remain an opt-in background style.
- **No blur** — nav-bar blur, transition blur, progressive blur, and backdrop blur are off by default (including MEDIUM/HIGH device presets). Glass/tint surfaces still render correctly without the blur cost.
- **60 fps scroll optimizations** — removed the live `.blur(24.dp)` RenderEffect from scrolling search top-result cards (replaced with a lightweight 64×64 ambient wash under the existing scrim), cached home background `Brush.radialGradient` shaders with `drawWithCache`, and wired `YumaMorphingHeader` to respect `LocalGlassConfig.current.disableBlur`.
- **Brand evergreen theme** — default theme seed `#156B3B`, dynamic wallpaper colour off, dot-matrix accent font off (clean Poppins headings).
- **Lighter idle particle rendering** — when the particle background is enabled, idle frames are skipped (every 2nd frame on HIGH/MEDIUM, every 3rd on LOW), and the splash particle count/duration is trimmed.

### Existing installs
- Added a **one-time migration** (`applyPuroTuningDefaultsIfNeeded`) on startup. It only moves settings that were still at the old untouched defaults (animated particle background, blur on, dynamic colour on, dot-matrix accents on, old default theme) to the new puro defaults, and **preserves any customisation** you made. A marker preference ensures it runs once. To see fresh-install defaults on an existing install, clear app data or use the Desktop Test Kit's "Reset app data (fresh defaults)" button.

### Release engineering
- Application ID changed to `com.puro.player` (debug: `com.puro.player.debug`), label `puro`, version `1.3.2` (versionCode 12).
- Built-in updater disabled (`UPDATER_AVAILABLE = false`) so this fork will not pull upstream APKs.
- Upstream Telegram/canary CI workflows removed; replaced with a single self-contained GitHub Actions release workflow (`.github/workflows/release.yml`) that builds arm64 release + debug APKs and publishes a GitHub Release. Optional private signing keystore can be supplied via repository secrets (`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `ALIAS`, `KEY_PASSWORD`); otherwise the release APK is signed with a debug/test certificate.
- README and issue templates rewritten for puro; GPL-3.0 license and upstream credits retained.

## Assets

| File | Description |
| :--- | :--- |
| `puro-1.3.2-arm64-release.apk` | Recommended. R8-minified, resource-shrunk arm64 release build (smaller and faster; no LeakCanary/Timber). |
| `puro-1.3.2-arm64-debug.apk` | Debug-signed diagnostics build (larger, debuggable, slower). |
| `puro-test-kit-1.3.2.exe` | Windows companion **Desktop Test Kit** — UI preview of the new splash/home, SHA-256 checks, and ADB device testing (install, launch, cold-start timing, gfxinfo, reset data). **Not** a Windows port of the player. |
| `SHA256SUMS.txt` | SHA-256 checksums for the APKs. |

## Install / test notes

- The release APK is signed with a **debug/test certificate**: it installs over USB or sideloading, but it is not Play Store publishable and cannot update an app installed from a different signing key. Uninstall older puro/YumaPlayer builds first if the signature differs.
- No physical device or emulator was available while preparing this build, so runtime testing was not performed here: validation covered compiling both variants, inspecting the built APK manifest/resources, and checksum/signature verification. Test the **release** APK on a phone — the debug build is noticeably slower by design.
- Windows test kit: place `puro-test-kit-1.3.2.exe` next to the `puro-apk` folder (or use "Browse APK folder...") and connect a phone with USB debugging enabled. If `adb` is not found, set `ANDROID_HOME` or add `platform-tools` to `PATH`.

## Known limitations

- Full puro player on Windows is not provided; the Android app remains Android-only and the `.exe` is a companion test kit.
- Package/namespace split: user-visible ID is `com.puro.player`, internal Kotlin namespace and some internal resource names remain `re.muwmix.yuma` / `yuma_*` to avoid breaking integrations and cached data.
- Existing installs of the old Yuma app (`com.muwmix.yuma` or earlier IDs) are separate apps and will not receive this update in place.
- **Live Alerts / realme dynamic island**: because no realme device or public ColorOS Live Alerts SDK is available in this environment, the Live Alerts entry is a safe settings shortcut with graceful fallback to Android app notification settings. It has not been runtime-tested on a realme phone.

## Credits and license

Based on **YumaPlayer** by MuwMix and contributors, which builds on **ArchiveTune** by Rukamori and ideas from Meld, Mochy Music, Stash, Metrolist, SimpMusic, and PixelPlayer. Licensed under **GPL-3.0**; original copyright and license notices are retained.
