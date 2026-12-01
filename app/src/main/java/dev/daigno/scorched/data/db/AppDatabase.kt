package dev.daigno.scorched.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.daigno.scorched.data.db.dao.MediaDao
import dev.daigno.scorched.data.db.dao.PieceDao
import dev.daigno.scorched.data.db.dao.SeriesDao
import dev.daigno.scorched.data.db.dao.TagDao
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.entity.Piece
import dev.daigno.scorched.data.db.entity.PieceTagCrossRef
import dev.daigno.scorched.data.db.entity.Series
import dev.daigno.scorched.data.db.entity.Tag

@Database(
    entities = [Series::class, Piece::class, Media::class, Tag::class, PieceTagCrossRef::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun seriesDao(): SeriesDao
    abstract fun pieceDao(): PieceDao
    abstract fun mediaDao(): MediaDao
    abstract fun tagDao(): TagDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pottery-logbook.db"
                )
                    // Pre-release dev builds: no real migrations yet, schema still moving.
                    // Revisit before shipping - this wipes local data on every version bump.
                    .fallbackToDestructiveMigration()
                    .build().also { instance = it }
            }
    }
}
