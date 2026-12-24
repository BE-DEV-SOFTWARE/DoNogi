package com.bereydev.donogi.common

inline fun <reified T : Enum<T>> findEnumByNameOrNull(rawValue: String?): T? {
    return enumValues<T>().find {
        it.name.equals(rawValue, true)
    }
}
