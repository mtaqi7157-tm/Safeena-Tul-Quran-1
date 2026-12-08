package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.QuranAudioController
import com.example.data.local.*
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.SafeenatRepository
import com.example.ui.navigation.SafeenatRoutes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SafeenatQuranIntegrityTest {

    private lateinit var context: Context
    private lateinit var db: SafeenatDatabase
    private lateinit var prefs: UserPreferencesRepository
    private lateinit var seeder: QuranDatabaseSeeder
    private lateinit var repo: SafeenatRepository

    @Before
    fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, SafeenatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = UserPreferencesRepository(context)
        seeder = QuranDatabaseSeeder(context, db)
        seeder.ensureSeeded()
        repo = SafeenatRepository(db, prefs)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `all 114 surahs and 6236 ayahs are seeded without duplicates and correctly ordered`() = runBlocking {
        val surahs = db.surahDao().getAllSurahsSync()
        assertEquals(114, surahs.size)
        assertEquals((1..114).toList(), surahs.map { it.id })
        assertEquals(114, surahs.map { it.id }.toSet().size)

        val totalAyahCount = surahs.sumOf { it.ayahCount }
        assertEquals(6236, totalAyahCount)
        assertEquals(6236, db.ayahDao().countAyahs())

        // Verify Al-Fatihah (1), Al-Baqarah (2), and An-Nas (114)
        val fatihah = repo.getSurah(1)!!
        assertEquals(7, fatihah.ayahCount)
        val fatihahAyahs = repo.getAyahsForSurah(1)
        assertEquals(7, fatihahAyahs.size)
        assertTrue(fatihahAyahs[0].textAr.contains("بِسْمِ"))
        assertTrue(fatihahAyahs[0].textUr.isNotBlank())

        val baqarah = repo.getSurah(2)!!
        assertEquals(286, baqarah.ayahCount)
        val baqarahAyahs = repo.getAyahsForSurah(2)
        assertEquals(286, baqarahAyahs.size)
        assertEquals("الم", baqarahAyahs[0].textUr)

        val nas = repo.getSurah(114)!!
        assertEquals(6, nas.ayahCount)
        val nasAyahs = repo.getAyahsForSurah(114)
        assertEquals(6, nasAyahs.size)
        assertTrue(nasAyahs.last().textUr.isNotBlank())

        // Verify every single Surah 1..114 has exact Ayah counts, ordered 1..N, and non-empty Arabic & Urdu
        for (s in surahs) {
            val ayahs = repo.getAyahsForSurah(s.id)
            assertEquals("Surah ${s.id} count mismatch", s.ayahCount, ayahs.size)
            assertEquals((1..s.ayahCount).toList(), ayahs.map { it.numberInSurah })
            assertTrue("Surah ${s.id} has blank Arabic", ayahs.all { it.textAr.isNotBlank() })
            assertTrue("Surah ${s.id} has blank Urdu", ayahs.all { it.textUr.isNotBlank() })
            assertTrue("Surah ${s.id} has blank nameUr", s.nameUr.isNotBlank())
        }
    }

    @Test
    fun `all 30 juz open valid starting surah and ayah positions`() = runBlocking {
        val juzList = db.ayahDao().getJuzSummariesSync()
        assertEquals(30, juzList.size)
        assertEquals((1..30).toList(), juzList.map { it.juzNumber })
        for (juz in juzList) {
            assertTrue(juz.startSurahId in 1..114)
            assertTrue(juz.startAyahNumber >= 1)
            val ayah = repo.getAyah(juz.startSurahId, juz.startAyahNumber)
            assertNotNull("Juz ${juz.juzNumber} start ayah missing", ayah)
            assertEquals(juz.juzNumber, ayah!!.juz)
        }
    }

    @Test
    fun `centralized navigation routes generate valid destinations for all 114 surahs`() {
        for (s in 1..114) {
            assertEquals("reader/$s?ayah=1", SafeenatRoutes.reader(s, 1))
        }
        assertEquals("reader/1?ayah=1", SafeenatRoutes.reader(0, 0))
        assertEquals("reader/114?ayah=6", SafeenatRoutes.reader(999, 6))
    }

    @Test
    fun `search supports surah name, arabic without diacritics, urdu, english, ayah ref, and juz`() = runBlocking {
        val bySurah = repo.searchQuran("Baqara")
        assertTrue(bySurah.surahMatches.any { it.id == 2 })

        val byRef = repo.searchQuran("2:255")
        assertTrue(byRef.ayahMatches.any { it.surahId == 2 && it.numberInSurah == 255 })

        val byJuz = repo.searchQuran("Juz 30")
        assertTrue(byJuz.juzMatches.any { it.juzNumber == 30 && it.startSurahId == 78 })

        val byArabic = repo.searchQuran("قل هو الله")
        assertTrue(byArabic.ayahMatches.any { it.surahId == 112 && it.numberInSurah == 1 })

        val byUrdu = repo.searchQuran("نہایت رحم والا")
        assertTrue(byUrdu.ayahMatches.isNotEmpty())
    }

    @Test
    fun `bookmarks and continue reading save and restore accurately`() = runBlocking {
        val surah = repo.getSurah(36)!!
        val ayah = repo.getAyah(36, 58)!!

        repo.toggleBookmark(surah, ayah)
        val saved = repo.observeBookmarks().first()
        assertTrue(saved.any { it.surahId == 36 && it.numberInSurah == 58 })

        repo.saveLastReadPosition(surah, ayah)
        val progress = repo.readingProgress.first()
        assertEquals(36, progress.lastSurahId)
        assertEquals(58, progress.lastAyahNumber)

        repo.removeBookmark(36, 58)
        assertFalse(repo.observeBookmarks().first().any { it.surahId == 36 && it.numberInSurah == 58 })
    }

    @Test
    fun `admin authentication and dua CRUD operations enforce security and integrity`() = runBlocking {
        assertNull(repo.authenticateAdmin("admin", "wrong_password"))
        val admin = repo.authenticateAdmin("admin", "Safeena@114")
        assertNotNull(admin)
        assertEquals("SUPER_ADMIN", admin!!.role)

        val changeRes = repo.changeAdminPassword("admin", "Safeena@114", "NewStrong#2026")
        assertTrue(changeRes.isSuccess)
        assertNull(repo.authenticateAdmin("admin", "Safeena@114"))
        assertNotNull(repo.authenticateAdmin("admin", "NewStrong#2026"))

        // Dua CRUD
        val id = repo.saveDua(
            DuaEntity(
                category = DuaCategories.DAILY_DUAS,
                titleEn = "Test Supplication",
                titleUr = "ٹیسٹ دعا",
                arabicText = "رَبَّنَا تَقَبَّلْ مِنَّا",
                urduTranslation = "اے ہمارے رب ہم سے قبول فرما",
                englishTranslation = "Our Lord, accept from us",
                reference = "Quran 2:127"
            )
        )
        assertTrue(id > 0)
        val created = db.duaDao().getDuaById(id)!!
        assertTrue(created.isPublished)

        repo.toggleDuaPublished(created)
        assertFalse(db.duaDao().getDuaById(id)!!.isPublished)

        repo.deleteDua(id)
        assertNull(db.duaDao().getDuaById(id))
    }

    @Test
    fun `audio controller handles unavailable audio source gracefully`() {
        val controller = QuranAudioController(context)
        controller.playExternalUrl(title = "Test Dua", subtitle = "Ref", url = null)
        val state = controller.state.value
        assertTrue(state.isVisible)
        assertFalse(state.isPlaying)
        assertNotNull(state.errorMessage)
    }
}
