package utils

import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.Foundation.NSError
import platform.darwin.NSObject

class AVAudioPlayerDelegate(private val onFinishedPlaying: () -> Unit) : NSObject(),
    AVAudioPlayerDelegateProtocol {
    override fun audioPlayerDidFinishPlaying(
        player: AVAudioPlayer,
        successfully: Boolean,
    ) {
        onFinishedPlaying()
    }

    override fun audioPlayerDecodeErrorDidOccur(
        player: AVAudioPlayer,
        error: NSError?,
    ) {

    }

    override fun audioPlayerBeginInterruption(player: AVAudioPlayer) {

    }

    override fun audioPlayerEndInterruption(player: AVAudioPlayer) {

    }
}