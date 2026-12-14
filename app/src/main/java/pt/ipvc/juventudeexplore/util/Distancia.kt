package pt.ipvc.juventudeexplore.util

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Distância em linha reta entre dois pontos, em km (fórmula de Haversine). */
fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val h = sin(dLat / 2).let { it * it } +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).let { it * it }
    return 2 * r * asin(sqrt(h))
}

/** Tempo aproximado a pé entre dois pontos (linha reta x 1,3, a 5 km/h). */
fun minutosAPe(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
    val km = distanciaKm(lat1, lon1, lat2, lon2)
    return (km * 1.3 / 5.0 * 60).roundToInt().coerceAtLeast(1)
}
