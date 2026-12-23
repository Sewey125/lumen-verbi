# Lumen Verbi — Floating Catholic Bible Bubble (with CCC & Church Fathers)

A calm, offline-first native Android app (Kotlin + Jetpack Compose + Material 3) that floats a luminous **pearl bubble** on your screen. **Sacred Scripture from the Catholic Bible is always first**: touch the bubble to open comforting verses from the 73-book Catholic canon (Douay-Rheims public-domain edition), and only when you want deeper understanding, touch inside to explore the **Catechism of the Catholic Church (CCC)**, the **Church Fathers**, original language & context, and quiet **Lectio Divina** prayer.

## Download APK

Download the latest built Android APK directly from GitHub Releases (no login required):
- **Releases page:** https://github.com/Sewey125/lumen-verbi/releases/latest
- **Direct APK download:** https://github.com/Sewey125/lumen-verbi/releases/latest/download/LumenVerbi-v1.0.0.apk

*(Android 8.0+ / API 26+. When installing from your browser, allow “Install unknown apps” if prompted. Once opened, toggle **Floating Bubble on Screen** and grant **Display over other apps**.)*

## Highlights

- **Floating Pearl Bubble on Screen (`FloatingBubbleService`)**
  - Translucent breathing glass pearl drawn on a custom Android `Canvas` (`TYPE_APPLICATION_OVERLAY`, Android 8.0+ / API 26+).
  - Drag smoothly anywhere with magnetic left/right edge snapping, drag to bottom `X` halo to hide, hold to open the full app, or **tap** to bloom the Catholic Bible verse directly out from the bubble's exact screen coordinates (`BubbleRevealActivity`).
- **5-Layer "Digging Inside" Experience (`DepthDiveCard`)**
  1. **Word of God (Priority)** — Comforting Catholic Bible verse (Douay-Rheims), verse reference (with DR Vulgate Psalm numbering where applicable), translation label, and quiet preview pills hinting at the CCC & Church Father waiting inside.
  2. **Catechism of the Catholic Church (CCC)** — Verified CCC paragraph number(s), official theme heading, faithful summary, and short excerpt explaining what the Church teaches about the verse.
  3. **Voice of the Church Fathers** — Authentic early Church Father quote (1st–8th centuries), era, city/see, tradition, feast day, and how he unlocks this exact Bible passage.
  4. **Deeper Study** — Biblical setting, key Hebrew/Greek/Latin word with transliteration and literal meaning, phrase-by-phrase unpacking, and cross-references across the Catholic Bible.
  5. **Prayer & Sources** — Quiet meditation, optional interactive breathing halo ring (4s inhale / 4s exhale), short prayer, one small practice for today, full source citations, and **More Comforting Verses** mini-bubbles to tunnel sideways.
- **20 Verified Catholic Bible Passages (`app/src/main/assets/catholic_scripture_words.json`)**
  - Covers **Old Testament (5)**, **Deuterocanonical Catholic books (3: Wisdom, Sirach/Ecclesiasticus, Baruch)**, and **New Testament (12)**, each paired with verified CCC paragraphs and authentic Church Father writings (St. Augustine, St. John Chrysostom, St. Basil the Great, St. Ambrose, St. Cyprian, St. Cyril of Jerusalem, St. Ignatius of Antioch, St. Gregory of Nazianzus, St. Athanasius, St. Irenaeus, St. Leo the Great, St. Gregory the Great, St. Ephrem the Syrian, St. Clement of Rome, St. John of Damascus, St. Jerome, and St. Maximus the Confessor).
- **Sanctuary Home (`MainActivity`)**
  - Interactive live bubble hero displaying the Bible reference & mood.
  - **Bible** tab with **Testament filters** (`All Books`, `Old Testament`, `Deuterocanonical`, `New Testament`) + **Mood filters** (`Peace & Rest`, `Grief & Loss`, `Mercy & Healing`, `Hope & Light`, `Strength & Trial`, `Prayer & Trust`).
  - Search across Bible verses, books, references, **CCC numbers/headings**, Church Fathers, work titles, and original language terms.
  - Saved Verses & recently opened history stored locally via `SharedPreferences`.
  - Bubble size (`Delicate` / `Balanced` / `Generous`), translucency slider, and `System` / `Parchment` / `Vigil Night` themes.
- **100% Offline & Private**
  - No `INTERNET` permission, no accounts, no analytics, no ads.

## Project Structure

- `app/src/main/assets/catholic_scripture_words.json` — 20 Catholic Bible passages with CCC & Church Father layers.
- `app/src/main/java/org/lumenpatrum/bubble/data/` — `Models.kt`, `CatholicWordRepository.kt`, `BubblePreferences.kt`.
- `app/src/main/java/org/lumenpatrum/bubble/overlay/` — `FloatingBubbleView.kt`, `DismissTargetView.kt`, `FloatingBubbleService.kt`.
- `app/src/main/java/org/lumenpatrum/bubble/ui/theme/LumenTheme.kt` — Parchment Light & Vigil Night themes.
- `app/src/main/java/org/lumenpatrum/bubble/ui/components/` — `PearlBubbleHero.kt`, `DepthDiveSheet.kt`.
- `app/src/main/java/org/lumenpatrum/bubble/ui/screens/` — `SanctuaryHomeScreen.kt`, `BubbleRevealOverlay.kt`.
- `app/src/main/java/org/lumenpatrum/bubble/MainActivity.kt` & `BubbleRevealActivity.kt`.

## How to Build & Run

Targets **Gradle 8.14.2**, **AGP 8.10.1**, **Kotlin 2.2.0**, **JDK 17+**, `minSdk = 26`, `compileSdk = 36`.

1. Open `PatristicBubble` in **Android Studio** (recommended) and let Gradle sync, OR once the Android SDK is installed:
   ```bash
   gradle wrapper --gradle-version 8.14.2
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
2. Toggle **Floating Bubble on Screen** inside the app and allow **Display over other apps**.
