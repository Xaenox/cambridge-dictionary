package message.domain

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import message.domain.Message

class MessageInteractor {
    private val channel: Channel<Message> = Channel(capacity = Channel.BUFFERED)
    val messages: ReceiveChannel<Message>
        get() = channel

    suspend fun sendMessage(message: Message) {
        channel.send(message)
    }
}