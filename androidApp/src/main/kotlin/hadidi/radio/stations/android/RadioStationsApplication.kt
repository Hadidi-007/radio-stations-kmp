package hadidi.radio.stations.android

import android.app.Application
import hadidi.radio.stations.shared.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class RadioStationsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@RadioStationsApplication)
        }
    }
}
