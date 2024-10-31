package audio

import com.arkivanov.decompose.ComponentContext
import utils.MediaController
import utils.componentScope
import utils.safeLaunch

interface MediaPlayerComponent {

    fun playMediaFile(uri: String)

    fun stopAllPlayedMedia()

}

class DefaultMediaPlayerComponent(
    componentContext: ComponentContext,
    private val mediaController: MediaController
) : MediaPlayerComponent, ComponentContext by componentContext {

    override fun playMediaFile(uri: String) {
        componentScope.safeLaunch {
            mediaController.playSound(uri)
        }
    }

    override fun stopAllPlayedMedia() {
        mediaController.stopSound()
    }


}
