package dev.diegogl.carparker.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

object LocationProvider {
    val PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

    private const val FRESH_TIMEOUT_MS = 20_000L
    private const val MAX_LAST_AGE_MS = 2 * 60_000L

    fun hasPermission(context: Context): Boolean = PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Pide una ubicación nueva de alta precisión. Si no llega a tiempo,
     * usa la última conocida siempre que sea reciente.
     */
    @SuppressLint("MissingPermission")
    suspend fun current(context: Context): Location? {
        if (!hasPermission(context)) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellation = CancellationTokenSource()
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(0)
            .build()

        val fresh: Location? = try {
            withTimeoutOrNull(FRESH_TIMEOUT_MS) {
                client.getCurrentLocation(request, cancellation.token).await()
            }
        } catch (e: Exception) {
            null
        } finally {
            cancellation.cancel()
        }
        if (fresh != null) return fresh

        val last: Location? = try {
            client.lastLocation.await()
        } catch (e: Exception) {
            null
        }
        return last?.takeIf { System.currentTimeMillis() - it.time < MAX_LAST_AGE_MS }
    }
}
