package com.example.marvelcomicstracker.recordatorios

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/**
 * Programa un recordatorio diario con WorkManager.
 * Usa un nombre unico para que al activarlo varias veces no se duplique.
 */
object ProgramadorRecordatorios {

    private const val NOMBRE_TRABAJO = "recordatorio_comics_pendientes"

    fun programar(context: Context, usuarioId: Long) {
        val solicitud = PeriodicWorkRequestBuilder<RecordatorioWorker>(1, TimeUnit.DAYS)
            .setInputData(workDataOf(RecordatorioWorker.CLAVE_USUARIO_ID to usuarioId))
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build(),
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NOMBRE_TRABAJO,
            ExistingPeriodicWorkPolicy.UPDATE,
            solicitud,
        )
    }

    fun cancelar(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(NOMBRE_TRABAJO)
    }
}
