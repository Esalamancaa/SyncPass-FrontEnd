package com.example.syncpass_ea2.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncpass_ea2.model.entities.Evento
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.syncpass_ea2.network.sincronizarEventos
import com.example.syncpass_ea2.network.sincronizarInscripciones
import com.example.syncpass_ea2.network.sincronizarProyectos
import com.example.syncpass_ea2.network.sincronizarUsuarios
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistentesEvento(navController: NavController, eventoId: String) {
    val context = LocalContext.current
    val baseDeDatos = remember { AppDataBase.obtenerBaseDeDatos(context) }

    val flujoRegistros = remember(eventoId) {
        baseDeDatos.inscripcionDao().observarAsistentesPorEvento(eventoId)
    }
    val registros by flujoRegistros.collectAsState(initial = emptyList())

    val asistentes = remember(registros) {
        registros.distinctBy { it.usuarioId }
    }

    val flujoUsuarios = remember { baseDeDatos.usuarioDao().obtenerUsuarios() }
    val usuarios by flujoUsuarios.collectAsState(initial = emptyList())
    val nombres = remember(usuarios) { usuarios.associate { it.id to it.nombre } }

    var evento by remember { mutableStateOf<Evento?>(null) }

    LaunchedEffect(eventoId) {
        evento = baseDeDatos.eventoDao().obtenerPorId(eventoId)
    }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) {
                sincronizarProyectos(context)
                sincronizarEventos(context)
                sincronizarUsuarios(context)
                sincronizarInscripciones(context)
            }
            Log.d("SyncPass", "Datos refrescados en AsistentesEvento")
        } catch (e: Exception) {
            Log.e("SyncPass", "Error al refrescar en AsistentesEvento", e)
        }
    }

    val formatoHora = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ASISTENTES",
                        color = Color.White,
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2B88C4)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "${evento?.nombre ?: "Evento"} · ${asistentes.size} asistentes",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                color = Color.Black,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            if (asistentes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay asistentes registrados",
                        fontSize = 25.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    items(asistentes, key = { it.usuarioId }) { inscripcion ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.LightGray,
                                contentColor = Color.Black
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            border = BorderStroke(width = 1.dp, color = Color.Black)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    nombres[inscripcion.usuarioId] ?: "Usuario desconocido",
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(

                                    Instant.ofEpochMilli(inscripcion.actualizado)
                                        .atZone(ZoneId.systemDefault())
                                        .format(formatoHora),
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}