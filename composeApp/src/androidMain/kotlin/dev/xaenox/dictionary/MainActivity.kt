package dev.xaenox.dictionary

import App
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import auth.GoogleAuthUiProvider
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import firebase.FirebaseAuthDataSource
import notifications.NotificationManager
import notifications.NotificationManagerImpl
import notifications.NotificationPermissionHandler
import notifications.NotificationPermissionHandlerImpl
import notifications.NotificationTopicManager
import notifications.NotificationTopicManagerImpl
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import root.DefaultRootComponent
import utils.Logger

class MainActivity : ComponentActivity(), KoinComponent {
    fun requestPermission(permission: String, callback: (Boolean) -> Unit) {
        val launcher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
            callback
        )
        launcher.launch(permission)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Logger.init(BuildConfig.DEBUG)
        val root = DefaultRootComponent(defaultComponentContext(), get())
        initFirebase()

        val notificationPermissionHandler: NotificationPermissionHandler = get()
        notificationPermissionHandler.checkNotificationPermission()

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

            // Notification related
            single<NotificationManager> { NotificationManagerImpl(this@MainActivity, get()) }
            single<NotificationTopicManager> { NotificationTopicManagerImpl() }
            single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl(this@MainActivity) }
        })
    }
}
