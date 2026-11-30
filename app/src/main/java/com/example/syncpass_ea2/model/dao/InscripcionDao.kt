package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.syncpass_ea2.model.entities.Inscripcion
import com.example.syncpass_ea2.model.entities.Usuario

@Dao
interface InscripcionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(inscripcion: Inscripcion)

    @Query("SELECT COUNT(*) FROM incripciones WHERE eventoId = :eventoId")
    suspend fun contarInscritos(eventoId: String): Int

    @Query("SELECT COUNT(*) FROM incripciones WHERE eventoId = :eventoId AND asistio = 1")
    suspend fun contarAsistencias(eventoId: String): Int

    @Query("UPDATE incripciones SET asistio = 1, sincronizado = 0 WHERE usuarioId = :usuarioId AND eventoId = :eventoId")
    suspend fun marcarAsistencia(usuarioId: String, eventoId: String)

    @Query("SELECT u.* FROM usuarios u INNER JOIN incripciones i ON u.id = i.usuarioId WHERE i.eventoId = :eventoId")
    suspend fun usuariosDeEvento(eventoId: String): List<Usuario>

    @Query("SELECT cupos FROM eventos WHERE id = :eventoId")
    abstract suspend fun obtenerCupos(eventoId: String): Int

    @Query("UPDATE eventos SET cupos = cupos - 1 WHERE id = :eventoId")
    abstract suspend fun descontarCupo(eventoId: String)

    @Query("SELECT * FROM incripciones WHERE usuarioId = :usuarioId AND eventoId = :eventoId")
    abstract suspend fun obtenerInscripcion(usuarioId: String, eventoId: String): Inscripcion?

    @Transaction
    open suspend fun inscribir(usuarioId: String, eventoId: String): Boolean {
        if (obtenerCupos(eventoId) <= 0) return false
        insertar(Inscripcion(usuarioId, eventoId))
        descontarCupo(eventoId)
        return true
    }
}