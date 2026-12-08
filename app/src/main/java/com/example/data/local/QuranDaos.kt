package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {
    @Query("SELECT * FROM surahs ORDER BY id ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs ORDER BY id ASC")
    suspend fun getAllSurahsSync(): List<SurahEntity>

    @Query("SELECT * FROM surahs WHERE id = :surahId LIMIT 1")
    suspend fun getSurahById(surahId: Int): SurahEntity?

    @Query("SELECT * FROM surahs WHERE id = :surahId LIMIT 1")
    fun observeSurahById(surahId: Int): Flow<SurahEntity?>

    @Query(
        """
        SELECT * FROM surahs
        WHERE englishName LIKE '%' || :query || '%'
           OR englishNameTranslation LIKE '%' || :query || '%'
           OR nameAr LIKE '%' || :query || '%'
           OR nameUr LIKE '%' || :query || '%'
           OR CAST(id AS TEXT) = :query
        ORDER BY id ASC
        """
    )
    suspend fun searchSurahs(query: String): List<SurahEntity>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun countSurahs(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(surahs: List<SurahEntity>)
}

@Dao
interface AyahDao {
    @Query("SELECT * FROM ayahs WHERE surahId = :surahId ORDER BY numberInSurah ASC")
    fun observeAyahsBySurah(surahId: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahId = :surahId ORDER BY numberInSurah ASC")
    suspend fun getAyahsBySurahSync(surahId: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahId = :surahId AND numberInSurah = :ayahNumber LIMIT 1")
    suspend fun getAyah(surahId: Int, ayahNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE globalNumber = :globalNumber LIMIT 1")
    suspend fun getAyahByGlobalNumber(globalNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE juz = :juzNumber ORDER BY globalNumber ASC LIMIT 1")
    suspend fun getFirstAyahOfJuz(juzNumber: Int): AyahEntity?

    @Query(
        """
        SELECT j.juzNumber,
               j.startGlobalNumber,
               a2.surahId AS startSurahId,
               a2.numberInSurah AS startAyahNumber,
               j.ayahCount,
               s.nameAr AS startSurahNameAr,
               s.nameUr AS startSurahNameUr,
               s.englishName AS startSurahEnglishName
        FROM (
            SELECT juz AS juzNumber,
                   MIN(globalNumber) AS startGlobalNumber,
                   COUNT(*) AS ayahCount
            FROM ayahs
            GROUP BY juz
        ) j
        INNER JOIN ayahs a2 ON a2.globalNumber = j.startGlobalNumber
        INNER JOIN surahs s ON s.id = a2.surahId
        ORDER BY j.juzNumber ASC
        """
    )
    fun observeJuzSummaries(): Flow<List<JuzSummary>>

    @Query(
        """
        SELECT j.juzNumber,
               j.startGlobalNumber,
               a2.surahId AS startSurahId,
               a2.numberInSurah AS startAyahNumber,
               j.ayahCount,
               s.nameAr AS startSurahNameAr,
               s.nameUr AS startSurahNameUr,
               s.englishName AS startSurahEnglishName
        FROM (
            SELECT juz AS juzNumber,
                   MIN(globalNumber) AS startGlobalNumber,
                   COUNT(*) AS ayahCount
            FROM ayahs
            GROUP BY juz
        ) j
        INNER JOIN ayahs a2 ON a2.globalNumber = j.startGlobalNumber
        INNER JOIN surahs s ON s.id = a2.surahId
        ORDER BY j.juzNumber ASC
        """
    )
    suspend fun getJuzSummariesSync(): List<JuzSummary>

    @Query(
        """
        SELECT a.globalNumber, a.surahId, a.numberInSurah, a.juz, a.page, a.sajda,
               a.textAr, a.textUr, a.textEn,
               s.nameAr AS surahNameAr, s.nameUr AS surahNameUr, s.englishName AS surahEnglishName
        FROM ayahs a
        INNER JOIN surahs s ON a.surahId = s.id
        WHERE a.textAr LIKE '%' || :rawQuery || '%'
           OR (:normalizedAr != '' AND a.textArPlain LIKE '%' || :normalizedAr || '%')
           OR a.textUr LIKE '%' || :rawQuery || '%'
           OR a.textEn LIKE '%' || :rawQuery || '%'
        ORDER BY a.globalNumber ASC
        LIMIT 80
        """
    )
    suspend fun searchAyahText(rawQuery: String, normalizedAr: String): List<AyahWithSurah>

    @Query(
        """
        SELECT a.globalNumber, a.surahId, a.numberInSurah, a.juz, a.page, a.sajda,
               a.textAr, a.textUr, a.textEn,
               s.nameAr AS surahNameAr, s.nameUr AS surahNameUr, s.englishName AS surahEnglishName
        FROM ayahs a
        INNER JOIN surahs s ON a.surahId = s.id
        WHERE a.surahId = :surahId AND a.numberInSurah = :ayahNumber
        LIMIT 1
        """
    )
    suspend fun getAyahWithSurah(surahId: Int, ayahNumber: Int): AyahWithSurah?

    @Query(
        """
        SELECT a.globalNumber, a.surahId, a.numberInSurah, a.juz, a.page, a.sajda,
               a.textAr, a.textUr, a.textEn,
               s.nameAr AS surahNameAr, s.nameUr AS surahNameUr, s.englishName AS surahEnglishName
        FROM ayahs a
        INNER JOIN surahs s ON a.surahId = s.id
        WHERE a.numberInSurah = :ayahNumber
        ORDER BY a.surahId ASC
        LIMIT 50
        """
    )
    suspend fun getAyahsByNumberInSurah(ayahNumber: Int): List<AyahWithSurah>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun countAyahs(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(ayahs: List<AyahEntity>)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getBookmarksSync(): List<BookmarkEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE surahId = :surahId AND numberInSurah = :ayahNumber)")
    fun observeIsBookmarked(surahId: Int, ayahNumber: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surahId = :surahId AND numberInSurah = :ayahNumber")
    suspend fun deleteBookmark(surahId: Int, ayahNumber: Int)

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}

@Dao
interface DuaDao {
    @Query("SELECT * FROM duas WHERE isPublished = 1 ORDER BY id ASC")
    fun observePublishedDuas(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas ORDER BY id ASC")
    fun observeAllDuasAdmin(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas ORDER BY id ASC")
    suspend fun getAllDuasSync(): List<DuaEntity>

    @Query("SELECT * FROM duas WHERE id = :id LIMIT 1")
    suspend fun getDuaById(id: Long): DuaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDua(dua: DuaEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(duas: List<DuaEntity>)

    @Update
    suspend fun updateDua(dua: DuaEntity)

    @Query("UPDATE duas SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Long, bookmarked: Boolean)

    @Query("UPDATE duas SET isPublished = :published WHERE id = :id")
    suspend fun setPublished(id: Long, published: Boolean)

    @Query("DELETE FROM duas WHERE id = :id")
    suspend fun deleteDuaById(id: Long)

    @Query("SELECT COUNT(*) FROM duas")
    suspend fun countDuas(): Int
}

@Dao
interface HadithDao {
    @Query("SELECT * FROM hadiths WHERE isPublished = 1 ORDER BY id ASC")
    fun observePublishedHadiths(): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths ORDER BY id ASC")
    fun observeAllHadithsAdmin(): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths ORDER BY id ASC")
    suspend fun getAllHadithsSync(): List<HadithEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadith(hadith: HadithEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(hadiths: List<HadithEntity>)

    @Update
    suspend fun updateHadith(hadith: HadithEntity)

    @Query("DELETE FROM hadiths WHERE id = :id")
    suspend fun deleteHadithById(id: Long)

    @Query("SELECT COUNT(*) FROM hadiths")
    suspend fun countHadiths(): Int
}

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events WHERE isPublished = 1 ORDER BY hijriMonth ASC, hijriDay ASC")
    fun observePublishedEvents(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events ORDER BY hijriMonth ASC, hijriDay ASC")
    fun observeAllEventsAdmin(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events ORDER BY hijriMonth ASC, hijriDay ASC")
    suspend fun getAllEventsSync(): List<CalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(events: List<CalendarEventEntity>)

    @Update
    suspend fun updateEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)

    @Query("SELECT COUNT(*) FROM calendar_events")
    suspend fun countEvents(): Int
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun observePublishedAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAllAnnouncementsAdmin(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    suspend fun getAllAnnouncementsSync(): List<AnnouncementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(announcements: List<AnnouncementEntity>)

    @Update
    suspend fun updateAnnouncement(announcement: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncementById(id: Long)

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun countAnnouncements(): Int
}

@Dao
interface ReciterDao {
    @Query("SELECT * FROM audio_reciters WHERE isEnabled = 1 ORDER BY nameEn ASC")
    fun observeEnabledReciters(): Flow<List<AudioReciterEntity>>

    @Query("SELECT * FROM audio_reciters ORDER BY nameEn ASC")
    fun observeAllRecitersAdmin(): Flow<List<AudioReciterEntity>>

    @Query("SELECT * FROM audio_reciters ORDER BY nameEn ASC")
    suspend fun getAllRecitersSync(): List<AudioReciterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReciter(reciter: AudioReciterEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(reciters: List<AudioReciterEntity>)

    @Update
    suspend fun updateReciter(reciter: AudioReciterEntity)

    @Query("DELETE FROM audio_reciters WHERE id = :id")
    suspend fun deleteReciterById(id: String)

    @Query("SELECT COUNT(*) FROM audio_reciters")
    suspend fun countReciters(): Int
}

@Dao
interface AdminAccountDao {
    @Query("SELECT * FROM admin_accounts WHERE username = :username LIMIT 1")
    suspend fun getAdminByUsername(username: String): AdminAccountEntity?

    @Query("SELECT * FROM admin_accounts ORDER BY createdAt ASC")
    fun observeAllAdmins(): Flow<List<AdminAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceAdmin(admin: AdminAccountEntity)

    @Query("DELETE FROM admin_accounts WHERE username = :username")
    suspend fun deleteAdmin(username: String)

    @Query("SELECT COUNT(*) FROM admin_accounts")
    suspend fun countAdmins(): Int
}
