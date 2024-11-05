import androidx.credentials.CredentialManager
import auth.GoogleAuthCredentials
import auth.UserTokenManager
import dev.xaenox.dictionary.BuildConfig
import firebase.FirebaseFirestoreDataSource
import firebase.FirebaseAuthDataSource
import notifications.FCMTokenManager
import notifications.FCMTokenManagerImpl
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandlerImpl
import org.koin.dsl.module
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.createDataStore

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
    single { createDataStore(context = get()) }
    single { NotificationManagerImpl(get()) }
    single { NotificationPermissionHandlerImpl(get()) }
    single<FCMTokenManager> { FCMTokenManagerImpl() }
    single { UserTokenManager(get(), get()) }
    single { FirebaseAuthDataSource(get(), get()) }
}
