package dev.daigno.scorched.ui.nav

object NavRoutes {
    const val GALLERY = "gallery"
    const val SERIES = "series/{seriesId}"
    const val EDIT_SERIES = "series/{seriesId}/edit"
    const val PIECE = "piece/{pieceId}"
    const val PIECE_FORM = "pieceForm?pieceId={pieceId}&seriesId={seriesId}"

    fun series(seriesId: String) = "series/$seriesId"
    fun editSeries(seriesId: String) = "series/$seriesId/edit"
    fun piece(pieceId: String) = "piece/$pieceId"
    fun newPieceIn(seriesId: String?) = "pieceForm?seriesId=${seriesId.orEmpty()}"
    fun editPiece(pieceId: String) = "pieceForm?pieceId=$pieceId"
}
