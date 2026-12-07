package com.example.marvelcomicstracker.recordatorios

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.marvelcomicstracker.data.local.MarvelDatabase
import com.example.marvelcomicstracker.data.prefs.PreferenciasApp
import kotlinx.coroutines.flow.first

/**
 * Trabajo en segundo plano que revisa cuantos comics pendientes tiene el usuario
 * y muestra una notificacion. WorkManager lo ejecuta aunque la app este cerrada.
 */
class RecordatorioWorker(
    context: Context,
    parametros: WorkerParameters,
) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {
        val usuarioId = inputData.getLong(CLAVE_USUARIO_ID, -1L)
        if (usuarioId <= 0) return Result.success()

        val preferencias = PreferenciasApp(applicationContext)
        if (preferencias.usuarioId.first() != usuarioId || !preferencias.recordatoriosActivos.first()) {
            return Result.success()
        }

        val baseDatos = MarvelDatabase.obtener(applicationContext)
        val pendientes = baseDatos.comicDao().contarPendientes(usuarioId)

        if (pendientes > 0) {
            mostrarNotificacionPendientes(applicationContext, pendientes)
        }

        return Result.success()
    }

    companion object {
        const val CLAVE_USUARIO_ID = "usuario_id"
    }
}
