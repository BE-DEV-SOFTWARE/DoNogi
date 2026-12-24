package com.bereydev.donogi.data.domain.model

data class User(
    val id: String,
    val email: String? = null,
    val username: String? = null,
    val role: UserRole? = null,
    val language: Language? = null
) {
    /** False for a [Guest], who can browse the ads without an account */
    fun isUser() = this != Guest

    companion object {
        val Guest = User(id = "")
    }
}

enum class UserRole {
    User, Moderator, Admin;
}

enum class Language {
    PL, EN
}
