package com.example.belmonte.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.belmonte.R
import com.example.belmonte.model.Viaje
import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.min
import kotlin.math.tan
import org.json.JSONObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

// Mapa del viaje con MapLibre (mismo patrón que AppOpenMap del profe):
// marcador verde = origen, marcador rojo = destino, línea azul = ruta en línea recta.
// Las coordenadas vienen del backend (latitud/longitud de origen y destino del viaje).
@Composable
fun MapaViaje(viaje: Viaje, modifier: Modifier = Modifier) {

    // GeoJSON: el formato que entiende MapLibre (longitud primero, después latitud)
    val origen = remember(viaje.idViaje) { puntoGeoJson(viaje.latitudOrigen, viaje.longitudOrigen) }
    val destino = remember(viaje.idViaje) { puntoGeoJson(viaje.latitudDestino, viaje.longitudDestino) }
    val ruta = remember(viaje.idViaje) { rutaGeoJson(viaje) }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        // La cámara parte en el punto medio entre origen y destino
        initialCameraPosition = CameraPosition(
            center = Position(
                latitude = (viaje.latitudOrigen + viaje.latitudDestino) / 2,
                longitude = (viaje.longitudOrigen + viaje.longitudDestino) / 2
            ),
            zoom = zoomParaVerAmbos(viaje)
        )
    ) {
        val fuenteRuta = rememberGeoJsonSource(GeoJsonData.JsonString(ruta))
        val fuenteOrigen = rememberGeoJsonSource(GeoJsonData.JsonString(origen))
        val fuenteDestino = rememberGeoJsonSource(GeoJsonData.JsonString(destino))

        LineLayer(
            id = "ruta",
            source = fuenteRuta,
            color = const(Color(0xFF2B6CB0)),
            width = const(4.dp)
        )

        SymbolLayer(
            id = "origen",
            source = fuenteOrigen,
            iconImage = image(painterResource(R.drawable.ic_marcador_origen), size = DpSize(30.dp, 40.dp)),
            iconAllowOverlap = const(true),
            iconIgnorePlacement = const(true)
        )

        SymbolLayer(
            id = "destino",
            source = fuenteDestino,
            iconImage = image(painterResource(R.drawable.ic_marcador), size = DpSize(30.dp, 40.dp)),
            iconAllowOverlap = const(true),
            iconIgnorePlacement = const(true)
        )
    }

    MaplibreMap(
        modifier = modifier,
        state = mapState
    )
}

// Calcula el zoom para que origen y destino quepan en el recuadro del mapa (~340 x 220 dp).
// En MapLibre, con zoom z el mundo mide 512 * 2^z dp de ancho.
private fun zoomParaVerAmbos(v: Viaje): Double {
    val anchoDp = 340.0
    val altoDp = 220.0
    val difLng = abs(v.longitudOrigen - v.longitudDestino).coerceAtLeast(0.0005)
    // Mercator: la latitud se "estira" hacia los polos
    val y1 = ln(tan(PI / 4 + Math.toRadians(v.latitudOrigen) / 2))
    val y2 = ln(tan(PI / 4 + Math.toRadians(v.latitudDestino) / 2))
    val difY = abs(y1 - y2).coerceAtLeast(0.00001)

    val zoomAncho = log2(anchoDp * 360.0 / (512.0 * difLng))
    val zoomAlto = log2(altoDp * 2 * PI / (512.0 * difY))
    // -0.6 = margen para que los marcadores no queden pegados al borde
    return (min(zoomAncho, zoomAlto) - 0.6).coerceIn(3.0, 15.0)
}

private fun puntoGeoJson(latitud: Double, longitud: Double): String {
    val geometry = JSONObject()
        .put("type", "Point")
        .put("coordinates", JSONArray().put(longitud).put(latitud))
    return JSONObject()
        .put("type", "Feature")
        .put("geometry", geometry)
        .put("properties", JSONObject())
        .toString()
}

private fun rutaGeoJson(viaje: Viaje): String {
    val coordenadas = JSONArray()
        .put(JSONArray().put(viaje.longitudOrigen).put(viaje.latitudOrigen))
        .put(JSONArray().put(viaje.longitudDestino).put(viaje.latitudDestino))
    val geometry = JSONObject()
        .put("type", "LineString")
        .put("coordinates", coordenadas)
    return JSONObject()
        .put("type", "Feature")
        .put("geometry", geometry)
        .put("properties", JSONObject())
        .toString()
}
