package dev.daigno.scorched.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * category is a free-form grouping label (e.g. "technique", "glaze",
 * "form") chosen by the user, not a fixed enum - see spec: "Tags vs. series".
 */
@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey val id: String,
    val name: String,
    val category: String
)
