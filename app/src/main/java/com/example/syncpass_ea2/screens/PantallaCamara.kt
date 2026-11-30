package com.example.syncpass_ea2.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.RegistroAsistencia
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private val RADIO_METROS = 200f

@SuppressLint("MissingPermission")
private suspend fun obtenerUbicacion(context: Context): Location? =
    suspendCoroutine { cont ->
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
    }

private fun distanciaEnMetros(
    ubicacion: Location,
    evento: Evento
): Float {
    val resultado = FloatArray(1)

    Location.distanceBetween(
        ubicacion.latitude,
        ubicacion.longitude,
        evento.gpsLatitud,
        evento.gpsLongitud,
        resultado
    )

    return resultado[0]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCamara(navController: NavController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val baseDeDatos = remember {
        AppDataBase.obtenerBaseDeDatos(context)
    }

    val muestraEventos = remember {
        baseDeDatos.eventoDao().obtenerEventos()
    }

    val eventos by muestraEventos.collectAsState(initial = emptyList())

    val muestraProyectos = remember {
        baseDeDatos.proyectoDao().obtenerProyectos()
    }

    val proyectos by muestraProyectos.collectAsState(initial = emptyList())

    val nombresProyectos = remember(proyectos) {
        proyectos.associate { it.id to it.titulo }
    }

    val registroDao = remember {
        baseDeDatos.registroAsistenciaDao()
    }

    val formatoFecha = remember {
        DateTimeFormatter.ofPattern("dd/MM/yyyy")
    }

    val formatoHora = remember {
        DateTimeFormatter.ofPattern("HH:mm")
    }

    var evento by remember {
        mutableStateOf<Evento?>(null)
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        tienePermisoUbicacion = it
    }

    LaunchedEffect(Unit) {
        if (!tienePermisoUbicacion) {
            launcherUbicacion.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    val launcherEscaneo = rememberLauncherForActivityResult(
        ScanContract()
    ) { resultado ->

        val contenido = resultado.contents
            ?: return@rememberLauncherForActivityResult

        val eventoActual = evento

        if (eventoActual == null) {
            mensaje = "Primero seleccione un evento"
            return@rememberLauncherForActivityResult
        }

        if (!contenido.startsWith("usuario:")) {
            mensaje = "Código QR no válido"
            return@rememberLauncherForActivityResult
        }

        val usuarioId = contenido.removePrefix("usuario:")

        scope.launch {

            val inscripcionDao = baseDeDatos.inscripcionDao()
            val inscripcion = inscripcionDao.obtenerInscripcion(usuarioId, eventoActual.id.toString())

            if (inscripcion == null) {
                mensaje = "El usuario no está inscrito en este evento"
                return@launch
            }
            if (inscripcion.asistio) {
                mensaje = "La asistencia ya estaba registrada"
                return@launch
            }

            val ubicacion = if (tienePermisoUbicacion) {
                obtenerUbicacion(context)
            } else {
                null
            }

            val validado = ubicacion != null &&
                    distanciaEnMetros(ubicacion, eventoActual) <= RADIO_METROS

            registroDao.insertar(
                RegistroAsistencia(
                    eventoId = eventoActual.id,
                    usuarioId = usuarioId,
                    latitud = ubicacion?.latitude,
                    longitud = ubicacion?.longitude,
                    validado = validado
                )
            )

            mensaje = if (validado) {
                "Asistencia registrada correctamente"
            } else {
                "Fuera del radio del evento. Asistencia inválida"
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (evento == null) "SELECCIONAR EVENTO" else "ESCANEAR QR",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2B88C4)
                )
            )
        }
    ) { innerPadding ->

        if (evento == null) {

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
                        text = "Aún no hay eventos registrados.",
                        fontSize = 25.sp,
                        textAlign = TextAlign.Center
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {

                    items(eventos, key = { it.id }) { eventoItem ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 8.dp
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = Color.Black
                            )
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        evento = eventoItem
                                        mensaje = ""
                                    }
                                    .padding(16.dp)
                            ) {

                                Text(
                                    eventoItem.nombre,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    "Proyecto asociado: ${nombresProyectos[eventoItem.proyectoId]}",
                                    fontSize = 18.sp
                                )

                                Text(
                                    "Dirección: ${eventoItem.direccion}",
                                    fontSize = 18.sp
                                )

                                Text(
                                    "${eventoItem.fecha.format(formatoFecha)} - ${eventoItem.hora.format(formatoHora)}",
                                    fontSize = 18.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(8.dp),
                    border = BorderStroke(1.dp, Color.Black)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            evento!!.nombre,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Dirección: ${evento!!.direccion}",
                            fontSize = 18.sp
                        )

                        Text(
                            "${evento!!.fecha.format(formatoFecha)} - ${evento!!.hora.format(formatoHora)}",
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        val opciones = ScanOptions().apply {
                            setOrientationLocked(true)
                            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                        }

                        launcherEscaneo.launch(opciones)
                    },
                    modifier = Modifier.size(
                        width = 250.dp,
                        height = 55.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2B88C4),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCode,
                        contentDescription = "Escanear QR"
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        "ESCANEAR QR",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = mensaje,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedButton(
                    onClick = {
                        evento = null
                        mensaje = ""
                    },
                    modifier = Modifier.size(
                        width = 250.dp,
                        height = 50.dp
                    )
                ) {
                    Text(
                        "CAMBIAR EVENTO",
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}