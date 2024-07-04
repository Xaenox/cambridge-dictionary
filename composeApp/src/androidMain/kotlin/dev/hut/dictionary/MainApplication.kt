package dev.hut.dictionary

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module
import utils.MediaController
import utils.appKoinModule

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MainApplication)
            androidLogger()
            modules(appKoinModule, androidModule)
        }
    }
}

val androidModule = module {
    single<MediaController> { MediaController(get()) }
}