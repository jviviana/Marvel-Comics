package com.example.marvelcomicstracker.ui.configuracion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marvelcomicstracker.viewmodel.ConfiguracionViewModel

@Composable
fun ConfiguracionScreen(usuarioId: Long, viewModel: ConfiguracionViewModel = viewModel()) {
    val contexto = LocalContext.current
    val activos by viewModel.recordatoriosActivos.collectAsState()
    var permisoDenegado by remember { mutableStateOf(false) }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoDenegado = !concedido
        viewModel.activarRecordatorios(usuarioId, concedido)
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Recordatorios", style = MaterialTheme.typography.headlineMedium)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Avisar sobre cómics pendientes", Modifier.weight(1f))
            Switch(
                checked = activos,
                modifier = Modifier.semantics { contentDescription = "Avisar sobre cómics pendientes" },
                onCheckedChange = { activar ->
                    if (activar && Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        permisoDenegado = false
                        viewModel.activarRecordatorios(usuarioId, activar)
                    }
                },
            )
        }
        if (permisoDenegado) {
            Text("Para recibir avisos, permite las notificaciones en los ajustes de Android.")
        }
        OutlinedButton(onClick = viewModel::cerrarSesion) { Text("Cerrar sesión") }
    }
}
