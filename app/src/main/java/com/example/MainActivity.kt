package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.GolazoManagerRoot
import com.example.ui.theme.GolazoTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefsRepository = remember { UserPreferencesRepository(applicationContext) }
            val themeMode by prefsRepository.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
            GolazoTheme(themeMode = themeMode) {
                GolazoManagerRoot(
                    themeMode = themeMode,
                    prefsRepository = prefsRepository
                )
            }
        }
    }
}
