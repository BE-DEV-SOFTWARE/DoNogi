package com.bereydev.donogi.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.data.domain.model.Message
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val itemsWidthPercent = Percentage.percent_90

@Composable
fun MessagesDoNogi(
    messages: List<Message>, // fixme its a list, so we should make it immutable or stabel
    scrollState: LazyListState,
    modifier: Modifier = Modifier,
    topSpace: Dp
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        LazyColumn(
            reverseLayout = false,
            state = scrollState,
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(topSpace))
            }
            items(messages) { message ->
                SingleMessage(
                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                    message = message.content,
                    isUserMe = message.ownMessage,
                    time = message.time
                )
                Spacer(modifier = Modifier.height(Spacing.spacing04))
            }
        }
    }
}

@Composable
fun SingleMessage(
    message: String,
    time: String,
    isUserMe: Boolean,
    modifier: Modifier = Modifier,
) {
    when (isUserMe) {
        true -> SentMessage(
            message = message,
            time = time,
            modifier = modifier
        )
        else -> ReceivedMessage(
            message = message,
            time = time,
            modifier = modifier
        )
    }
}

@Composable
fun ReceivedMessage(
    message: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ChatBubble(
            message = message,
            isUserMe = false,
            modifier = Modifier.weight(1f, false)
        )
        Spacer(modifier = Modifier.width(Spacing.spacing04))
        Text(
            text = time,
            style = PoppinsRegular14,
            color = GrayNo4,
            maxLines = 1
        )
    }
}

@Composable
fun SentMessage(
    message: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = time,
            style = PoppinsRegular14,
            color = GrayNo4,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(Spacing.spacing04))
        ChatBubble(
            message = message,
            isUserMe = true,
            modifier = Modifier.weight(1f, false)
        )
    }
}

@Preview
@Composable
fun MessagesPreview() {
    PhonePreviewAppTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            MessagesDoNogi(
                messages = listOf(
                    Message("Hi! I saw that you were looking for a dog, I found similar one, but in place that is far...", "Today 17:31", ownMessage = false),
                    Message("Omg, that’s great to hear! Can you send me some photos of him???", "Today 17:35", ownMessage = true),
                    Message("Sure!", "Today 18:31", ownMessage = false ),
                    Message("OMG IT’S HIM!!!!!!!", "Today 19:31", ownMessage = true),
                ),
                scrollState = rememberLazyListState(),
                topSpace = 0.dp
            )
        }
    }
}

@Preview
@Composable
fun MessageRowPreview() {
    PhonePreviewAppTheme {
        SingleMessage(
            message = "Omg, that’s great to hear! Can you send me some photos of him???",
            isUserMe = false,
            time = "Today 11:00"
        )
    }
}

@Preview
@Composable
fun MessageRowMePreview() {
    PhonePreviewAppTheme {
        SingleMessage(
            message = "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far...",
            isUserMe = true,
            time = "Today 11:00"
        )
    }
}
