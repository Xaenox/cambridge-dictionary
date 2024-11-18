package utils

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue

data object PreferencesDataStoreQualifier: Qualifier {
    override val value: QualifierValue = "PreferencesDataStore"
}

data object CachesDataStoreQualifier: Qualifier {
    override val value: QualifierValue = "CachesDataStore"
}

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = { producePath().toPath() }
    )

internal const val dataStorePreferencesFileName = "dictionary.preferences_pb"
internal const val dataStoreCacheFileName = "dictionary.cache.preferences_pb"