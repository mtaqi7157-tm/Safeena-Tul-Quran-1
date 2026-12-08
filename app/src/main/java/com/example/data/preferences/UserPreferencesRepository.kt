package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "safeenat_prefs")

data class ReaderSettings(
    val arabicFontSizeSp: Float = 28f,
    val urduFontSizeSp: Float = 18f,
    val isDarkMode: Boolean = false,
    val showEnglishTranslation: Boolean = false,
    val selectedReciterId: String = "ar.alafasy",
    val playbackSpeed: Float = 1.0f,
    val audioVolume: Float = 1.0f
)

data class ReadingProgress(
    val lastSurahId: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastGlobalNumber: Int = 1,
    val lastJuz: Int = 1,
    val lastSurahNameAr: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val lastSurahNameUr: String = "سورۃ الفاتحہ",
    val lastSurahEnglishName: String = "Al-Faatiha",
    val ayahsReadCount: Int = 0
)

data class CmsSettings(
    val dailyAyahSurahId: Int = 2,
    val dailyAyahNumber: Int = 255,
    val dailyHadithId: Long = 1L,
    val dailyDuaId: Long = 1L,
    val welcomeMessage: String = "Peace and blessings upon you. Welcome to Safeenat-ul-Quran by Idara Safeena Hussaini.",
    val featuredReminder: String = "Verily, in the remembrance of Allah do hearts find rest. (Quran 13:28)",
    val showDailyAyah: Boolean = true,
    val showDailyHadith: Boolean = true,
    val showDailyDua: Boolean = true,
    val showProgress: Boolean = true,
    val showReminders: Boolean = true,
    val showAnnouncements: Boolean = true,
    val aboutTitle: String = "Idara Safeena Hussaini (ادارہ سفینہ حسینی)",
    val aboutBodyEn: String = "Idara Safeena Hussaini is dedicated to serving the Holy Quran, authentic prophetic supplications, and Islamic education with reverence, scholarly accuracy, and accessible digital tools for daily spiritual nourishment.",
    val aboutBodyUr: String = "ادارہ سفینہ حسینی قرآن مجید، مستند مسنون دعاؤں اور اسلامی تعلیمات کی ترویج و اشاعت کے لیے کوشاں ہے تاکہ ہر مسلمان روزمرہ تلاوت، فہمِ قرآن اور ذکرِ الٰہی سے مستفید ہو سکے۔",
    val contactEmail: String = "info@safeenahussaini.org",
    val contactPhone: String = "+92 300 0000114",
    val contactAddress: String = "Idara Safeena Hussaini Islamic Centre, Lahore",
    val contactWebsite: String = "https://safeenahussaini.org",
    val privacyPolicyText: String = "Safeenat-ul-Quran respects your privacy. All Quran bookmarks, reading progress, and preferences are stored locally on your device. No personal data, analytics tracking, or advertising identifiers are collected or sold to third parties. Audio recitation streams are fetched directly from verified Quran CDN servers only when you initiate playback.",
    val primaryGreenHex: Long = 0xFF0A3622,
    val goldAccentHex: Long = 0xFFC9A227
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val URDU_FONT_SIZE = floatPreferencesKey("urdu_font_size")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val AUDIO_VOLUME = floatPreferencesKey("audio_volume")

        val LAST_SURAH_ID = intPreferencesKey("last_surah_id")
        val LAST_AYAH_NUM = intPreferencesKey("last_ayah_num")
        val LAST_GLOBAL_NUM = intPreferencesKey("last_global_num")
        val LAST_JUZ = intPreferencesKey("last_juz")
        val LAST_SURAH_AR = stringPreferencesKey("last_surah_ar")
        val LAST_SURAH_UR = stringPreferencesKey("last_surah_ur")
        val LAST_SURAH_EN = stringPreferencesKey("last_surah_en")
        val AYAHS_READ_COUNT = intPreferencesKey("ayahs_read_count")

        val DAILY_AYAH_SURAH = intPreferencesKey("daily_ayah_surah")
        val DAILY_AYAH_NUM = intPreferencesKey("daily_ayah_num")
        val DAILY_HADITH_ID = longPreferencesKey("daily_hadith_id")
        val DAILY_DUA_ID = longPreferencesKey("daily_dua_id")
        val WELCOME_MSG = stringPreferencesKey("welcome_msg")
        val FEATURED_REMINDER = stringPreferencesKey("featured_reminder")
        val SHOW_DAILY_AYAH = booleanPreferencesKey("show_daily_ayah")
        val SHOW_DAILY_HADITH = booleanPreferencesKey("show_daily_hadith")
        val SHOW_DAILY_DUA = booleanPreferencesKey("show_daily_dua")
        val SHOW_PROGRESS = booleanPreferencesKey("show_progress")
        val SHOW_REMINDERS = booleanPreferencesKey("show_reminders")
        val SHOW_ANNOUNCEMENTS = booleanPreferencesKey("show_announcements")
        val ABOUT_TITLE = stringPreferencesKey("about_title")
        val ABOUT_EN = stringPreferencesKey("about_en")
        val ABOUT_UR = stringPreferencesKey("about_ur")
        val CONTACT_EMAIL = stringPreferencesKey("contact_email")
        val CONTACT_PHONE = stringPreferencesKey("contact_phone")
        val CONTACT_ADDRESS = stringPreferencesKey("contact_address")
        val CONTACT_WEBSITE = stringPreferencesKey("contact_website")
        val PRIVACY_POLICY = stringPreferencesKey("privacy_policy")
        val PRIMARY_GREEN_HEX = longPreferencesKey("primary_green_hex")
        val GOLD_ACCENT_HEX = longPreferencesKey("gold_accent_hex")
    }

    val readerSettings: Flow<ReaderSettings> = context.dataStore.data.map { prefs ->
        ReaderSettings(
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 28f,
            urduFontSizeSp = prefs[Keys.URDU_FONT_SIZE] ?: 18f,
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            showEnglishTranslation = prefs[Keys.SHOW_ENGLISH] ?: false,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "ar.alafasy",
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            audioVolume = prefs[Keys.AUDIO_VOLUME] ?: 1.0f
        )
    }

    val readingProgress: Flow<ReadingProgress> = context.dataStore.data.map { prefs ->
        ReadingProgress(
            lastSurahId = prefs[Keys.LAST_SURAH_ID] ?: 1,
            lastAyahNumber = prefs[Keys.LAST_AYAH_NUM] ?: 1,
            lastGlobalNumber = prefs[Keys.LAST_GLOBAL_NUM] ?: 1,
            lastJuz = prefs[Keys.LAST_JUZ] ?: 1,
            lastSurahNameAr = prefs[Keys.LAST_SURAH_AR] ?: "سُورَةُ ٱلْفَاتِحَةِ",
            lastSurahNameUr = prefs[Keys.LAST_SURAH_UR] ?: "سورۃ الفاتحہ",
            lastSurahEnglishName = prefs[Keys.LAST_SURAH_EN] ?: "Al-Faatiha",
            ayahsReadCount = prefs[Keys.AYAHS_READ_COUNT] ?: 0
        )
    }

    val cmsSettings: Flow<CmsSettings> = context.dataStore.data.map { prefs ->
        val defaults = CmsSettings()
        CmsSettings(
            dailyAyahSurahId = prefs[Keys.DAILY_AYAH_SURAH] ?: defaults.dailyAyahSurahId,
            dailyAyahNumber = prefs[Keys.DAILY_AYAH_NUM] ?: defaults.dailyAyahNumber,
            dailyHadithId = prefs[Keys.DAILY_HADITH_ID] ?: defaults.dailyHadithId,
            dailyDuaId = prefs[Keys.DAILY_DUA_ID] ?: defaults.dailyDuaId,
            welcomeMessage = prefs[Keys.WELCOME_MSG] ?: defaults.welcomeMessage,
            featuredReminder = prefs[Keys.FEATURED_REMINDER] ?: defaults.featuredReminder,
            showDailyAyah = prefs[Keys.SHOW_DAILY_AYAH] ?: defaults.showDailyAyah,
            showDailyHadith = prefs[Keys.SHOW_DAILY_HADITH] ?: defaults.showDailyHadith,
            showDailyDua = prefs[Keys.SHOW_DAILY_DUA] ?: defaults.showDailyDua,
            showProgress = prefs[Keys.SHOW_PROGRESS] ?: defaults.showProgress,
            showReminders = prefs[Keys.SHOW_REMINDERS] ?: defaults.showReminders,
            showAnnouncements = prefs[Keys.SHOW_ANNOUNCEMENTS] ?: defaults.showAnnouncements,
            aboutTitle = prefs[Keys.ABOUT_TITLE] ?: defaults.aboutTitle,
            aboutBodyEn = prefs[Keys.ABOUT_EN] ?: defaults.aboutBodyEn,
            aboutBodyUr = prefs[Keys.ABOUT_UR] ?: defaults.aboutBodyUr,
            contactEmail = prefs[Keys.CONTACT_EMAIL] ?: defaults.contactEmail,
            contactPhone = prefs[Keys.CONTACT_PHONE] ?: defaults.contactPhone,
            contactAddress = prefs[Keys.CONTACT_ADDRESS] ?: defaults.contactAddress,
            contactWebsite = prefs[Keys.CONTACT_WEBSITE] ?: defaults.contactWebsite,
            privacyPolicyText = prefs[Keys.PRIVACY_POLICY] ?: defaults.privacyPolicyText,
            primaryGreenHex = prefs[Keys.PRIMARY_GREEN_HEX] ?: defaults.primaryGreenHex,
            goldAccentHex = prefs[Keys.GOLD_ACCENT_HEX] ?: defaults.goldAccentHex
        )
    }

    suspend fun updateArabicFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 44f) }
    }

    suspend fun updateUrduFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.URDU_FONT_SIZE] = sizeSp.coerceIn(14f, 30f) }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setShowEnglish(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ENGLISH] = enabled }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }

    suspend fun setAudioVolume(volume: Float) {
        context.dataStore.edit { it[Keys.AUDIO_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun saveLastReadPosition(
        surahId: Int,
        ayahNumber: Int,
        globalNumber: Int,
        juz: Int,
        surahNameAr: String,
        surahNameUr: String,
        surahEnglishName: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SURAH_ID] = surahId
            prefs[Keys.LAST_AYAH_NUM] = ayahNumber
            prefs[Keys.LAST_GLOBAL_NUM] = globalNumber
            prefs[Keys.LAST_JUZ] = juz
            prefs[Keys.LAST_SURAH_AR] = surahNameAr
            prefs[Keys.LAST_SURAH_UR] = surahNameUr
            prefs[Keys.LAST_SURAH_EN] = surahEnglishName
            val prevMax = prefs[Keys.AYAHS_READ_COUNT] ?: 0
            if (globalNumber > prevMax) {
                prefs[Keys.AYAHS_READ_COUNT] = globalNumber
            }
        }
    }

    suspend fun updateCmsSettings(transform: (CmsSettings) -> CmsSettings) {
        context.dataStore.edit { prefs ->
            val current = CmsSettings(
                dailyAyahSurahId = prefs[Keys.DAILY_AYAH_SURAH] ?: 2,
                dailyAyahNumber = prefs[Keys.DAILY_AYAH_NUM] ?: 255,
                dailyHadithId = prefs[Keys.DAILY_HADITH_ID] ?: 1L,
                dailyDuaId = prefs[Keys.DAILY_DUA_ID] ?: 1L,
                welcomeMessage = prefs[Keys.WELCOME_MSG] ?: CmsSettings().welcomeMessage,
                featuredReminder = prefs[Keys.FEATURED_REMINDER] ?: CmsSettings().featuredReminder,
                showDailyAyah = prefs[Keys.SHOW_DAILY_AYAH] ?: true,
                showDailyHadith = prefs[Keys.SHOW_DAILY_HADITH] ?: true,
                showDailyDua = prefs[Keys.SHOW_DAILY_DUA] ?: true,
                showProgress = prefs[Keys.SHOW_PROGRESS] ?: true,
                showReminders = prefs[Keys.SHOW_REMINDERS] ?: true,
                showAnnouncements = prefs[Keys.SHOW_ANNOUNCEMENTS] ?: true,
                aboutTitle = prefs[Keys.ABOUT_TITLE] ?: CmsSettings().aboutTitle,
                aboutBodyEn = prefs[Keys.ABOUT_EN] ?: CmsSettings().aboutBodyEn,
                aboutBodyUr = prefs[Keys.ABOUT_UR] ?: CmsSettings().aboutBodyUr,
                contactEmail = prefs[Keys.CONTACT_EMAIL] ?: CmsSettings().contactEmail,
                contactPhone = prefs[Keys.CONTACT_PHONE] ?: CmsSettings().contactPhone,
                contactAddress = prefs[Keys.CONTACT_ADDRESS] ?: CmsSettings().contactAddress,
                contactWebsite = prefs[Keys.CONTACT_WEBSITE] ?: CmsSettings().contactWebsite,
                privacyPolicyText = prefs[Keys.PRIVACY_POLICY] ?: CmsSettings().privacyPolicyText,
                primaryGreenHex = prefs[Keys.PRIMARY_GREEN_HEX] ?: 0xFF0A3622,
                goldAccentHex = prefs[Keys.GOLD_ACCENT_HEX] ?: 0xFFC9A227
            )
            val updated = transform(current)
            prefs[Keys.DAILY_AYAH_SURAH] = updated.dailyAyahSurahId
            prefs[Keys.DAILY_AYAH_NUM] = updated.dailyAyahNumber
            prefs[Keys.DAILY_HADITH_ID] = updated.dailyHadithId
            prefs[Keys.DAILY_DUA_ID] = updated.dailyDuaId
            prefs[Keys.WELCOME_MSG] = updated.welcomeMessage
            prefs[Keys.FEATURED_REMINDER] = updated.featuredReminder
            prefs[Keys.SHOW_DAILY_AYAH] = updated.showDailyAyah
            prefs[Keys.SHOW_DAILY_HADITH] = updated.showDailyHadith
            prefs[Keys.SHOW_DAILY_DUA] = updated.showDailyDua
            prefs[Keys.SHOW_PROGRESS] = updated.showProgress
            prefs[Keys.SHOW_REMINDERS] = updated.showReminders
            prefs[Keys.SHOW_ANNOUNCEMENTS] = updated.showAnnouncements
            prefs[Keys.ABOUT_TITLE] = updated.aboutTitle
            prefs[Keys.ABOUT_EN] = updated.aboutBodyEn
            prefs[Keys.ABOUT_UR] = updated.aboutBodyUr
            prefs[Keys.CONTACT_EMAIL] = updated.contactEmail
            prefs[Keys.CONTACT_PHONE] = updated.contactPhone
            prefs[Keys.CONTACT_ADDRESS] = updated.contactAddress
            prefs[Keys.CONTACT_WEBSITE] = updated.contactWebsite
            prefs[Keys.PRIVACY_POLICY] = updated.privacyPolicyText
            prefs[Keys.PRIMARY_GREEN_HEX] = updated.primaryGreenHex
            prefs[Keys.GOLD_ACCENT_HEX] = updated.goldAccentHex
        }
    }
}
