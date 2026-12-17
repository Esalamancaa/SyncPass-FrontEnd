package com.example.syncpass_ea2.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncpass_ea2.navigation.AdministradorSesion
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import com.example.syncpass_ea2.network.sincronizarEventos
import com.example.syncpass_ea2.network.sincronizarInscripciones
import com.example.syncpass_ea2.network.sincronizarProyectos
import com.example.syncpass_ea2.network.sincronizarUsuarios
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuarios(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val usuarioDao = remember { AppDataBase.obtenerBaseDeDatos(context).usuarioDao() }

    val muestraUsuarios = remember { usuarioDao.obtenerUsuarios() }
    val usuarios by muestraUsuarios.collectAsState(initial = emptyList())

    var identificador by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        identificador = AdministradorSesion(context).obtenerIdUsuario()
    }

    LaunchedEffect(Unit) {
        try {
            withContext(Dispatchers.IO) {
                sincronizarUsuarios(context)
            }
            Log.d("SyncPass", "Datos descargados en GestionUsuarios")
        } catch (e: Exception) {
            Log.e("SyncPass", "Error al descargar datos", e)
            Toast.makeText(
                context,
                "No se pudieron descargar los datos: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }

    }

    val roles = listOf("Docente","Monitor","Asistente")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "USUARIOS",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            items(usuarios, key = {it.id}) {usuario ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    border = BorderStroke(width = 1.dp, color = Color.Black)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(usuario.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(usuario.correo, fontSize = 16.sp)
                        }

                        if(usuario.id == identificador){
                            Text("${usuario.tipoUsuario} (TÚ)", fontSize = 20.sp)
                        }else{
                            var menuAbierto by remember { mutableStateOf(false) }
                            Box{
                                OutlinedButton(
                                    onClick = {menuAbierto = true},
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(usuario.tipoUsuario, fontSize = 18.sp)
                                }
                                DropdownMenu(
                                    expanded = menuAbierto,
                                    onDismissRequest = { menuAbierto = false }
                                ) {
                                    roles.forEach { rol ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(rol)
                                            },
                                            onClick = {
                                                menuAbierto = false

                                                scope.launch {
                                                    usuarioDao.actualizarRol(usuario.id, rol)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}