package servando.contreras.jimenez.biometricauth_contrerasjimenezservando.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class UserStore(private val context: Context) {

    private object Keys {
        val USER = stringPreferencesKey("user")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
    }

    val user: Flow<String?> = context.dataStore.data.map { it[Keys.USER] }

    val biometricEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.BIOMETRIC] ?: false }

    suspend fun saveUser(user: String) {
        context.dataStore.edit { it[Keys.USER] = user }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.remove(Keys.USER) }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC] = enabled }
    }
}