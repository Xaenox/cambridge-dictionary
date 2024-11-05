package utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream


actual class MediaController(
    private val applicationContext: Context
) {
    private var mediaPlayer: MediaPlayer? = null

    private val httpClient by lazy { HttpClient {} }

    actual suspend fun playSound(uri: String) {
        val tempFile = withContext(Dispatchers.IO) {
            File.createTempFile("audio", ".mp3")
        }

        httpClient.prepareRequest {
            header("Connection", "keep-alive")
            header("User-Agent", "Mozilla/5.0 (Android)")
            url(uri)
        }.execute { resp ->
            FileOutputStream(tempFile).use { fos ->
                fos.write(resp.bodyAsBytes())
            }
        }

        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_UNKNOWN)
                    .build()
            )
            setDataSource(tempFile.path)
            prepareAsync()
            setOnPreparedListener {
                setVolume(1f, 1f)
                start()
                seekTo(0)
            }
        }
    }

    actual fun stopSound() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}