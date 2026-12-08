package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        DuaEntity::class,
        HadithEntity::class,
        CalendarEventEntity::class,
        AnnouncementEntity::class,
        AudioReciterEntity::class,
        AdminAccountEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SafeenatDatabase : RoomDatabase() {
    abstract fun surahDao(): SurahDao
    abstract fun ayahDao(): AyahDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun duaDao(): DuaDao
    abstract fun hadithDao(): HadithDao
    abstract fun calendarDao(): CalendarDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun reciterDao(): ReciterDao
    abstract fun adminAccountDao(): AdminAccountDao

    companion object {
        @Volatile
        private var INSTANCE: SafeenatDatabase? = null

        fun getInstance(context: Context): SafeenatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SafeenatDatabase::class.java,
                    "safeenat_ul_quran.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
