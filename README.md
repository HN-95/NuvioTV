<div align="center">

  <img src="assets/brand/app_logo_wordmark.png" alt="Nuvio TV" width="320" />

  <h3>Nuvio TV — Enhanced Android TV Fork</h3>

  <p>
    An enhanced, community-maintained fork of <a href="https://github.com/NuvioMedia/NuvioTV"><strong>NuvioMedia/NuvioTV</strong></a> for Android TV — automatically synced with upstream and extended with customizable Netflix/Apple TV–inspired UI, hardware-accurate HDR &amp; media format badges, stream quality filtering, spoiler controls, and zero-stutter playback refinements.
  </p>

  <p>
    <a href="https://github.com/HN-95/NuvioTV/releases/latest">
      <img src="https://img.shields.io/github/v/release/HN-95/NuvioTV?include_prereleases&style=for-the-badge&logo=github&color=38bdf8" alt="Latest Release" />
    </a>
    <a href="https://github.com/HN-95/NuvioTV/actions/workflows/sync-and-release.yml">
      <img src="https://img.shields.io/github/actions/workflow/status/HN-95/NuvioTV/sync-and-release.yml?branch=dev&style=for-the-badge&label=Upstream%20Sync&logo=githubactions" alt="Upstream Sync" />
    </a>
    <a href="./LICENSE">
      <img src="https://img.shields.io/badge/License-GPLv3-8b5cf6?style=for-the-badge" alt="GPLv3 License" />
    </a>
  </p>

  <p>
    <a href="https://github.com/HN-95/NuvioTV/releases/latest"><strong>Download Latest APK</strong></a>
    ·
    <a href="#whats-new-in-this-fork"><strong>Fork Features</strong></a>
    ·
    <a href="#build-from-source"><strong>Build from Source</strong></a>
    ·
    <a href="https://github.com/NuvioMedia/NuvioTV"><strong>Upstream Project</strong></a>
    ·
    <a href="https://nuvio.tv/support"><strong>Support Nuvio</strong></a>
  </p>

</div>

---

## What's New in This Fork

Everything from upstream **Nuvio TV** stays intact — including addons, Debrid, Usenet, Plex/Jellyfin/Emby, Trakt/Simkl, profiles, and Media3/MPV playback — plus the following enhancements designed specifically for a clean 10-foot living-room TV experience.

### 1. Detail Page Media Format Badges (with TV & AVR Capability Matching)

<p align="center">
  <img src="assets/readme/detail_format_badges.png" alt="Customizable Detail Page Media Format Badges" width="100%" />
</p>

- **Stream-Backed Accuracy:** Detects real resolution (`4K`, `1440p`, `FHD`, `720p`, `SD`), dynamic range (`Dolby Vision`, `HDR10+`, `HDR10`, `HLG`, `SDR`), and audio codec + channel count (`ATMOS - 7.1`, `TRUEHD - 7.1`, `DTS-HD MA - 5.1`, `EAC3 - 5.1`, etc.) directly from your available streams while warming NuvioTV's 15-minute stream cache so **Play** launches faster.
- **4 Selectable Styles:** Choose between **Netflix Outlined**, **Premium Marks**, **Frosted Glass**, and **Unified Capsule**.
- **Flexible Placement:** Show badges inline at the **Top (Director Row)** or along the **Bottom (Metadata Row)**.
- **Match TV Video Capabilities:** Caps dynamic range badges to what your connected TV panel actually supports (`Display.HdrCapabilities`).
- **Match Device Audio Capabilities:** Filter audio badges to your TV, soundbar, or AVR with two modes:
  - **Hardware Output:** Only displays codecs and channel layouts natively supported by your output chain.
  - **Hardware + Software Decode:** Includes surround codecs decoded in software by the player while capping channels and excluding passthrough-only object formats (`Atmos`, `DTS:X`).

---

### 2. Minimalist Apple TV Player UI & Floating Glass Overlays

<p align="center">
  <img src="assets/readme/minimalist_player_ui.png" alt="Minimalist Apple TV Player UI and Floating Glass Drawers" width="100%" />
</p>

- **3 Selectable Player UI Styles:** Switch anytime between **Official**, **Compact** (floating translucent side menus over the official bottom bar), and **Minimalist** (full Apple TV–inspired glass HUD).
- **Minimalist HUD:** Features title logo artwork, live format pills, slim full-width scrubber, top-right clock & end-time capsule, and luminous focused D-pad controls — built with pure GPU gradients and hairline rims (no expensive real-time blur) for stutter-free 4K HDR playback.
- **In-Drawer Subtitle Settings:** Edit subtitle font size, vertical offset, colors, outline, and **Prefer Addon Subtitles** directly inside the floating glass drawer while watching live subtitles on screen.
- **Top-Center Sync Capsules:** Adjusting Audio Sync or Manual Subtitle Sync immediately dismisses the side drawer and opens a compact floating top capsule (`−` / `+`, `By Line`, `Reset`) so the video stays unobstructed.
- **Minimalist Pause & Up Next Overlays:** Clean atmospheric pause screen (respecting spoiler settings) and a floating **Up Next / Still Watching** countdown capsule.

---

### 3. Hardware-Accurate HDR Badges, Top-Center Display Mode Notch & OLED Splash

<p align="center">
  <img src="assets/readme/hdr_and_display_notch.png" alt="In-Player TV HDR Badges and Top-Center Display Mode Notch" width="100%" />
</p>

