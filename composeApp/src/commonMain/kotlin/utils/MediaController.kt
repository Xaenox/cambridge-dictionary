package utils

expect class MediaController {

    suspend fun playSound(uri: String)

    fun stopSound()

}