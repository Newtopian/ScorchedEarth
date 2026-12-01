package dev.daigno.scorched

import android.app.Application
import dev.daigno.scorched.data.db.AppDatabase
import dev.daigno.scorched.data.repository.MediaRepository
import dev.daigno.scorched.data.repository.MediaStorage
import dev.daigno.scorched.data.repository.SeriesRepository
import dev.daigno.scorched.data.repository.TagRepository

class PotteryLogbookApp : Application() {
    val seriesRepository: SeriesRepository by lazy {
        val db = AppDatabase.get(this)
        SeriesRepository(db.seriesDao(), db.pieceDao())
    }

    val mediaRepository: MediaRepository by lazy {
        MediaRepository(AppDatabase.get(this).mediaDao(), MediaStorage(this))
    }

    val tagRepository: TagRepository by lazy {
        TagRepository(AppDatabase.get(this).tagDao())
    }
}
