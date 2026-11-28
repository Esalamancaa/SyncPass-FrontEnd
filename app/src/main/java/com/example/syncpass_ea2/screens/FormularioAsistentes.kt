package com.example.syncpass_ea2.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.syncpass_ea2.model.database.AppDataBase
import com.example.syncpass_ea2.model.entities.Asistente
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioAsistentes(navController: NavController){

    var idAsistente by remember() { mutableStateOf("") }
    var tipoAsistente by remember() { mutableStateOf("") }
    var estadoInscripcion by remember() { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val asistenteDao = remember { AppDataBase.obtenerBaseDeDatos(context).asistenteDao() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "NUEVO ASISTENTE",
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
                value = idAsistente,
                onValueChange = {idAsistente = it},
                label = { Text("Identificacion asistente") }
            )
            OutlinedTextField(
                value = tipoAsistente,
                onValueChange = {tipoAsistente = it},
                label = { Text("Tipo de asistente") }
            )
            OutlinedTextField(
                value = estadoInscripcion,
                onValueChange = {estadoInscripcion = it},
                label = { Text("Estado de la inscripción") }
            )

            if (mensajeError != null) {
                Text(text = mensajeError!!, color = Color.Red, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if(idAsistente.isBlank() || tipoAsistente.isBlank() || estadoInscripcion.isBlank()){
                        mensajeError = "Complete todos los campos"
                        return@Button
                    }

                    scope.launch {
                        try {
                            asistenteDao.insertarAsistente(
                                Asistente(
                                    id = idAsistente.trim(),
                                    tipoParticipante = tipoAsistente.trim(),
                                    estadoInscripcion = estadoInscripcion.trim()
                                )
                            )
                            navController.popBackStack()
                        } catch (e: Exception) {
                            mensajeError = "Ya existe un asistente con ese identificador"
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