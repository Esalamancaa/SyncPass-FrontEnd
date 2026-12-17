package com.example.syncpass_ea2.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.Proyecto
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.syncpass_ea2.network.sincronizarEventos
import com.example.syncpass_ea2.network.sincronizarProyectos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioEventos(navController: NavController){

    val context = LocalContext.current
    val baseDeDatos = remember { AppDataBase.obtenerBaseDeDatos(context) }
    val proyectos by baseDeDatos.proyectoDao().obtenerProyectos().collectAsState(initial = emptyList())

    var proyectoSeleccionado by remember { mutableStateOf<Proyecto?>(null) }
    var mostrarProyectos by remember { mutableStateOf(false) }
    var nombreEvento by remember() { mutableStateOf("") }
    var cuposMaximos by remember() { mutableStateOf("") }
    var direccion by remember() { mutableStateOf("") }
    var gpsLatitud by remember { mutableStateOf("") }
    var gpsLongitud by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    var fechaEvento by remember { mutableStateOf("") }
    val seleccionFecha = rememberDatePickerState()
    var mostrarSeleccionFecha by remember { mutableStateOf(false) }

    var horaEvento by remember { mutableStateOf("") }
    val seleccionHora = rememberTimePickerState(initialHour = 12, initialMinute = 0)
    var mostrarSeleccionHora by remember { mutableStateOf(false) }
    var mostrarmapa by remember { mutableStateOf(false) }

    if (mostrarSeleccionFecha) {
        DatePickerDialog(
            onDismissRequest = { mostrarSeleccionFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    seleccionFecha.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        fechaEvento = sdf.format(Date(millis))
                    }
                    mostrarSeleccionFecha = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSeleccionFecha = false }) {
                    Text("Cancelar")
                }
            }
        )
        {
            DatePicker(state = seleccionFecha)
        }
    }

    if (mostrarSeleccionHora) {
        AlertDialog(
            onDismissRequest = { mostrarSeleccionHora = false },
            confirmButton = {
                TextButton(onClick = {
                    horaEvento = String.format(Locale.getDefault(), "%02d:%02d", seleccionHora.hour, seleccionHora.minute)
                    mostrarSeleccionHora = false
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSeleccionHora = false }) {
                    Text("Cancelar")
                }
            },
            text = {
                TimePicker(state = seleccionHora)
            }
        )
    }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Nuevo eventos",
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
            Box {
                OutlinedTextField(
                    value = proyectoSeleccionado?.titulo ?: "",
                    onValueChange = {},
                    label = { Text("Proyecto Asociado") },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .clickable { mostrarProyectos = true }
                )
                DropdownMenu (
                    expanded = mostrarProyectos,
                    onDismissRequest = { mostrarProyectos = false }
                ) {
                    proyectos.forEach { proyecto ->
                        DropdownMenuItem(
                            text = { Text(proyecto.titulo) },
                            onClick = {
                                proyectoSeleccionado = proyecto
                                mostrarProyectos = false
                            }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = nombreEvento,
                onValueChange = {nombreEvento = it},
                label = { Text("Nombre del evento") }
            )
            OutlinedTextField(
                value = fechaEvento,
                onValueChange = {},
                label = {Text("Fecha del evento")},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .clickable{mostrarSeleccionFecha = true}
            )
            OutlinedTextField(
                value = horaEvento,
                onValueChange = {},
                label = {Text("Hora del evento")},
                readOnly = true,
                enabled = false,
                modifier = Modifier
                    .clickable{mostrarSeleccionHora = true}
            )
            OutlinedTextField(
                value = cuposMaximos,
                onValueChange = {cuposMaximos = it},
                label = { Text("Cupos máximos") }
            )
            OutlinedTextField(
                value = direccion,
                onValueChange = {direccion = it},
                label = { Text("Dirección") }
            )
            Button(
                onClick = { mostrarmapa = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2B88C4)
                )
            ) {
                Text("Seleccionar ubicación en el mapa")
            }

            if (mostrarmapa) {
                Dialog(
                    onDismissRequest = {mostrarmapa = false},
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SeleccionarUbicacion(
                                latitudInicial = gpsLatitud.toDoubleOrNull() ?: -33.51797424619235,
                                longitudInicial = gpsLongitud.toDoubleOrNull() ?: -70.60208992066939,
                                styleUrl = "https://api.maptiler.com/maps/streets-v4/style.json?key=0RJHnBQagQn0wO4LpD96",
                                onConfirmar = { lat, lon ->
                                    gpsLatitud = lat.toString()
                                    gpsLongitud = lon.toString()
                                    mostrarmapa = false
                                }
                            )
                        }
                    }
                }

            }

            if (mensajeError != null) {
                Text(text = mensajeError!!, color = Color.Red, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    val proyecto = proyectoSeleccionado
                    val cupos = cuposMaximos.trim().toIntOrNull()
                    val latitud = gpsLatitud.trim().replace(',','.').toDoubleOrNull()
                    val longitud = gpsLongitud.trim().replace(',','.').toDoubleOrNull()

                    when {
                        proyecto == null ->
                            mensajeError = "Seleccione un proyecto (cree uno primero si no hay)"
                        nombreEvento.isBlank() || direccion.isBlank() ||
                                fechaEvento.isBlank() || horaEvento.isBlank() ->
                            mensajeError = "Complete todos los campos"
                        cupos == null || cupos <= 0 ->
                            mensajeError = "Los cupos deben ser un número mayor a ceo"
                        latitud == null || longitud == null ->
                            mensajeError = "Latitud y/o longitud no válidas"
                        else -> {
                            val dia = LocalDate.parse(
                                fechaEvento, DateTimeFormatter.ofPattern("dd/MM/yyyy")
                            )

                            val appContext = context.applicationContext

                            scope.launch {
                                baseDeDatos.eventoDao().insertarEvento(
                                    Evento(
                                        proyectoId = proyecto.id,
                                        nombre = nombreEvento.trim(),
                                        fecha = dia.atStartOfDay(),
                                        hora = dia.atTime(LocalTime.parse(horaEvento)),
                                        cupos = cupos,
                                        direccion = direccion.trim(),
                                        gpsLatitud = latitud,
                                        gpsLongitud = longitud
                                    )
                                )
                                CoroutineScope(Dispatchers.IO).launch {
                                    try {
                                        sincronizarProyectos(appContext)
                                        sincronizarEventos(appContext)
                                    }catch (e: Exception){
                                        Log.e("SyncPass", "Queda pendiente de sincronizar", e)
                                    }
                                }
                                navController.popBackStack()
                            }
                        }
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