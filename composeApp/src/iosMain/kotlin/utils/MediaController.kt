package utils

import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSURL

@OptIn(ExperimentalForeignApi::class)
actual class MediaController {
    private var audioPlayer: AVAudioPlayer? = null
    private val delegate = AVAudioPlayerDelegate {
        stopSound()
    }

    // TODO: Wrap in coroutine
    actual suspend fun playSound(uri: String) {
        audioPlayer = AVAudioPlayer(NSURL(string = uri), null).apply {
            this.delegate = this@MediaController.delegate
            prepareToPlay()
            play()
        }

    }

    // TODO: Wrap in coroutine
    actual fun stopSound() {
        audioPlayer?.takeIf { it.isPlaying() }?.pause()
    }

}