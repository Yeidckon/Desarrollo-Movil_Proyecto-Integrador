package com.example.unifood.ui.components

import android.annotation.SuppressLint
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.unifood.domain.Establecimiento
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/** Centro aproximado del campus (Facultad de Ingeniería Mochis, UAS). */
val CENTRO_CAMPUS = GeoPoint(25.8139, -108.9797)

/** Controlador mínimo para que la pantalla pueda pedir acciones al MapView. */
class ControladorMapa {
    internal var mapa: MapView? = null
    internal var miUbicacion: MyLocationNewOverlay? = null

    fun centro(): GeoPoint = (mapa?.mapCenter as? GeoPoint) ?: CENTRO_CAMPUS

    fun irA(lat: Double, lon: Double, zoom: Double = 18.0) {
        mapa?.controller?.animateTo(GeoPoint(lat, lon), zoom, 600L)
    }

    /** Centra en la ubicación del usuario; devuelve false si aún no hay fix de GPS. */
    fun irAMiUbicacion(): Boolean {
        val punto = miUbicacion?.myLocation ?: return false
        mapa?.controller?.animateTo(punto, 18.0, 600L)
        return true
    }
}

/**
 * MapView de osmdroid (OpenStreetMap) envuelto en Compose con AndroidView.
 * Se sincroniza con el ciclo de vida para pausar/reanudar la descarga de mosaicos.
 */
@SuppressLint("MissingPermission")
@Composable
fun MapaOsm(
    establecimientos: List<Establecimiento>,
    modifier: Modifier = Modifier,
    centro: GeoPoint = CENTRO_CAMPUS,
    zoom: Double = 17.0,
    interactivo: Boolean = true,
    mostrarMiUbicacion: Boolean = false,
    controlador: ControladorMapa = remember { ControladorMapa() },
    onSeleccionar: (Establecimiento) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(interactivo)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            isTilesScaledToDpi = true
            controller.setZoom(zoom)
            controller.setCenter(centro)
            if (!interactivo) setOnTouchListener { _, _ -> true }
        }
    }
    controlador.mapa = mapView

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controlador.miUbicacion?.disableMyLocation()
            mapView.onDetach()
        }
    }

    LaunchedEffect(mostrarMiUbicacion) {
        if (mostrarMiUbicacion && controlador.miUbicacion == null) {
            val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).apply {
                enableMyLocation()
            }
            controlador.miUbicacion = overlay
            mapView.overlays.add(overlay)
            mapView.invalidate()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier.clipToBounds(),
        update = { mapa ->
            mapa.overlays.removeAll { it is Marker }
            establecimientos.forEach { est ->
                val marcador = Marker(mapa).apply {
                    position = GeoPoint(est.latitud, est.longitud)
                    title = est.nombre
                    snippet = if (est.abierta) "Abierta · ${est.horarioTexto}" else "Cerrada · ${est.horarioTexto}"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = iconoMarcador(context, est.abierta)
                    setOnMarkerClickListener { _, _ ->
                        onSeleccionar(est)
                        true
                    }
                }
                mapa.overlays.add(marcador)
            }
            mapa.invalidate()
        }
    )
}

private fun iconoMarcador(context: android.content.Context, abierta: Boolean): Drawable? =
    ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.marker_default)?.mutate()?.apply {
        setTint(if (abierta) 0xFF0B6E79.toInt() else 0xFFC62828.toInt())
    }
