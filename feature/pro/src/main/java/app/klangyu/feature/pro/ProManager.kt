package app.klangyu.feature.pro

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.proDataStore by preferencesDataStore("pro_state")

@Singleton
class ProManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val KEY_PRO = booleanPreferencesKey("is_pro")
    private val KEY_CODE = stringPreferencesKey("unlock_code")

    val isPro: Flow<Boolean> = context.proDataStore.data.map { it[KEY_PRO] ?: false }

    suspend fun unlockWithCode(code: String): Boolean {
        val valid = code.trim().uppercase().let { it.startsWith("KLANGYU-") && it.length >= 12 }
        if (valid) {
            context.proDataStore.edit {
                it[KEY_PRO] = true
                it[KEY_CODE] = code.trim()
            }
        }
        return valid
    }

    suspend fun unlockFromPlay() {
        context.proDataStore.edit { it[KEY_PRO] = true }
    }

    suspend fun clearPro() {
        context.proDataStore.edit { it.clear() }
    }
}
