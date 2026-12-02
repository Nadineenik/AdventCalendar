package com.nadinee.adventcalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nadinee.adventcalendar.ui.navigation.AdventAppRoot
import com.nadinee.adventcalendar.ui.viewmodel.AdventViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            val adventViewModel: AdventViewModel = viewModel()
            val uiState by adventViewModel.uiState.collectAsStateWithLifecycle()
            AdventAppRoot(uiState = uiState, viewModel = adventViewModel)
        }
    }
}
