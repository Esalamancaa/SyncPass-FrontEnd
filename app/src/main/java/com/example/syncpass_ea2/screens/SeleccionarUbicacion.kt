package com.example.syncpass_ea2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext

import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.camera.CameraPosition

@Composable
fun SeleccionarUbicacion(
    latitudInicial: Double = -33.4489,
    longitudInicial: Double = -70.6693,
    styleUrl: String,
    onConfirmar: (Double, Double) -> Unit
) {
    val context = LocalContext.current

    var mapLibreInicializado by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        MapLibre.getInstance(
            context.applicationContext,
            "",
            WellKnownTileServer.MapLibre
        )

        mapLibreInicializado = true
    }

    var latitud by remember {
        mutableDoubleStateOf(latitudInicial)
    }

    var longitud by remember {
        mutableDoubleStateOf(longitudInicial)
    }

    var mapaListo by remember {
        mutableStateOf(false)
    }

    var marcador by remember {
        mutableStateOf<Marker?>(null)
    }

    var mapView by remember {
        mutableStateOf<MapView?>(null)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = "Selecciona la ubicación del evento",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (mapLibreInicializado) {

            AndroidView(
                factory = { ctx ->

                    MapView(ctx).also { view ->

                        mapView = view
                        view.onCreate(null)

                        view.getMapAsync { map ->

                            map.setStyle(styleUrl) {

                                mapaListo = true

                                val posicion = LatLng(
                                    latitud,
                                    longitud
                                )

                                map.cameraPosition =
                                    CameraPosition.Builder()
                                        .target(posicion)
                                        .zoom(14.0)
                                        .build()

                                marcador = map.addMarker(
                                    MarkerOptions()
                                        .position(posicion)
                                        .title("Ubicación del evento")
                                )

                                map.addOnMapClickListener { punto ->

                                    latitud = punto.latitude
                                    longitud = punto.longitude

                                    marcador?.let {
                                        map.removeMarker(it)
                                    }

                                    marcador = map.addMarker(
                                        MarkerOptions()
                                            .position(punto)
                                            .title("Ubicación seleccionada")
                                    )

                                    true
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            )

        } else {

            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Latitud: $latitud")
        Text("Longitud: $longitud")

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                onConfirmar(latitud, longitud)
            },
            enabled = mapaListo,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2B88C4),
                contentColor = Color.White
            )
        ) {
            Text("Confirmar ubicación")
        }
    }

    DisposableEffect(mapView) {

        val view = mapView

        onDispose {
            view?.onPause()
            view?.onStop()
            view?.onDestroy()
            mapView = null
        }
    }
}