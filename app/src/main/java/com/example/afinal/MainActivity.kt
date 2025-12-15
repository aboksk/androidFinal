package com.example.afinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.afinal.navigation.NavGraph
import com.example.afinal.ui.theme.FinalTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @javax.inject.Inject
    lateinit var userPreferencesRepository: com.example.afinal.repository.UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val theme by userPreferencesRepository.theme.collectAsState(initial = com.example.afinal.repository.AppTheme.SYSTEM)
            val darkTheme = when(theme) {
                com.example.afinal.repository.AppTheme.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                com.example.afinal.repository.AppTheme.LIGHT -> false
                com.example.afinal.repository.AppTheme.DARK -> true
            }

            FinalTheme(darkTheme = darkTheme) {
                NavGraph()
            }
        }
    }
}