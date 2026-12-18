package dev.diegogl.carparker.data

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.parkingStore by preferencesDataStore(name = "parking")

data class ParkingSpot(
    val latitude: Double,
    val longitude: Double,
    val street: String?,
    val time: Long,
)

data class ParkingState(
    val spot: ParkingSpot?,
    val busy: Boolean,
)

object ParkingRepository {
    private val LAT = doublePreferencesKey("lat")
    private val LNG = doublePreferencesKey("lng")
    private val STREET = stringPreferencesKey("street")
    private val TIME = longPreferencesKey("time")
    private val BUSY_SINCE = longPreferencesKey("busy_since")

    // Si la app muere mientras busca, el estado "Buscando…" caduca solo.
    private const val BUSY_TIMEOUT_MS = 60_000L

    fun state(context: Context): Flow<ParkingState> =
        context.applicationContext.parkingStore.data.map { p ->
            val lat = p[LAT]
            val lng = p[LNG]
            val time = p[TIME]
            val spot = if (lat != null && lng != null && time != null) {
                ParkingSpot(lat, lng, p[STREET], time)
            } else {
                null
            }
            val busySince = p[BUSY_SINCE] ?: 0L
            ParkingState(spot, System.currentTimeMillis() - busySince < BUSY_TIMEOUT_MS)
        }

    suspend fun current(context: Context): ParkingState = state(context).first()

    suspend fun save(context: Context, latitude: Double, longitude: Double, time: Long) {
        context.applicationContext.parkingStore.edit {
            it[LAT] = latitude
            it[LNG] = longitude
            it[TIME] = time
            it.remove(STREET)
        }
    }

    /** Guarda la calle solo si sigue siendo la misma ubicación (no se ha vuelto a aparcar). */
    suspend fun setStreet(context: Context, street: String, time: Long) {
        context.applicationContext.parkingStore.edit {
            if (it[TIME] == time) it[STREET] = street
        }
    }

    suspend fun setBusy(context: Context, busy: Boolean) {
        context.applicationContext.parkingStore.edit {
            if (busy) it[BUSY_SINCE] = System.currentTimeMillis() else it.remove(BUSY_SINCE)
        }
    }
}
