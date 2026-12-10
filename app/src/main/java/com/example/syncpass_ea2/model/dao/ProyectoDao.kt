package com.example.syncpass_ea2.model.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.syncpass_ea2.model.entities.Proyecto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProyectoDao {
    @Insert
    suspend fun insertarProyecto(proyectoEntity: Proyecto)

    @Query("SELECT * FROM proyectos ORDER BY fechaInicio")
    fun obtenerProyectos(): Flow<List<Proyecto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(proyectos: List<Proyecto>)

    @Query("SELECT * FROM proyectos WHERE sincronizado = 0")
    suspend fun obtenerPendientes(): List<Proyecto>

    @Query("UPDATE proyectos SET sincronizado = 1 WHERE id IN (:ids)")
    suspend fun marcarSincronizados(ids: List<String>)
}