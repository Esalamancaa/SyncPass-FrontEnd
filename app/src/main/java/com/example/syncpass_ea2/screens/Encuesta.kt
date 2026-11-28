package com.example.syncpass_ea2.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.example.syncpass_ea2.model.entities.Encuesta as EncuestaEntidad
import com.example.syncpass_ea2.navigation.AdministradorSesion
import kotlinx.coroutines.launch

@Composable
private fun FilaEstrellas(
    valoracion: Int,
    onCambioValoracion: (Int) -> Unit,
    maxEstrellas: Int
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (estrella in 1..maxEstrellas) {
            IconButton(
                onClick = { onCambioValoracion(estrella) }
            ) {
                Icon(
                    imageVector = if (estrella <= valoracion) {
                        Icons.Filled.Star
                    } else {
                        Icons.Outlined.Star
                    },
                    contentDescription = "$estrella de $maxEstrellas estrellas",
                    tint = if (estrella <= valoracion) {
                        Color.Black
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Encuesta(
    navController: NavController,
    maxEstrellas: Int = 5
) {
    val context = LocalContext.current
    val encuestaDao = remember { AppDataBase.obtenerBaseDeDatos(context).encuestaDao() }
    val scope = rememberCoroutineScope()

    val eventoId = "SIN_EVENTO"

    var satisfaccion by remember { mutableStateOf(0) }
    var calidadAcceso by remember { mutableStateOf(0) }
    var recomendacion by remember { mutableStateOf(0) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    Scaffold(

        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ENCUESTA",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            Text(
                text = "¡Comparte tu opinión con nosotros para seguir mejorando!",
                modifier = Modifier.fillMaxWidth(),
                color = Color.Black,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "¿Qué tal estuvo el evento?",
                modifier = Modifier.fillMaxWidth(),
                color = Color.Black,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = satisfaccion,
                onCambioValoracion = { satisfaccion = it },
                maxEstrellas = maxEstrellas
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Calidad del acceso al evento",
                modifier = Modifier.fillMaxWidth(),
                color = Color.Black,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = calidadAcceso,
                onCambioValoracion = { calidadAcceso = it },
                maxEstrellas = maxEstrellas
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "¿Qué tan probable es que lo recomiendes a amigos/familiares?",
                modifier = Modifier.fillMaxWidth(),
                color = Color.Black,
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = recomendacion,
                onCambioValoracion = { recomendacion = it },
                maxEstrellas = maxEstrellas
            )

            if (mensajeError != null) {
                Text(
                    text = mensajeError!!,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(15.dp))
            }

            Button(
                onClick = {
                    if (satisfaccion == 0 || calidadAcceso == 0 || recomendacion == 0) {
                        mensajeError = "Responda las tres preguntas"
                        return@Button
                    }

                    scope.launch {
                        val usuarioId = AdministradorSesion(context).obtenerIdUsuario()
                        encuestaDao.insertar(
                            EncuestaEntidad(
                                eventoId = eventoId,
                                usuarioId = usuarioId,
                                satisfaccion = satisfaccion,
                                calidadAcceso = calidadAcceso,
                                recomendacion = recomendacion
                            )
                        )
                        navController.navigate(route = "RespuestaEncuesta")
                    }
                },
                modifier = Modifier.size(width = 250.dp, height = 50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2B88C4),
                    contentColor = Color.White
                )
            ){
                Text("Enviar")
            }
        }
    }
}