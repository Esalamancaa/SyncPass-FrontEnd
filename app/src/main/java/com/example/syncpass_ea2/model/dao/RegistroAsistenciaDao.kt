package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.syncpass_ea2.model.entities.RegistroAsistencia

@Dao
interface RegistroAsistenciaDao {
    @Insert
    suspend fun insertar(registro: RegistroAsistencia)

    @Query("SELECT * FROM registro_asistencia WHERE estadoSync = 0")
    suspend fun pendientes(): List<RegistroAsistencia>

    @Query("UPDATE registro_asistencia SET estadoSync = 1 WHERE id IN (:ids)")
    suspend fun marcarSincronizados(ids: List<String>)
}