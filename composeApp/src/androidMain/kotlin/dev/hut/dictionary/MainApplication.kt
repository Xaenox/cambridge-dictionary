package dev.hut.dictionary

import android.app.Application
import androidModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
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