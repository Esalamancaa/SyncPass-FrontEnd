package com.example.syncpass_ea2

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.navigation.AppNavigation
import com.example.syncpass_ea2.network.RetrofitClient
import com.example.syncpass_ea2.network.toDTO
import com.example.syncpass_ea2.network.toEntity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}