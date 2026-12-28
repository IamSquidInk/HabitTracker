package dev.sqdev.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.sqdev.habittracker.ui.theme.HabitTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: LedgerViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            val appTheme by viewModel.appTheme.collectAsState()

            // Shown once per launch, until your data is in (and long enough not to just flash)
            var loading by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                if (loading) {
                    delay(1200)
                    withTimeoutOrNull(2000) { viewModel.categories.first { it.isNotEmpty() } }
                    loading = false
                }
            }

            HabitTrackerTheme(darkTheme = isDarkTheme, theme = appTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // The app draws underneath, so it's already warmed up when the cover lifts
                        LedgerScreen(viewModel = viewModel)
                        if (loading) LoadingScreen()
                    }
                }
            }
        }
    }
}