package dev.diegogl.carparker.parking

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.diegogl.carparker.data.ParkingRepository
import dev.diegogl.carparker.location.StreetResolver
import java.util.concurrent.TimeUnit

/** Busca la calle de la última ubicación guardada cuando vuelve a haber red. */
class StreetWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val spot = ParkingRepository.current(applicationContext).spot ?: return Result.success()
        if (spot.street != null) return Result.success()

        val street = StreetResolver.resolve(applicationContext, spot.latitude, spot.longitude)
            ?: return if (runAttemptCount < 5) Result.retry() else Result.success()

        ParkingRepository.setStreet(applicationContext, street, spot.time)
        ParkingManager.refreshWidgets(applicationContext)
        return Result.success()
    }

    companion object {
        fun enqueue(context: Context) {
            val request = OneTimeWorkRequestBuilder<StreetWorker>()
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("street", ExistingWorkPolicy.REPLACE, request)
        }
    }
}
