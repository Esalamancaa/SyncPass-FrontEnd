package com.example.syncpass_ea2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaEventos(navController : NavController){
    val context = LocalContext.current
    val muestraEventos = remember{
        AppDataBase.obtenerBaseDeDatos(context).eventoDao().obtenerEventos()
    }
    val eventos by muestraEventos.collectAsState(initial = emptyList())
    val muestraProyectos = remember{
        AppDataBase.obtenerBaseDeDatos(context).proyectoDao().obtenerProyectos()
    }
    val proyectos by muestraProyectos.collectAsState(initial = emptyList())
    val nombresProyectos = remember(proyectos) { proyectos.associate { it.id to it.titulo } }

    val formatoFecha = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val formatoHora = remember { DateTimeFormatter.ofPattern("HH:MM") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "EVENTOS",
                        color = Color.White,
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2B88C4)
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {navController.navigate("FormularioEventos")},
                containerColor = Color(0xFF2B88C4),
                contentColor = Color.White,
                icon = {Icon(Icons.Filled.Add, "Nuevo evento")},
                text = {Text("NUEVO EVENTO", fontSize = 18.sp, fontWeight = FontWeight.Bold)}
            )
        }
    ) { innerPadding ->
        if(eventos.isEmpty()){
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Text(
                    text = "Aún no hay eventos. ¡Crea el primero!",
                    fontSize = 25.sp,
                    textAlign = TextAlign.Center
                )
            }
        }else{
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                items(eventos, key = {it.id}) { evento ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        border = BorderStroke(width = 1.dp, color = Color.Black)
                    ) {
                        Column(modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("AsistentesEvento/${evento.id}") }
                            .padding(16.dp)) {
                            Text(evento.nombre, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("Proyecto asociado: ${nombresProyectos[evento.proyectoId]}", fontSize = 18.sp)
                            Text("Dirección: ${evento.direccion}", fontSize = 18.sp)
                            Text("Fecha: ${evento.fecha} - ${evento.hora}", fontSize = 18.sp)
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