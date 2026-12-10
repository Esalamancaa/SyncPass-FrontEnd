package com.example.syncpass_ea2.network

import com.example.syncpass_ea2.model.entities.Proyecto
import java.time.LocalDateTime

data class LoginRequest(val correo: String, val password: String)

data class RegistroRequest(val nombre: String, val correo: String, val password: String)

data class UsuarioDTO(
    val id: String,
    val nombre: String,
    val correo: String,
    val tipoUsuario: String
)

data class ProyectoDTO(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val areaTematica: String,
    val unidadVecinal: String,
    val encargado: String,
    val fechaInicio: String,
    val fechaTermino: String,
    val estado: Boolean,
    val actualizado: Long,
    val tiempoServidor: Long = 0
)

data class EventoDTO(
    val id: String,
    val proyectoId: String,
    val nombre: String,
    val fechaHora: String,
    val cupos: Int,
    val direccion: String,
    val gpsLatitud: Double,
    val gpsLongitud: Double,
    val actualizado: Long,
    val tiempoServidor: Long = 0
)

data class RegistroAsistenciaDTO(
    val id: String,
    val eventoId: String,
    val usuarioId: String,
    val timestamp: Long,
    val latitud: Double?,
    val longitud: Double?,
    val validado: Boolean,
    val actualizado: Long
)

data class EncuestaDTO(
    val id: String,
    val eventoId: String,
    val usuarioId: String,
    val satisfaccion: Int,
    val calidadAcceso: Int,
    val recomendacion: Int,
    val fechaEnvio: Long,
    val actualizado: Long
)

data class respuestaSincronizacion(val aceptados: List<String>, val horaServidor: Long)

fun ProyectoDTO.toEntity() = Proyecto(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    areaTematica = areaTematica,
    unidadVecinal = unidadVecinal,
    encargado = encargado,
    fechaInicio = LocalDateTime.parse(fechaInicio),
    fechaTermino = LocalDateTime.parse(fechaTermino),
    estado = estado
)

fun Proyecto.toDTO() = ProyectoDTO(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    areaTematica = areaTematica,
    unidadVecinal = unidadVecinal,
    encargado = encargado,
    fechaInicio = fechaInicio.toString(),
    fechaTermino = fechaTermino.toString(),
    estado = estado,
    actualizado = actualizado
)