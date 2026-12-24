package com.bereydev.donogi.data.domain.mapper

import com.bereydev.donogi.common.findEnumByNameOrNull
import com.bereydev.donogi.data.domain.model.Language
import com.bereydev.donogi.data.domain.model.Provider
import com.bereydev.donogi.data.domain.model.StatusInfo
import com.bereydev.donogi.data.domain.model.User
import com.bereydev.donogi.data.domain.model.UserRole
import com.bereydev.donogi.data.network.model.UserDto

fun UserDto.toDomain() = User(
    id = id,
    email = email,
    username = username,
    provider = provider?.let { findEnumByNameOrNull<Provider>(it) },
    socialId = socialId,
    banned = banned,
    role = role?.let { findEnumByNameOrNull<UserRole>(it) },
    language = language?.let { findEnumByNameOrNull<Language>(it) },
    statusInfo = statusInfo?.let { findEnumByNameOrNull<StatusInfo>(it) },
    createdDate = createdDate,
    updatedDate = updatedDate,
    lastLoginDate = lastLoginDate,
    deletedDate = deletedDate,
    deviceId = deviceId,
    osVersion = osVersion
)
