package com.example.ui.navigation

object SafeenatRoutes {
    const val HOME = "home"
    const val SURAH_INDEX = "surah_index"
    const val PARA_INDEX = "para_index"
    const val READER_PATTERN = "reader/{surahId}?ayah={ayahNumber}"
    const val SEARCH = "search"
    const val DUA_AZKAR = "dua_azkar"
    const val BOOKMARKS = "bookmarks"
    const val DAILY_AYAH = "daily_ayah"
    const val DAILY_HADITH = "daily_hadith"
    const val CALENDAR = "calendar"
    const val ABOUT = "about"
    const val CONTACT = "contact"
    const val PRIVACY = "privacy"
    const val ADMIN = "admin"

    fun reader(surahId: Int, ayahNumber: Int = 1): String {
        val safeSurah = surahId.coerceIn(1, 114)
        val safeAyah = ayahNumber.coerceAtLeast(1)
        return "reader/$safeSurah?ayah=$safeAyah"
    }
}
