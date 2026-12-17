package com.example.syncpass_ea2.model.dao

import com.example.syncpass_ea2.model.entities.Usuario
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface UsuarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registrarUsuario(user: Usuario)

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND password = :password LIMIT 1")
    suspend fun login(correo: String, password: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarCorreo(correo: String): Usuario?

    @Query("SELECT * FROM usuarios")
    fun obtenerUsuarios(): kotlinx.coroutines.flow.Flow<List<Usuario>>

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: String): Usuario?

    @Query("UPDATE usuarios SET tipoUsuario =:rol WHERE id = :id")
    suspend fun actualizarRol(id: String, rol: String)

    @Upsert
    suspend fun insertarTodos(usuarios: List<Usuario>)

    @Query("SELECT * FROM usuarios")
    suspend fun obtenerTodosLista(): List<Usuario>
}
