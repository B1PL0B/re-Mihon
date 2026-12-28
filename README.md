<div align="center">

<img src="./.github/assets/logo.svg" alt="re:Mihon logo" title="re:Mihon logo" width="96"/>

# re:Mihon

### v1.0.0 — A refined, expressive & optimized Android manga reader

Based on [**mihonapp/mihon**](https://github.com/mihonapp/mihon) [**v0.21.0**](https://github.com/mihonapp/mihon/releases/tag/v0.21.0).

*Requires Android 8.0 or higher.*

</div>

---

## About

**re:Mihon** is a custom build derived from **[Mihon v0.21.0](https://github.com/mihonapp/mihon/releases/tag/v0.21.0)** focused on a cohesive **Material 3 Expressive** interface, **SF Pro Display** typography, smoother navigation, smarter reading defaults, faster large-library imports, and lower battery & RAM usage — while preserving full compatibility with third-party extensions and core Mihon functionality.

> [!NOTE]
> Upstream Mihon credit belongs to the [Mihon Open Source Project](https://github.com/mihonapp/mihon) and contributors. All core reading, backup, tracking, and extension foundations originate from **Mihon v0.21.0**.

---

## Summary of Changes from Mihon v0.21.0

### Brand, Typography & Themes
- **Version `1.0.0`, package `app.remihon` & renamed to `re:Mihon`** with a custom **blue `み` ring emblem** (`#F8FAFC` light-slate canvas, `#E2E8F0` outer ring, `#0EA5E9` rounded top-right arc, `#0052A3` → `#0EA5E9` gradient glyph traced as a pure cubic Bezier vector `<path>`) applied across:
  - Adaptive launcher icons (`main` + `debug` overrides, scaled inside the safe zone) and Material You monochrome themed icon
  - Light splash screen (`#F8FAFC`) with Android 12+ `72dp`-safe icon and dark status/navigation bar icons (`windowLightStatusBar` / `windowLightNavigationBar`)
  - Launcher shortcut colors (`@color/icon_background` / `@color/accent_blue`), tight white tintable in-app/notification mark (`ic_mihon`), and `.github/assets/logo.svg`
- **Switched typography to SF Pro Display** (upright `Regular 400`, `Medium 500`, and `Bold 700` bundled from OTF; removed `Plus Jakarta Sans`), rebalanced text weights so body text stays light and legible instead of over-bold.
- **20 unified Dark, Light & AMOLED themes** — **Golden Sand** set as default and first in the picker:
  - `Golden Sand` (default), `Dynamic (Monet)`, `Indigo Pulse`, `Sakura Blush`, `Matcha Leaf`, `Sunset Amber`, `Royal Violet`, `Ocean Sky`, `Coral Flame`, `Crimson Rose`, `Cyber Mint`, `Slate Mono`, `Catppuccin`, `Tokyo Night`, `Nord`, `Lavender`, `Midnight Dusk`, `Teal & Turquoise`, `Tako`, and `Yotsuba`.
  - All 19 static themes are **lazily instantiated (`by lazy`)** so unused themes consume zero startup RAM.
  - **Zero-flicker instant theme switching** — `TachiyomiTheme` observes `appTheme`, `amoled`, and `themeMode` reactively and updates status/nav bar polarity via `WindowCompat` without destroying or recreating the `Activity`.
  - Theme-harmonized `outline`, `outlineVariant`, switch thumbs, and icon avatar backgrounds across all themes (replaced legacy rainbow pastel icon backgrounds and deleted all 14 legacy `*ColorScheme.kt` files).

### Navigation, Motion & Layout Polish
- **Floating Navigation Dock** (`60.dp` tall, rounded pill, phone UI; tablet keeps `NavigationRail`):
  - Constant-sum weighted slot layout (`drawBehind` pill rendering, zero `SpaceEvenly` jitter) with a silky `260ms` ease-out glide (`CubicBezierEasing(0.22f, 1f, 0.36f, 1f)`), `220ms` pill/tint transition, and scroll-to-hide behavior.
  - **Global snackbar clearance** — `LocalSnackbarBottomPadding` keeps every snackbar/toast floating cleanly *above* the visible nav dock instead of behind it.
- **Unified `30.sp Bold` primary headers** (`Library`, `Updates`, `History`, `Browse`, `More`, `Settings`) with `40.dp` circular `ExpressiveCircleButton` actions.
- **Smoother page & sheet transitions** — replaced `materialSharedAxisX` with a `palette.bg`-backed slide + fade (`220ms`), tuned tab crossfades (`180ms/120ms`), raised spring damping to `0.88f`, and replaced bouncy default `animateContentSize()` calls with `tween(180–200ms, FastOutSlowInEasing)`.
- **Removed `Support Us`** page and donation campaign prompt from `More` and `MainActivity`.

### Redesigned Screens & Components
- **Manga View Page**:
  - Dual-radial ambient hero glow (zero GPU blur cost), asymmetric `2:3` organic cover card, pastel status pill + bordered source chip, `Add / In library` pill + adaptive circular action buttons (`Interval`, `Tracking`, `WebView`, `Share`).
  - **Decoupled Synopsis & Genre Tags** — rounded synopsis card with soft bottom fade and independent `More`/`Less` toggle; dedicated `FlowRow` `MangaGenreTags` section (caps at 6 tags with an independent `+N`/`Less` pill toggle, eliminating the `LazyRow ↔ FlowRow` jump).
  - `ChapterHeader` with `Unread: X` pill + `Newest`/`Oldest` sort pill; grouped `22dp`/`6dp`/`4dp` chapter cards with `10dp` status dots, `0.55f` read dimming, `40dp` circular `ChapterDownloadIndicator` (`mint` + checkmark when downloaded), and `20dp` extended FAB.
- **History**: Continue Reading hero card, stable keys, proper chapter formatting, and **persistent Manga Pinning** (`Pinned` top section + circular pin toggle, stored safely in preferences with zero DB migration risk).
- **Updates**: Rounded `18dp` cards with `heightIn(min = 66.dp)` (no clipping at larger font scales), fixed `48dp` covers, and circular download indicators.
- **Library**: Capsule pill category tabs with count badges and auto-scroll, `displayMedium` toolbar title, `palette.surface` count pill, and `palette.bg` canvas.
- **Browse (`Sources` | `Extensions` | `Migrate`)**: Sliding `ExpressiveSegmentedTabs`, rounded `18dp` source/extension cards, accent headers, pill `Update all` button, and `38dp` circular action/pin/sort buttons.
- **More & Settings**: Grouped `22dp`/`6dp`/`3dp` cards, theme-harmonized icon avatars (distinct `Folder` icon for Download storage breakdown), status bar overlap fix, `ExpressiveSwitch`, `ExpressiveChevron`, and `ExpressiveSegmentedTabs` for `System | Light | Dark`.
- **Download Queue**: Grouped draggable cards per source with count pills, rounded `LinearProgressIndicator`, page counter pills, circular item menus, and `20dp` Pause/Resume FAB.
- **Statistics**: Hero read-time card, lightweight `Canvas` chapter progress bar, 3-tile library breakdown grid, and trackers card.
- **Download Storage Breakdown** *(new, `#1894` — linked from `More` and `Data and storage`)*: Single-pass `Semaphore(4)` scanner, hero total card with stacked `Canvas` category bar, capsule filter pills, grouped series cards with per-series size bars, and circular delete actions.
- **Migration Source Sorting** *(new, `#4473`)*: Library series count pills and overflow sorting (low→high, high→low, alphabetical).
- **Bottom Sheets, Dialogs & Input Fields**: Upgraded `AdaptiveSheet` (`28dp` corners, drag handle pill, tablet scrim), `TabbedDialog` (`ExpressiveSegmentedTabs`), and unified `ExpressiveTextFieldShape` / `expressiveTextFieldColors()` across text input dialogs and settings.

### Reader Improvements
- **Auto-detect Vertical / Long Strip mode** *(enabled by default at `2.5×` ratio)*:
  - **Tag detection before pager creation** — automatically enables `ReadingMode.WEBTOON` (zero reload/flash) when a manga has `DEFAULT` reading mode and tags matching `Long Strip`, `longstrip`, `Web Comic`, `webcomic`, or `Webtoon`.
  - **Image aspect-ratio detection** — inspects only the **first 2 images** (`index 0..1`) and switches immediately to vertical scrolling if **either** image has `height >= width * 2.5` (skipping header checks for pages `2+`).

### Performance, Large Import, Battery & RAM Optimizations
- **Huge manga import speedups**:
  - `RestoreRepositoryImpl.kt`, `chapter.sq` (`insertIgnoringConflict`), `history.sq` (`upsertDirect`), `FetchInterval.kt`, `MangaRestorer.kt`, and `BackupRestorer.kt` (`chunked(500)` batching, inline chapter ID maps, skipped nested transactions).
  - `LocalSource.kt` parallel cover lookups (`Semaphore(8)`) and metadata reading (`Semaphore(4)`).
- **Binary & allocation cleanup**: Removed `kotlin-reflect`, `leakCanary.plumber`, debug symbols in JNI libs, universal APK split, `DebugProbesKt.bin`, and release `isProfileable`; fixed `telemetry` noop manifest typo; guarded telemetry collectors behind `BuildConfig.TELEMETRY_INCLUDED`; cached `WebViewUtil.spoofedPackageName()`.
  - *Note:* `okhttp-brotli` is intentionally retained for full compatibility with third-party extensions.
- **Battery & RAM hygiene**:
  - Capped Coil `MemoryCache` (`15%` normal / `10%` low-RAM), enabled `allowRgb565(true)`, trimmed fetcher/decoder pools to `4 / 2`.
  - Cleared/trimmed Coil memory cache in `onStop` and `onTrimMemory` (guarded so Coil is never instantiated while backgrounded).
  - Verified `LibraryUpdateWorker` requires battery-not-low; manga progress trackers (MAL, AniList, Kitsu, etc.) remain intact.

---

## Building from Source

### Requirements
- **JDK 21** (e.g., Eclipse Temurin 21)
- **Android SDK** configured in `local.properties` (`sdk.dir=...`)

### Commands
```powershell
# Debug build (per-ABI APKs under app/build/outputs/apk/debug/)
.\gradlew.bat :app:assembleDebug --console=plain

# Shrunk FOSS release build
.\gradlew.bat :app:assembleFoss --console=plain
```

---

## Credits & Upstream

- Upstream project: **[mihonapp/mihon](https://github.com/mihonapp/mihon)** — base version **[v0.21.0](https://github.com/mihonapp/mihon/releases/tag/v0.21.0)**
- Original Tachiyomi / Mihon license & copyright notices are preserved below.

## Disclaimer

The developer(s) of this application have no affiliation with any content providers available, and this application hosts zero content.

## License

```text
Copyright © 2015 Javier Tomás
Copyright © 2024 Mihon Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
