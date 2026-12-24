package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.Cowpeas
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.MustardBrown
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular24
import com.kizitonwose.calendar.compose.CalendarLayoutInfo
import com.kizitonwose.calendar.compose.CalendarState
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.nextMonth
import com.kizitonwose.calendar.core.previousMonth
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    selectedDateDefault: LocalDate?,
    onDateClick: (date: LocalDate) -> Unit
) {
    val currentMonth: YearMonth = remember {
        YearMonth.now()
    }
    val startMonth = remember { currentMonth.minusMonths(500) }
    val endMonth = remember { currentMonth.plusMonths(500) }
    val daysOfWeek = remember { daysOfWeek() }

    val calendarState = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first()
    )
    val visibleMonth = rememberFirstMostVisibleMonth(calendarState, viewportPercent = 90f)
    val today = remember { LocalDate.now() }

    val coroutineScope = rememberCoroutineScope()

    var selectedDate by remember {
        mutableStateOf(selectedDateDefault)
    }

    Column(modifier = modifier) {
        SimpleCalendarTitle(
            modifier = Modifier.padding(
                vertical = 18.dp,
            ),
            currentMonth = visibleMonth.yearMonth,
            goToPrevious = {
                coroutineScope.launch {
                    calendarState.animateScrollToMonth(calendarState.firstVisibleMonth.yearMonth.previousMonth)
                }
            },
            goToNext = {
                coroutineScope.launch {
                    calendarState.animateScrollToMonth(calendarState.firstVisibleMonth.yearMonth.nextMonth)
                }
            },
        )
        HorizontalCalendar(
            state = calendarState,
            dayContent = { value ->
                Day(
                    day = value,
                    today = today,
                    selectedDate = selectedDate,
                    onClick = { day ->
                        when(day.position) {
                            DayPosition.InDate -> {
                                selectedDate = day.date
                                onDateClick(day.date)
                                coroutineScope.launch {
                                    calendarState.animateScrollToMonth(calendarState.firstVisibleMonth.yearMonth.previousMonth)
                                }
                            }
                            DayPosition.MonthDate -> {
                                if(day.date <= LocalDate.now() && day.date >= today.minusMonths(3)) {
                                    selectedDate = day.date
                                    onDateClick(day.date)
                                }
                            }
                            DayPosition.OutDate -> {
                                if(day.date <= LocalDate.now()) {
                                    selectedDate = day.date
                                    onDateClick(day.date)
                                    coroutineScope.launch {
                                        calendarState.animateScrollToMonth(calendarState.firstVisibleMonth.yearMonth.nextMonth)
                                    }
                                }
                            }
                        }
                    }
                )
            },
            monthHeader = {
                MonthHeader(daysOfWeek = daysOfWeek)
            }
        )
    }
}

@Composable
fun SimpleCalendarTitle(
    modifier: Modifier = Modifier,
    currentMonth: YearMonth,
    goToPrevious: () -> Unit,
    goToNext: () -> Unit,
) {
    val locale = LocalContext.current.resources.configuration.locales[0]

    val year = currentMonth.year
    val month = currentMonth.month
    Row(
        modifier = modifier.height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${month.getDisplayName(TextStyle.FULL_STANDALONE, locale)} $year",
            style = PoppinsRegular24,
            color = Cowpeas,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.weight(1f))
        CalendarNavigationIcon(
            icon = painterResource(id = R.drawable.arrow_back_small),
            contentDescription = "Previous",
            onClick = goToPrevious
        )
        Spacer(modifier = Modifier.width(5.dp))
        CalendarNavigationIcon(
            icon = painterResource(id = R.drawable.arrow_front_small),
            contentDescription = "Next",
            onClick = goToNext,
        )
    }
}

