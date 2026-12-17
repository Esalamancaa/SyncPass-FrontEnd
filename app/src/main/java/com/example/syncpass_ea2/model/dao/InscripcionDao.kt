package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.syncpass_ea2.model.entities.Inscripcion
import com.example.syncpass_ea2.model.entities.Usuario
import kotlinx.coroutines.flow.Flow

@Dao
interface InscripcionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(inscripcion: Inscripcion)

    @Query("SELECT COUNT(*) FROM incripciones WHERE eventoId = :eventoId")
    suspend fun contarInscritos(eventoId: String): Int

    @Query("SELECT COUNT(*) FROM incripciones WHERE eventoId = :eventoId AND asistio = 1")
    suspend fun contarAsistencias(eventoId: String): Int

    @Query("SELECT u.* FROM usuarios u INNER JOIN incripciones i ON u.id = i.usuarioId WHERE i.eventoId = :eventoId")
    suspend fun usuariosDeEvento(eventoId: String): List<Usuario>

    @Query("SELECT cupos FROM eventos WHERE id = :eventoId")
    suspend fun obtenerCupos(eventoId: String): Int?

    @Query("UPDATE eventos SET cupos = cupos - 1 WHERE id = :eventoId")
    suspend fun descontarCupo(eventoId: String)

    @Query("SELECT * FROM incripciones WHERE usuarioId = :usuarioId AND eventoId = :eventoId")
    suspend fun obtenerInscripcion(usuarioId: String, eventoId: String): Inscripcion?

    @Query("SELECT * FROM incripciones WHERE eventoId = :eventoId AND asistio = 1")
    fun observarAsistentesPorEvento(eventoId: String): Flow<List<Inscripcion>>

    @Transaction
    suspend fun inscribir(usuarioId: String, eventoId: String): Boolean {
        val cupos = obtenerCupos(eventoId) ?: return false
        if (cupos <= 0) return false
        try {
            insertar(Inscripcion(usuarioId = usuarioId, eventoId = eventoId))
        } catch (e: Exception) {
            return false
        }
        descontarCupo(eventoId)
        return true
    }

    @Query("SELECT * FROM incripciones WHERE sincronizado = 0")
    suspend fun inscripcionesPendientes(): List<Inscripcion>

    @Query("UPDATE incripciones SET sincronizado = 1 WHERE usuarioId || '_' || eventoId IN (:ids)")
    suspend fun marcarInscripcionesSincronizadas(ids: List<String>)

    @Query("""
        UPDATE incripciones
        SET asistio = 1, actualizado = :ahora, sincronizado = 0
        WHERE usuarioId = :usuarioId AND eventoId = :eventoId AND asistio = 0
    """)
    suspend fun marcarAsistencia(usuarioId: String, eventoId: String, ahora: Long): Int

    @Transaction
    suspend fun marcarAsistenciaSiInscrito(usuarioId: String, eventoId: String): Boolean {
        val insc = obtenerInscripcion(usuarioId, eventoId) ?: return false
        if (insc.asistio) return false
        marcarAsistencia(usuarioId, eventoId, System.currentTimeMillis())
        return true
    }

    @Query("""
        UPDATE incripciones
        SET asistio = :asistio, fechaInscripcion = :fechaInscripcion,
            actualizado = :actualizado, sincronizado = 1
        WHERE usuarioId = :usuarioId AND eventoId = :eventoId
          AND actualizado <= :actualizado
    """)
    suspend fun actualizarDesdeServidor(
        usuarioId: String,
        eventoId: String,
        asistio: Boolean,
        fechaInscripcion: Long,
        actualizado: Long
    ): Int

    @Query("""
        INSERT OR IGNORE INTO incripciones
            (usuarioId, eventoId, asistio, fechaInscripcion, actualizado, sincronizado)
        SELECT :usuarioId, :eventoId, :asistio, :fechaInscripcion, :actualizado, 1
        WHERE EXISTS (SELECT 1 FROM usuarios WHERE id = :usuarioId)
          AND EXISTS (SELECT 1 FROM eventos WHERE id = :eventoId)
    """)
    suspend fun insertarDesdeServidor(
        usuarioId: String,
        eventoId: String,
        asistio: Boolean,
        fechaInscripcion: Long,
        actualizado: Long
    )
}