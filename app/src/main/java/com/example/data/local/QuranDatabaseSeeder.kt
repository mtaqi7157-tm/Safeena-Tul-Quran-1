package com.example.data.local

import android.content.Context
import android.util.JsonReader
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

sealed interface SeedState {
    data object Loading : SeedState
    data class Ready(val surahCount: Int, val ayahCount: Int) : SeedState
    data class Error(val message: String) : SeedState
}

class QuranDatabaseSeeder(
    private val context: Context,
    private val db: SafeenatDatabase
) {
    private val _seedState = MutableStateFlow<SeedState>(SeedState.Loading)
    val seedState: StateFlow<SeedState> = _seedState.asStateFlow()

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            try {
                val surahCount = db.surahDao().countSurahs()
                val ayahCount = db.ayahDao().countAyahs()

                if (surahCount == 114 && ayahCount == 6236) {
                    seedSecondaryContentIfNeeded()
                    _seedState.value = SeedState.Ready(114, 6236)
                    return@withContext
                }

                val surahs = ArrayList<SurahEntity>(114)
                val ayahs = ArrayList<AyahEntity>(6236)

                context.assets.open("quran_data.json").use { input ->
                    JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "surahs" -> {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        surahs.add(readSurah(reader))
                                    }
                                    reader.endArray()
                                }
                                "ayahs" -> {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        ayahs.add(readAyah(reader))
                                    }
                                    reader.endArray()
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    }
                }

                check(surahs.size == 114) { "Quran dataset verification failed: expected 114 surahs, got ${surahs.size}" }
                check(ayahs.size == 6236) { "Quran dataset verification failed: expected 6236 ayahs, got ${ayahs.size}" }

                db.withTransaction {
                    db.surahDao().insertAllIgnore(surahs)
                    ayahs.chunked(500).forEach { batch ->
                        db.ayahDao().insertAllIgnore(batch)
                    }
                    seedSecondaryContentIfNeeded()
                }

                _seedState.value = SeedState.Ready(surahs.size, ayahs.size)
            } catch (e: Exception) {
                _seedState.value = SeedState.Error(e.localizedMessage ?: "Failed to load Quran dataset")
            }
        }
    }

    private suspend fun seedSecondaryContentIfNeeded() {
        if (db.reciterDao().countReciters() == 0) {
            db.reciterDao().insertAllIgnore(InitialSeedData.defaultReciters())
        }
        if (db.duaDao().countDuas() == 0) {
            db.duaDao().insertAllIgnore(InitialSeedData.defaultDuas())
        }
        if (db.hadithDao().countHadiths() == 0) {
            db.hadithDao().insertAllIgnore(InitialSeedData.defaultHadiths())
        }
        if (db.calendarDao().countEvents() == 0) {
            db.calendarDao().insertAllIgnore(InitialSeedData.defaultCalendarEvents())
        }
        if (db.announcementDao().countAnnouncements() == 0) {
            db.announcementDao().insertAllIgnore(InitialSeedData.defaultAnnouncements())
        }
        if (db.adminAccountDao().countAdmins() == 0) {
            db.adminAccountDao().insertOrReplaceAdmin(InitialSeedData.defaultAdminAccount())
        }
    }

    private fun readSurah(reader: JsonReader): SurahEntity {
        var id = 0
        var nameAr = ""
        var nameUr = ""
        var englishName = ""
        var englishNameTranslation = ""
        var revelationType = ""
        var revelationTypeUr = ""
        var ayahCount = 0

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextInt()
                "nameAr" -> nameAr = reader.nextString()
                "nameUr" -> nameUr = reader.nextString()
                "englishName" -> englishName = reader.nextString()
                "englishNameTranslation" -> englishNameTranslation = reader.nextString()
                "revelationType" -> revelationType = reader.nextString()
                "revelationTypeUr" -> revelationTypeUr = reader.nextString()
                "ayahCount" -> ayahCount = reader.nextInt()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return SurahEntity(
            id = id,
            nameAr = nameAr,
            nameUr = nameUr,
            englishName = englishName,
            englishNameTranslation = englishNameTranslation,
            revelationType = revelationType,
            revelationTypeUr = revelationTypeUr,
            ayahCount = ayahCount
        )
    }

    private fun readAyah(reader: JsonReader): AyahEntity {
        var globalNumber = 0
        var surahId = 0
        var numberInSurah = 0
        var juz = 0
        var page = 0
        var manzil = 0
        var ruku = 0
        var hizbQuarter = 0
        var sajda = false
        var textAr = ""
        var textUr = ""
        var textEn = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "globalNumber" -> globalNumber = reader.nextInt()
                "surahId" -> surahId = reader.nextInt()
                "numberInSurah" -> numberInSurah = reader.nextInt()
                "juz" -> juz = reader.nextInt()
                "page" -> page = reader.nextInt()
                "manzil" -> manzil = reader.nextInt()
                "ruku" -> ruku = reader.nextInt()
                "hizbQuarter" -> hizbQuarter = reader.nextInt()
                "sajda" -> sajda = reader.nextBoolean()
                "textAr" -> textAr = reader.nextString()
                "textUr" -> textUr = reader.nextString()
                "textEn" -> textEn = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return AyahEntity(
            globalNumber = globalNumber,
            surahId = surahId,
            numberInSurah = numberInSurah,
            juz = juz,
            page = page,
            manzil = manzil,
            ruku = ruku,
            hizbQuarter = hizbQuarter,
            sajda = sajda,
            textAr = textAr,
            textArPlain = ArabicNormalizer.normalize(textAr),
            textUr = textUr,
            textEn = textEn
        )
    }
}
