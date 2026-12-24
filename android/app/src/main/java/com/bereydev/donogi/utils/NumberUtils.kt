package com.bereydev.donogi.utils

fun String.extractDoubleNumber(): Double? {
    val regex = """(\d+\.\d+)""".toRegex()
    val matchResult = regex.find(this)

    return matchResult?.value?.toDoubleOrNull()
}