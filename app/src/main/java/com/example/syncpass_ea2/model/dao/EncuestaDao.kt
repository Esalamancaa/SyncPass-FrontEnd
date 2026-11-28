package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.syncpass_ea2.model.entities.Encuesta

@Dao
interface EncuestaDao {
    @Insert
    suspend fun insertar(encuesta: Encuesta)

    @Query("SELECT * FROM encuestas WHERE estadoSync = 0")
    suspend fun pendientes(): List<Encuesta>

    @Query("UPDATE encuestas SET estadoSync = 1 WHERE id IN (:ids)")
    suspend fun marcarSincronizados(ids: List<String>)
}