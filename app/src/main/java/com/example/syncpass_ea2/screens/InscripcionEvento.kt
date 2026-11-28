package com.example.syncpass_ea2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.syncpass_ea2.navigation.AdministradorSesion
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InscripcionEvento(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val flujoEventos = remember {
        AppDataBase.obtenerBaseDeDatos(context).eventoDao().obtenerProyectos()
    }
    val eventos by flujoEventos.collectAsState(initial = emptyList())
    val formatoFecha = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val formatoHora = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ELEGIR EVENTO",
                        color = Color.White,
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2B88C4)
                )
            )
        }
    ) { innerPadding ->
        if (eventos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Aún no hay eventos",
                    fontSize = 25.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                items(eventos, key = { it.id }) { evento ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    AdministradorSesion(context).guardarEventoActivo(evento.id)
                                    navController.navigate("PantallaCamara")
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        border = BorderStroke(width = 1.dp, color = Color.Black)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(evento.nombre, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text(evento.direccion, fontSize = 18.sp)
                            Text(
                                "${evento.fecha.format(formatoFecha)} · ${evento.hora.format(formatoHora)}",
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}