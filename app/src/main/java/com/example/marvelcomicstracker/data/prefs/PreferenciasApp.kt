package com.example.marvelcomicstracker.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Un unico archivo de preferencias para toda la app.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferencias")

/**
 * Guarda datos pequenos que deben sobrevivir al cerrar la app:
 * - el id del usuario con sesion iniciada (para no pedir login cada vez), y
 * - si los recordatorios estan activados.
 */
class PreferenciasApp(private val context: Context) {

    val usuarioId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[USUARIO_ID]
    }

    val recordatoriosActivos: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[RECORDATORIOS_ACTIVOS] ?: false
    }

    suspend fun guardarSesion(usuarioId: Long) {
        context.dataStore.edit { prefs -> prefs[USUARIO_ID] = usuarioId }
    }

    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.remove(USUARIO_ID)
            prefs.remove(RECORDATORIOS_ACTIVOS)
        }
    }

    suspend fun guardarRecordatoriosActivos(activos: Boolean) {
        context.dataStore.edit { prefs -> prefs[RECORDATORIOS_ACTIVOS] = activos }
    }

    private companion object {
        val USUARIO_ID = longPreferencesKey("usuario_id")
        val RECORDATORIOS_ACTIVOS = booleanPreferencesKey("recordatorios_activos")
    }
}
