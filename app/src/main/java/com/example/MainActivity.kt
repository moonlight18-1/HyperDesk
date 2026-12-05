package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DesktopScreen
import com.example.ui.theme.HyperDeskTheme
import com.example.viewmodel.DesktopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DesktopViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            HyperDeskTheme(
                darkTheme = uiState.config.darkTheme,
                accentPreset = uiState.config.accentPreset
            ) {
                DesktopScreen(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}
