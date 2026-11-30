package hadidi.radio.stations.core.database

import androidx.room.Room
import org.koin.core.module.Module
import org.koin.dsl.module

/** The JVM target only runs the unit tests: an in-memory database is enough. */
internal actual val platformDatabaseModule: Module = module {
    single { Room.inMemoryDatabaseBuilder<RadioStationsDatabase>() }
}
