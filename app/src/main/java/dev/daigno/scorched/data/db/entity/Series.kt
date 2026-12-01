package dev.daigno.scorched.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Base organizing unit (see docs/Spec - Pottery Logbook.md). A single logged
 * piece gets a Series with name = null; it renders as standalone until named
 * or joined by a second piece.
 */
@Entity(tableName = "series")
data class Series(
    @PrimaryKey val id: String,
    val name: String?,
    val notes: String,
    val createdAt: Long
)
