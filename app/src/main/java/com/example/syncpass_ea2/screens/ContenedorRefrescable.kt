package com.example.syncpass_ea2.screens

import android.widget.Toast
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.syncpass_ea2.network.sincronizarTodo
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenedorRefrescable(
    modifier: Modifier = Modifier,
    contenido: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refrescando by remember { mutableStateOf(false) }

    suspend fun refrescar() {
        refrescando = true
        val ok = sincronizarTodo(context)
        refrescando = false
        if (!ok) {
            Toast.makeText(context, "No se pudo sincronizar todo", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) { refrescar() }

    PullToRefreshBox(
        isRefreshing = refrescando,
        onRefresh = { scope.launch { refrescar() } }, // Al deslizar hacia abajo
        modifier = modifier.fillMaxSize(),
        content = contenido
    )
}