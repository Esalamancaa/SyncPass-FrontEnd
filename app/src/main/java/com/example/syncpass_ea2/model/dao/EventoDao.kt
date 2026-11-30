package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.syncpass_ea2.model.entities.Evento
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoDao {
    @Insert
    suspend fun insertarEvento(evento: Evento)

    @Query("SELECT * FROM eventos ORDER BY fecha DESC")
    fun obtenerEventos(): Flow<List<Evento>>

    @Query("SELECT * FROM eventos WHERE id = :id")
    suspend fun obtenerPorId(id: String): Evento?

    @Query("SELECT * FROM eventos WHERE id NOT IN (SELECT eventoId FROM incripciones WHERE usuarioId = :usuarioId)")
    fun obtenerEventosNoInscritos(usuarioId: String): Flow<List<Evento>>

    @Query("SELECT e.* FROM eventos e INNER JOIN incripciones i ON e.id = i.eventoId WHERE i.usuarioId = :usuarioId")
    fun obtenerEventosInscritos(usuarioId: String): Flow<List<Evento>>
}