package com.example.syncpass_ea2.screens

import android.util.Log
import android.widget.Space
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Proyecto
import com.example.syncpass_ea2.navigation.AdministradorSesion
import com.example.syncpass_ea2.network.sincronizarProyectos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioProyectos(navController: NavController){

    var titulo by remember() { mutableStateOf("") }
    var descripcion by remember() { mutableStateOf("") }
    var areaTematica by remember() { mutableStateOf("") }
    var unidadVecinal by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val proyectoDao = remember { AppDataBase.obtenerBaseDeDatos(context).proyectoDao() }

    var fechaInicio by remember { mutableStateOf("") }
    val seleccionFechaInicio = rememberDatePickerState()
    var mostrarSeleccionInicio by remember { mutableStateOf(false) }

    var fechaTermino by remember { mutableStateOf("") }
    val seleccionFechaTermino = rememberDatePickerState()
    var mostrarSeleccionTermino by remember { mutableStateOf(false) }

    if (mostrarSeleccionInicio) {
        DatePickerDialog(
            onDismissRequest = { mostrarSeleccionInicio = false },
            confirmButton = {
                TextButton(onClick = {
                    seleccionFechaInicio.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        fechaInicio = sdf.format(Date(millis))
                    }
                    mostrarSeleccionInicio = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSeleccionInicio = false }) {
                    Text("Cancelar")
                }
            }
        )
        {
            DatePicker(state = seleccionFechaInicio)
        }
    }

    if (mostrarSeleccionTermino) {
        DatePickerDialog(
            onDismissRequest = { mostrarSeleccionTermino = false },
            confirmButton = {
                TextButton(onClick = {
                    seleccionFechaTermino.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        fechaTermino = sdf.format(Date(millis))
                    }
                    mostrarSeleccionTermino = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSeleccionTermino = false }) {
                    Text("Cancelar")
                }
            }
        )
        {
            DatePicker(state = seleccionFechaTermino)
        }
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Nuevo proyecto",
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
    ) {innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
            ,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = {titulo = it},
                label = { Text("Titulo") }
            )
            OutlinedTextField(
                value = descripcion,
                onValueChange = {descripcion = it},
                label = { Text("Descripción") }
            )
            OutlinedTextField(
                value = areaTematica,
                onValueChange = {areaTematica = it},
                label = { Text("Area temática") }
            )
            OutlinedTextField(
                value = unidadVecinal,
                onValueChange = {unidadVecinal = it},
                label = { Text("Unidad vecinal") }
            )
            OutlinedTextField(
                value = fechaInicio,
                onValueChange = {},
                label = {Text("Fecha de inicio")},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .clickable{mostrarSeleccionInicio = true}
            )
            OutlinedTextField(
                value = fechaTermino,
                onValueChange = {},
                label = {Text("Fecha de termino")},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .clickable{mostrarSeleccionTermino = true}
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Proyecto activo")
                Switch(checked = estado, onCheckedChange = { estado = it })
            }

            if (mensajeError != null) {
                Text(text = mensajeError!!, color = Color.Red, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if(titulo.isBlank() || descripcion.isBlank() || areaTematica.isBlank() ||
                        unidadVecinal.isBlank() || fechaInicio.isBlank() || fechaTermino.isBlank()){
                        mensajeError = "Complete todos los campos"
                        return@Button
                    }

                    val formato = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    val inicio = LocalDate.parse(fechaInicio,formato).atStartOfDay()
                    val termino = LocalDate.parse(fechaTermino, formato).atStartOfDay()

                    if(termino.isBefore(inicio)){
                        mensajeError = "La fecha de término no puede ser anterior al inicio"
                        return@Button
                    }

                    scope.launch {
                        val encargado = AdministradorSesion(context).obtenerNombreUsuario()
                        proyectoDao.insertarProyecto(
                            Proyecto(
                                titulo = titulo.trim(),
                                descripcion = descripcion.trim(),
                                areaTematica = areaTematica.trim(),
                                unidadVecinal = unidadVecinal.trim(),
                                encargado = encargado,
                                fechaInicio = inicio,
                                fechaTermino = termino,
                                estado = estado
                            )
                        )
                        try {
                            sincronizarProyectos(context)
                        } catch (e: Exception) {
                            Log.e("SyncPass", "Sin conexión, queda pendiente", e)
                        }
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.size(width = 250.dp, height = 50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2B88C4),
                    contentColor = Color.White
                )
            ){
                Text("Registrar")
            }
        }
    }
}