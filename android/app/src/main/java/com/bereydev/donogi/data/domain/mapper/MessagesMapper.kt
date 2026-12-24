package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.data.domain.model.ConversationState
import com.bereydev.donogi.data.domain.model.Message
import com.bereydev.donogi.data.network.model.chat.ConversationDto
import com.bereydev.donogi.data.network.model.chat.MessageDto
import javax.inject.Inject

class MessagesMapper @Inject constructor(
    private val advertisementMapper: AdvertisementMapper
) {
    fun mapToDomain(
        conversationDto: ConversationDto,
        currentUserId: String
    ): ConversationState {
        val advertisement = advertisementMapper.mapToAdvertisement(conversationDto.advertisement)
        return ConversationState(
            recipientName = conversationDto.contactUsername,
            advertisementId = advertisement.id,
            advertisementHeaderPicture = advertisement.pictures.first(),
            initialMessages = mapMessagesToDomain(
                conversationDto.messages,
                currentUserId
            )
        )
    }

    private fun mapMessagesToDomain(
        messages: List<MessageDto>,
        currentUserId: String
    ): List<Message> {
        return messages.map {
            mapMessageToDomain(it, currentUserId)
        }
    }

    fun mapMessageToDomain(message: MessageDto, currentUserId: String): Message {
        return with(message) {
            Message(
                content = content,
                time = createdAt,
                ownMessage = message.senderId == currentUserId
            )
        }
    }
}
