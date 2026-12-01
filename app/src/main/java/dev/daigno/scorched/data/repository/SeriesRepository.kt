package dev.daigno.scorched.data.repository

import dev.daigno.scorched.data.db.dao.PieceDao
import dev.daigno.scorched.data.db.dao.SeriesDao
import dev.daigno.scorched.data.db.entity.Piece
import dev.daigno.scorched.data.db.entity.Series
import dev.daigno.scorched.data.db.relation.PieceWithDetails
import dev.daigno.scorched.data.db.relation.SeriesWithPieces
import dev.daigno.scorched.data.model.Outcome
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SeriesRepository(
    private val seriesDao: SeriesDao,
    private val pieceDao: PieceDao
) {
    fun observeGallery(): Flow<List<SeriesWithPieces>> = seriesDao.observeAllWithPieces()

    fun observeSeries(seriesId: String): Flow<SeriesWithPieces?> = seriesDao.observeWithPieces(seriesId)

    fun observeSeriesName(seriesId: String): Flow<String?> = seriesDao.observeName(seriesId)

    fun observePiece(pieceId: String): Flow<PieceWithDetails?> = pieceDao.observeWithDetails(pieceId)

    /** Creates an unnamed, single-member series - see spec: "Implicit series". */
    suspend fun createImplicitSeries(): String {
        val id = UUID.randomUUID().toString()
        seriesDao.insert(Series(id = id, name = null, notes = "", createdAt = System.currentTimeMillis()))
        return id
    }

    /** Naming an unnamed series is what promotes it from implicit to a tracked batch. */
    suspend fun renameSeries(seriesId: String, name: String?, notes: String) {
        seriesDao.updateNameAndNotes(seriesId, name, notes)
    }

    suspend fun savePiece(
        pieceId: String?,
        seriesId: String?,
        label: String?,
        outcome: Outcome,
        notes: String,
        existingCreatedAt: Long?
    ): Pair<String, String> {
        val resolvedSeriesId = seriesId ?: createImplicitSeries()
        val resolvedPieceId = pieceId ?: UUID.randomUUID().toString()
        pieceDao.insert(
            Piece(
                id = resolvedPieceId,
                seriesId = resolvedSeriesId,
                label = label,
                outcome = outcome,
                notes = notes,
                createdAt = existingCreatedAt ?: System.currentTimeMillis()
            )
        )
        return resolvedPieceId to resolvedSeriesId
    }

    /** A series with zero members left over is clutter, not data - clean it up too. */
    suspend fun deletePiece(pieceId: String, seriesId: String) {
        pieceDao.deleteById(pieceId)
        if (pieceDao.countForSeries(seriesId) == 0) {
            seriesDao.deleteById(seriesId)
        }
    }

    /** Cascades to every member piece, their media, and their tags (FK ON DELETE CASCADE). */
    suspend fun deleteSeries(seriesId: String) {
        seriesDao.deleteById(seriesId)
    }

    /** Manual override for the piece's "facing picture" - see Media.stage / pickCoverMedia. */
    suspend fun setCoverMedia(pieceId: String, mediaId: String?) {
        pieceDao.setCoverMedia(pieceId, mediaId)
    }
}
