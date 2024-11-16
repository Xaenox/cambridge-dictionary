package utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.QualifierValue

fun createPreferencesDataStore(context: Context): DataStore<Preferences> = createDataStore(
    producePath = { context.filesDir.resolve(dataStorePreferencesFileName).absolutePath }
)

fun createCachesDataStore(context: Context): DataStore<Preferences> = createDataStore(
    producePath = { context.filesDir.resolve(dataStoreCacheFileName).absolutePath }
)