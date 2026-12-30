# Changelog

All notable changes to **Zhmyrar (ژمێرەر · محاسب)** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [2.0.0] — 2026-12-30

### Changed
- **Full Native Kotlin Rewrite (Capacitor Abandoned):** Completely removed the legacy Capacitor / WebView / Node.js stack (`android/`, `www/`, `node_modules/`, `package.json`) and moved the native **Kotlin + Jetpack Compose + Room + DataStore** project to the repository root (`applicationId = com.zhmyrar.procraftkrd`, `versionCode = 9`).
- **Package Rename:** Renamed internal package from `com.procraft.zhmyrar` to `com.procraftkrd.zhmyrar` across all 53 source, Gradle, ProGuard, test, and doc files.
- **Trilingual App Name Update:** Updated in-app and Android launcher labels (`values`, `values-ckb`, `values-ar`) to **`Zhmyrar`** (English), **`ژمێرەر`** (Kurdish Sorani), and **`محاسب`** (Arabic).
- **Authentic HyperOS / MIUIX Redesign:**
  - Integrated **`top.yukonga.miuix.kmp:miuix-android:0.3.0`** with collapsing `TopAppBar` + `MiuixScrollBehavior`, `SmallTitle`, borderless `Card` groups, `SuperDropdown`, `SuperArrow`, `SuperSwitch`, `overScrollVertical()`, and inset hairline dividers.
  - Applied pure neutral HyperOS canvas (`#F7F7F7` light / `#000000` OLED dark) with 10 accent palettes (`Dynamic`, `Indigo`, `Navy`, `AMOLED`, `Yin & Yang`, `Emerald`, `Teal`, `Amethyst`, `Rose`, Xiaomi Orange `Sunset`) and tabular numerals (`tnum`).
  - Removed non-HyperOS `AuroraBackground` blobs, gradient shimmer text, card borders, and nested boxes.
- **Theme-Matching Logo & Icons:** Added dynamic `ZhmyrarLogo` composable adapting live to every palette/mode, updated static vector/SVG/PNG/adaptive/monochrome icons to HyperOS Blue (`#3482FF` → `#1F68E5`), and upgraded all Edit/Delete/Clear buttons app-wide to tonal `12.dp` squircles.
- **Accessible Display & Readability Size (`AppDisplayScale`):** Replaced raw `12–22 pt` font-size slider with 4 harmonious presets (**Compact**, **Normal**, **Large**, **XL**) scaling typography, icons, spacing, and touch targets together across all screen sizes, DPIs, and system font scales.
- **EPU-Style Settings Footer & Clean Copy:** Added `DeveloperCreditCard` (Mohammed Sabir + theme-adaptive `ProCraftKRD` mark) and circular GitHub/Telegram links, removed duplicate Telegram row inside About, and stripped all library/framework mentions from user-facing strings.
- **R8 Full-Mode Optimization:** Enabled `android.enableR8.fullMode=true`, `isMinifyEnabled = true`, `isShrinkResources = true`, `proguard-android-optimize.txt`, tightened ProGuard rules, stripped debug logs and Kotlin `Intrinsics` strings, and restricted packaged locales (`en`, `ckb`, `ar`) — shrinking release APK from **`15.42 MB` → `1.62 MB` (`89.5%` smaller)**.

### Added
- **Bluetooth Printer Filtering & On/Off Switch:** Filtered paired Bluetooth devices via `BluetoothPrinterManager.isLikelyPrinter` (class, model keywords, SPP UUID on uncategorized devices) and added persistent **Enable printing system** switch (`PRINTER_ENABLED`) in Settings.
- **Directional Tab Transitions & Full Predictive Back:** RTL/LTR-aware `AnimatedContent` slide+fade transitions, live `Calculator` screen-behind predictive-back reveal with smooth completion and zero-flash handoff, 1:1 continuous bottom nav bar glow interpolation (zero double animation), and straight-downward predictive-back dismiss on `HyperOsDialog`.
- **Inline Category Dropdown & "Add Category":** Theme-matched inline category picker inside `MaterialsScreen` Add Material card with built-in custom category creation.
- **Unit Test Suite (25/25 passing across 7 suites):** `ArabicNumeralsTest`, `InvoiceItemTest`, `TelegramServiceTest`, `AppStringsTest`, `DisplayScaleTest`, `MaterialSyncTest`, and `BluetoothPrinterFilterTest`, plus GitHub Actions CI workflow (`.github/workflows/ci.yml`).
- **Trilingual Documentation & Brand Banner:** English `README.md`, Kurdish Sorani `README.ckb.md`, Arabic `README.ar.md`, HyperOS Blue `assets/hero.svg`, and release notes `docs/releases/v2.0.0.md`.

### Fixed
- **Stuck / Glitching Dialogs (`MiuixPopupUtil` Singleton Leak):** Replaced conditionally unmounted `SuperDialog` wrappers in `ConfirmDialog`, `EditMaterialDialog`, and `HistoryScreen` detail view with `HyperOsDialog`.
- **Material Price / Name / Unit Sync:** Editing a material template updates matching cart items whose price matched the old default (preserving manual price overrides, merge history, and timestamps).
- **Non-Blocking Receipt Finalization:** Saves receipt and clears cart immediately before Bluetooth printing or Telegram auto-send, updating `sentToTelegram` after delivery succeeds.
- **Drag-and-Drop Jitter & Category Reordering:** Fixed stable built-in category order (`کانزا`, `خۆراک`, `گشتی`) + sorted customs, assigned recategorized items `maxOrder + 1`, disabled `animateItem()` on the actively dragged row, added `0.62×` swap hysteresis, `zIndex(100f)`, and `finally` cleanup.
- **Thermal Printing & Telegram Escaping:** Dynamic `StaticLayout` height measurement with bundled **Vazirmatn** typeface, `TelegramService.escapeHtml`, and unconfigured Telegram summary fixed from `No Price` to `—`.
- **Numpad State & Timestamp Preservation:** Keyed `CustomNumpadSheet` state and preserved `timestamp` on edits so edited cart rows stay in place.

---

## [1.3.3] — Legacy Capacitor Release
- Final Capacitor / WebView Android release (`com.zhmyrar.procraftkrd`, `versionCode 8`, APK size: `15.42 MB`).
