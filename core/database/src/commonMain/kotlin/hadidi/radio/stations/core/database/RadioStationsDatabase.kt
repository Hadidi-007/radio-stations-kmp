package hadidi.radio.stations.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(entities = [ResumePointEntity::class], version = 1, exportSchema = true)
@ConstructedBy(RadioStationsDatabaseConstructor::class)
internal abstract class RadioStationsDatabase : RoomDatabase() {

    abstract fun resumePointDao(): ResumePointDao
}

/** Implemented by the Room compiler for every platform. */
@Suppress("KotlinNoActualForExpect") // Room generates the actual for each platform.
internal expect object RadioStationsDatabaseConstructor : RoomDatabaseConstructor<RadioStationsDatabase> {
    override fun initialize(): RadioStationsDatabase
}

internal const val DATABASE_FILE_NAME = "radio_stations.db"