@Composable
private fun CalendarNavigationIcon(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxHeight()
        .aspectRatio(1f)
        .clip(shape = CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
) {
    Icon(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
            .align(Alignment.Center),
        painter = icon,
        contentDescription = contentDescription,
        tint = Color.Unspecified
    )
}

@Composable
fun Day(day: CalendarDay, today: LocalDate, selectedDate: LocalDate?, onClick: (CalendarDay) -> Unit) {
    var textColor = Color.Transparent
    var fontWeight = FontWeight.Normal
    Box(
        modifier = Modifier
            .aspectRatio(1f) // This is important for square sizing!
            .clickableWithoutIndication(
                onClick = { onClick(day) },
            )
            .backgroundHighlight(
                day = day,
                today = today,
                selectedDate = selectedDate,
                textColor = {
                    textColor = it
                },
                fontWeight = {
                    fontWeight = it
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            style = PoppinsRegular16,
            color = textColor,
            fontWeight = fontWeight
        )
    }
}

@Composable
fun MonthHeader(daysOfWeek: List<DayOfWeek>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        daysOfWeek.map { dayOfWeek ->
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                text = stringResource(
                    id = when (dayOfWeek.value) {
                        1 -> R.string.mon
                        2 -> R.string.tue
                        3 -> R.string.wed
                        4 -> R.string.thu
                        5 -> R.string.fri
                        6 -> R.string.sat
                        else -> R.string.sun
                    }
                ),
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

fun Modifier.backgroundHighlight(
    day: CalendarDay,
    today: LocalDate,
    selectedDate: LocalDate?,
    textColor: (Color) -> Unit,
    fontWeight: (FontWeight) -> Unit
): Modifier = composed {
    val padding = 5.dp
    when (day.position) {
        DayPosition.MonthDate -> {
            when {
                selectedDate == day.date -> {
                    textColor(Color.White)
                    fontWeight(FontWeight.Bold)
                    padding(padding)
                        .background(color = Cowpeas, shape = CircleShape)
                }
                day.date == today -> {
                    textColor(Color.White)
                    fontWeight(FontWeight.Bold)
                    padding(padding)
                        .border(
                            width = 1.dp,
                            shape = CircleShape,
                            color = Cowpeas,
                        )
                        .background(color = MustardBrown, shape = CircleShape)
                }
                day.date > today || day.date < today.minusMonths(3) -> {
                    textColor(GrayNo4)
                    fontWeight(FontWeight.Normal)
                    padding(padding)
                        .background(color = DoNogiColor.Gray, shape = CircleShape)
                }
                else -> {
                    textColor(Color.White)
                    fontWeight(FontWeight.Bold)
                    padding(padding)
                        .background(color = MustardBrown, shape = CircleShape)
                }
            }
        }

        DayPosition.InDate -> {
            if(day.date > today || day.date < today.minusMonths(3)){
                textColor(GrayNo4)
                fontWeight(FontWeight.Normal)
                padding(padding)
                    .background(color = DoNogiColor.Gray, shape = CircleShape)
            } else {
                textColor(GrayNo4)
                fontWeight(FontWeight.Normal)
                padding(padding)
                    .background(color = Color.White, shape = CircleShape)
            }
        }

        DayPosition.OutDate -> {
            if (day.date > today || day.date < today.minusMonths(3)) {
                textColor(GrayNo4)
                fontWeight(FontWeight.Normal)
                padding(padding)
                    .background(color = DoNogiColor.Gray, shape = CircleShape)
            } else {
                textColor(GrayNo4)
                fontWeight(FontWeight.Normal)
                padding(padding)
                    .background(color = Color.White, shape = CircleShape)
            }
        }
    }
}

@Composable
fun rememberFirstMostVisibleMonth(
    state: CalendarState,
    viewportPercent: Float = 50f,
): CalendarMonth {
    val visibleMonth = remember(state) { mutableStateOf(state.firstVisibleMonth) }
    LaunchedEffect(state) {
        snapshotFlow { state.layoutInfo.firstMostVisibleMonth(viewportPercent) }
            .filterNotNull()
            .collect { month -> visibleMonth.value = month }
    }
    return visibleMonth.value
}

private fun CalendarLayoutInfo.firstMostVisibleMonth(viewportPercent: Float = 50f): CalendarMonth? {
    return if (visibleMonthsInfo.isEmpty()) {
        null
    } else {
        val viewportSize = (viewportEndOffset + viewportStartOffset) * viewportPercent / 100f
        visibleMonthsInfo.firstOrNull { itemInfo ->
            if (itemInfo.offset < 0) {
                itemInfo.offset + itemInfo.size >= viewportSize
            } else {
                itemInfo.size - itemInfo.offset >= viewportSize
            }
        }?.month
    }
}

@Preview(showBackground = true)
@Composable
fun SimpleCalendarTitleReview() {
    SimpleCalendarTitle(
        currentMonth = YearMonth.now(),
        goToPrevious = {},
        goToNext = {},
    )
}
