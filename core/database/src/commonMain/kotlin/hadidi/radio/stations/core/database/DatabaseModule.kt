package hadidi.radio.stations.core.database

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The same SQLite (bundled with the app) runs on every platform, and queries never run on the main thread.
 * Only the location of the database file depends on the platform.
 */
val databaseModule = module {
    includes(platformDatabaseModule)

    single {
        get<RoomDatabase.Builder<RadioStationsDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single { get<RadioStationsDatabase>().resumePointDao() }
}

/** Provides the platform `RoomDatabase.Builder<RadioStationsDatabase>`. */
internal expect val platformDatabaseModule: Module
