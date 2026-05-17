package com.kutirakone.data.utils

import androidx.compose.ui.geometry.Offset
import kotlin.math.*

object LocationUtils {
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Calculates the distance between two points in kilometers using the Haversine formula.
     */
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    /**
     * Converts a LatLng to a screen Offset relative to a center point.
     * This is a simple linear projection for small areas (like a city).
     */
    fun latLngToOffset(
        lat: Double,
        lng: Double,
        centerLat: Double,
        centerLng: Double,
        scale: Float
    ): Offset {
        // Simple linear mapping for a demo. 
        // 1 degree lat is approx 111km, 1 degree lon depends on lat but approx 111km at equator.
        // We'll use a relative scale for the demo map.
        val x = (lng - centerLng) * scale
        val y = (centerLat - lat) * scale // Y is inverted in screen coords
        return Offset(x.toFloat(), y.toFloat())
    }
}
