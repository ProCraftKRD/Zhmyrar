<div align="center">

**English** &nbsp;·&nbsp; [**کوردی (سۆرانی)**](README.ckb.md) &nbsp;·&nbsp; [**العربية**](README.ar.md)

<br />

<img src="assets/hero.png" alt="Zhmyrar v2.0.0 — Native Android Warehouse Weighing, Pricing & Thermal Receipt App" width="100%" />

<br /><br />

<a href="https://github.com/ProCraftKRD/Zhmyrar/releases/latest"><img src="https://img.shields.io/github/v/release/ProCraftKRD/Zhmyrar?label=Download%20v2.0.0&style=for-the-badge&color=3482FF" alt="Download v2.0.0" /></a>
&nbsp;
<a href="#getting-started"><img src="https://img.shields.io/badge/Android-8.0%2B-0F766E?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" /></a>
&nbsp;
<a href="#core-capabilities"><img src="https://img.shields.io/badge/Languages-EN%20%7C%20CKB%20%7C%20AR-1A417A?style=for-the-badge" alt="EN | CKB | AR" /></a>
&nbsp;
<a href="#core-capabilities"><img src="https://img.shields.io/badge/Offline--First-Zero%20Ads-111827?style=for-the-badge" alt="Offline-First Zero Ads" /></a>

<br />

<a href="#core-capabilities">Capabilities</a> &nbsp;·&nbsp;
<a href="#whats-new-in-v200">What's New</a> &nbsp;·&nbsp;
<a href="#architecture">Architecture</a> &nbsp;·&nbsp;
<a href="#getting-started">Build</a>

</div>

---

