package dev.hut.dictionary

import App
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import auth.GoogleAuthUiProvider
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import dev.xaenox.dictionary.BuildConfig
import firebase.FirebaseAuthDataSource
import notifications.FCMTokenManager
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
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle permission result if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Logger.init(BuildConfig.DEBUG)
        val root = DefaultRootComponent(defaultComponentContext(), get())
        initFirebase()
        checkNotificationPermission()

        setContent {
            App(root)
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission is granted, notifications can be shown
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Explain why the app needs this permission
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    private fun initFirebase() {
        Firebase.initialize(this)
        loadKoinModules(module {
            // Depends on Activity context
            factory { FirebaseAuthDataSource(this@MainActivity) }
            factory { GoogleAuthUiProvider(this@MainActivity, get(), get()) }
            
            // Notification related
            single<NotificationManager> { NotificationManagerImpl(this@MainActivity) }
            single { FCMTokenManager() }
            single<NotificationTopicManager> { NotificationTopicManagerImpl() }
            single<NotificationPermissionHandler> { NotificationPermissionHandlerImpl(this@MainActivity) }
        })
    }
}
