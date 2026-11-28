package com.example.syncpass_ea2.model.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey
    val id: String = java.util.UUID.randomUUID().toString(),
    val nombre: String,
    val correo: String,
    val tipoUsuario: String,
    val password: String
)