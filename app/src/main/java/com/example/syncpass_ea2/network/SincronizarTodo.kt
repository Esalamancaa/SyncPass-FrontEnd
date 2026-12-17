package com.example.syncpass_ea2.network

import android.content.Context
import android.util.Log
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
private val candado = Mutex()

suspend fun sincronizarTodo(context: Context): Boolean = candado.withLock {
    val appContext = context.applicationContext

    val pasos: List<suspend (Context) -> Unit> = listOf(
        ::sincronizarProyectos,
        ::sincronizarEventos,
        ::sincronizarInscripciones
    )

    var todoBien = true
    for (paso in pasos) {
        try {
            paso(appContext)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("SyncPass", "Falló un paso de la sincronización", e)
            todoBien = false
        }
    }
    todoBien
}