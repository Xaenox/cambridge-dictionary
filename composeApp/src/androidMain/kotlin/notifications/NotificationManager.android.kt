package notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dev.hut.dictionary.R

class NotificationManagerImpl(private val context: Context) : NotificationManager {
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_WORD_OF_THE_DAY,
                    "Word of the Day",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily notifications for new words"
                },
                NotificationChannel(
                    CHANNEL_NEW_FEATURES,
                    "New Features",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Updates about new app features"
                },
                NotificationChannel(
                    CHANNEL_WEEKLY_DIGEST,
                    "Weekly Digest",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Weekly summary of your learning progress"
                }
            )
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { channel ->
                notificationManager.createNotificationChannel(channel)
            }
        }
    }
    
    fun showWordOfTheDayNotification(word: String, definition: String) {
        showNotification(
            channelId = CHANNEL_WORD_OF_THE_DAY,
            title = "Word of the Day: $word",
            content = definition,
            notificationId = NOTIFICATION_ID_WORD_OF_THE_DAY
        )
    }
    
    fun showNewFeatureNotification(title: String, content: String) {
        showNotification(
            channelId = CHANNEL_NEW_FEATURES,
            title = title,
            content = content,
            notificationId = NOTIFICATION_ID_NEW_FEATURES
        )
    }
    
    fun showWeeklyDigestNotification(title: String, content: String) {
        showNotification(
            channelId = CHANNEL_WEEKLY_DIGEST,
            title = title,
            content = content,
            notificationId = NOTIFICATION_ID_WEEKLY_DIGEST
        )
    }
    
    private fun showNotification(
        channelId: String,
        title: String,
        content: String,
        notificationId: Int
    ) {
        try {
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
            
            with(NotificationManagerCompat.from(context)) {
                if (areNotificationsEnabled()) {
                    notify(notificationId, builder.build())
                }
            }
        } catch (e: SecurityException) {
            // Handle the case where notification permission is not granted
            // You might want to log this or handle it in some way
        }
    }

    private fun NotificationManagerCompat.areNotificationsEnabled(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            areNotificationsEnabled() && context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            areNotificationsEnabled()
        }
    }
    
    companion object {
        private const val CHANNEL_WORD_OF_THE_DAY = "word_of_the_day"
        private const val CHANNEL_NEW_FEATURES = "new_features"
        private const val CHANNEL_WEEKLY_DIGEST = "weekly_digest"
        
        private const val NOTIFICATION_ID_WORD_OF_THE_DAY = 1
        private const val NOTIFICATION_ID_NEW_FEATURES = 2
        private const val NOTIFICATION_ID_WEEKLY_DIGEST = 3
    }
}
package notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dev.hut.dictionary.R

class NotificationManagerImpl(private val context: Context) : NotificationManager {
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_WORD_OF_THE_DAY,
                    "Word of the Day",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily notifications for new words"
                },
                NotificationChannel(
                    CHANNEL_NEW_FEATURES,
                    "New Features",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Updates about new app features"
                },
                NotificationChannel(
                    CHANNEL_WEEKLY_DIGEST,
                    "Weekly Digest",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Weekly summary of your learning progress"
                }
            )
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            channels.forEach { channel ->
                notificationManager.createNotificationChannel(channel)
            }
        }
    }
    
    override fun showWordOfTheDayNotification(word: String, definition: String) {
        showNotification(
            channelId = CHANNEL_WORD_OF_THE_DAY,
            title = "Word of the Day: $word",
            content = definition,
            notificationId = NOTIFICATION_ID_WORD_OF_THE_DAY
        )
    }
    
    override fun showNewFeatureNotification(title: String, content: String) {
        showNotification(
            channelId = CHANNEL_NEW_FEATURES,
            title = title,
            content = content,
            notificationId = NOTIFICATION_ID_NEW_FEATURES
        )
    }
    
    override fun showWeeklyDigestNotification(title: String, content: String) {
        showNotification(
            channelId = CHANNEL_WEEKLY_DIGEST,
            title = title,
            content = content,
            notificationId = NOTIFICATION_ID_WEEKLY_DIGEST
        )
    }
    
    private fun showNotification(
        channelId: String,
        title: String,
        content: String,
        notificationId: Int
    ) {
        try {
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
            
            with(NotificationManagerCompat.from(context)) {
                if (areNotificationsEnabled()) {
                    notify(notificationId, builder.build())
                }
            }
        } catch (e: SecurityException) {
            // Handle the case where notification permission is not granted
        }
    }

    private fun NotificationManagerCompat.areNotificationsEnabled(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            areNotificationsEnabled() && context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            areNotificationsEnabled()
        }
    }
    
    companion object {
        private const val CHANNEL_WORD_OF_THE_DAY = "word_of_the_day"
        private const val CHANNEL_NEW_FEATURES = "new_features"
        private const val CHANNEL_WEEKLY_DIGEST = "weekly_digest"
        
        private const val NOTIFICATION_ID_WORD_OF_THE_DAY = 1
        private const val NOTIFICATION_ID_NEW_FEATURES = 2
        private const val NOTIFICATION_ID_WEEKLY_DIGEST = 3
    }
}
