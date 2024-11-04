import androidx.credentials.CredentialManager
import auth.GoogleAuthCredentials
import dev.hut.dictionary.BuildConfig
import firebase.FirebaseFirestoreDataSource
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
}
