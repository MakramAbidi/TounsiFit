package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.firebase.configureAppCheck
import com.example.data.repository.PreferencesRepository
import com.example.ui.TounsiFitRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge and render TounsiFit Compose root
        enableEdgeToEdge()
        val preferencesRepository = PreferencesRepository(applicationContext)
        setContent {
            TounsiFitRoot(preferencesRepository = preferencesRepository)
        }
    }
}