- **TV-Style HDR Badge Popups:** Accurate playback detection for **Dolby Vision**, **HDR10+** (with official 6-plane color prism vector mark), **HDR10**, and **HLG** — reading hardware decoder output and HEVC/AV1/VP9/MKV metadata. Available as a floating **TV Badge Popup** or integrated into the **Playback Side Panel**.
- **Top-Center Display Mode Notch:** Optional compact bezel-anchored notch (`4K | 3840 × 2160 | 23.976 Hz`) with GPU draw-phase animations that eliminate playback stutter.
- **Resolution Matching Scaling Fix:** Keeps player controls and subtitles crisp and properly proportioned when Auto Resolution Matching changes display modes.
- **Pure OLED Black Startup Splash:** Uses `#000000` background on OLED TVs from cold start, paired with an optional **Smooth Splash Animation** toggle.

---

### 4. Search Addon Filter, Stream Hygiene & Spoiler Shield

<p align="center">
  <img src="assets/readme/search_addons_and_filters.png" alt="Search Addons Glass Drawer and Smart Playback Controls" width="100%" />
</p>

- **Search Addons Filter Drawer:** Right-side glass drawer next to the Search bar listing only search-capable addons with individual **Movies** and **Series** toggles saved per profile. Disabled addons are skipped before any network request is made.
- **Exclude Untrusted Release Groups:** Filters out links from **111 canonical release groups** (plus **42 domain/codec/branding aliases**) curated from TRaSH Guides LQ / Bad Dual lists and known micro-encode or video-tampering groups (hardcoded ads/watermarks, fake HDR/DV upscales, heavy compression) while keeping reputable release groups untouched.
- **Prefer Addon Subtitles:** Automatically defaults to the first matching subtitle from your installed addons instead of embedded tracks — toggleable in **Playback Settings**, **Essential Settings**, and directly inside **all in-player subtitle menus**.
- **Preferred-Language Audio Filter:** Option to hide non-preferred audio languages from the in-player track selector.
- **Spoiler Shield:** Dedicated **Spoilers** section under Detail Page settings with **Hide Unwatched Episode Description** and **Hide Unwatched Cast** (applied on both detail pages and the player pause screen).
- **Granular IntroDB Skip Buttons:** Independently enable or disable in-player skip buttons for **Intro**, **Recap**, **Ending**, and **Movie Credits**.
- **Performance Optimizations Toggle:** Opt-in playback optimization mode reducing UI recompositions, GPU layers, and background polling during playback without removing features.

---

## Quick Settings Map

| Feature | Where to Find It |
| :--- | :--- |
| **Detail Media Format Badges** (Style, Position, TV Video & Audio Matching) | `Settings → Layout → Detail Page → Media Format Badges` |
| **Spoiler Shield** (Hide Unwatched Descriptions & Cast) | `Settings → Layout → Detail Page → Spoilers` |
| **Player UI Style** (Official / Compact / Minimalist) | `Settings → Playback → General → Player UI Style` |
| **HDR Format Indicator & Top-Center Display Notch** | `Settings → Playback → Display / Frame Rate Matching` |
| **Prefer Addon Subtitles** | `Settings → Playback → Subtitles` *and* in-player Subtitles menu |
| **Preferred-Language Audio Filter** | `Settings → Playback → Audio` |
| **Exclude Untrusted Release Groups** | `Settings → Playback → Auto-Play / Streams` |
| **Per-Segment Skip Buttons** (Intro / Recap / Ending / Credits) | `Settings → Playback → Skip Buttons` |
| **Performance Optimizations** | `Settings → Playback → General` |
| **Smooth Splash Animation** | `Settings → Appearance` |
| **Search Addon Filter** | `Search → Addons` button beside the search bar |

---

## Download & Updates

- **Android TV APK (Recommended):** Download the latest signed release from [GitHub Releases](https://github.com/HN-95/NuvioTV/releases/latest).
- **In-App Updater:** Built-in GitHub Releases update checker points directly to `HN-95/NuvioTV`, so you receive fork updates directly on your TV.
- **Automated Upstream Sync:** A scheduled GitHub Actions workflow checks `NuvioMedia/NuvioTV` (`dev`) every 3 hours, merges upstream updates while preserving fork features, and builds signed `armeabi-v7a` Android TV release APKs automatically.

> [!NOTE]
> Release APKs built by this fork's automated workflow target `armeabi-v7a` (compatible with both 32-bit and 64-bit Android TV devices such as Nvidia Shield, Google TV Streamer, Chromecast with Google TV, Onn, Fire TV, and Sony/TCL/Hisense TVs). To build `arm64-v8a` or universal APKs, build from source below.

---

## Build from Source

```bash
git clone https://github.com/HN-95/NuvioTV.git
cd NuvioTV
./gradlew :app:assembleFullDebug
```

Nuvio TV is built with **Kotlin**, **Jetpack Compose**, **TV Material 3**, and **Media3** (plus optional **libmpv** and native **FFmpeg** audio downmix). Development requires Android Studio, JDK 17+, and the Android SDK.

Copy [`local.example.properties`](./local.example.properties) to `local.properties` if you want to configure optional API keys (TMDB, Trakt, Simkl, MDBList, etc.).

---

## Credits & Upstream

All core architecture and foundation belong to the official **[Nuvio TV](https://github.com/NuvioMedia/NuvioTV)** project and its contributors. If you enjoy Nuvio, consider supporting the upstream project at [nuvio.tv/support](https://nuvio.tv/support).

## License

[GNU General Public License v3.0](./LICENSE)
