package dev.hut.dictionary

import android.app.Application
import androidx.credentials.CredentialManager
import auth.GoogleAuthCredentials
import auth.GoogleAuthUiProvider
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import utils.MediaController
import utils.PlatformInteractionRepository
import utils.appKoinModule

class MainApplication : Application() {
    override fun onCreate() {
        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(appKoinModule, androidModule)
        }
        super.onCreate()
    }
}

val androidModule = module {
    single<MediaController> { MediaController(get()) }
    single { PlatformInteractionRepository(get()) }
    single {
        GoogleAuthCredentials(
            serverId = "1044255754393-qgv7bllu5tlucdoo758l4e7btekfer2o.apps.googleusercontent.com",
        )
    }
    factory { CredentialManager.create(get()) }
    factory { GoogleAuthUiProvider(get(), get(), get()) }
}