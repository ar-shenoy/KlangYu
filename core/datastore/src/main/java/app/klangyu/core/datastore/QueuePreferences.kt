package app.klangyu.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.klangyu.core.model.QueueState
import app.klangyu.core.model.RepeatMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.queueDataStore: DataStore<Preferences> by preferencesDataStore(name = "queue_state")

/**
 * PB-06: Persist queue, position, shuffle, repeat across process death and reboot.
 */
@Singleton
class QueuePreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore = context.queueDataStore

    private val KEY_TRACK_IDS = stringPreferencesKey("track_ids")
    private val KEY_INDEX = intPreferencesKey("current_index")
    private val KEY_POSITION = longPreferencesKey("position_ms")
    private val KEY_SHUFFLE = booleanPreferencesKey("shuffle")
    private val KEY_REPEAT = stringPreferencesKey("repeat_mode")

    val queueState: Flow<QueueState> = dataStore.data.map { prefs ->
        val ids = prefs[KEY_TRACK_IDS]
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?: emptyList()
        QueueState(
            trackIds = ids,
            currentIndex = prefs[KEY_INDEX] ?: 0,
            positionMs = prefs[KEY_POSITION] ?: 0L,
            shuffle = prefs[KEY_SHUFFLE] ?: false,
            repeatMode = when (prefs[KEY_REPEAT]) {
                "ALL" -> RepeatMode.ALL
                "ONE" -> RepeatMode.ONE
                else -> RepeatMode.OFF
            },
            savedAt = System.currentTimeMillis(),
        )
    }

    suspend fun save(state: QueueState) {
        dataStore.edit { prefs ->
            prefs[KEY_TRACK_IDS] = state.trackIds.joinToString(",")
            prefs[KEY_INDEX] = state.currentIndex
            prefs[KEY_POSITION] = state.positionMs
            prefs[KEY_SHUFFLE] = state.shuffle
            prefs[KEY_REPEAT] = state.repeatMode.name
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}
