package figueroa.rene.biometricauth.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AuthPreferences(
    val savedUser: String = "",
    val biometricEnabled: Boolean = false
)

interface AuthPreferencesRepository {
    val preferences: Flow<AuthPreferences>

    suspend fun saveUser(user: String)
    suspend fun setBiometricEnabled(enabled: Boolean)
}

class DataStoreAuthPreferencesRepository(context: Context) : AuthPreferencesRepository {
    private val dataStore = context.applicationContext.authDataStore

    override val preferences: Flow<AuthPreferences> = dataStore.data.map { storedPreferences ->
        AuthPreferences(
            savedUser = storedPreferences[USER_KEY].orEmpty(),
            biometricEnabled = storedPreferences[BIOMETRIC_ENABLED_KEY] ?: false
        )
    }

    override suspend fun saveUser(user: String) {
        dataStore.edit { it[USER_KEY] = user }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { it[BIOMETRIC_ENABLED_KEY] = enabled }
    }

    private companion object {
        val USER_KEY = stringPreferencesKey("saved_user")
        val BIOMETRIC_ENABLED_KEY = booleanPreferencesKey("biometric_enabled")
    }
}

private val Context.authDataStore by preferencesDataStore(name = "auth_preferences")
