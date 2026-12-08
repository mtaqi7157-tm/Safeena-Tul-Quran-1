package com.example.data.repository

import com.example.data.local.*
import com.example.data.preferences.CmsSettings
import com.example.data.preferences.ReaderSettings
import com.example.data.preferences.ReadingProgress
import com.example.data.preferences.UserPreferencesRepository
import com.example.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class QuranSearchResults(
    val surahMatches: List<SurahEntity> = emptyList(),
    val juzMatches: List<JuzSummary> = emptyList(),
    val ayahMatches: List<AyahWithSurah> = emptyList()
)

data class AdminDashboardStats(
    val totalSurahs: Int,
    val totalAyahs: Int,
    val totalDuas: Int,
    val publishedDuas: Int,
    val totalHadiths: Int,
    val totalCalendarEvents: Int,
    val totalAnnouncements: Int,
    val enabledReciters: Int,
    val totalBookmarks: Int
)

class SafeenatRepository(
    private val db: SafeenatDatabase,
    private val prefs: UserPreferencesRepository
) {
    // Quran Read-Only Streams (Protected against modification/deletion)
    fun observeAllSurahs(): Flow<List<SurahEntity>> = db.surahDao().observeAllSurahs()
    fun observeSurah(surahId: Int): Flow<SurahEntity?> = db.surahDao().observeSurahById(surahId)
    fun observeAyahsForSurah(surahId: Int): Flow<List<AyahEntity>> = db.ayahDao().observeAyahsBySurah(surahId)
    fun observeJuzSummaries(): Flow<List<JuzSummary>> = db.ayahDao().observeJuzSummaries()

    suspend fun getSurah(surahId: Int): SurahEntity? = db.surahDao().getSurahById(surahId)
    suspend fun getAyah(surahId: Int, ayahNumber: Int): AyahEntity? = db.ayahDao().getAyah(surahId, ayahNumber)
    suspend fun getAyahWithSurah(surahId: Int, ayahNumber: Int): AyahWithSurah? =
        db.ayahDao().getAyahWithSurah(surahId, ayahNumber)
    suspend fun getAyahsForSurah(surahId: Int): List<AyahEntity> = db.ayahDao().getAyahsBySurahSync(surahId)
    suspend fun getAyahByGlobal(globalNumber: Int): AyahEntity? = db.ayahDao().getAyahByGlobalNumber(globalNumber)
    suspend fun getFirstAyahOfJuz(juzNumber: Int): AyahEntity? = db.ayahDao().getFirstAyahOfJuz(juzNumber)

    // Unified Quran Search (Surah name, Arabic, Urdu, English, Ayah number, Surah:Ayah, Juz)
    suspend fun searchQuran(rawQuery: String): QuranSearchResults {
        val query = rawQuery.trim()
        if (query.isEmpty()) return QuranSearchResults()

        val surahMatches = db.surahDao().searchSurahs(query)
        val allJuz = db.ayahDao().getJuzSummariesSync()
        val juzMatches = mutableListOf<JuzSummary>()
        val ayahMatches = mutableListOf<AyahWithSurah>()

        // Check "surah:ayah" pattern e.g. "2:255" or "18:10"
        val refMatch = Regex("^(\\d{1,3})[:\\s/-](\\d{1,3})$").matchEntire(query)
        if (refMatch != null) {
            val sId = refMatch.groupValues[1].toIntOrNull()
            val aNum = refMatch.groupValues[2].toIntOrNull()
            if (sId != null && aNum != null && sId in 1..114) {
                db.ayahDao().getAyahWithSurah(sId, aNum)?.let { ayahMatches.add(it) }
            }
        }

        // Check Juz search e.g. "juz 30", "para 1", "30"
        val juzMatch = Regex("^(?:juz|para|پارہ)\\s*(\\d{1,2})$", RegexOption.IGNORE_CASE).matchEntire(query)
        if (juzMatch != null) {
            val jNum = juzMatch.groupValues[1].toIntOrNull()
            if (jNum != null && jNum in 1..30) {
                allJuz.firstOrNull { it.juzNumber == jNum }?.let { juzMatches.add(it) }
            }
        }

        // Check pure number search (Ayah number / Juz number)
        val pureNumber = query.toIntOrNull()
        if (pureNumber != null) {
            if (pureNumber in 1..30) {
                allJuz.firstOrNull { it.juzNumber == pureNumber }?.let {
                    if (!juzMatches.contains(it)) juzMatches.add(it)
                }
            }
            if (pureNumber >= 1) {
                ayahMatches.addAll(db.ayahDao().getAyahsByNumberInSurah(pureNumber))
            }
        }

        // Text search across Arabic (with/without diacritics), Urdu Jalandhry, and English
        val normalizedAr = ArabicNormalizer.normalize(query)
        val textHits = db.ayahDao().searchAyahText(query, normalizedAr)
        val existingGlobals = ayahMatches.map { it.globalNumber }.toHashSet()
        for (hit in textHits) {
            if (existingGlobals.add(hit.globalNumber)) {
                ayahMatches.add(hit)
            }
        }

        return QuranSearchResults(
            surahMatches = surahMatches,
            juzMatches = juzMatches,
            ayahMatches = ayahMatches
        )
    }

    // Bookmarks
    fun observeBookmarks(): Flow<List<BookmarkEntity>> = db.bookmarkDao().observeBookmarks()
    fun observeIsBookmarked(surahId: Int, ayahNumber: Int): Flow<Boolean> =
        db.bookmarkDao().observeIsBookmarked(surahId, ayahNumber)

    suspend fun toggleBookmark(surah: SurahEntity, ayah: AyahEntity, note: String = "") {
        val existing = db.bookmarkDao().getBookmarksSync()
            .any { it.surahId == surah.id && it.numberInSurah == ayah.numberInSurah }
        if (existing) {
            db.bookmarkDao().deleteBookmark(surah.id, ayah.numberInSurah)
        } else {
            db.bookmarkDao().insertBookmark(
                BookmarkEntity(
                    surahId = surah.id,
                    numberInSurah = ayah.numberInSurah,
                    globalNumber = ayah.globalNumber,
                    surahNameAr = surah.nameAr,
                    surahNameUr = surah.nameUr,
                    surahEnglishName = surah.englishName,
                    textAr = ayah.textAr,
                    textUr = ayah.textUr,
                    note = note
                )
            )
        }
    }

    suspend fun removeBookmark(surahId: Int, ayahNumber: Int) =
        db.bookmarkDao().deleteBookmark(surahId, ayahNumber)

    // Preferences & Progress
    val readerSettings: Flow<ReaderSettings> = prefs.readerSettings
    val readingProgress: Flow<ReadingProgress> = prefs.readingProgress
    val cmsSettings: Flow<CmsSettings> = prefs.cmsSettings

    suspend fun updateArabicFontSize(sizeSp: Float) = prefs.updateArabicFontSize(sizeSp)
    suspend fun updateUrduFontSize(sizeSp: Float) = prefs.updateUrduFontSize(sizeSp)
    suspend fun setDarkMode(enabled: Boolean) = prefs.setDarkMode(enabled)
    suspend fun setShowEnglish(enabled: Boolean) = prefs.setShowEnglish(enabled)
    suspend fun setSelectedReciter(reciterId: String) = prefs.setSelectedReciter(reciterId)
    suspend fun setPlaybackSpeed(speed: Float) = prefs.setPlaybackSpeed(speed)
    suspend fun setAudioVolume(volume: Float) = prefs.setAudioVolume(volume)
    suspend fun saveLastReadPosition(surah: SurahEntity, ayah: AyahEntity) =
        prefs.saveLastReadPosition(
            surahId = surah.id,
            ayahNumber = ayah.numberInSurah,
            globalNumber = ayah.globalNumber,
            juz = ayah.juz,
            surahNameAr = surah.nameAr,
            surahNameUr = surah.nameUr,
            surahEnglishName = surah.englishName
        )

    // Duas & Azkar
    fun observePublishedDuas(): Flow<List<DuaEntity>> = db.duaDao().observePublishedDuas()
    fun observeAllDuasAdmin(): Flow<List<DuaEntity>> = db.duaDao().observeAllDuasAdmin()
    suspend fun toggleDuaBookmark(dua: DuaEntity) = db.duaDao().setBookmarked(dua.id, !dua.isBookmarked)
    suspend fun saveDua(dua: DuaEntity): Long = db.duaDao().insertDua(dua)
    suspend fun toggleDuaPublished(dua: DuaEntity) = db.duaDao().setPublished(dua.id, !dua.isPublished)
    suspend fun deleteDua(duaId: Long) = db.duaDao().deleteDuaById(duaId)

    // Hadiths
    fun observePublishedHadiths(): Flow<List<HadithEntity>> = db.hadithDao().observePublishedHadiths()
    fun observeAllHadithsAdmin(): Flow<List<HadithEntity>> = db.hadithDao().observeAllHadithsAdmin()
    suspend fun saveHadith(hadith: HadithEntity): Long = db.hadithDao().insertHadith(hadith)
    suspend fun deleteHadith(hadithId: Long) = db.hadithDao().deleteHadithById(hadithId)

    // Calendar Events
    fun observePublishedCalendarEvents(): Flow<List<CalendarEventEntity>> = db.calendarDao().observePublishedEvents()
    fun observeAllCalendarEventsAdmin(): Flow<List<CalendarEventEntity>> = db.calendarDao().observeAllEventsAdmin()
    suspend fun saveCalendarEvent(event: CalendarEventEntity): Long = db.calendarDao().insertEvent(event)
    suspend fun deleteCalendarEvent(id: Long) = db.calendarDao().deleteEventById(id)

    // Announcements
    fun observePublishedAnnouncements(): Flow<List<AnnouncementEntity>> = db.announcementDao().observePublishedAnnouncements()
    fun observeAllAnnouncementsAdmin(): Flow<List<AnnouncementEntity>> = db.announcementDao().observeAllAnnouncementsAdmin()
    suspend fun saveAnnouncement(item: AnnouncementEntity): Long = db.announcementDao().insertAnnouncement(item)
    suspend fun deleteAnnouncement(id: Long) = db.announcementDao().deleteAnnouncementById(id)

    // Reciters
    fun observeEnabledReciters(): Flow<List<AudioReciterEntity>> = db.reciterDao().observeEnabledReciters()
    fun observeAllRecitersAdmin(): Flow<List<AudioReciterEntity>> = db.reciterDao().observeAllRecitersAdmin()
    suspend fun saveReciter(reciter: AudioReciterEntity) = db.reciterDao().insertReciter(reciter)
    suspend fun deleteReciter(id: String) = db.reciterDao().deleteReciterById(id)

    // CMS Settings
    suspend fun updateCmsSettings(transform: (CmsSettings) -> CmsSettings) = prefs.updateCmsSettings(transform)

    // Admin Auth & Accounts (Hashed passwords only)
    fun observeAllAdmins(): Flow<List<AdminAccountEntity>> = db.adminAccountDao().observeAllAdmins()

    suspend fun authenticateAdmin(username: String, password: String): AdminAccountEntity? {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) return null
        val account = db.adminAccountDao().getAdminByUsername(cleanUser) ?: return null
        val ok = PasswordHasher.verifyPassword(password.toCharArray(), account.passwordHash, account.salt)
        return if (ok) account else null
    }

    suspend fun changeAdminPassword(username: String, currentPassword: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        val account = authenticateAdmin(username, currentPassword)
            ?: return Result.failure(IllegalArgumentException("Current password is incorrect"))
        val hashed = PasswordHasher.hashPassword(newPassword.toCharArray())
        db.adminAccountDao().insertOrReplaceAdmin(
            account.copy(passwordHash = hashed.hashBase64, salt = hashed.saltBase64)
        )
        return Result.success(Unit)
    }

    suspend fun createAdminAccount(username: String, displayName: String, role: String, password: String): Result<Unit> {
        val cleanUser = username.trim()
        if (cleanUser.length < 3 || password.length < 6) {
            return Result.failure(IllegalArgumentException("Username >= 3 chars and password >= 6 chars required"))
        }
        val hashed = PasswordHasher.hashPassword(password.toCharArray())
        db.adminAccountDao().insertOrReplaceAdmin(
            AdminAccountEntity(
                username = cleanUser,
                displayName = displayName.trim().ifEmpty { cleanUser },
                role = role,
                passwordHash = hashed.hashBase64,
                salt = hashed.saltBase64
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteAdminAccount(username: String) {
        if (username != "admin") {
            db.adminAccountDao().deleteAdmin(username)
        }
    }

    suspend fun getAdminStats(): AdminDashboardStats {
        val duas = db.duaDao().getAllDuasSync()
        val reciters = db.reciterDao().getAllRecitersSync()
        return AdminDashboardStats(
            totalSurahs = db.surahDao().countSurahs(),
            totalAyahs = db.ayahDao().countAyahs(),
            totalDuas = duas.size,
            publishedDuas = duas.count { it.isPublished },
            totalHadiths = db.hadithDao().countHadiths(),
            totalCalendarEvents = db.calendarDao().countEvents(),
            totalAnnouncements = db.announcementDao().countAnnouncements(),
            enabledReciters = reciters.count { it.isEnabled },
            totalBookmarks = db.bookmarkDao().getBookmarksSync().size
        )
    }

    // Export CMS & User Bookmarks Backup JSON (Quran & Jalandhry remain immutable)
    suspend fun exportBackupJson(): String {
        val cms = prefs.cmsSettings.first()
        val duas = db.duaDao().getAllDuasSync()
        val hadiths = db.hadithDao().getAllHadithsSync()
        val events = db.calendarDao().getAllEventsSync()
        val announcements = db.announcementDao().getAllAnnouncementsSync()
        val bookmarks = db.bookmarkDao().getBookmarksSync()

        return JSONObject().apply {
            put("app", "Safeenat-ul-Quran")
            put("exportedAt", System.currentTimeMillis())
            put("cms", JSONObject().apply {
                put("dailyAyahSurahId", cms.dailyAyahSurahId)
                put("dailyAyahNumber", cms.dailyAyahNumber)
                put("dailyHadithId", cms.dailyHadithId)
                put("dailyDuaId", cms.dailyDuaId)
                put("welcomeMessage", cms.welcomeMessage)
                put("featuredReminder", cms.featuredReminder)
                put("aboutTitle", cms.aboutTitle)
                put("aboutBodyEn", cms.aboutBodyEn)
                put("aboutBodyUr", cms.aboutBodyUr)
                put("contactEmail", cms.contactEmail)
                put("contactPhone", cms.contactPhone)
                put("contactAddress", cms.contactAddress)
                put("contactWebsite", cms.contactWebsite)
                put("privacyPolicyText", cms.privacyPolicyText)
                put("primaryGreenHex", cms.primaryGreenHex)
                put("goldAccentHex", cms.goldAccentHex)
            })
            put("duas", JSONArray().apply {
                duas.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("category", d.category)
                        put("titleEn", d.titleEn)
                        put("titleUr", d.titleUr)
                        put("arabicText", d.arabicText)
                        put("urduTranslation", d.urduTranslation)
                        put("englishTranslation", d.englishTranslation)
                        put("reference", d.reference)
                        put("audioUrl", d.audioUrl ?: JSONObject.NULL)
                        put("isPublished", d.isPublished)
                        put("isBookmarked", d.isBookmarked)
                    })
                }
            })
            put("hadiths", JSONArray().apply {
                hadiths.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("arabicText", h.arabicText)
                        put("urduTranslation", h.urduTranslation)
                        put("englishTranslation", h.englishTranslation)
                        put("reference", h.reference)
                        put("narrator", h.narrator)
                        put("isPublished", h.isPublished)
                    })
                }
            })
            put("calendarEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("hijriDay", e.hijriDay)
                        put("hijriMonth", e.hijriMonth)
                        put("hijriMonthName", e.hijriMonthName)
                        put("titleEn", e.titleEn)
                        put("titleUr", e.titleUr)
                        put("description", e.description)
                        put("isPublished", e.isPublished)
                    })
                }
            })
            put("announcements", JSONArray().apply {
                announcements.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("title", a.title)
                        put("message", a.message)
                        put("isPublished", a.isPublished)
                    })
                }
            })
            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("surahId", b.surahId)
                        put("numberInSurah", b.numberInSurah)
                        put("globalNumber", b.globalNumber)
                        put("note", b.note)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<String> {
        return try {
            val root = JSONObject(rawJson)
            if (root.has("cms")) {
                val c = root.getJSONObject("cms")
                prefs.updateCmsSettings { prev ->
                    prev.copy(
                        dailyAyahSurahId = c.optInt("dailyAyahSurahId", prev.dailyAyahSurahId),
                        dailyAyahNumber = c.optInt("dailyAyahNumber", prev.dailyAyahNumber),
                        dailyHadithId = c.optLong("dailyHadithId", prev.dailyHadithId),
                        dailyDuaId = c.optLong("dailyDuaId", prev.dailyDuaId),
                        welcomeMessage = c.optString("welcomeMessage", prev.welcomeMessage),
                        featuredReminder = c.optString("featuredReminder", prev.featuredReminder),
                        aboutTitle = c.optString("aboutTitle", prev.aboutTitle),
                        aboutBodyEn = c.optString("aboutBodyEn", prev.aboutBodyEn),
                        aboutBodyUr = c.optString("aboutBodyUr", prev.aboutBodyUr),
                        contactEmail = c.optString("contactEmail", prev.contactEmail),
                        contactPhone = c.optString("contactPhone", prev.contactPhone),
                        contactAddress = c.optString("contactAddress", prev.contactAddress),
                        contactWebsite = c.optString("contactWebsite", prev.contactWebsite),
                        privacyPolicyText = c.optString("privacyPolicyText", prev.privacyPolicyText),
                        primaryGreenHex = c.optLong("primaryGreenHex", prev.primaryGreenHex),
                        goldAccentHex = c.optLong("goldAccentHex", prev.goldAccentHex)
                    )
                }
            }
            if (root.has("duas")) {
                val arr = root.getJSONArray("duas")
                for (i in 0 until arr.length()) {
                    val d = arr.getJSONObject(i)
                    db.duaDao().insertDua(
                        DuaEntity(
                            id = d.optLong("id", 0),
                            category = d.optString("category", DuaCategories.DAILY_DUAS),
                            titleEn = d.optString("titleEn"),
                            titleUr = d.optString("titleUr"),
                            arabicText = d.optString("arabicText"),
                            urduTranslation = d.optString("urduTranslation"),
                            englishTranslation = d.optString("englishTranslation"),
                            reference = d.optString("reference"),
                            audioUrl = if (d.isNull("audioUrl")) null else d.optString("audioUrl"),
                            isPublished = d.optBoolean("isPublished", true),
                            isBookmarked = d.optBoolean("isBookmarked", false)
                        )
                    )
                }
            }
            Result.success("Backup restored successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
