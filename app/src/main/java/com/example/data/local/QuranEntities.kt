package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val id: Int,
    val nameAr: String,
    val nameUr: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val revelationTypeUr: String,
    val ayahCount: Int
)

@Entity(
    tableName = "ayahs",
    foreignKeys = [
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["id"],
            childColumns = ["surahId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["surahId", "numberInSurah"], unique = true),
        Index(value = ["juz"]),
        Index(value = ["textArPlain"])
    ]
)
data class AyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahId: Int,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val manzil: Int,
    val ruku: Int,
    val hizbQuarter: Int,
    val sajda: Boolean,
    val textAr: String,
    val textArPlain: String,
    val textUr: String,
    val textEn: String
)

data class JuzSummary(
    val juzNumber: Int,
    val startSurahId: Int,
    val startAyahNumber: Int,
    val startGlobalNumber: Int,
    val ayahCount: Int,
    val startSurahNameAr: String,
    val startSurahNameUr: String,
    val startSurahEnglishName: String
)

data class AyahWithSurah(
    val globalNumber: Int,
    val surahId: Int,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val sajda: Boolean,
    val textAr: String,
    val textUr: String,
    val textEn: String,
    val surahNameAr: String,
    val surahNameUr: String,
    val surahEnglishName: String
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["surahId", "numberInSurah"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahId: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val surahNameAr: String,
    val surahNameUr: String,
    val surahEnglishName: String,
    val textAr: String,
    val textUr: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "duas")
data class DuaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val titleEn: String,
    val titleUr: String,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val reference: String,
    val audioUrl: String? = null,
    val isPublished: Boolean = true,
    val isBookmarked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hadiths")
data class HadithEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val arabicText: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val reference: String,
    val narrator: String,
    val isPublished: Boolean = true
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriMonthName: String,
    val titleEn: String,
    val titleUr: String,
    val description: String,
    val isPublished: Boolean = true
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isPublished: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audio_reciters")
data class AudioReciterEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameUr: String,
    val style: String,
    val ayahBaseUrl: String,
    val surahBaseUrl: String,
    val isEnabled: Boolean = true
)

@Entity(tableName = "admin_accounts")
data class AdminAccountEntity(
    @PrimaryKey val username: String,
    val displayName: String,
    val role: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis()
)
