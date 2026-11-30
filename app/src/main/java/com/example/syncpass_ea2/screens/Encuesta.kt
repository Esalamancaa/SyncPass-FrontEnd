package com.example.syncpass_ea2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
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
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Encuesta as EncuestaEntidad
import com.example.syncpass_ea2.navigation.AdministradorSesion
import kotlinx.coroutines.launch

@Composable
private fun FilaEstrellas(
    valoracion: Int,
    onCambioValoracion: (Int) -> Unit,
    maxEstrellas: Int = 5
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
                    imageVector = if (estrella <= valoracion)
                        Icons.Filled.Star
                    else
                        Icons.Outlined.Star,
                    contentDescription = "$estrella estrellas",
                    tint = if (estrella <= valoracion)
                        Color(0xFFFFC107)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Encuesta(
    navController: NavController,
    eventoId: String
) {
    val context = LocalContext.current
    val encuestaDao = remember {
        AppDataBase.obtenerBaseDeDatos(context).encuestaDao()
    }
    val scope = rememberCoroutineScope()

    var satisfaccion by remember { mutableIntStateOf(0) }
    var utilidad by remember { mutableIntStateOf(0) }
    var calidadAcceso by remember { mutableIntStateOf(0) }
    var recomendacion by remember { mutableIntStateOf(0) }

    var comentario by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }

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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                "¡Comparte tu opinión!",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                "¿Qué tan satisfecho estás con esta actividad?",
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = satisfaccion,
                onCambioValoracion = { satisfaccion = it }
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                "¿Qué tan útil fue el evento?",
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = utilidad,
                onCambioValoracion = { utilidad = it }
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                "¿Cómo calificarías el acceso al evento?",
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = calidadAcceso,
                onCambioValoracion = { calidadAcceso = it }
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                "¿Recomendarías esta actividad?",
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            FilaEstrellas(
                valoracion = recomendacion,
                onCambioValoracion = { recomendacion = it }
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                "¿Qué mejorarías de esta actividad?",
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = comentario,
                onValueChange = { comentario = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Escribe tus comentarios")
                },
                minLines = 3,
                maxLines = 5
            )

            if (mensajeError != null) {
                Text(
                    text = mensajeError!!,
                    color = Color.Red,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (
                        satisfaccion == 0 ||
                        utilidad == 0 ||
                        calidadAcceso == 0 ||
                        recomendacion == 0
                    ) {
                        mensajeError = "Responde todas las preguntas"
                        return@Button
                    }

                    scope.launch {
                        enviando = true

                        try {
                            val usuarioId =
                                AdministradorSesion(context).obtenerIdUsuario()

                            encuestaDao.insertar(
                                EncuestaEntidad(
                                    eventoId = eventoId,
                                    usuarioId = usuarioId,
                                    satisfaccion = satisfaccion,
                                    utilidad = utilidad,
                                    calidadAcceso = calidadAcceso,
                                    recomendacion = recomendacion,
                                    comentario = comentario
                                )
                            )

                            navController.navigate("RespuestaEncuesta")
                        } catch (e: Exception) {
                            mensajeError = "No se pudo guardar la encuesta"
                        } finally {
                            enviando = false
                        }
                    }
                },
                enabled = !enviando,
                modifier = Modifier.size(
                    width = 250.dp,
                    height = 50.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2B88C4),
                    contentColor = Color.White
                )
            ) {
                Text(if (enviando) "Guardando..." else "Enviar")
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}