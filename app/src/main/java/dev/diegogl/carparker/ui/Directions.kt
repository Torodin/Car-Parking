package dev.diegogl.carparker.ui

import android.content.Intent
import android.net.Uri
import dev.diegogl.carparker.data.ParkingSpot

object Directions {
    /** Ruta a pie en Google Maps (o en el navegador si no está Maps). */
    fun intent(spot: ParkingSpot): Intent {
        val uri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1" +
                "&destination=${spot.latitude},${spot.longitude}" +
                "&travelmode=walking"
        )
        return Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
