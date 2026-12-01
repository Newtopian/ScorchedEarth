package dev.daigno.scorched.data.db

import androidx.room.TypeConverter
import dev.daigno.scorched.data.model.MediaType
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage

class Converters {
    @TypeConverter
    fun outcomeToString(value: Outcome): String = value.name

    @TypeConverter
    fun stringToOutcome(value: String): Outcome = Outcome.valueOf(value)

    @TypeConverter
    fun stageToString(value: Stage): String = value.name

    @TypeConverter
    fun stringToStage(value: String): Stage = Stage.valueOf(value)

    @TypeConverter
    fun mediaTypeToString(value: MediaType): String = value.name

    @TypeConverter
    fun stringToMediaType(value: String): MediaType = MediaType.valueOf(value)
}
