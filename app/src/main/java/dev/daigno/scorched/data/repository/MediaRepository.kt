package dev.daigno.scorched.data.repository

import android.net.Uri
import dev.daigno.scorched.data.db.dao.MediaDao
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.model.MediaType
import dev.daigno.scorched.data.model.Stage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class MediaRepository(
    private val mediaDao: MediaDao,
    private val mediaStorage: MediaStorage
) {
    fun observeForPiece(pieceId: String): Flow<List<Media>> = mediaDao.observeForPiece(pieceId)

    /** Photos are tagged with one stage per batch, not per photo - see spec. */
    suspend fun addPhotos(
        pieceId: String,
        stage: Stage,
        photos: List<Uri>,
        captions: Map<Uri, String>
    ) {
        val existingCount = mediaDao.observeForPiece(pieceId).first().size
        val entities = photos.mapIndexed { index, uri ->
            Media(
                id = UUID.randomUUID().toString(),
                pieceId = pieceId,
                uri = mediaStorage.importPhoto(uri),
                type = MediaType.PHOTO,
                stage = stage,
                caption = captions[uri]?.takeIf { it.isNotBlank() },
                sortOrder = existingCount + index
            )
        }
        mediaDao.insertAll(entities)
    }

    suspend fun delete(media: Media) = mediaDao.delete(media)
}
