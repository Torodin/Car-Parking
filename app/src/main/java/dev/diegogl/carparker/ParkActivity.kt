package dev.diegogl.carparker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import dev.diegogl.carparker.data.ParkingRepository
import dev.diegogl.carparker.location.LocationProvider
import dev.diegogl.carparker.ui.CarParkerTheme
import dev.diegogl.carparker.ui.ParkDialog
import kotlinx.coroutines.launch

/**
 * Pantalla transparente que abre el botón "Aparcar" del widget.
 * Al estar visible, Android deja usar el GPS sin servicio en segundo plano.
 */
class ParkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!LocationProvider.hasPermission(this)) {
            // Sin permiso: abre la app para concederlo.
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            finish()
            return
        }

        lifecycleScope.launch {
            val hasSpot = ParkingRepository.current(this@ParkActivity).spot != null
            setContent {
                CarParkerTheme {
                    ParkDialog(askFirst = hasSpot, onClose = { finish() })
                }
            }
        }
    }
}
