package com.example.syncpass_ea2.network

import android.content.Context
import android.util.Log
import com.example.syncpass_ea2.model.database.AppDataBase

suspend fun sincronizarProyectos(context: Context) {
    val dao = AppDataBase.obtenerBaseDeDatos(context).proyectoDao()

    try {
        Log.d("SyncPass", "Iniciando sincronización")

        val pendientes = dao.obtenerPendientes()

        Log.d("SyncPass", "Proyectos pendientes: ${pendientes.size}")

        if (pendientes.isNotEmpty()) {

            val respuesta = RetrofitClient.apiService.subirProyectos(
                pendientes.map { it.toDTO() }
            )

            Log.d("SyncPass", "Aceptados por servidor: ${respuesta.aceptados}")

            if (respuesta.aceptados.isNotEmpty()) {
                dao.marcarSincronizados(respuesta.aceptados)
            }
        }

        val lista = RetrofitClient.apiService.bajarProyectos(0L)

        Log.d("SyncPass", "Proyectos recibidos: ${lista.size}")

        dao.insertarTodos(lista.map { it.toEntity() })

        Log.d("SyncPass", "Sincronización terminada")

    } catch (e: Exception) {
        Log.e("SyncPass", "Error al sincronizar proyectos", e)
        throw e
    }
}