package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "incripciones",
    primaryKeys = ["usuarioId", "eventoId"],
    foreignKeys = [
        ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Evento::class, parentColumns = ["id"], childColumns = ["eventoId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("eventoId")]
)
data class Inscripcion (
    val usuarioId: String,
    val eventoId: String,
    val asistio: Boolean = false,
    val fechaInscripcion: Long = System.currentTimeMillis(),
    val sincronizado: Boolean = false,
    val timestamp: Long = 0,
    val validado: Boolean = false,
    val actualizado: Long = 0,
    val inscripcionSincronizada: Boolean = false
)
