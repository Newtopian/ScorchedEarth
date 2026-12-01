package dev.daigno.scorched.data.model

import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.entity.Piece

/**
 * A piece's "facing picture". Prefers the user's manual choice (Piece.coverMediaId,
 * set by long-pressing a thumbnail on the piece detail screen); falls back to the
 * latest finished-stage photo, then the most recent photo of any stage - see spec
 * "Photos across a piece's lifecycle".
 */
fun pickCoverMedia(piece: Piece, media: List<Media>): Media? {
    piece.coverMediaId?.let { id -> media.firstOrNull { it.id == id } }?.let { return it }
    return media.firstOrNull { it.stage == Stage.FINISHED } ?: media.firstOrNull()
}
