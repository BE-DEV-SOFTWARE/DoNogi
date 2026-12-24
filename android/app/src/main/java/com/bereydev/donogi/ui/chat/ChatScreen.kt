package com.bereydev.donogi.ui.chat

import android.view.ViewTreeObserver
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.ConversationState
import com.bereydev.donogi.data.domain.model.Message
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.PopupItem
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.BeigeShadow
import com.bereydev.donogi.ui.theme.Blue3
import com.bereydev.donogi.ui.theme.Cornsilk
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold24
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.theme.WhityCornsilk
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.utils.ClippedShadowSurface
import kotlinx.coroutines.launch

private val itemsWidthPercent = Percentage.percent_90

@Composable
fun ChatScreen(
    uiState: MessagesScreenState,
    modifier: Modifier = Modifier,
    onEvent: (MessageScreenEvent) -> Unit,
    onBackButtonClick: () -> Unit,
    onAdvertisementClick: (String) -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    val scrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    LaunchedEffect(uiState.conversation.messages) {
        scope.launch {
            if (uiState.conversation.messages.isNotEmpty()) {
                scrollState.scrollToItem(uiState.conversation.messages.size - 1)
            }
        }
    }

    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            val isKeyboardOpen = ViewCompat.getRootWindowInsets(view)
                ?.isVisible(WindowInsetsCompat.Type.ime()) ?: true
            if (isKeyboardOpen) {
                scope.launch {
                    // this (scrollState.layoutInfo.totalItemsCount) is life saver
                    scrollState.scrollToItem(scrollState.layoutInfo.totalItemsCount)
                }
            }
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose {
            view.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
    }

    val localDensity = LocalDensity.current
    var headerHeightDp by remember {
        mutableStateOf(0.dp)
    }

    val fullyVisibleIndices: List<Int> by remember {
        derivedStateOf {
            val layoutInfo = scrollState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (visibleItemsInfo.isEmpty()) {
                emptyList()
            } else {
                val fullyVisibleItemsInfo = visibleItemsInfo.toMutableList()

                val lastItem = fullyVisibleItemsInfo.last()

                val viewportHeight = layoutInfo.viewportEndOffset + layoutInfo.viewportStartOffset

                if (lastItem.offset + lastItem.size > viewportHeight) {
                    fullyVisibleItemsInfo.removeLast()
                }

                val firstItemIfLeft = fullyVisibleItemsInfo.firstOrNull()
                if (firstItemIfLeft != null && firstItemIfLeft.offset < layoutInfo.viewportStartOffset) {
                    fullyVisibleItemsInfo.removeFirst()
                }

                fullyVisibleItemsInfo.map { it.index }
            }
        }
    }

    val isVisible by remember(0) {
        derivedStateOf {
            fullyVisibleIndices.contains(0)
        }
    }

    DoNogiGlobalStateScreenWrapper(
        showLoading = uiState.isLoading,
        showError = uiState.isError,
        showAuthError = uiState.isUserLoggedIn.not() || uiState.isAuthError,
        backButtonVisible = true,
        onCreateAccountClick = onCreateAccountClick,
        onLoginClick = onLoginClick,
        onBackButtonClick = onBackButtonClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MessagesDoNogi(
                messages = uiState.conversation.messages,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickableWithoutIndication {
                        focusManager.clearFocus()
                    },
                scrollState = scrollState,
                topSpace = headerHeightDp + 20.dp
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    )
                    // let this element handle the padding so that the elevation is shown behind the
                    // navigation bar
                    .navigationBarsPadding()
                    .imePadding(),
                contentAlignment = Alignment.Center
            ) {
                UserInputDoNogi(
                    onMessageSent = {
                        onEvent(MessageScreenEvent.OnSendMessage(it))
                    },
                    resetScroll = {
                        scope.launch {
                            if (uiState.conversation.messages.isNotEmpty()) {
                                scrollState.scrollToItem(uiState.conversation.messages.size - 1)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(itemsWidthPercent)
                )
            }
        }
        ChatScreenHeader(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .onGloballyPositioned { coordinates ->
                    headerHeightDp = with(localDensity) { coordinates.size.height.toDp() }
                },
            centerLabelText = uiState.conversation.recipientName,
            advertisementPicture = uiState.conversation.advertisementHeaderPicture,
            isScrolled = !isVisible,
            onBackButtonClick = onBackButtonClick,
            onAdvertisementClick = { onAdvertisementClick(uiState.conversation.advertisementId) },
            onBlockUserClick = { onEvent(MessageScreenEvent.OnBlockUserClick) },
            onReportClick = { onEvent(MessageScreenEvent.OnReportClick) }
        )
    }
}

@Composable
private fun ChatScreenHeader(
    centerLabelText: String,
    advertisementPicture: String,
    isScrolled: Boolean,
    modifier: Modifier = Modifier,
    onBackButtonClick: () -> Unit,
    onAdvertisementClick: () -> Unit,
    onBlockUserClick: () -> Unit,
    onReportClick: () -> Unit
) {
    var popupControl by remember { mutableStateOf(false) }

    ClippedShadowSurface(
        modifier = modifier,
        color = if(isScrolled) WhityCornsilk.copy(alpha = .95f) else Cornsilk,
        elevation = if(isScrolled) Dimensions.CommonElevation else 0.dp,
        ambientColor = BeigeShadow,
        spotColor = BeigeShadow
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .shadow(
                            elevation = Dimensions.CommonElevation,
                            shape = CircleShape
                        )
                        .background(color = Color.White, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            onBackButtonClick()
                        }
                ) {
                    Icon(
                        modifier = Modifier.align(Alignment.Center),
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = stringResource(id = R.string.cont_desc_go_back),
                        tint = GrayNo4
                    )
                }
                GradientText(
                    text = centerLabelText,
                    style = PoppinsBold24.copy(
                        brush = PrimaryGradientBrush
                    ),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = Spacing.spacing01)
                )
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .shadow(
                            elevation = Dimensions.CommonElevation,
                            shape = CircleShape
                        )
                        .background(color = Color.White, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            popupControl = true
                        }
                ) {
                    Icon(
                        modifier = Modifier.align(Alignment.Center),
                        painter = painterResource(id = R.drawable.more_icon),
                        contentDescription = stringResource(id = R.string.cont_desc_more),
                        tint = GrayNo4
                    )

                    // TODO what options should we display and do what?
                    if (popupControl) {
                        Popup(
                            alignment = Alignment.BottomStart,
                            offset = IntOffset(-400, 150),
                            onDismissRequest = { popupControl = false }
                        ) {
                            ChatPopup(
                                onBlockUserClick = {
                                    popupControl = false
                                    onBlockUserClick()
                                },
                                onReportClick = {
                                    popupControl = false
                                    onReportClick()
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(itemsWidthPercent)
                    .height(80.dp)
                    .shadow(
                        elevation = if (isScrolled) Dimensions.CommonElevation else Dimensions.SmallCommonElevation,
                        shape = RoundedCornerShape(size = 16.dp)
                    )
                    .clip(shape = RoundedCornerShape(size = 16.dp))
                    .border(
                        width = 1.dp,
                        color = Color.White,
                        shape = RoundedCornerShape(size = 16.dp)
                    )
                    .clickable {
                        onAdvertisementClick()
                    }
            ) {
                SubcomposeAsyncImage(
                    model = advertisementPicture,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color = Color.White)
                        ) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                painter = painterResource(id = R.drawable.pet_image),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alpha = 0.5f
                            )
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center), color = DoombullBrown
                            )
                        }
                    },
                    error = {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(id = R.drawable.pet_image),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    },
                    contentDescription = null,
                    modifier = Modifier.weight(1f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            color = Color.White
                        )
                ) {
                    AsyncImage(
                        modifier = Modifier.fillMaxSize(),
                        model = advertisementPicture,
                        contentDescription = null,
                        contentScale = ContentScale.None
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Color.White.copy(alpha = .9f)
                            )
                            .align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "View pet",
                            style = PoppinsSemiBold20.copy(
                                color = GrayNo4
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            modifier = Modifier.padding(end = 10.dp),
                            painter = painterResource(id = R.drawable.arrow_front),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun ChatPopup(
    onBlockUserClick: () -> Unit,
    onReportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(205.dp)
            .border(width = 1.dp, color = Blue3, shape = RoundedCornerShape(15.dp))
            .background(color = Color.White, shape = RoundedCornerShape(15.dp))
    ) {
        PopupItem(
            modifier = Modifier.clip(RoundedCornerShape(15.dp)),
            painter = painterResource(id = R.drawable.ban),
            text = stringResource(id = R.string.block),
            onClick = onBlockUserClick
        )
//        HorizontalDivider(
//            thickness = 1.dp,
//            color = Blue3
//        )
//        PopupItem(
//            modifier = Modifier.clip(RoundedCornerShape(bottomStart = 15.dp, bottomEnd = 15.dp)),
//            painter = painterResource(id = R.drawable.report),
//            text = stringResource(id = R.string.report),
//            onClick = onReportClick
//        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun ChatScreenPreview() = PhonePreviewAppTheme() {
    ChatScreen(
        uiState = MessagesScreenState(
            isLoading = false,
            isError = false,
            conversation = ConversationState(
                initialMessages = listOf(
                    Message(
                        "Hi! I saw that you were looking for a dog, I found similar one, but in place that is far...",
                        "Today 17:31",
                        ownMessage = false
                    ),
                    Message(
                        "Omg, that’s great to hear! Can you send me some photos of him???",
                        "Today 17:35",
                        ownMessage = true
                    ),
                    Message("Sure!", "Today 18:31", ownMessage = false),
                    Message("OMG IT’S HIM!!!!!!!", "Today 19:31", ownMessage = true),
                ),
                recipientName = "Long Recipient Name"
            )
        ),
        modifier = Modifier,
        onEvent = {},
        onBackButtonClick = {},
        onAdvertisementClick = {},
        onCreateAccountClick = {},
        onLoginClick = {}
    )
}
