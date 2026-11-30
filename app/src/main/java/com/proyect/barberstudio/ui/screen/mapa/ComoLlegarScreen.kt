package com.proyect.barberstudio.ui.screen.mapa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.proyect.barberstudio.R

private const val BARBERIA_LATITUD = -27.7951
private const val BARBERIA_LONGITUD = -64.2614
private const val ZOOM_CALLE = 15.0 // 0 = el mundo entero, 20 = una casa

@Composable
fun ComoLlegarScreen(
    onVolver: () -> Unit // aviso hacia afuera: "tocaron la flecha de volver"
) {
    //1) El permiso de ubicación
    // El Context es la "conexión" con Android. Lo necesitamos para preguntar por el permiso.
    val context = LocalContext.current

    // ¿Ya tenemos permiso? (por ejemplo, si lo dio una vez anterior)
    val permisoAlAbrir = tienePermisoDeUbicacion(context)

    // Variable que Compose vigila: cuando cambia, la pantalla se redibuja (punto 2.4)
    var tienePermiso by remember { mutableStateOf(permisoAlAbrir) }

    //2) La cámara del mapa
    //Mapbox pide primero la LONGITUD y después la LATITUD
    val barberia = Point.fromLngLat(BARBERIA_LONGITUD, BARBERIA_LATITUD)

    //Dónde arranca mirando el mapa: centrado en la barbería, con zoom de calle
    val estadoCamara = rememberMapViewportState {
        setCameraOptions {
            center(barberia)
            zoom(ZOOM_CALLE)
        }
    }

    //3) El lanzador de la ventanita de permisos
    val pedirPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas ->
        // Esto se ejecuta CUANDO EL USUARIO CONTESTA la ventanita
        val aceptoPrecisa = respuestas[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val aceptoAproximada = respuestas[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val aceptoAlguna = aceptoPrecisa || aceptoAproximada

        tienePermiso = aceptoAlguna

        // Si aceptó, llevamos el mapa hasta donde está él
        if (aceptoAlguna) {
            estadoCamara.transitionToFollowPuckState()
        }
    }

    // Leemos el nombre de la barbería acá afuera, porque lo usa el marcador
    val nombreBarberia = stringResource(R.string.marca_nombre)

    //4) Lo que se dibuja
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Encabezado: flecha de volver + título + dirección
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.mapa_volver)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.mapa_titulo),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(R.string.mapa_direccion),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // El mapa: weight(1f) = ocupa todo el alto que sobra entre el encabezado y los botones
        MapboxMap(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            mapViewportState = estadoCamara
        ) {
            // El dibujito del marcador: el ícono "Place" (el alfiler) de Material
            val iconoMarcador = rememberIconImage(
                key = "marcador_barberia",
                painter = rememberVectorPainter(Icons.Filled.Place)
            )

            // El marcador, clavado en la barbería, con el nombre abajo
            PointAnnotation(point = barberia) {
                iconImage = iconoMarcador
                textField = nombreBarberia
            }

            // El punto azul. Se vuelve a ejecutar cada vez que cambia "tienePermiso"
            MapEffect(tienePermiso) { mapView ->
                if (tienePermiso) {
                    mapView.location.updateSettings {
                        locationPuck = createDefault2DPuck(withBearing = true) // el punto azul con "flechita"
                        puckBearingEnabled = true                              // la flechita gira...
                        puckBearing = PuckBearing.HEADING                      // ...según hacia dónde mira el celu
                        enabled = true                                         // prenderlo
                    }
                }
            }
        }

        // Los dos botones de abajo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    // Armo la cámara: centrada en la barbería, con zoom de calle
                    val camaraBarberia = CameraOptions.Builder()
                        .center(barberia)
                        .zoom(ZOOM_CALLE)
                        .build()
                    // Cuánto dura la animación: 2000 milisegundos = 2 segundos
                    val animacion = MapAnimationOptions.Builder()
                        .duration(2000L)
                        .build()
                    // El mapa "vuela" hasta ahí con esa animación
                    estadoCamara.flyTo(
                        cameraOptions = camaraBarberia,
                        animationOptions = animacion
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.mapa_ver_barberia))
            }

            Button(
                onClick = {
                    if (tienePermiso) {
                        //Ya tengo permiso: el mapa sigue al punto azul
                        estadoCamara.transitionToFollowPuckState()
                    } else {
                        //No tengo permiso: muestro la ventanita de Android
                        val permisosAPedir = arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                        pedirPermiso.launch(permisosAPedir)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.mapa_mi_ubicacion))
            }
        }
    }
}

// Pregunta a Android si el usuario ya dio el permiso de ubicación (preciso o aproximado).
// Es una función común solo hace una consulta.
private fun tienePermisoDeUbicacion(context: Context): Boolean {
    val estadoPrecisa = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    val estadoAproximada = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val tienePrecisa = estadoPrecisa == PackageManager.PERMISSION_GRANTED
    val tieneAproximada = estadoAproximada == PackageManager.PERMISSION_GRANTED

    return tienePrecisa || tieneAproximada
}