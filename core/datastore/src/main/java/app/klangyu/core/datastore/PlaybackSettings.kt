package app.klangyu.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.playbackDataStore by preferencesDataStore("playback_settings")

@Singleton
class PlaybackSettings @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val ds = context.playbackDataStore
    private val KEY_CROSSFADE = intPreferencesKey("crossfade_sec")
    private val KEY_AUTOMIX = stringPreferencesKey("automix_style")
    private val KEY_GAPLESS = booleanPreferencesKey("gapless_albums")
    private val KEY_LOUDNESS = stringPreferencesKey("loudness_mode")
    private val KEY_VOCAL = floatPreferencesKey("vocal_reduction")

    data class State(
        val crossfadeSeconds: Int = 0,
        val automixStyle: String = "SUBTLE",
        val gaplessAlbums: Boolean = true,
        val loudnessMode: String = "OFF",
        val vocalReduction: Float = 0f,
    )

    val state: Flow<State> = ds.data.map { p ->
        State(
            crossfadeSeconds = p[KEY_CROSSFADE] ?: 0,
            automixStyle = p[KEY_AUTOMIX] ?: "SUBTLE",
            gaplessAlbums = p[KEY_GAPLESS] ?: true,
            loudnessMode = p[KEY_LOUDNESS] ?: "OFF",
            vocalReduction = p[KEY_VOCAL] ?: 0f,
        )
    }

    suspend fun setCrossfade(sec: Int) = ds.edit { it[KEY_CROSSFADE] = sec.coerceIn(0, 12) }
    suspend fun setAutomixStyle(style: String) = ds.edit { it[KEY_AUTOMIX] = style }
    suspend fun setGaplessAlbums(on: Boolean) = ds.edit { it[KEY_GAPLESS] = on }
    suspend fun setLoudnessMode(mode: String) = ds.edit { it[KEY_LOUDNESS] = mode }
    suspend fun setVocalReduction(v: Float) = ds.edit { it[KEY_VOCAL] = v.coerceIn(0f, 1f) }
}
