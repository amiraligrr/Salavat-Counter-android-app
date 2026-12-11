package ir.amiraligrr.salavatcounter

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import ir.amiraligrr.salavatcounter.ui.SalavatApp
import ir.amiraligrr.salavatcounter.widget.CounterWidget
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SalavatApplication).container
        setContent {
            SalavatApp(container = container)
        }
    }

    override fun onStop() {
        super.onStop()
        lifecycleScope.launch {
            runCatching { CounterWidget().updateAll(applicationContext) }
        }
    }
}
