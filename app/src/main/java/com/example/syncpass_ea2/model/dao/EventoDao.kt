package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.Proyecto
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoDao {
    @Insert
    suspend fun insertarEvento(evento: Evento)

    @Upsert
    suspend fun insertarTodos(eventos: List<Evento>)

    @Query("SELECT * FROM eventos ORDER BY fecha DESC")
    fun obtenerEventos(): Flow<List<Evento>>

    @Query("SELECT * FROM eventos WHERE id = :id")
    suspend fun obtenerPorId(id: String): Evento?

    @Query("SELECT * FROM eventos WHERE id NOT IN (SELECT eventoId FROM incripciones WHERE usuarioId = :usuarioId)")
    fun obtenerEventosNoInscritos(usuarioId: String): Flow<List<Evento>>

    @Query("SELECT e.* FROM eventos e INNER JOIN incripciones i ON e.id = i.eventoId WHERE i.usuarioId = :usuarioId")
    fun obtenerEventosInscritos(usuarioId: String): Flow<List<Evento>>

    @Query("SELECT * FROM eventos WHERE sincronizado = 0")
    suspend fun obtenerPendientes(): List<Evento>

    @Query("UPDATE eventos SET sincronizado = 1 WHERE id IN (:ids)")
    suspend fun marcarSincronizados(ids: List<String>)
}