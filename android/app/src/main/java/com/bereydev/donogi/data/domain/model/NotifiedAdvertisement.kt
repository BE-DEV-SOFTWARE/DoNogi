package com.bereydev.donogi.data.domain.model

data class NotifiedAdvertisement(
    val id: String,
    val advertisement: Advertisement,
    val isRead: Boolean
)
