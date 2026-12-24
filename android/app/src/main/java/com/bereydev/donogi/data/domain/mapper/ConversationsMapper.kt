package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.data.domain.model.Conversation
import com.bereydev.donogi.data.network.model.chat.ConversationListDto
import javax.inject.Inject

class ConversationsMapper @Inject constructor() {
    fun mapToDomain(conversationListDto: List<ConversationListDto>): List<Conversation> {
        return conversationListDto.map {
            Conversation(
                contactUserName = it.contactUsername,
                lastMessageTime = it.lastMessage.createdAt,
                lastMessage = it.lastMessage.content,
                isRead = it.isRead,
                id = it.id
            )
        }
    }
}
