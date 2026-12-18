package dev.diegogl.carparker.ui

import dev.diegogl.carparker.data.ParkingSpot
import dev.diegogl.carparker.data.ParkingState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Textos compartidos por la app y el widget. */
object Format {
    private val spanish = Locale.forLanguageTag("es-ES")
    private val hourFormat = DateTimeFormatter.ofPattern("HH:mm", spanish)
    private val dayFormat = DateTimeFormatter.ofPattern("d MMM", spanish)

    fun title(spot: ParkingSpot?): String = when {
        spot == null -> "Sin aparcar"
        spot.street != null -> spot.street
        else -> String.format(Locale.US, "%.5f, %.5f", spot.latitude, spot.longitude)
    }

    fun subtitle(state: ParkingState): String {
        val spot = state.spot
        return when {
            state.busy -> "Buscando ubicación…"
            spot == null -> "No hay ubicación guardada"
            else -> "Aparcado " + moment(spot.time)
        }
    }

    private fun moment(time: Long): String {
        val zone = ZoneId.systemDefault()
        val dateTime = Instant.ofEpochMilli(time).atZone(zone)
        val today = LocalDate.now(zone)
        val hour = dateTime.format(hourFormat)
        return when (dateTime.toLocalDate()) {
            today -> "hoy a las $hour"
            today.minusDays(1) -> "ayer a las $hour"
            else -> "el ${dateTime.format(dayFormat)} a las $hour"
        }
    }
}
