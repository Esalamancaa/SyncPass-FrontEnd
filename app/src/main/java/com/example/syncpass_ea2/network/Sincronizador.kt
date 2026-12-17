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

suspend fun sincronizarEventos(context: Context) {
    val dao = AppDataBase.obtenerBaseDeDatos(context).eventoDao()
    try {
        val pendientes = dao.obtenerPendientes()
        if (pendientes.isNotEmpty()) {
            val respuesta = RetrofitClient.apiService.subirEventos(pendientes.map { it.toDTO() })
            if (respuesta.aceptados.isNotEmpty()) {
                dao.marcarSincronizados(respuesta.aceptados)
            }
        }
        val lista = RetrofitClient.apiService.bajarEventos(0L)
        dao.insertarTodos(lista.map { it.toEntity() })
    } catch (e: Exception) {
        Log.e("SyncPass", "Error al sincronizar eventos", e)
        throw e
    }
}

suspend fun sincronizarInscripciones(context: Context) {
    val dao = AppDataBase.obtenerBaseDeDatos(context).inscripcionDao()

    try {
        val pendientes = dao.inscripcionesPendientes()
        Log.d("SyncPass", "Inscripciones pendientes: ${pendientes.size}")

        if (pendientes.isNotEmpty()) {
            val respuesta = RetrofitClient.apiService.subirInscripciones(
                pendientes.map { it.toInscripcionDTO() }
            )
            if (respuesta.aceptados.isNotEmpty()) {
                dao.marcarInscripcionesSincronizadas(respuesta.aceptados)
            }
        }

        val remotas = RetrofitClient.apiService.bajarInscripciones(0L)
        Log.d("SyncPass", "Inscripciones recibidas: ${remotas.size}")

        remotas.forEach { dto ->
            val filas = dao.actualizarDesdeServidor(
                usuarioId = dto.usuarioId,
                eventoId = dto.eventoId,
                asistio = dto.asistio,
                fechaInscripcion = dto.fechaInscripcion,
                actualizado = dto.actualizado
            )
            if (filas == 0) {
                dao.insertarDesdeServidor(
                    usuarioId = dto.usuarioId,
                    eventoId = dto.eventoId,
                    asistio = dto.asistio,
                    fechaInscripcion = dto.fechaInscripcion,
                    actualizado = dto.actualizado
                )
            }
        }
    } catch (e: Exception) {
        Log.e("SyncPass", "Error al sincronizar inscripciones", e)
        throw e
    }
}

suspend fun sincronizarUsuarios(context: Context) {
    val dao = AppDataBase.obtenerBaseDeDatos(context).usuarioDao()
    try {
        val locales = dao.obtenerTodosLista()
        Log.d("SyncPass", "Usuarios locales a subir: ${locales.size}")
        if (locales.isNotEmpty()) {
            RetrofitClient.apiService.subirUsuarios(locales.map { it.toDTO() })
        }

        val lista = RetrofitClient.apiService.bajarUsuarios(0L)
        val localesPorId = locales.associateBy { it.id }
        Log.d("SyncPass", "Usuarios recibidos: ${lista.size}")
        dao.insertarTodos(
            lista.map { dto ->
                val passwordExistente = localesPorId[dto.id]?.password ?: ""
                dto.toEntity(passwordExistente)
            }
        )
    } catch (e: Exception) {
        Log.e("SyncPass", "Error al sincronizar usuarios", e)
        throw e
    }
}