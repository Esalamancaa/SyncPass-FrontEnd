package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "eventos")
data class Evento (
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val proyectoId: String,
    val nombre: String,
    val fecha: LocalDateTime,
    val hora: LocalDateTime,
    val cupos: Int,
    val direccion: String,
    val gpsLatitud: Double,
    val gpsLongitud: Double,
    val estado: Boolean = true,
    val actualizado: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false
)
