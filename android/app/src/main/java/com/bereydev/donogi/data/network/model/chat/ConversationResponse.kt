package com.bereydev.donogi.data.network.model.chat

import com.bereydev.donogi.data.network.model.AdvertisementDto
import com.google.gson.annotations.SerializedName

data class MessageDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("content")
    val content: String,
    // fixme this is no longer valid, relay on senderId. Make those non null
    @SerializedName("senderId")
    val senderId: String? = null,
    @SerializedName("receiverId")
    val receiverId: String? = null
//    @SerializedName("type")
//    val type: MessageType
)

data class ConversationDto(
    @SerializedName("contactUsername")
    val contactUsername: String,
    @SerializedName("id")
    val id: String,
    @SerializedName("messages")
    val messages: List<MessageDto>,
    @SerializedName("createdAt")
    val createdAt: String? = null,
    @SerializedName("advertisement")
    val advertisement: AdvertisementDto
)

data class ConversationListDto(
    @SerializedName("contactUsername")
    val contactUsername: String,
    @SerializedName("lastMessage")
    val lastMessage: MessageDto,
    @SerializedName("isRead")
    val isRead: Boolean,
    @SerializedName("id")
    val id: String,
    @SerializedName("createdAt")
    val createdAt: String
)

data class EmptyConversationDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("advertisementId")
    val advertisementId: String,
    @SerializedName("conversationAuthorId")
    val conversationAuthorId: String,
    @SerializedName("conversationReceiverId")
    val conversationReceiverId: String,
    @SerializedName("createdAt")
    val createdAt: String,
    @SerializedName("updatedAt")
    val updatedAt: String,
    @SerializedName("deletedAt")
    val deletedAt: String? = null
)

//enum class MessageType {
//    Sent, Received
//}

// FIXME BE: no schema defined for this
data class MessageRequest(
    @SerializedName("content")
    val content: String,
)