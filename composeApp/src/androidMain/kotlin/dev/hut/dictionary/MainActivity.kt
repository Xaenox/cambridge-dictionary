package dev.hut.dictionary

import App
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import auth.GoogleAuthUiProvider
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import firebase.FirebaseAuthDataSource
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import root.DefaultRootComponent

class MainActivity : ComponentActivity(), KoinComponent {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = DefaultRootComponent(defaultComponentContext(), get())
        initFirebase()

        setContent {
            App(root)
        }
    }

    private fun initFirebase() {
        Firebase.initialize(this)
        loadKoinModules(module {
            // Depends on Activity context

            factory { FirebaseAuthDataSource(this@MainActivity) }
            factory { GoogleAuthUiProvider(this@MainActivity, get(), get()) }
        })
    }
}
