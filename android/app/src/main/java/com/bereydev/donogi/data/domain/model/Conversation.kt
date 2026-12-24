package com.bereydev.donogi.data.domain.model

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.toMutableStateList

data class Conversation(
    val id: String,
    val contactUserName: String,
    val lastMessage: String,
    val lastMessageTime: String,
    val isRead: Boolean
)

@Immutable
data class Message(
    val content: String,
    val time: String,
    val ownMessage: Boolean = false
)

data class ConversationState(
    val recipientName: String = "",
    val advertisementId: String = "",
    val advertisementHeaderPicture: String = "",
    val initialMessages: List<Message> = emptyList()
) {
    private val _messages: MutableList<Message> = initialMessages.toMutableStateList()
    val messages: List<Message> = _messages

    fun onNewMessage(msg: Message) {
        _messages.add(msg)
    }
}
