package audio

import com.arkivanov.decompose.ComponentContext
import utils.MediaController

interface MediaPlayerComponent {

    fun playMediaFile(uri: String)

    fun stopAllPlayedMedia()

}

class DefaultMediaPlayerComponent(
    componentContext: ComponentContext,
    private val mediaController: MediaController
) : MediaPlayerComponent, ComponentContext by componentContext {

    override fun playMediaFile(uri: String) {
        mediaController.playSound(uri)
    }

    override fun stopAllPlayedMedia() {
        mediaController.stopSound()
    }


}
