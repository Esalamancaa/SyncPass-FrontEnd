package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "asistentes")
data class Asistente(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val tipoParticipante: String,
    val estadoInscripcion: String
)