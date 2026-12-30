<div align="center">

**English** &nbsp;·&nbsp; [**کوردی (سۆرانی)**](README.ckb.md) &nbsp;·&nbsp; [**العربية**](README.ar.md)

<br />

<img src="assets/hero.png" alt="Zhmyrar v2.0.0 — Native Android Warehouse Weighing, Pricing & Thermal Receipt App" width="100%" />

<br /><br />

[**Download `v2.0.0` APK (`1.64 MB`)**](https://github.com/ProCraftKRD/Zhmyrar/releases/latest) &nbsp;·&nbsp; Android 8.0+ (`minSdk 26` / `targetSdk 35`) &nbsp;·&nbsp; EN / CKB / AR &nbsp;·&nbsp; MIT License

<br />

[Capabilities](#core-capabilities) &nbsp;·&nbsp;
[Tech Stack](#tech-stack) &nbsp;·&nbsp;
[Architecture & Codebase Map](#architecture--codebase-map) &nbsp;·&nbsp;
[What's New](#whats-new-in-v200) &nbsp;·&nbsp;
[Build & Test](#getting-started)

</div>

---

> [!NOTE]
> **Zhmyrar (ژمێرەر · محاسب)** is a fast, offline-first native Android app for warehouse material weighing, pricing, and thermal receipt management—crafted by **Mohammed Sabir ([ProCraftKRD](https://github.com/ProCraftKRD))**. Rebuilt from the ground up in **Kotlin `2.0.21` & Jetpack Compose** with **MIUIX (HyperOS-style UI)**, **Room + DataStore persistence**, **Bluetooth SPP / USB OTG thermal printing**, and **full trilingual RTL/LTR support**—shrunk with R8 full mode to a **`1.64 MB`** signed release APK.

---

## Core Capabilities

- **Instant Calculator & Tactile Numpad:** Pre-seeded with **33 Kurdish warehouse materials** across Metals (`کانزا`) and Food (`خۆراک`), plus custom item entry. Dual-field numpad supports Eastern/Western digits, live subtotals, long-press clear, and preserves cart item order on edits.
- **Smart Cart Merging & Live Template Sync:** Re-adding the same material at the same price merges quantities with inline history trails (e.g., `(١٠ + ٥)`). Updating a material's default price, name, or unit automatically syncs matching cart items while preserving manually overridden custom prices.
- **Authentic HyperOS / MIUIX Interface & 10 Palettes:** Pure neutral canvas (`#F7F7F7` light / `#000000` OLED dark), borderless squircle cards, collapsing large `TopAppBar`, `SmallTitle` group headers, `overScrollVertical()` bounce physics, tabular numerals (`tnum`), and dynamic theme-aware in-app logo. Supports Android 12+ **Dynamic Color** plus 9 curated palettes.
- **Accessible Display & Readability Size (`AppDisplayScale`):** Four presets—**Compact**, **Normal**, **Large**, and **XL**—scale text, icons, spacing, and touch targets across screen sizes, DPIs, and system font scales, with balanced Kurdish/Arabic line heights and adaptive 2–5 column grids.
- **Full Trilingual & Instant RTL/LTR:** Live switching between **English (`Zhmyrar`)**, **Kurdish Sorani (`ژمێرەر`)**, and **Arabic (`محاسب`)** with zero restart, automatic layout mirroring, localized launcher labels, and localized receipts/Telegram messages.
- **Fluid Navigation & Predictive Back:** Directional RTL/LTR tab transitions with zero ghosting, live screen-behind predictive-back reveal showing `Calculator` underneath swiped tabs, 1:1 nav bar glow interpolation, and downward predictive-back dialog dismiss.
- **Smart Thermal Printing (58mm & 80mm):** Direct **Bluetooth SPP** (`BluetoothSocket`) and **USB OTG** (`UsbManager`) printing rendered with the bundled **Vazirmatn** typeface and dynamic `StaticLayout` height measurement. Paired Bluetooth discovery filters strictly to real thermal/POS printers (`IMAGING` class, printer keywords, or SPP UUID)—paired with a persistent **Enable printing system** toggle.
- **Live Receipt Designer:** Configure paper width (`58mm` / `80mm`), header size, receipt number, date, seller name, weight, pieces, auto-cut, feed lines (`0–8`), and custom footer with a real-time paper preview.
- **Telegram Bot Integration:** Send HTML-escaped receipts manually or automatically on save with masked token input, connection testing, non-blocking save-first delivery, and archived delivery status dots.
- **Dynamic Material Catalog & Drag Reordering:** Inline category dropdown with **Add category**, category pills in Edit Material, real-time search, stable category ordering, and category-constrained drag-and-drop with `animateItem()` spring placement and edge auto-scroll.
- **Offline Room Archive:** Searchable history with KPI summary cards, simultaneous weight (`kg`) and piece totals, one-tap reprint, Telegram resend, and emoji-free clipboard export.

---

## Tech Stack

Verified directly from [`gradle/libs.versions.toml`](gradle/libs.versions.toml) and [`app/build.gradle.kts`](app/build.gradle.kts):

| Layer | Technology & Version |
| :--- | :--- |
| **Language & Toolchain** | Kotlin `2.0.21`, AGP `8.7.3`, JDK 17, KSP `2.0.21-1.0.28` |
| **SDK Targets** | `minSdk 26` (Android 8.0) · `compileSdk 35` · `targetSdk 35` |
| **UI & Design System** | Jetpack Compose (BOM `2024.12.01`), Material 3, MIUIX `0.3.0` (`top.yukonga.miuix.kmp:miuix-android`) |
| **Architecture** | MVVM + Repository (`MainViewModel` → `AppRepository` → Room DAOs / DataStore) with reactive `Flow` / `StateFlow` |
| **Persistence** | Room `2.6.1` (`room.generateKotlin = true`), DataStore Preferences `1.1.1` |
| **Hardware Printing** | Bluetooth SPP (`BluetoothSocket`) & USB OTG (`UsbManager`) with `StaticLayout` + bundled Vazirmatn bitmap rendering |
| **Release Optimization** | R8 full mode (`isMinifyEnabled = true`), `isShrinkResources = true`, locale stripping (`en`, `ckb`, `ar`) → **`1.64 MB` APK** |
| **Testing** | JUnit `4.13.2` — **7 unit test files** covering models, i18n, scaling, numerals, printer filtering, Telegram escaping, and cart sync |

---

## Architecture & Codebase Map

Quick entry points for engineering review:

| Package / File | Responsibility |
| :--- | :--- |
| [`MainViewModel.kt`](app/src/main/java/com/procraftkrd/zhmyrar/viewmodel/MainViewModel.kt) | Reactive `StateFlow` orchestration across cart, catalog sync, receipts, printing, and Telegram |
| [`AppRepository.kt`](app/src/main/java/com/procraftkrd/zhmyrar/data/repository/AppRepository.kt) | Single source of truth wrapping Room DAOs and DataStore `PreferencesManager` |
| [`AppDatabase.kt`](app/src/main/java/com/procraftkrd/zhmyrar/data/local/AppDatabase.kt) | Room database definition (`MaterialItem`, `InvoiceItem`, `SavedReceipt`) & pre-seeding |
| [`BluetoothPrinterManager.kt`](app/src/main/java/com/procraftkrd/zhmyrar/utils/BluetoothPrinterManager.kt) | Thermal printer discovery/filtering, Bluetooth SPP & USB OTG I/O, and `StaticLayout` bitmap rendering |
| [`TelegramService.kt`](app/src/main/java/com/procraftkrd/zhmyrar/utils/TelegramService.kt) | HTML-escaped receipt formatting and non-blocking Telegram Bot API dispatch |
| [`ArabicNumerals.kt`](app/src/main/java/com/procraftkrd/zhmyrar/utils/ArabicNumerals.kt) | Eastern/Western numeral normalization and formatting helpers |
| [`ui/i18n/`](app/src/main/java/com/procraftkrd/zhmyrar/ui/i18n) | Trilingual `AppStrings` contracts (`StringsEn`, `StringsCkb`, `StringsAr`) |
| [`ui/theme/DisplayScale.kt`](app/src/main/java/com/procraftkrd/zhmyrar/ui/theme/DisplayScale.kt) | Accessible 4-tier display scaling tokens across typography, icons, and touch targets |
| [`app/src/test/`](app/src/test/java/com/procraftkrd/zhmyrar) | Unit tests: `InvoiceItemTest`, `AppStringsTest`, `DisplayScaleTest`, `ArabicNumeralsTest`, `BluetoothPrinterFilterTest`, `TelegramServiceTest`, `MaterialSyncTest` |

```text
app/src/main/java/com/procraftkrd/zhmyrar/
├── MainActivity.kt                  # Edge-to-edge host activity
├── data/
│   ├── local/                       # Room AppDatabase, DAOs, Converters, DefaultMaterials, PreferencesManager
│   ├── model/                       # MaterialItem, InvoiceItem, SavedReceipt, ReceiptDesignConfig
│   └── repository/                  # AppRepository (single source of truth)
├── ui/
│   ├── components/                  # BottomNavigationBar, HyperOsDialog, DeveloperCreditCard, TopHeader, Numpad, ReceiptSheet, ZhmyrarLogo
│   ├── i18n/                        # Trilingual AppStrings (EN / CKB / AR)
│   ├── screens/                     # Calculator, Materials, History, Settings, MainScreen
│   └── theme/                       # MIUIX HyperOS neutral palette (10 accents), DisplayScale, Vazirmatn typography
├── utils/                           # ArabicNumerals, BluetoothPrinterManager, TelegramService, Haptics, AppIcons
└── viewmodel/                       # MainViewModel (reactive StateFlow orchestration)
```

---

## What's New in `v2.0.0`

See [`CHANGELOG.md`](CHANGELOG.md) and [`docs/releases/v2.0.0.md`](docs/releases/v2.0.0.md) for the complete release notes.

- **R8-Shrunk Native Build:** Built with 100% native Kotlin & Jetpack Compose, optimized with R8 full mode and resource shrinking into a **`1.64 MB`** signed release APK.
- **MIUIX (HyperOS) Redesign & Dynamic Themed Logo:** Pure neutral light/OLED dark surfaces, collapsing headers, inset hairline dividers, 10 palettes, and a dynamic theme-matching logo + HyperOS Blue launcher icon.
- **Full Trilingual & Launcher Name Update:** `Zhmyrar` (EN), `ژمێرەر` (CKB), and `محاسب` (AR) across both in-app copy and Android launcher resources.
- **Predictive Back & Tab Motion Polish:** Screen-behind tab reveal, zero-flash handoff, gradual 1:1 nav bar glow interpolation, directional tab transitions, and downward dialog dismiss.
- **Bluetooth Printer Filtering & On/Off Switch:** Hides non-printer Bluetooth devices and adds a persistent **Enable printing system** toggle that switches receipt actions cleanly to **Save**.
- **Catalog, Dialog & Price Sync Fixes:** Replaced unmounted `SuperDialog` wrappers with `HyperOsDialog`, added inline category dropdown + **Add category**, stabilized drag reordering and category ordering, and added automatic cart price/name/unit sync.
- **Package Rename & Developer Footer:** Renamed package `com.procraft.zhmyrar` → `com.procraftkrd.zhmyrar` and updated the Settings footer with `DeveloperCreditCard`.

---

## Getting Started

**Requirements:** JDK 17 · Android Studio Ladybug+ (or Gradle CLI with Android SDK 35)

```bash
# Clone the repository
git clone https://github.com/ProCraftKRD/Zhmyrar.git
cd Zhmyrar

# Run all 7 unit test suites
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build R8-shrunk release APK
./gradlew assembleRelease
```

---

<div align="center">

Crafted by **Mohammed Sabir ([ProCraftKRD](https://github.com/ProCraftKRD))**

[Portfolio](https://procraftkrd.cc.cd/) &nbsp;·&nbsp;
[Release Notes](docs/releases/v2.0.0.md) &nbsp;·&nbsp;
[Changelog](CHANGELOG.md) &nbsp;·&nbsp;
[Issues](https://github.com/ProCraftKRD/Zhmyrar/issues) &nbsp;·&nbsp;
[Telegram](https://t.me/ProCraftKRD) &nbsp;·&nbsp;
[MIT License](LICENSE)

</div>
