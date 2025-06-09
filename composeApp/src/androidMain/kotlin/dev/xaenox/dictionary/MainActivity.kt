package dev.xaenox.dictionary

import App
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import kotlinx.coroutines.*
import notifications.NotificationPermissionHandler
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import root.DefaultRootComponent
import utils.Logger
import utils.safeLaunch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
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
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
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

    private val maxAttempts = 100

    fun setMainActivity(mainActivity: MainActivity?) {
        Logger.d("Setting main activity to $mainActivity", "ActivityProvider")
        currentActivity = mainActivity
    }

    suspend fun getMainActivity(): MainActivity {
        return suspendCoroutine { continuation ->
            var activity: MainActivity? = currentActivity
            var attempts = 0
            scope.launch {
                while (isActive && attempts < maxAttempts && activity == null) {
                    Logger.d("Waiting for main activity", "ActivityProvider")
                    delay(100)
                    attempts++
                    activity = currentActivity
                }

                val finalActivity = activity
                if (finalActivity != null) {
                    continuation.resume(finalActivity)
                } else {
                    continuation.resumeWithException(NullPointerException("Activity is null after $maxAttempts attempts"))
                }
            }
        }
    }
}
