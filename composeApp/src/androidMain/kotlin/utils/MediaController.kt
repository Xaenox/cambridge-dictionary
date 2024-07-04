package utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri

actual class MediaController(
    private val applicationContext: Context
) {
    private var mediaPlayer: MediaPlayer? = null

    actual fun playSound(uri: String) {
        val myUri: Uri = Uri.parse(uri)
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(applicationContext, myUri)
            prepare()
            start()
        }
    }

    actual fun stopSound() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}