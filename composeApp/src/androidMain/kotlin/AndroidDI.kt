import androidx.credentials.CredentialManager
import auth.GoogleAuthCredentials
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
            serverId = "1044255754393-qgv7bllu5tlucdoo758l4e7btekfer2o.apps.googleusercontent.com",
        )
    }
    factory { CredentialManager.create(get()) }
    single { FirebaseFirestoreDataSource() }
    single { createDataStore(context = get()) }
}