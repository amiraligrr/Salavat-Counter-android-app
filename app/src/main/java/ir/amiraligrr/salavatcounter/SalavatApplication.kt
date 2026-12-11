package ir.amiraligrr.salavatcounter

import android.app.Application
import android.content.Context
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
        container = AppContainer(this)
        container.bootstrap()
    }
}
