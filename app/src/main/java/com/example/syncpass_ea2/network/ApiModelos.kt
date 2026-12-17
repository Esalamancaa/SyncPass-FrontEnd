package com.example.syncpass_ea2.network

import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.Inscripcion
import com.example.syncpass_ea2.model.entities.Proyecto
import com.example.syncpass_ea2.model.entities.Usuario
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
    val fecha: String,
    val hora: String,
    val cupos: Int,
    val direccion: String,
    val gpsLatitud: Double,
    val gpsLongitud: Double,
    val estado: Boolean,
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

data class InscripcionDTO(
    val id: String,
    val usuarioId: String,
    val eventoId: String,
    val asistio: Boolean,
    val fechaInscripcion: Long,
    val actualizado: Long
)

data class respuestaSincronizacion(
    val aceptados: List<String> = emptyList(),
    val horaServidor: Long = 0
)

fun ProyectoDTO.toEntity() = Proyecto(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    areaTematica = areaTematica,
    unidadVecinal = unidadVecinal,
    encargado = encargado,
    fechaInicio = LocalDateTime.parse(fechaInicio),
    fechaTermino = LocalDateTime.parse(fechaTermino),
    estado = estado,
    sincronizado = true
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

fun Evento.toDTO() = EventoDTO(
    id = id,
    proyectoId = proyectoId,
    nombre = nombre,
    fecha = fecha.toString(),
    hora = hora.toString(),
    cupos = cupos,
    direccion = direccion,
    gpsLatitud = gpsLatitud,
    gpsLongitud = gpsLongitud,
    estado = estado,
    actualizado = actualizado
)

fun EventoDTO.toEntity() = Evento(
    id = id,
    proyectoId = proyectoId,
    nombre = nombre,
    fecha = LocalDateTime.parse(fecha),
    hora = LocalDateTime.parse(hora),
    cupos = cupos,
    direccion = direccion,
    gpsLatitud = gpsLatitud,
    gpsLongitud = gpsLongitud,
    estado = estado,
    actualizado = actualizado,
    sincronizado = true
)

fun Inscripcion.toInscripcionDTO() = InscripcionDTO(
    id = "${usuarioId}_$eventoId",
    usuarioId = usuarioId,
    eventoId = eventoId,
    asistio = asistio,
    fechaInscripcion = fechaInscripcion,
    actualizado = if (actualizado > 0) actualizado else System.currentTimeMillis()
)

fun UsuarioDTO.toEntity(password: String) = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    tipoUsuario = tipoUsuario,
    password = password
)

fun Usuario.toDTO() = UsuarioDTO(
    id = id,
    nombre = nombre,
    correo = correo,
    tipoUsuario = tipoUsuario
)