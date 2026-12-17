package com.example.syncpass_ea2.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = AzulSync,
    secondary = AzulClaro,
    tertiary = AzulOscuro,
    background = GrisFondo,
    surface = Blanco,
    onPrimary = Blanco,
    onBackground = Negro,
    onSurface = Negro
)

private val DarkColors = darkColorScheme(
    primary = AzulClaro,
    secondary = AzulSync,
    tertiary = AzulOscuroTema,
    background = GrisOscuro,
    surface = Color(0xFF1E1E1E),
    onPrimary = Negro,
    onBackground = Blanco,
    onSurface = Blanco
)

@Composable
fun Syncpass_ea2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}