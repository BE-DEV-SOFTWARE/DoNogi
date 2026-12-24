package com.bereydev.donogi.common

import org.joda.time.DateTime
import javax.inject.Inject

class DateTimeProvider @Inject constructor() {
    fun getMillis(): Long {
        return DateTime().millis
    }
}
