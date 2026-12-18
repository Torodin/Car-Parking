package dev.diegogl.carparker.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object StreetResolver {
    private const val TIMEOUT_MS = 10_000L

    /** Devuelve "Calle, número" o null si no hay red o no se encuentra. */
    suspend fun resolve(context: Context, latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context)
        val address = withTimeoutOrNull(TIMEOUT_MS) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<Address?> { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            cont.resume(null)
                        }
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    try {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                    } catch (e: Exception) {
                        null
                    }
                }
            }
        }
        return address?.let(::format)
    }

    private fun format(address: Address): String? {
        val street = address.thoroughfare
        val number = address.subThoroughfare
        return when {
            street != null && number != null -> "$street, $number"
            street != null -> street
            else -> address.getAddressLine(0)?.substringBefore(",")?.takeIf { it.isNotBlank() }
        }
    }
}
