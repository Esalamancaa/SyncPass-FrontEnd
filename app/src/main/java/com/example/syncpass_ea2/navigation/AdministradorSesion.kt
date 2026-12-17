package com.example.syncpass_ea2.navigation

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = "session_syncpass"
)

class AdministradorSesion(private val context: Context) {

    companion object {
        private val sesionActiva =
            booleanPreferencesKey("sesionActiva")
        private val idUsuario =
            stringPreferencesKey("id_usuario")
        private val nombreUsuario =
            stringPreferencesKey("nombre_usuario")

        private val correo =
            stringPreferencesKey("correo")

        private val rolUsuario =
            stringPreferencesKey("rol_usuario")

        private val eventoActivo =
            stringPreferencesKey("evento_activo")
    }
    suspend fun guardarSesion(id: String, nombre: String, rol: String, correo: String) {
        context.dataStore.edit { preferences ->
            preferences[sesionActiva] = true
            preferences[idUsuario] = id
            preferences[nombreUsuario] = nombre
            preferences[rolUsuario] = rol
            preferences[Companion.correo] = correo
        }
    }

    suspend fun haySesionActiva(): Boolean {
        return context.dataStore.data.first()[sesionActiva] ?: false
    }
    suspend fun obtenerIdUsuario(): String {
        return context.dataStore.data.first()[idUsuario] ?: ""
    }
    suspend fun obtenerNombreUsuario(): String {
        return context.dataStore.data.first()[nombreUsuario] ?: "Usuario"
    }

    suspend fun obtenerCorreoUsuario(): String {
        return context.dataStore.data.first()[correo] ?: "Correo"
    }

    suspend fun obtenerRolUsuario(): String {
        return context.dataStore.data.first()[rolUsuario] ?: ""
    }

    suspend fun guardarEventoActivo(id: String){
        context.dataStore.edit { preferences ->
            preferences[eventoActivo] = id
        }
    }

    suspend fun obtenerEventoActivo(): String{
        return context.dataStore.data.first()[eventoActivo]?: ""
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { preferences ->
            preferences[sesionActiva] = false
            preferences.remove(idUsuario)
            preferences.remove(nombreUsuario)
            preferences.remove(rolUsuario)
            preferences.remove(eventoActivo)
        }
    }
}