package hadidi.radio.stations.core.database

import androidx.room.Room
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val platformDatabaseModule: Module = module {
    single { Room.databaseBuilder<RadioStationsDatabase>(name = documentsDirectory() + "/" + DATABASE_FILE_NAME) }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentsDirectory(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(directory?.path) { "The documents directory is not available" }
}
