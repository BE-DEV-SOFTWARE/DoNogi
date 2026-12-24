package com.bereydev.donogi.ui.add

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.ui.theme.AutumnAvenue
import com.bereydev.donogi.ui.theme.Tabasco

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProgressPageIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    currentPageColor: Color = Tabasco,
    otherPageColor: Color = AutumnAvenue
) {
    Row(
        Modifier
            .wrapContentHeight(
                align = Alignment.CenterVertically
            )
            .fillMaxWidth()
            .then(modifier),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(pagerState.pageCount) { iteration ->
            val color = if (pagerState.currentPage >= iteration) {
                currentPageColor
            } else otherPageColor
            val size = if (pagerState.currentPage == iteration) 15.dp else 11.dp
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(color)
                    .size(size)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PageIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    currentPageColor: Color = Tabasco,
    otherPageColor: Color = AutumnAvenue
) {
    Row(
        Modifier
            .wrapContentHeight(
                align = Alignment.CenterVertically
            )
            .fillMaxWidth()
            .then(modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(pagerState.pageCount) { iteration ->
            val color = if (pagerState.currentPage == iteration) {
                currentPageColor
            } else otherPageColor
            val size = if (pagerState.currentPage == iteration) 15.dp else 11.dp
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(color)
                    .size(size)
            )
        }
    }
}
