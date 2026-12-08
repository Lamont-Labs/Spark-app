package com.lamontlabs.spark.affirm

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.affirmationStore by preferencesDataStore(name = "spark-affirmations")
private val savedKey = stringSetPreferencesKey("saved-affirmation-ids")

internal class AffirmationPreferences(context: Context) {
    private val store = context.applicationContext.affirmationStore
    val saved = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[savedKey].orEmpty() }

    suspend fun toggle(id: String) {
        store.edit { preferences ->
            val current = preferences[savedKey].orEmpty()
            preferences[savedKey] = if (id in current) current - id else current + id
        }
    }
}
