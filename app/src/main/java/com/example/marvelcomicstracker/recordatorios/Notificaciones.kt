package com.example.marvelcomicstracker.recordatorios

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.marvelcomicstracker.MainActivity
import com.example.marvelcomicstracker.R

private const val CANAL_ID = "recordatorios_pendientes"
private const val NOTIFICACION_ID = 1001

/**
 * Crea el "canal" de notificaciones. Android 8+ lo exige antes de mostrar avisos.
 * En Android 13+ ademas hay que pedir el permiso POST_NOTIFICATIONS.
 */
fun crearCanalRecordatorios(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

    val canal = NotificationChannel(
        CANAL_ID,
        "Recordatorios de comics",
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        description = "Avisos de comics pendientes por leer."
    }

    context.getSystemService(NotificationManager::class.java)
        .createNotificationChannel(canal)
}

/** Muestra cuantos comics pendientes tiene el usuario. */
fun mostrarNotificacionPendientes(context: Context, cantidad: Int) {
    // Si el usuario no dio permiso, simplemente no se muestra nada (la app sigue funcionando).
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        if (permiso != PackageManager.PERMISSION_GRANTED) return
    }

    crearCanalRecordatorios(context)

    val abrirApp = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    val contenido = PendingIntent.getActivity(
        context,
        0,
        abrirApp,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notificacion = NotificationCompat.Builder(context, CANAL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle("Tienes comics pendientes")
        .setContentText("Te quedan $cantidad comics por leer.")
        .setContentIntent(contenido)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(NOTIFICACION_ID, notificacion)
}
