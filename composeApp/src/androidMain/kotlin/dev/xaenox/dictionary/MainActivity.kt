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
import java.lang.ref.WeakReference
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
        try {
            activityProvider.setMainActivity(null)
        } catch (e: Exception) {
            Logger.e("Failed to clear activity provider", "MainActivity", e)
        }
        super.onDestroy()
    }

    private fun initFirebase() {
        Firebase.initialize(this)
    }
}

class ActivityProvider(private val scope: CoroutineScope) {
    // WeakReference prevents memory leaks if Activity is not properly cleared
    private var currentActivityRef: WeakReference<MainActivity>? = null

    // StateFlow is simpler than MutableSharedFlow for single-value state
    private val _activityState = MutableStateFlow<MainActivity?>(null)

    companion object {
        private const val MAX_WAIT_TIME_MS = 10_000L // 10 seconds max wait
        private const val TAG = "ActivityProvider"
    }

    fun setMainActivity(mainActivity: MainActivity?) {
        Logger.d("Setting main activity to $mainActivity", TAG)
        synchronized(this) {
            currentActivityRef = mainActivity?.let { WeakReference(it) }
        }
        _activityState.value = mainActivity
    }

    /**
     * Returns Result.success with MainActivity if available,
     * or Result.failure with ActivityNotAvailableException if not available after timeout.
     */
    suspend fun getMainActivity(): Result<MainActivity> {
        // Fast path: if activity is available, return immediately
        synchronized(this) {
            currentActivityRef?.get()?.let {
                return Result.success(it)
            }
        }

        // Wait for activity to become available
        return withTimeoutOrNull(MAX_WAIT_TIME_MS) {
            _activityState
                .filterNotNull()
                .first()
                .let { Result.success(it) }
        } ?: Result.failure(ActivityNotAvailableException())
    }

    fun getCurrentActivityOrNull(): MainActivity? {
        return synchronized(this) { currentActivityRef?.get() }
    }
}

class ActivityNotAvailableException : Exception("MainActivity not available")
