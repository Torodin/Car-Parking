package dev.diegogl.carparker

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.diegogl.carparker.data.ParkingRepository
import dev.diegogl.carparker.data.ParkingState
import dev.diegogl.carparker.location.LocationProvider
import dev.diegogl.carparker.ui.CarParkerTheme
import dev.diegogl.carparker.ui.Directions
import dev.diegogl.carparker.ui.Format
import dev.diegogl.carparker.ui.ParkDialog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CarParkerTheme { MainScreen() } }
    }
}

@Composable
private fun MainScreen() {
    val context = LocalContext.current
    val state: ParkingState? by remember { ParkingRepository.state(context) }.collectAsState(initial = null)
    var hasPermission by remember { mutableStateOf(LocationProvider.hasPermission(context)) }
    var showPark by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasPermission = LocationProvider.hasPermission(context) }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(LocationProvider.PERMISSIONS)
    }
    // Al volver de Ajustes, comprueba otra vez el permiso.
    LifecycleResumeEffect(Unit) {
        hasPermission = LocationProvider.hasPermission(context)
        onPauseOrDispose { }
    }

    val current = state
    val spot = current?.spot

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "Car Parking",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp)) {
                    Text(
                        if (current == null) "" else Format.title(spot),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (current == null) "" else Format.subtitle(current),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            if (!hasPermission) {
                Text(
                    "Car Parking necesita acceso a tu ubicación para guardar dónde aparcas.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row {
                    TextButton(onClick = { permissionLauncher.launch(LocationProvider.PERMISSIONS) }) {
                        Text("Dar permiso")
                    }
                    TextButton(onClick = { openAppSettings(context) }) { Text("Abrir ajustes") }
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { showPark = true },
                    enabled = hasPermission && current?.busy != true,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("Aparcar") }
                OutlinedButton(
                    onClick = { spot?.let { context.startActivity(Directions.intent(it)) } },
                    enabled = spot != null,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) { Text("Cómo llegar") }
            }
        }
    }

    if (showPark) {
        ParkDialog(askFirst = spot != null, onClose = { showPark = false })
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
