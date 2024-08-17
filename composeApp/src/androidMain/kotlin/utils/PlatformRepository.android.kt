package utils

import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import androidx.core.net.toUri

actual class PlatformInteractionRepository(
    private val context: Context
) {
    actual fun openLink(uri: String) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri.toUri()).addFlags(FLAG_ACTIVITY_NEW_TASK)
        )
    }

}