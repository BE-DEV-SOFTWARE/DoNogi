package com.bereydev.donogi.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.data.domain.model.Conversation
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.TopBlurShadow
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.Cornsilk
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsBold20
import com.bereydev.donogi.ui.theme.PoppinsBold28
import com.bereydev.donogi.ui.theme.PoppinsMedium20
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

enum class InputSelector {
    NONE
}

@Composable
fun ConversationsScreen(
    state: ConversationScreenState,
    modifier: Modifier = Modifier,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
    onConversationClicked: (adId: String, currentUserId: String?) -> Unit
) {
    DoNogiGlobalStateScreenWrapper(
        showLoading = state.isLoading,
        showError = state.isError,
        showAuthError = state.isUserLoggedIn.not() || state.isAuthError,
        backButtonVisible = false,
        navBarShown = true,
        onCreateAccountClick = onCreateAccountClick,
        onLoginClick = onLoginClick
    ) {
        if (!state.isLoading) {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    ConversationsHeader(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        unreadMessagesCount = state.conversations.filter { !it.isRead }.size
                    )
                    Spacer(modifier = Modifier.height(Spacing.spacing02))
                    HorizontalDivider(thickness = 1.dp, color = CrushedAlmond)
                }
                items(state.conversations) { conversation ->
                    ConversationItem(
                        author = conversation.contactUserName,
                        time = conversation.lastMessageTime,
                        messageRead = conversation.isRead,
                        messagePreview = conversation.lastMessage,
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clickableWithoutIndication {
                                onConversationClicked.invoke(conversation.id, state.userId)
                            }
                    )
                    HorizontalDivider(thickness = 1.dp, color = CrushedAlmond)
                }
                item {
                    Spacer(modifier = Modifier.height(40.dp + BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
                }
            }
            TopBlurShadow(
                height = 15.dp,
                brush = DoNogiColor.TopBackgroundBlurBrush
            )
        }
    }
}

@Composable
fun ConversationsHeader(
    modifier: Modifier = Modifier,
    unreadMessagesCount: Int
) {
    Text(
        text = "Messages ($unreadMessagesCount)",
        style = PoppinsBold28,
        color = DynamicBlack,
        modifier = modifier,
        textAlign = TextAlign.Start
    )
}

@Composable
fun ConversationItem(
    author: String,
    time: String,
    messagePreview: String,
    messageRead: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        Spacer(modifier = Modifier.height(Spacing.spacing04))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            if (messageRead) {
                Text(
                    text = author,
                    style = PoppinsMedium20,
                    color = GrayNo4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                GradientText(
                    text = author,
                    style = PoppinsBold20
                )
            }
            Spacer(modifier = Modifier.width(Spacing.spacing02))
            Text(
                text = time,
                style = PoppinsRegular18,
                color = GrayNo3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(Spacing.spacing02))
        Text(
            text = messagePreview,
            style = PoppinsRegular16,
            color = GrayNo4,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(Spacing.spacing04))
    }
}

@Composable
@Preview
fun ConversationScreenPreview() {
    PhonePreviewAppTheme(
        previewBackgroundColor = Cornsilk
    ) {
        ConversationsScreen(
            state = ConversationScreenState(
                conversations = listOf(
                    Conversation(
                        id = "1",
                        contactUserName = "pantadeusz88",
                        lastMessage = "Hi! I saw that you were looking for a dog, I found similar one, but in place that...",
                        lastMessageTime = "today at 17:34",
                        isRead = true
                    ),
                    Conversation(
                        id = "2",
                        contactUserName = "izabela-lecka",
                        lastMessage = "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far...",
                        lastMessageTime = "today at 17:34",
                        isRead = true
                    ),
                    Conversation(
                        id = "3",
                        contactUserName = "rejmont",
                        lastMessage = "Some message",
                        lastMessageTime = "today at 17:34",
                        isRead = true
                    ),
                )
            ),
            onLoginClick = {},
            onCreateAccountClick = {}
        ) { _, _ -> }
    }
}
@Composable
@Preview
fun ConversationItemPreview() {
    PhonePreviewAppTheme {
        ConversationItem(
            author = "pantadeusz88",
            time = "today at 17:34",
            messageRead = false,
            messagePreview = "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far..."
        )
    }
}

@Composable
@Preview
fun ConversationItemReadPreview() {
    PhonePreviewAppTheme {
        ConversationItem(
            author = "pantadeusz88",
            time = "today at 17:34",
            messageRead = true,
            messagePreview = "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far..."
        )
    }
}
