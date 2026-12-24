package com.bereydev.donogi.utils

import com.bereydev.donogi.R
import com.bereydev.donogi.common.DateTimeProvider
import com.bereydev.donogi.data.repository.LanguageRepository
import io.mockk.*
import junitparams.JUnitParamsRunner
import junitparams.NamedParameters
import junitparams.Parameters
import kotlinx.coroutines.test.runTest
import org.joda.time.DateTime
import org.junit.*
import org.junit.runner.*

@RunWith(JUnitParamsRunner::class)
class TimeFormatterTest {
    private val languageRepository: LanguageRepository = mockk {
        coEvery { getCurrentContextWithLocale().getString(R.string.published_time_today) } returns "Today at %s"
        coEvery { getCurrentContextWithLocale().getString(R.string.published_time_yesterday) } returns "Yesterday at %s"
        coEvery { getCurrentContextWithLocale().getString(R.string.published_time_days) } returns "%d days ago"
    }

    private val dateTimeProvider: DateTimeProvider = mockk(relaxed = true)

    private val cut by lazy {
        TimeFormatter(
            dateTimeProvider = dateTimeProvider,
            languageRepository = languageRepository
        )
    }

    @Test
    @Parameters(named = "getTimeParams")
    fun `test mapping`(
        currentTime: String,
        publishTime: String,
        expectedString: String
    ) = runTest {
        every { dateTimeProvider.getMillis() } returns DateTime.parse(currentTime).millis
        val result = cut.getReadableComponentPublishTime(publishTime)
        assert(result.equals(expectedString))
    }

    @NamedParameters("getTimeParams")
    fun getTimeParams() =
        arrayOf(
            // current time; publish time; expected string
            arrayOf("2023-11-21T20:16:49.200Z", "2023-11-21T02:16:49.200Z", "Today at 03:16"),
            arrayOf("2023-11-22T20:16:49.200Z", "2023-11-21T02:16:49.200Z", "Yesterday at 03:16"),
            arrayOf("2023-11-23T20:16:49.200Z", "2023-11-21T02:16:49.200Z", "2 days ago"),
            arrayOf("2023-11-30T20:16:49.200Z", "2023-11-21T02:16:49.200Z", "9 days ago"),
            arrayOf("2023-12-30T20:16:49.200Z", "2023-11-21T02:16:49.200Z", "39 days ago"),

        )
}
