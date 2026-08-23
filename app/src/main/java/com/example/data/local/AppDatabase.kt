package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.*
import com.example.data.local.entities.*
import com.example.data.model.DhikrItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PrayerCacheEntity::class,
        DailyPrayerTrackerEntity::class,
        QazaRecordEntity::class,
        DhikrEntity::class,
        QuranBookmarkEntity::class,
        DownloadedSurahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao
    abstract fun trackerDao(): TrackerDao
    abstract fun qazaDao(): QazaDao
    abstract fun dhikrDao(): DhikrDao
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "huzur_vakti_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        // Pre-populate default Dhikrs
                        val defaultDhikrs = DhikrItem.PRESETS.map {
                            DhikrEntity(
                                id = it.id,
                                arabicText = it.arabicText,
                                turkishTitle = it.turkishTitle,
                                meaning = it.meaning,
                                virtue = it.virtue,
                                count = 0,
                                target = it.target,
                                lap = 0,
                                isPreset = true
                            )
                        }
                        database.dhikrDao().insertAll(defaultDhikrs)

                        // Initialize Qaza record
                        database.qazaDao().upsertQazaRecord(
                            QazaRecordEntity(
                                id = 1,
                                fajrCount = 0,
                                dhuhrCount = 0,
                                asrCount = 0,
                                maghribCount = 0,
                                ishaCount = 0,
                                witrCount = 0,
                                fastingDays = 0
                            )
                        )
                    }
                }
            }
        }
    }
}
