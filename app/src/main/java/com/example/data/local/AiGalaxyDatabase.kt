package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteToolEntity::class,
        CollectionEntity::class,
        CollectionToolCrossRef::class,
        CustomToolEntity::class,
        AnnouncementEntity::class,
        NewsletterDraftEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AiGalaxyDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun collectionDao(): CollectionDao
    abstract fun customToolDao(): CustomToolDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun newsletterDraftDao(): NewsletterDraftDao

    companion object {
        @Volatile
        private var INSTANCE: AiGalaxyDatabase? = null

        fun getInstance(context: Context): AiGalaxyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AiGalaxyDatabase::class.java,
                    "ai_galaxy.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
