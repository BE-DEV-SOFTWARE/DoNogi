package com.bereydev.donogi.data.repository

import com.bereydev.donogi.data.domain.mapper.ConversationsMapper
import com.bereydev.donogi.data.domain.mapper.MessagesMapper
import com.bereydev.donogi.data.domain.model.Conversation
import com.bereydev.donogi.data.domain.model.ConversationState
import com.bereydev.donogi.data.domain.model.Message
import com.bereydev.donogi.data.network.DoNogiApi
import com.bereydev.donogi.data.network.checkError
import com.bereydev.donogi.data.network.model.chat.EmptyConversationDto
import com.bereydev.donogi.data.network.model.chat.MessageRequest
import com.bereydev.donogi.di.AppModule
import com.bereydev.donogi.di.CoroutineDispatcherHolder
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MessagesRepository @Inject constructor(
    @AppModule.FullDoNogiApi private val api: DoNogiApi,
    private val coroutineDispatcher: CoroutineDispatcherHolder,
    private val conversationsMapper: ConversationsMapper,
    private val messagesMapper: MessagesMapper
) {
    suspend fun createEmptyConversation(
        advertisementId: String
    ) : EmptyConversationDto {
        return withContext(coroutineDispatcher.IO) {
            val newConversation = api.createEmptyConversation(advertisementId).checkError()
            newConversation
        }
    }

    suspend fun sendMessage(
        conversationId: String,
        content: String,
        currentUserId: String
    ) : Message {
        return withContext(coroutineDispatcher.IO) {
            val messageToSendRequest = MessageRequest(content = content)
            val messageDto = api.sendMessage(conversationId, messageToSendRequest).checkError()
            messagesMapper.mapMessageToDomain(messageDto, currentUserId)
        }
    }

    suspend fun markConversationRead(id: String) {
        withContext(coroutineDispatcher.IO) {
            api.markConversationAsRead(id)
        }
    }

    suspend fun fetchConversations(): List<Conversation> {
        return withContext(coroutineDispatcher.IO) {
            val conversations = api.getConversations().checkError()
            conversationsMapper.mapToDomain(conversations)
        }
    }

    suspend fun fetchConversationMessages(
        conversationId: String,
        currentUserId: String
    ): ConversationState {
        return withContext(coroutineDispatcher.IO) {
            val conversation = api.getConversation(conversationId).checkError()
            messagesMapper.mapToDomain(conversation, currentUserId)
        }
    }
}