> [!NOTE]
> **Zhmyrar (ژمێرەر · محاسب)** is a fast, offline-first native Android app for warehouse material weighing, pricing, and thermal receipt management—crafted by **Mohammed Sabir ([ProCraftKRD](https://github.com/ProCraftKRD))**. Built with **100% native Kotlin & Jetpack Compose** using **MIUIX (HyperOS-style UI)**, **10 adaptive accent palettes**, **full trilingual RTL/LTR support**, **smart Bluetooth printer filtering**, and **predictive back navigation** — packed into a tiny **1.64 MB** APK.

---

## Core Capabilities

- **Instant Calculator & Tactile Numpad:** Pre-seeded with **33 Kurdish warehouse materials** across Metals (`کانزا`) and Food (`خۆراک`), plus custom item entry. Dual-field numpad supports Eastern/Western digits, live subtotals, long-press clear, and preserves cart item order on edits.
- **Smart Cart Merging & Live Template Sync:** Re-adding the same material at the same price merges quantities with inline history trails (e.g., `(١٠ + ٥)`). Updating a material's default price, name, or unit automatically syncs matching cart items while preserving manually overridden custom prices.
- **Authentic HyperOS / MIUIX Interface & 10 Palettes:** Pure neutral canvas (`#F7F7F7` light / `#000000` OLED dark), borderless squircle cards, collapsing large `TopAppBar`, `SmallTitle` group headers, `SuperDropdown`, `SuperArrow`, `SuperSwitch`, `overScrollVertical()` bounce physics, tabular numerals (`tnum`), and dynamic theme-aware in-app logo. Choose Android 12+ **Dynamic Color** or **Indigo**, **Navy**, **AMOLED**, **Yin & Yang**, **Emerald**, **Teal**, **Amethyst**, **Rose**, and **Sunset** (Xiaomi Orange).
- **Accessible Display & Readability Size (`AppDisplayScale`):** Four harmonious presets—**Compact**, **Normal**, **Large**, and **XL**—scale text, icons, spacing, and touch targets together across every screen size, DPI, and system font scale, with balanced Kurdish/Arabic line heights and adaptive 2–5 column grids.
- **Full Trilingual & Instant RTL/LTR:** Live switching between **English (`Zhmyrar`)**, **Kurdish Sorani (`ژمێرەر`)**, and **Arabic (`محاسب`)** with zero restart, automatic layout mirroring, localized launcher labels, and localized receipts/Telegram messages.
- **Fluid Navigation & Predictive Back:** Directional RTL/LTR tab transitions with zero ghosting, live screen-behind predictive-back reveal showing `Calculator` underneath swiped tabs, continuous bottom nav bar active-tab glow interpolation synced 1:1 with the gesture, and smooth downward predictive-back dismiss inside floating dialogs.
- **Smart Thermal Printing (58mm & 80mm):** Direct **Bluetooth SPP** and **USB OTG** printing rendered with the bundled **Vazirmatn** typeface and dynamic `StaticLayout` height measurement. Paired Bluetooth discovery filters strictly to real thermal/POS printers (`IMAGING` class, printer model keywords, or SPP UUID on uncategorized devices)—hiding headphones, cars, phones, and watches—paired with a persistent **Enable printing system** on/off switch.
- **Live Receipt Designer:** Configure paper width (`58mm` / `80mm`), header size, receipt number, date, seller name, weight, pieces, auto-cut, feed lines (`0–8`), and custom footer with a real-time paper preview.
- **Telegram Bot Integration:** Send HTML-escaped receipts manually or automatically on save with masked token input, connection testing, non-blocking save-first delivery, and archived delivery status dots.
- **Dynamic Material Catalog & Smooth Drag Reordering:** Theme-matched inline category dropdown with built-in **Add category**, category pills in Edit Material (without cluttered text boxes), real-time search, stable category ordering, and smooth category-constrained drag-and-drop with `animateItem()` spring placement and edge auto-scroll.
- **Offline Room Archive:** Searchable history with KPI summary cards, simultaneous weight (`kg`) and piece totals, one-tap reprint, Telegram resend, and emoji-free clipboard export.

---

## What's New in `v2.0.0`

See [`CHANGELOG.md`](CHANGELOG.md) and [`docs/releases/v2.0.0.md`](docs/releases/v2.0.0.md) for the complete release notes.

- **R8-Shrunk Native Build:** Built with 100% native Kotlin & Jetpack Compose, optimized with R8 full mode and resource shrinking into a **`1.64 MB`** signed release APK.
- **MIUIX (HyperOS) Redesign & Dynamic Themed Logo:** Pure neutral light/OLED dark surfaces, collapsing headers, inset hairline dividers, 10 palettes, consistent tonal Edit/Delete buttons, and a dynamic theme-matching logo + HyperOS Blue launcher icon.
- **Full Trilingual & Launcher Name Update:** `Zhmyrar` (EN), `ژمێرەر` (CKB), and `محاسب` (AR) across both in-app copy and Android launcher resources.
- **Predictive Back & Tab Motion Polish:** Screen-behind tab reveal, zero-flash handoff, gradual 1:1 nav bar glow interpolation with no double animation, directional tab transitions, and straight-downward dialog dismiss.
- **Bluetooth Printer Filtering & On/Off Switch:** Hides non-printer Bluetooth devices and adds a persistent **Enable printing system** toggle that switches receipt actions cleanly to **Save**.
- **Catalog, Dialog & Price Sync Fixes:** Replaced glitchy unmounted `SuperDialog` wrappers with `HyperOsDialog`, added theme-matched inline category dropdown + **Add category**, fixed smooth jitter-free drag reordering, stabilized category ordering, added automatic cart price/name/unit sync, and removed all library/framework mentions from in-app copy.
- **Package Rename & Developer Footer:** Renamed package `com.procraft.zhmyrar` → `com.procraftkrd.zhmyrar` across all 53 files and updated the Settings footer to match EPU Bologna's `DeveloperCreditCard` + GitHub/Telegram links.

---

## Architecture

```text
app/src/main/java/com/procraftkrd/zhmyrar/
├── MainActivity.kt                  # Edge-to-edge host activity
├── data/
│   ├── local/                       # Room database, DAOs, Converters, DefaultMaterials, DataStore
│   ├── model/                       # MaterialItem, InvoiceItem, SavedReceipt, ReceiptDesignConfig
│   └── repository/                  # Single source of truth repository
├── ui/
│   ├── components/                  # BottomNavigationBar, HyperOsDialog, DeveloperCreditCard, TopHeader, GrandTotalBar, Numpad, ReceiptSheet, Dialogs, ZhmyrarLogo
│   ├── i18n/                        # Trilingual AppStrings (EN / CKB / AR)
│   ├── screens/                     # Calculator, Materials, History, Settings, MainScreen
│   └── theme/                       # MIUIX HyperOS neutral palette (10 accents), AppDisplayScale, Vazirmatn typography
├── utils/                           # ArabicNumerals, BluetoothPrinterManager, TelegramService, Haptics, AppIcons
└── viewmodel/                       # MainViewModel (reactive StateFlow orchestration)
```

---

## Getting Started

**Requirements:** JDK 17 · Android Studio Ladybug+ (or Gradle CLI with Android SDK 35)

```bash
# Clone the repository
git clone https://github.com/ProCraftKRD/Zhmyrar.git
cd Zhmyrar

# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build R8-shrunk release APK
./gradlew assembleRelease
```

---

<div align="center">

Crafted by **Mohammed Sabir ([ProCraftKRD](https://github.com/ProCraftKRD))**

[Release Notes](docs/releases/v2.0.0.md) &nbsp;·&nbsp;
[Changelog](CHANGELOG.md) &nbsp;·&nbsp;
[Issues](https://github.com/ProCraftKRD/Zhmyrar/issues) &nbsp;·&nbsp;
[Telegram](https://t.me/ProCraftKRD)

</div>
