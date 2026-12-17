package com.example.syncpass_ea2.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.syncpass_ea2.model.database.AppDataBase
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.syncpass_ea2.screens.AsistentesEvento
import com.example.syncpass_ea2.screens.DetallesEvento
import com.example.syncpass_ea2.screens.Encuesta
import com.example.syncpass_ea2.screens.EventosAsistente
import com.example.syncpass_ea2.screens.HomeAsistente
import com.example.syncpass_ea2.screens.HomeDocente
import com.example.syncpass_ea2.screens.HomeMonitor
import com.example.syncpass_ea2.screens.PantallaEventos
import com.example.syncpass_ea2.screens.PantallaInformes
import com.example.syncpass_ea2.screens.PantallaProyectos
import com.example.syncpass_ea2.screens.PantallaQR
import com.example.syncpass_ea2.screens.PantallaRegistro
import com.example.syncpass_ea2.screens.PantallaRegistros
import com.example.syncpass_ea2.screens.RegistrosMonitor
import com.example.syncpass_ea2.screens.RespuestaEncuesta
import com.example.syncpass_ea2.screens.FormularioEventos
import com.example.syncpass_ea2.screens.FormularioProyectos
import com.example.syncpass_ea2.screens.GestionUsuarios
import com.example.syncpass_ea2.screens.InscripcionEvento
import com.example.syncpass_ea2.screens.MisEventos
import com.example.syncpass_ea2.screens.MisEventosDetalles
import com.example.syncpass_ea2.screens.PantallaCamara
import com.example.syncpass_ea2.screens.PantallaPerfil
import com.example.syncpass_ea2.screens.pantallaLogin

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    var rutaHome by remember { mutableStateOf<String?>(null) }

    val mostrarNavbar = rutaActual in listOf(
        "Encuesta",
        "EventosAsistente",
        "FormularioEventos",
        "FormularioProyectos",
        "HomeAsistente",
        "HomeDocente",
        "HomeMonitor",
        "PantallaCamara",
        "PantallaEventos",
        "PantallaInformes",
        "PantallaProyectos",
        "PantallaQR",
        "PantallaRegistros",
        "RegistrosMonitor",
        "RespuestaEncuesta",
        "AsistentesEvento",
        "InscripcionEvento",
        "DetallesEvento",
        "MisEventos",
        "PantallaPerfil"
    )

    val context = LocalContext.current
    val administradorSesion = remember { AdministradorSesion(context) }
    var rutaInicial by remember { mutableStateOf<String?>(null) }
    var rolUsuario by remember { mutableStateOf<String?>(null)

    }


    LaunchedEffect(rutaActual) {
        if (administradorSesion.haySesionActiva()) {
            rolUsuario = administradorSesion.obtenerRolUsuario()

            rutaHome = when (rolUsuario?.trim()) {
                "Asistente" -> "HomeAsistente"
                "Coordinador" -> "HomeCoordinador"
                "Monitor" -> "HomeMonitor"
                else -> null
            }

            if (rutaInicial == null) {
                rutaInicial = rutaHome ?: "InicioSesion"
            }
        } else {
            rolUsuario = null
            rutaHome = null

            if (rutaInicial == null) {
                rutaInicial = "InicioSesion"
            }
        }
    }

    val destino: String? = rutaInicial

    if(destino != null) {
        Scaffold(
            bottomBar = {
                if (mostrarNavbar) {
                    when (rolUsuario) {
                        "Monitor" -> BarraNavMonitor(
                            navController = navController,
                            rutaActual = rutaActual.orEmpty(),
                            rutaHome = "HomeMonitor"
                        )

                        "Docente" -> BarraNavDocente(
                            navController = navController,
                            rutaActual = rutaActual.orEmpty(),
                            rutaHome = "HomeDocente"
                        )

                        "Asistente" -> BarraNavAsistente(
                            navController = navController,
                            rutaActual = rutaActual.orEmpty(),
                            rutaHome = "HomeAsistente"
                        )
                    }
                }
            }
        ) { paddingValues ->

            NavHost(
                navController = navController,
                startDestination = destino,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable("InicioSesion") {
                    val context = LocalContext.current
                    val database = AppDataBase.obtenerBaseDeDatos(context)

                    pantallaLogin(
                        navController = navController,
                        usuarioDao = database.usuarioDao()
                    )
                }

                composable("HomeAsistente") {
                    HomeAsistente(navController = navController)
                }

                composable("HomeDocente") {
                    HomeDocente(navController = navController)
                }

                composable("HomeMonitor") {
                    HomeMonitor(navController = navController)
                }

                composable("FormularioEventos") {
                    FormularioEventos(navController)
                }

                composable("PantallaCamara") {
                    PantallaCamara(navController)
                }

                composable("FormularioProyectos") {
                    FormularioProyectos(navController)
                }

                composable("PantallaRegistros") {
                    PantallaRegistros(navController)
                }

                composable("PantallaRegistro"){
                    val context = LocalContext.current
                    val database = AppDataBase.obtenerBaseDeDatos(context)
                    PantallaRegistro(
                        navController = navController,
                        usuarioDao = database.usuarioDao()
                    )
                }

                composable(
                    route = "Encuesta/{eventoId}",
                    arguments = listOf(
                        navArgument("eventoId") {
                            type = NavType.StringType
                        }
                    )
                ) { entrada ->
                    Encuesta(
                        navController = navController,
                        eventoId = entrada.arguments?.getString("eventoId") ?: ""
                    )
                }

                composable("PantallaProyectos") {
                    PantallaProyectos(navController)
                }

                composable("PantallaEventos") {
                    PantallaEventos(navController)
                }

                composable("PantallaInformes"){
                    PantallaInformes(navController)
                }

                composable("RegistrosMonitor") {
                    RegistrosMonitor(navController)
                }

                composable("PantallaQR") {
                    PantallaQR(navController)
                }

                composable("RespuestaEncuesta") {
                    RespuestaEncuesta(navController, rutaHome = rutaHome ?: "InicioSesion")
                }

                composable("EventosAsistente") {
                    EventosAsistente(navController)
                }

                composable(
                    route = "AsistentesEvento/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
                ) { entrada ->
                    AsistentesEvento(
                        navController = navController,
                        eventoId = entrada.arguments?.getString("eventoId") ?: ""
                    )
                }

                composable("GestionUsuarios") {
                    GestionUsuarios(navController)
                }

                composable(
                    route = "DetallesEvento/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
                ) { entrada ->
                    DetallesEvento(
                        navController = navController,
                        eventoId = entrada.arguments?.getString("eventoId") ?: ""
                    )
                }

                composable("InscripcionEvento") {
                    InscripcionEvento(navController)
                }

                composable("MisEventos") {
                    MisEventos(navController)
                }

                composable(
                    route = "MisEventosDetalles/{eventoId}",
                    arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
                ) { entrada ->
                    MisEventosDetalles(
                        navController = navController,
                        eventoId = entrada.arguments?.getString("eventoId") ?: ""
                    )
                }

                composable(route = "PantallaPerfil") {
                    PantallaPerfil(navController)
                }
            }
        }
    }
}