package ir.amiraligrr.salavatcounter

import android.app.Application
import android.content.Context
import com.amiraligrr.arion.ARION
import com.amiraligrr.arion.ARIONConfig
import ir.amiraligrr.salavatcounter.core.LocaleController
import ir.amiraligrr.salavatcounter.data.ads.TapsellInitializer

class SalavatApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleController.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        TapsellInitializer.initialize(this)
        if (BuildConfig.ARION_API_KEY.isNotBlank()) {
            ARION.initialize(
                context = this,
                apiKey = BuildConfig.ARION_API_KEY,
                config = ARIONConfig(
                    baseUrl = BuildConfig.ARION_BASE_URL,
                    debugLogging = BuildConfig.DEBUG,
                ),
            )
        }
        container = AppContainer(this)
        container.bootstrap()
    }
}
