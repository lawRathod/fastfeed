package com.lawrathod.fastfeed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.lawrathod.fastfeed.data.local.model.CompletedSessionEntity
import java.time.Instant

@Database(
    entities = [CompletedSessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FastFeedDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
}

class Converters {
    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.epochSecond

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochSecond(it) }
}
