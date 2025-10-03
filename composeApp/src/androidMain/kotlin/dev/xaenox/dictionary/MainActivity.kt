package dev.xaenox.dictionary

import App
import analytics.AnalyticsFacade
import analytics.ComposedAnalyticsTrackerQualifier
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.arkivanov.decompose.defaultComponentContext
import com.google.firebase.Firebase
import com.google.firebase.initialize
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import notifications.NotificationPermissionHandler
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import root.DefaultRootComponent
import utils.Logger
import utils.safeLaunch

class MainActivity : ComponentActivity(), KoinComponent {
    private val activityProvider: ActivityProvider by inject()
    
    // Pre-register the permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        pendingPermissionCallback?.invoke(isGranted)
        pendingPermissionCallback = null
    }
    
    private var pendingPermissionCallback: ((Boolean) -> Unit)? = null

    fun requestPermission(permission: String, callback: (Boolean) -> Unit) {
        pendingPermissionCallback = callback
        permissionLauncher.launch(permission)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge display
        enableEdgeToEdge()
        
        Logger.init(BuildConfig.DEBUG)
        val root = DefaultRootComponent(defaultComponentContext(), get(), get(ComposedAnalyticsTrackerQualifier))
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

    override fun onDestroy() {
        super.onDestroy()
        activityProvider.setMainActivity(null)
    }

    private fun initFirebase() {
        Firebase.initialize(this)
    }
}

class ActivityProvider(private val scope: CoroutineScope) {
    @Volatile
    private var currentActivity: MainActivity? = null
    private val activityAvailabilityFlow = MutableSharedFlow<MainActivity?>(replay = 1)
    
    companion object {
        private const val MAX_WAIT_TIME_MS = 10_000L // 10 seconds max wait
    }

    fun setMainActivity(mainActivity: MainActivity?) {
        Logger.d("Setting main activity to $mainActivity", "ActivityProvider")
        synchronized(this) {
            currentActivity = mainActivity
        }
        // Emit the new activity state
        scope.launch {
            activityAvailabilityFlow.emit(mainActivity)
        }
    }

    suspend fun getMainActivity(): MainActivity {
        // Fast path: if activity is available, return immediately
        synchronized(this) {
            currentActivity?.let { return it }
        }
        
        // Wait for activity to become available
        return withTimeoutOrNull(MAX_WAIT_TIME_MS) {
            activityAvailabilityFlow
                .filterNotNull()
                .first()
        } ?: error("MainActivity not available after ${MAX_WAIT_TIME_MS}ms")
    }
    
    fun getCurrentActivityOrNull(): MainActivity? {
        return synchronized(this) { currentActivity }
    }
}
