package com.example.syncpass_ea2.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView

@Composable
fun MapaUbicacion(
    latitud: Double,
    longitud: Double,
    styleUrl: String,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val context = LocalContext.current

    var mapLibreInicializado by remember { mutableStateOf(false) }
    var mapView by remember { mutableStateOf<MapView?>(null) }

    LaunchedEffect(Unit) {
        MapLibre.getInstance(
            context.applicationContext,
            "",
            WellKnownTileServer.MapLibre
        )
        mapLibreInicializado = true
    }

    if (mapLibreInicializado) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).also { view ->
                    mapView = view
                    view.onCreate(null)

                    view.getMapAsync { map ->
                        map.setStyle(styleUrl) {
                            val posicion = LatLng(latitud, longitud)

                            map.cameraPosition = CameraPosition.Builder()
                                .target(posicion)
                                .zoom(14.0)
                                .build()

                            map.addMarker(
                                MarkerOptions()
                                    .position(posicion)
                                    .title("Ubicación del evento")
                            )
                        }
                    }
                }
            },
            modifier = modifier
        )
    } else {
        CircularProgressIndicator()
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