package com.bereydev.donogi.common

import org.joda.time.format.ISODateTimeFormat
import java.util.Date

/**
 * Extensions for parsing date which we got from server as String, to Date/long objects.
 * String should be in following format
 * "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" ex: "2020-03-13T09:16:49.200Z"
 */
fun String.asUTCDate(): Date? {
    return runCatching {
        ISODateTimeFormat.dateTimeParser().parseDateTime(this).toDate()
    }.getOrNull()
}
