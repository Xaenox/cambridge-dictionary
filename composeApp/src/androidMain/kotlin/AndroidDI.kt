import androidx.credentials.CredentialManager
import auth.GoogleAuthCredentials
import dev.xaenox.dictionary.BuildConfig
import firebase.FirebaseAuthDataSource
import firebase.FirebaseFirestoreDataSource
import notifications.FCMTokenManager
import notifications.FCMTokenManagerImpl
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandlerImpl
import org.koin.dsl.module
import utils.CachesDataStoreQualifier
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.PreferencesDataStoreQualifier
import utils.createCachesDataStore
import utils.createPreferencesDataStore

val androidModule = module {
    single<MediaController> { MediaController(get()) }
    single { PlatformInteractionRepository(get()) }
    single {
        GoogleAuthCredentials(
            serverId = BuildConfig.GOOGLE_AUTH_SERVER_ID,
        )
    }
    factory { CredentialManager.create(get()) }
    single { FirebaseFirestoreDataSource() }
    single(qualifier = PreferencesDataStoreQualifier) { createPreferencesDataStore(context = get()) }
    single(qualifier = CachesDataStoreQualifier) { createCachesDataStore(context = get()) }
    single { NotificationManagerImpl(get(), get()) }
    single { NotificationPermissionHandlerImpl(get()) }
    single<FCMTokenManager> { FCMTokenManagerImpl() }
    single { FirebaseAuthDataSource(get(), get()) }
}
