package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.toArgb
import com.example.ui.screens.AlexCompanionScreen
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.UltraAITheme
import com.example.viewmodel.AlexCompanionViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AlexCompanionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(CosmicVoid.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(CosmicVoid.toArgb()),
        )
        setContent {
            UltraAITheme {
                AlexCompanionScreen(viewModel = viewModel)
            }
        }
    }
}
