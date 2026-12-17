package com.example.syncpass_ea2

import android.os.Bundle
import android.util.Log
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.navigation.AppNavigation
import com.example.syncpass_ea2.network.RetrofitClient
import com.example.syncpass_ea2.network.toDTO
import com.example.syncpass_ea2.network.toEntity
import com.example.syncpass_ea2.ui.theme.Syncpass_ea2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.navigationBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.isAppearanceLightStatusBars = false

        setContent {
            Syncpass_ea2Theme(darkTheme = false, dynamicColor = false) {
                AppNavigation()
            }
        }
    }
}