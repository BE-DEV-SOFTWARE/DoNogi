package com.bereydev.donogi.data.domain.model

data class User(
    val id: String,
    val email: String? = null,
    val username: String? = null,
    val provider: Provider? = null,
    val socialId: String? = null,
    val banned: Boolean? = null,
    val role: UserRole? = null,
    val language: Language? = null,
    val statusInfo: StatusInfo? = null,
    val createdDate: String? = null,
    val updatedDate: String? = null,
    val lastLoginDate: String? = null,
    val deletedDate: String? = null,
    val deviceId: String? = null,
    val osVersion: String? = null
) {
    fun isVisitor() = role == UserRole.Visitor
    fun isUser() = role == UserRole.User
}

enum class UserRole {
    Visitor, User, Admin;
}

enum class Provider {
    Email, Facebook, Google, Apple
}

enum class Language {
    PL, EN
}

enum class StatusInfo {
    Active, Inactive
}
