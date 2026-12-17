package com.example.syncpass_ea2.screens

import android.database.sqlite.SQLiteConstraintException
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.example.syncpass_ea2.navigation.AdministradorSesion
import com.example.syncpass_ea2.network.sincronizarEventos
import com.example.syncpass_ea2.network.sincronizarInscripciones
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallesEvento(navController: NavController, eventoId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val baseDatos = remember {
        AppDataBase.obtenerBaseDeDatos(context)
    }

    val muestraEventos = remember {
        baseDatos.eventoDao().obtenerEventos()
    }

    val eventos by muestraEventos.collectAsState(initial = emptyList())

    val evento = eventos.firstOrNull {
        it.id.toString() == eventoId
    }

    val formatoFecha = remember {
        DateTimeFormatter.ofPattern("dd/MM/yyyy")
    }

    val formatoHora = remember {
        DateTimeFormatter.ofPattern("HH:mm")
    }

    val administradorSesion = remember {
        AdministradorSesion(context)
    }

    var usuarioId by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        usuarioId = administradorSesion.obtenerIdUsuario()
    }

    LaunchedEffect(eventoId) {
        try {
            sincronizarInscripciones(context)
            sincronizarEventos(context)
        } catch (e: Exception) {
            Log.e("SyncPass", "Sin conexión, se muestran datos locales", e)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("DETALLES", color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF2B88C4))
            )
        }
    ) { innerPadding ->
        if (evento == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Evento no encontrado", fontSize = 25.sp, textAlign = TextAlign.Center)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(evento.nombre, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Dirección: ${evento.direccion}", fontSize = 18.sp)
                    Text("${evento.fecha.format(formatoFecha)} - ${evento.hora.format(formatoHora)}", fontSize = 18.sp)
                    Text("Cupos disponibles: ${evento.cupos}", fontSize = 18.sp)
                }

                MapaUbicacion(
                    latitud = evento.gpsLatitud,
                    longitud = evento.gpsLongitud,
                    styleUrl = "https://api.maptiler.com/maps/streets-v4/style.json?key=0RJHnBQagQn0wO4LpD96",
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )

                Button(
                    onClick = {
                        val id = usuarioId
                        if (id == null) {
                            Toast.makeText(context, "No se pudo identificar al usuario", Toast.LENGTH_SHORT).show()
                        } else {
                            scope.launch {
                                var inscrito = false
                                val mensaje = try {
                                    if (baseDatos.inscripcionDao().inscribir(id, eventoId)) {
                                        inscrito = true
                                        "Inscripción exitosa"
                                    } else {
                                        "No quedan cupos"
                                    }
                                } catch (e: SQLiteConstraintException) {
                                    "Ya estás inscrito en este evento"
                                }
                                Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()

                                if (inscrito) {
                                    try {
                                        sincronizarInscripciones(context)
                                        Log.d("SyncPass", "Inscripción sincronizada con el servidor")
                                    } catch (e: Exception) {
                                        Log.e("SyncPass", "Guardada local, error al subir al servidor", e)
                                        Toast.makeText(
                                            context,
                                            "Guardada local, pero falló la subida: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                                    navController.navigate("HomeAsistente") {
                                        popUpTo("HomeAsistente") { inclusive = true }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2B88C4))
                ) {
                    Text("Inscribirme", fontSize = 20.sp)
                }
            }
        }
    }
}