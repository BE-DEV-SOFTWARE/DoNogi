package com.bereydev.donogi.utils

import android.text.format.DateUtils
import com.bereydev.donogi.R
import com.bereydev.donogi.common.DateTimeProvider
import com.bereydev.donogi.common.asUTCDate
import com.bereydev.donogi.data.repository.LanguageRepository
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class TimeFormatter @Inject constructor(
    private val dateTimeProvider: DateTimeProvider,
    private val languageRepository: LanguageRepository
) {

    private val hourMinuteDateFormat by lazy {
        SimpleDateFormat(HOUR_MINUTE_TIME_FORMAT, Locale.getDefault())
    }

    private val dayMonthYearFormat by lazy {
        SimpleDateFormat(DAY_MONTH_YEAR_FORMAT, Locale.getDefault())
    }

    fun formatToHourAndMinute(
        date: String?
    ): String? {
        return runCatching {
            date?.asUTCDate()?.let {
                val hourAndMinute: String = dayMonthYearFormat.format(it)
                hourAndMinute
            }
        }.getOrNull()
    }

    suspend fun getReadableComponentPublishTime(
        publishTime: String,
    ): String? {
        val publishTimeDate = publishTime.asUTCDate()
        return publishTimeDate?.let {
            getReadableComponentPublishTime(it, dateTimeProvider)
        }
    }

    private suspend fun getReadableComponentPublishTime(
        publishTime: Date,
        dateTimeProvider: DateTimeProvider
    ): String? {
        val timeDiff = dateTimeProvider.getMillis() - publishTime.time
        return runCatching {
            when {
                timeDiff < DateUtils.DAY_IN_MILLIS -> {
                    val hourAndMinute: String = hourMinuteDateFormat.format(publishTime)
                    languageRepository.getCurrentContextWithLocale().getString(
                        R.string.published_time_today
                    ).format(hourAndMinute)
                }
                timeDiff < DateUtils.DAY_IN_MILLIS * 2 -> {
                    val hourAndMinute: String = hourMinuteDateFormat.format(publishTime)
                    languageRepository.getCurrentContextWithLocale().getString(
                        R.string.published_time_yesterday
                    ).format(hourAndMinute)
                }
                else -> {
                    languageRepository.getCurrentContextWithLocale().getString(
                        R.string.published_time_days
                    ).format(timeDiff.div(DateUtils.DAY_IN_MILLIS).toInt())
                }
            }.apply { removeLeadingZero(this) }
        }.onFailure {
            Timber.e("Error parsing time: $it")
        }.getOrNull()
    }

    private fun removeLeadingZero(dateTimeString: String) =
        if (dateTimeString.getOrNull(0) == '0') dateTimeString.substring(1) else dateTimeString

    private companion object {
        private const val HOUR_MINUTE_TIME_FORMAT = "HH:mm"
        private const val DAY_MONTH_YEAR_FORMAT = "dd.MM.yyyy"
    }
}
