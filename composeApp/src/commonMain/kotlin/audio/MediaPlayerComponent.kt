package audio

interface MediaPlayerComponent {

    fun playMediaFile(uri: String)

    fun stopAllPlayedMedia()

}