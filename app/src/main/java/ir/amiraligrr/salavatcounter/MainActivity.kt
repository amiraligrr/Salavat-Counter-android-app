package ir.amiraligrr.salavatcounter

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.amiraligrr.arion.ARIONIdentity
import ir.amiraligrr.salavatcounter.core.LocaleController
import ir.amiraligrr.salavatcounter.ui.SalavatApp
import ir.amiraligrr.salavatcounter.widget.CounterWidget
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.glance.appwidget.updateAll

class MainActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleController.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        ARIONIdentity.handleRedirect(intent)
        enableEdgeToEdge()
        val container = (application as SalavatApplication).container
        setContent {
            SalavatApp(container = container)
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                container.preferences.settings
                    .map { it.language }
                    .distinctUntilChanged()
                    .collect { language ->
                        LocaleController.sync(this@MainActivity, language)
                    }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ARIONIdentity.handleRedirect(intent)
    }

    override fun onStop() {
        super.onStop()
        lifecycleScope.launch {
            runCatching { CounterWidget().updateAll(applicationContext) }
        }
    }
}
