package notifications

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import utils.PreferencesDataStoreQualifier

class FCMTokenManagerImpl : FCMTokenManager, KoinComponent {
    private val dataStore: DataStore<Preferences> by inject(PreferencesDataStoreQualifier)

    companion object {
        private val FCM_TOKEN_KEY = stringPreferencesKey("fcm_token")
    }

    override suspend fun getToken(): String {
        return FirebaseMessaging.getInstance().token.await()
    }

    override suspend fun deleteToken() {
        FirebaseMessaging.getInstance().deleteToken().await()
        // Также очистить локальный кэш
        dataStore.edit { preferences ->
            preferences.remove(FCM_TOKEN_KEY)
        }
    }

    override suspend fun saveTokenLocally(token: String) {
        dataStore.edit { preferences ->
            preferences[FCM_TOKEN_KEY] = token
        }
    }

    override suspend fun getCachedToken(): String? {
        return dataStore.data.map { preferences ->
            preferences[FCM_TOKEN_KEY]
        }.first()
    }
}
