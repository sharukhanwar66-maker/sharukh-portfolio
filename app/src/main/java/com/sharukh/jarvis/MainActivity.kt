package com.sharukh.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sharukh.jarvis.data.SettingsRepository
import com.sharukh.jarvis.ui.JarvisApp

class MainActivity : ComponentActivity() {
    private lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        settingsRepository = SettingsRepository(applicationContext)
        setContent {
            JarvisApp(settingsRepository = settingsRepository)
        }
    }
}
