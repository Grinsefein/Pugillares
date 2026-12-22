package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.prefs.SyncSettings
import com.example.ui.navigation.PugillaresNavHost
import com.example.ui.theme.PugillaresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PugillaresApp
        setContent {
            val settings by app.syncPreferences.settingsFlow.collectAsStateWithLifecycle(
                initialValue = SyncSettings()
            )
            PugillaresTheme(
                palettePreset = settings.palettePreset,
                glassEnabled = settings.glassmorphismEnabled
            ) {
                PugillaresNavHost()
            }
        }
    }
}
