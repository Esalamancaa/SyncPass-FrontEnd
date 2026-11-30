package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "encuestas")
data class Encuesta (
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val eventoId: String,
    val usuarioId: String,
    val satisfaccion: Int,
    val calidadAcceso: Int,
    val recomendacion: Int,
    val utilidad: Int = 0,
    val comentario: String = "",
    val fechaEnvio: Long = System.currentTimeMillis(),
    val estadoSync: Boolean = false,
    val fechaSync: Long = System.currentTimeMillis()
)
