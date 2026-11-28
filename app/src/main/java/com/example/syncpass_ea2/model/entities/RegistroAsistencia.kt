package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registro_asistencia")
data class RegistroAsistencia (
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val eventoId: String,
    val usuarioId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitud: Double? = null,
    val longitud: Double? = null,
    val validado: Boolean = false,
    val estadoSync: Boolean = false,
    val fechaSync: Long = System.currentTimeMillis()
)
