package com.example.syncpass_ea2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.syncpass_ea2.navigation.AdministradorSesion
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncpass_ea2.model.database.AppDataBase
import kotlinx.coroutines.flow.flowOf
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisEventos(navController: NavController) {
    val context = LocalContext.current

    val administradorSesion = remember {
        AdministradorSesion(context)
    }

    var usuarioId by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        usuarioId = administradorSesion.obtenerIdUsuario()
    }

    val baseDatos = remember {
        AppDataBase.obtenerBaseDeDatos(context)
    }

    val eventos by remember(usuarioId) {
        usuarioId?.let { baseDatos.eventoDao().obtenerEventosInscritos(it) } ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    val proyectos by remember { baseDatos.proyectoDao().obtenerProyectos() }
        .collectAsState(initial = emptyList())

    val nombresProyectos = remember(proyectos) { proyectos.associate { it.id to it.titulo } }

    val formatoFecha = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val formatoHora = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("MIS EVENTOS", color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.Bold)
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
        if (eventos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No estás inscrito en ningún evento", fontSize = 25.sp, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                items(eventos, key = { it.id }) { evento ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = Color.Black),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        border = BorderStroke(width = 1.dp, color = Color.Black)
                    ) {
                        Column(modifier = Modifier
                            .fillMaxWidth()
                            .clickable{navController.navigate("MisEventosDetalles/${evento.id}")}
                            .padding(16.dp)) {
                            Text(evento.nombre, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("Proyecto asociado: ${nombresProyectos[evento.proyectoId]}", fontSize = 18.sp)
                            Text("Dirección: ${evento.direccion}", fontSize = 18.sp)
                            Text(
                                "${evento.fecha.format(formatoFecha)} - ${evento.hora.format(formatoHora)}",
                                fontSize = 18.sp,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }
}