package dev.diegogl.carparker.parking

import android.content.Context
import androidx.glance.appwidget.updateAll
import dev.diegogl.carparker.data.ParkingRepository
import dev.diegogl.carparker.location.LocationProvider
import dev.diegogl.carparker.location.StreetResolver
import dev.diegogl.carparker.widget.CarParkerWidget

enum class ParkResult { Parked, NoPermission, NoLocation }

object ParkingManager {

    suspend fun park(context: Context): ParkResult {
        val app = context.applicationContext
        if (!LocationProvider.hasPermission(app)) return ParkResult.NoPermission

        ParkingRepository.setBusy(app, true)
        refreshWidgets(app)
        try {
            val location = LocationProvider.current(app) ?: return ParkResult.NoLocation
            val time = System.currentTimeMillis()
            ParkingRepository.save(app, location.latitude, location.longitude, time)

            val street = StreetResolver.resolve(app, location.latitude, location.longitude)
            if (street != null) {
                ParkingRepository.setStreet(app, street, time)
            } else {
                // Sin red: se guarda con coordenadas y la calle se busca cuando haya conexión.
                StreetWorker.enqueue(app)
            }
            return ParkResult.Parked
        } finally {
            ParkingRepository.setBusy(app, false)
            refreshWidgets(app)
        }
    }

    suspend fun refreshWidgets(context: Context) {
        CarParkerWidget().updateAll(context)
    }
}
