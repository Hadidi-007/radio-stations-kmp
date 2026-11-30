package hadidi.radio.stations.core.database

import android.content.Context
import androidx.room.Room
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformDatabaseModule: Module = module {
    single {
        val context = get<Context>().applicationContext
        Room.databaseBuilder<RadioStationsDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_FILE_NAME).absolutePath,
        )
    }
}
