package dev.hut.dictionary

import App
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import root.DefaultRootComponent

class MainActivity : ComponentActivity(), KoinComponent {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = DefaultRootComponent(defaultComponentContext(), get())
        Firebase.initialize(this)

        setContent {
            App(root)
        }
    }
}
