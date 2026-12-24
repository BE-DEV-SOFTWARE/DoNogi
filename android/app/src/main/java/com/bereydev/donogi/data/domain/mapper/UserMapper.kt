package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.common.findEnumByNameOrNull
import com.bereydev.donogi.data.domain.model.Language
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.domain.model.UserRole
import com.bereydev.donogi.data.network.model.UserDto

fun UserDto.toDomain() = User(
    id = id,
    email = email,
    username = username,
    role = role?.let { findEnumByNameOrNull<UserRole>(it) },
    language = language?.let { findEnumByNameOrNull<Language>(it) }
)
