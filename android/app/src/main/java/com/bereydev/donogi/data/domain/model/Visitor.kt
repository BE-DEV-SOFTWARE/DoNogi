package com.bereydev.donogi.data.domain.model

data class Visitor(
    val role: Role,
    val language: Language,
    val deviceId: String,
    val osVersion: String,
)
