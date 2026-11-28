package com.example.syncpass_ea2.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Evento
import com.example.syncpass_ea2.model.entities.RegistroAsistencia
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch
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

private fun distanciaEnMetros(ubicacion: Location, evento: Evento): Float{
    val resultado = FloatArray(1)
    Location.distanceBetween(
        ubicacion.latitude, ubicacion.longitude,
        evento.gpsLatitud, evento.gpsLongitud,
        resultado
    )
    return resultado[0]
}

@Composable
fun PantallaCamara(navController: NavController){
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val baseDeDatos = remember { AppDataBase.obtenerBaseDeDatos(context) }
    val registroDao = remember {
        AppDataBase.obtenerBaseDeDatos(context).registroAsistenciaDao()
    }
    var evento by remember { mutableStateOf<Evento?>(null) }
    var mensaje by remember { mutableStateOf("") }

    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcherUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {tienePermisoUbicacion = it }

    LaunchedEffect(Unit) {
        if(!tienePermisoUbicacion){
            launcherUbicacion.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val launcherEscaneo = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        val contenido = resultado.contents ?: return@rememberLauncherForActivityResult

        val eventoActual = evento
        if(eventoActual == null){
            mensaje = "Primero elija un evento"
            return@rememberLauncherForActivityResult
        }

        if(!contenido.startsWith("usuario:")){
            mensaje = "Código QR no válido"
            return@rememberLauncherForActivityResult
        }

        val usuarioId = contenido.removePrefix("usuario:")

        scope.launch {
            val ubicacion = if(tienePermisoUbicacion) obtenerUbicacion(context) else null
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
            mensaje = if(validado){
                "Asistencia registrada"
            }else{
                "Fuera de radio del evento"
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = evento?.let { "Evento: ${it.nombre}"} ?: "Ningún evento elegido",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { launcherEscaneo.launch(ScanOptions()) },
            modifier = Modifier.size(width = 250.dp, height = 50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2B88C4),
                contentColor = Color.White
            )
        ) {
            Text("Escanear QR", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = mensaje,
            fontSize = 25.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = { navController.navigate("SeleccionEvento") },
            modifier = Modifier.size(width = 250.dp, height = 50.dp)
        ) {
            Text("Cambiar evento", fontSize = 20.sp)
        }
    }
}