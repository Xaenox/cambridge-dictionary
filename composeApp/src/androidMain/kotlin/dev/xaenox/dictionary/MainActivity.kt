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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import notifications.NotificationPermissionHandler
import org.koin.androidx.scope.activityScope
import org.koin.androidx.scope.scope
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import root.DefaultRootComponent
import utils.Logger
import utils.safeLaunch
import kotlin.coroutines.suspendCoroutine

class MainActivity : ComponentActivity(), KoinComponent {
    private val activityProvider: ActivityProvider by inject()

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
        activityProvider.setMainActivity(this)

        CoroutineScope(Dispatchers.Main.immediate).safeLaunch {
            val notificationPermissionHandler: NotificationPermissionHandler = get()
            notificationPermissionHandler.checkNotificationPermission()
        }

        setContent {
            App(root)
        }
    }

    override fun onStop() {
        super.onStop()
        activityProvider.setMainActivity(null)
    }

    private fun initFirebase() {
        Firebase.initialize(this)
    }
}

class ActivityProvider(private val scope: CoroutineScope) {
    var currentActivity: MainActivity? = null
        private set

    fun setMainActivity(mainActivity: MainActivity?) {
        Logger.d("Setting main activity to $mainActivity", "ActivityProvider")
        currentActivity = mainActivity
    }

    suspend fun getMainActivity(): MainActivity {
        return suspendCoroutine { continuation ->
            var activity: MainActivity? = currentActivity
            scope.launch {
                while (currentActivity == null && isActive) {
                    Logger.d("Waiting for main activity", "ActivityProvider")
                    delay(100)
                    activity = currentActivity
                }

                val result = if (activity == null) {
                    Result.failure(NullPointerException("Activity is null"))
                } else {
                    Result.success(activity!!)
                }
                continuation.resumeWith(result)
            }
        }
    }
}
