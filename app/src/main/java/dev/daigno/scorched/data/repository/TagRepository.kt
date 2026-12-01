package dev.daigno.scorched.data.repository

import dev.daigno.scorched.data.db.dao.TagDao
import dev.daigno.scorched.data.db.entity.PieceTagCrossRef
import dev.daigno.scorched.data.db.entity.Tag
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class TagSpec(val name: String, val category: String)

class TagRepository(private val tagDao: TagDao) {
    fun observeAll(): Flow<List<Tag>> = tagDao.observeAll()

    /** Free-form vocabulary - find-or-create per spec: "Tags vs. series". */
    suspend fun setTagsForPiece(pieceId: String, tags: List<TagSpec>) {
        val tagIds = tags.map { spec ->
            tagDao.findByNameAndCategory(spec.name, spec.category)?.id ?: run {
                val id = UUID.randomUUID().toString()
                tagDao.insert(Tag(id = id, name = spec.name, category = spec.category))
                id
            }
        }
        tagDao.clearTagsForPiece(pieceId)
        tagDao.insertCrossRefs(tagIds.map { PieceTagCrossRef(pieceId = pieceId, tagId = it) })
    }
}
