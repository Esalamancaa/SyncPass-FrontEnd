package com.example.syncpass_ea2.model.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.syncpass_ea2.model.dao.EncuestaDao
import com.example.syncpass_ea2.model.dao.EventoDao
import com.example.syncpass_ea2.model.dao.InscripcionDao
import com.example.syncpass_ea2.model.dao.ProyectoDao
import com.example.syncpass_ea2.model.dao.RegistroAsistenciaDao
import com.example.syncpass_ea2.model.dao.UsuarioDao
import com.example.syncpass_ea2.model.entities.Encuesta
import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.Inscripcion
import com.example.syncpass_ea2.model.entities.Proyecto
import com.example.syncpass_ea2.model.entities.RegistroAsistencia
import com.example.syncpass_ea2.model.entities.Usuario

@Database(entities = [Proyecto::class, Evento::class, Usuario::class,
    RegistroAsistencia::class, Encuesta::class, Inscripcion::class], version = 1)

@TypeConverters(Converters::class)
abstract class AppDataBase : RoomDatabase() {

    abstract fun proyectoDao(): ProyectoDao
    abstract fun eventoDao(): EventoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun registroAsistenciaDao(): RegistroAsistenciaDao
    abstract fun encuestaDao(): EncuestaDao

    abstract fun inscripcionDao(): InscripcionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDataBase? = null

        fun obtenerBaseDeDatos(context: Context): AppDataBase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "syncpass_local_db"
                )
                    .addCallback(object : RoomDatabase.Callback() {

                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            db.execSQL(
                                """
                                INSERT INTO usuarios (id, nombre, correo, tipoUsuario, password)
                                VALUES ('admin-001','Administrador','admin@syncpass.cl','Docente','SyncPass123');
                                
                                INSERT INTO usuarios (id, nombre, correo, tipoUsuario, password)
                                VALUES ('monitor-001','Manuel','manuel@syncpass.cl','Asistente','SyncPass123')
                                """.trimIndent()
                            )
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}