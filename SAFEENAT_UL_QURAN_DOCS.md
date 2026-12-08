# Safeenat-ul-Quran (سفینۃ القرآن) — Architecture, Setup, Backup & Testing Guide

**Organization:** Idara Safeena Hussaini (ادارہ سفینہ حسینی)  
**Platform:** Native Android (Kotlin, Jetpack Compose Material 3, Room SQLite, DataStore)

## 1. Quran Data & Urdu Translation Attribution
- **Arabic Text:** Verified Uthmani Quran script (`quran-uthmani` via Tanzil / AlQuran.cloud), 114 Surahs, 30 Paras (Juz), 6,236 Ayahs.
- **Urdu Translation:** Maulana Fateh Muhammad Jalandhry (`ur.jalandhry`), mapped 1:1 to all 6,236 Ayahs.
- **English Reference:** Saheeh International (`en.sahih`).
- **Immutability Guard:** `SurahDao` and `AyahDao` expose read-only queries and initial transactional seeding (`OnConflictStrategy.IGNORE`) only. Neither the user UI nor the Admin Panel can modify or delete Quranic Arabic text or Jalandhry Urdu translations.

## 2. Local Database Schema (`SafeenatDatabase`)
- `surahs` — `id` (1..114), `nameAr`, `nameUr`, `englishName`, `englishNameTranslation`, `revelationType`, `revelationTypeUr`, `ayahCount`
- `ayahs` — `globalNumber` (1..6236), `surahId`, `numberInSurah`, `juz` (1..30), `page`, `manzil`, `ruku`, `hizbQuarter`, `sajda`, `textAr`, `textArPlain` (diacritics-stripped index), `textUr`, `textEn`
- `bookmarks` — `surahId`, `numberInSurah`, `globalNumber`, `surahNameAr`, `surahNameUr`, `surahEnglishName`, `textAr`, `textUr`, `note`, `createdAt`
- `duas` — 8 categories (`Morning Azkar`, `Evening Azkar`, `Daily Duas`, `Masnoon Duas`, `Quranic Duas`, `Protection Duas`, `Prayer-related Duas`, `General Islamic Supplications`), `isPublished`, `isBookmarked`, `reference`, `audioUrl`
- `hadiths` — Authentic Hadiths with Arabic, Urdu, English, narrator, and source reference
- `calendar_events` — Hijri lunar calendar events
- `announcements` — Idara Safeena Hussaini notices
- `audio_reciters` — Streaming reciter configurations (Alafasy, Al-Husary, Abdul Basit, Al-Minshawi)
- `admin_accounts` — Role-based (`SUPER_ADMIN`, `CONTENT_EDITOR`) credentials hashed with `PBKDF2WithHmacSHA256` and per-account random 16-byte salts.

## 3. Installation & Build Instructions
1. Open the project in Android Studio or build via CLI with JDK 21 and Android SDK 36.
2. Build debug APK: `./gradlew :app:assembleDebug`
3. Install on device/emulator or export APK/AAB via AI Studio build settings.

## 4. Admin Access, Backup & Restore
- **Initial Admin Account:** Username `admin`, Password `Safeena@114`. Change immediately in **Admin Panel → Security → Change Admin Password**.
- **Backup:** In **Admin Panel → Overview → Export Backup**, save `safeenat_cms_backup.json` via Android's Storage Access Framework (zero broad storage permissions required).
- **Restore:** Use **Restore Backup** to import CMS settings and Duas from a saved JSON file.

## 5. Testing Report
- **`QuranDataAndNavigationUnitTest` & `ExampleUnitTest`:** Verified all 114 Surahs, 30 Juz, 6,236 Ayahs, Al-Fatihah (7 Ayahs), Al-Baqarah (286 Ayahs), An-Nas (6 Ayahs), 1:1 Jalandhry Urdu mapping, `SafeenatRoutes` destination generation, `ArabicNormalizer` diacritics stripping, and authentic seed coverage.
- **`SafeenatQuranIntegrityTest` & `ExampleRobolectricTest`:** Authored for Robolectric Room/DataStore/Admin/Audio verification (requires Maven Central access to download `android-all-instrumented-16` runtime JAR when not rate-limited).
