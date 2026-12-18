package dev.diegogl.carparker.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import dev.diegogl.carparker.parking.ParkResult
import dev.diegogl.carparker.parking.ParkingManager

private enum class Step { Confirm, Working, Failed }

/**
 * Flujo de "Aparcar": confirma si ya hay una ubicación guardada,
 * busca la nueva y se cierra al terminar. Lo usan la app y el widget.
 */
@Composable
fun ParkDialog(askFirst: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(if (askFirst) Step.Confirm else Step.Working) }

    LaunchedEffect(step) {
        if (step == Step.Working) {
            when (ParkingManager.park(context)) {
                ParkResult.Parked -> onClose()
                else -> step = Step.Failed
            }
        }
    }

    when (step) {
        Step.Confirm -> AlertDialog(
            onDismissRequest = onClose,
            title = { Text("¿Actualizar ubicación?") },
            text = { Text("La ubicación guardada se sustituirá por la actual.") },
            confirmButton = { TextButton(onClick = { step = Step.Working }) { Text("Aparcar") } },
            dismissButton = { TextButton(onClick = onClose) { Text("Cancelar") } },
        )

        Step.Working -> AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text("Aparcando") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                    Spacer(Modifier.width(16.dp))
                    Text("Buscando ubicación…")
                }
            },
            confirmButton = {},
        )

        Step.Failed -> AlertDialog(
            onDismissRequest = onClose,
            title = { Text("Sin ubicación") },
            text = { Text("No se pudo obtener la ubicación. Comprueba que la ubicación del móvil está activada.") },
            confirmButton = { TextButton(onClick = { step = Step.Working }) { Text("Reintentar") } },
            dismissButton = { TextButton(onClick = onClose) { Text("Cerrar") } },
        )
    }
}
