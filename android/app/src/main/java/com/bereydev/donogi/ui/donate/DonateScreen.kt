package com.bereydev.donogi.ui.donate

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.common.components.HeaderComponent
import com.bereydev.donogi.ui.extensions.clickableWithoutIndication
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.MustardBrown
import com.bereydev.donogi.ui.theme.PoppinsBold16
import com.bereydev.donogi.ui.theme.PoppinsBold32
import com.bereydev.donogi.ui.theme.PoppinsBold64
import com.bereydev.donogi.ui.theme.PoppinsRegular12
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.theme.ignoreFontPadding
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

private fun presentPaymentSheet(
    paymentSheet: PaymentSheet,
    customerConfig: PaymentSheet.CustomerConfiguration?,
    paymentIntentClientSecret: String
) {
    paymentSheet.presentWithPaymentIntent(
        paymentIntentClientSecret,
        PaymentSheet.Configuration(
            merchantDisplayName = "DoNogi",
            customer = customerConfig,
            // Set `allowsDelayedPaymentMethods` to true if your business handles
            // delayed notification payment methods like US bank accounts.
            allowsDelayedPaymentMethods = false
        )
    )
}

@Composable
fun DonateScreen(
    modifier: Modifier = Modifier,
    state: DonateScreenState,
    onBackArrowClick: () -> Unit,
    onPriceEntered: (String) -> Unit,
    onPriceSelected: (PriceUiModel) -> Unit,
    onPayClick: () -> Unit,
    onPaymentCancelled: () -> Unit,
    onPaymentError: (cause: Throwable) -> Unit,
    onPaymentCompleted: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val paymentSheet = rememberPaymentSheet { paymentSheetResult ->
        when(paymentSheetResult) {
            is PaymentSheetResult.Canceled -> {
                onPaymentCancelled.invoke()
            }
            is PaymentSheetResult.Failed -> {
                onPaymentError.invoke(paymentSheetResult.error)
            }
            is PaymentSheetResult.Completed -> {
                onPaymentCompleted.invoke()
            }
        }
    }
    val context = LocalContext.current
    var customerConfig by remember { mutableStateOf<PaymentSheet.CustomerConfiguration?>(null) }
    var paymentIntentClientSecret by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.paymentInfo) {
        state.paymentInfo?.let { paymentInfo ->
            paymentIntentClientSecret = paymentInfo.paymentIntent
            // Without an account, Stripe does not remember the card
            customerConfig = if (paymentInfo.customerId != null && paymentInfo.ephemeralKey != null) {
                PaymentSheet.CustomerConfiguration(
                    id = paymentInfo.customerId,
                    ephemeralKeySecret = paymentInfo.ephemeralKey
                )
            } else null

            val publishableKey = paymentInfo.publishableKey
            PaymentConfiguration.init(context, publishableKey)

            val currentConfig = customerConfig
            val currentClientSecret = paymentIntentClientSecret
            if (currentClientSecret != null) {
                presentPaymentSheet(paymentSheet, currentConfig, currentClientSecret)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(id = R.drawable.donate_background),
                contentScale = ContentScale.FillBounds
            )
            .clickableWithoutIndication {
                focusManager.clearFocus()
            }
    ) {
        DoNogiGlobalStateScreenWrapper(
            showLoading = state.isLoading,
            showError = state.isError,
            onBackButtonClick = onBackArrowClick
        ) {
            HeaderComponent(
                title = stringResource(id = R.string.donate),
                onBackArrowClick = onBackArrowClick,
                closeButtonVisible = false,
                bottomButtonVisible = false
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // We need LazyColumn to prevent screen blinking when keyboard appears
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.donate_header_info_label),
                                style = PoppinsRegular12,
                                modifier = Modifier.fillMaxWidth(0.9f)
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing02))
                        }
                        item {
                            PawDivider()
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing02))
                        }
                        item {
                            DonateAmount(
                                modifier = Modifier,
                                price = state.priceUiModel,
                                onPriceEntered = {
                                    if (it.isDigitsOnly()) {
                                        onPriceEntered(it)
                                    }
                                },
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing02))
                        }
                        item {
                            PawDivider()
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing02))
                        }
                        item {
                            DonationInfo(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing03))
                        }
                        item {
                            DonationChipsGroup(
                                modifier = Modifier.fillMaxWidth(),
                                prices = state.selectableDonationOptions,
                                selectedPrice = state.priceUiModel,
                                onSelectedChanged = { donationOption ->
                                    onPriceSelected(donationOption)
                                }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(Spacing.spacing04))
                        }
                        // DonationDogHeadWithPaws()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        MakePaymentComponent(
                            modifier = Modifier.fillMaxWidth(),
                            isDonationEnabled = state.isDonationEnabled,
                            onPayClick = onPayClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MakePaymentComponent(
    modifier: Modifier = Modifier,
    isDonationEnabled: Boolean,
    onPayClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
//        Spacer(modifier = Modifier.height(Spacing.spacing06))
//        Row(
//            modifier = Modifier,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(text = "${stringResource(R.string.payment_method)}")
//            Spacer(modifier = Modifier.width(Spacing.spacing04))
//        }
        Spacer(modifier = Modifier.height(Spacing.spacing06))
        GradientMaterialButtonV2(
            modifier = Modifier.fillMaxWidth(0.9f),
            enabled = isDonationEnabled,
            onClick = onPayClick
        ) {
            Text(
                text = stringResource(if(isDonationEnabled) R.string.support_do_nogi else R.string.minimal_donation),
                style = PoppinsSemiBold20,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(Spacing.spacing06))
    }
}

@Composable
fun DonationDogHeadWithPaws() {
    Box(
        modifier = Modifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.donation_dog_head),
            contentDescription = "dog head"
        )
        Image(
            painter = painterResource(id = R.drawable.donation_dog_paws),
            contentDescription = "dog paws",
            modifier = Modifier
                .offset(y = (8).dp)
                .align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun DonationChip(
    modifier: Modifier = Modifier,
    price: String,
    isSelected: Boolean
) {
    val chipBackground = if (isSelected) {
        Modifier.background(
            shape = RoundedCornerShape(100.dp),
            brush = PrimaryGradientBrush
        )
    } else {
        Modifier.background(
            shape = RoundedCornerShape(100.dp),
            color = Color.White
        )
    }
    Box(
        modifier = modifier
            .width(100.dp)
            .height(44.dp)
            .then(chipBackground),
    ) {
        Text(
            modifier = Modifier.align(Alignment.Center),
            text = price,
            color = if (isSelected) Color.White else GrayNo4,
            style = if (isSelected) PoppinsBold16 else PoppinsRegular16
        )
    }
}

@Composable
fun DonationChipsGroup(
    prices: List<PriceUiModel>,
    selectedPrice: PriceUiModel,
    onSelectedChanged: (PriceUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04, Alignment.CenterHorizontally)
    ) {
        items(items = prices) {
            DonationChip(
                price = "${it.amountFormatted} ${it.currency.currencyString}",
                isSelected = it == selectedPrice,
                modifier = Modifier.clickableWithoutIndication {
                    onSelectedChanged.invoke(it)
                }
            )
        }
    }
}

@Composable
fun DonationInfo(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // fixme PoppinsBold have weird padding at bototm, which makes it impossible to center
        GradientText(
            text = "50%",
            style = PoppinsBold32.ignoreFontPadding(),
            modifier = Modifier
                .align(Alignment.CenterVertically),
        )
        Spacer(modifier = Modifier.width(Spacing.spacing04))
        // fixme spannable text
        Text(
            text = stringResource(R.string.donation_shelters_info_label),
            style = PoppinsRegular12,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
        )
    }
}

@Composable
fun PawDivider(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.paws_divider),
        contentDescription = "paw divider",
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun DonateAmount(
    modifier: Modifier = Modifier,
    price: PriceUiModel,
    onPriceEntered: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    Column(
        modifier = modifier.width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.donate_amount),
            style = PoppinsRegular16,
            color = GrayNo4,
            modifier = Modifier
        )
        // Because of issue with compose after recent updates, we can't use rn suffix arg in BasicTextField (in TextWithNoForcePadding)
        // as when combined with Intrinsic measurements it crashes the app.
        // Thats why as a solution the suffix arg is not used, but we do it manually.
        Row(
            modifier = Modifier.width(145.dp),
        ) {
            TextWithNoForcedPadding(
                text = price.amountFormatted,
                onPriceEntered = onPriceEntered,
                modifier = Modifier.weight(1f),
                focusRequester = focusRequester,
            )
            Text(
                text = price.currency.currencyString,
                style = PoppinsBold64.copy(color = GrayNo4),
                color = GrayNo4,
                maxLines = 1,
                modifier = Modifier
            )
        }
        Box(
            modifier = Modifier
                .height(6.dp)
                .fillMaxWidth()
                .background(
                    color = MustardBrown,
                    shape = CircleShape
                )
        )
    }
}

/**
 * This cusstom text field using BasicTextField is mandatory to control the content paddings...
 * In future this can be updated using BasicTextField2 in newer compose version
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextWithNoForcedPadding(
    text: String,
    onPriceEntered: (String) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }
    BasicTextField(
        value = text,
        onValueChange = onPriceEntered,
        cursorBrush = SolidColor(GrayNo4),
        visualTransformation = TextOrDefaultVisualTransformation("0") {
            text.isBlank().not()
        },
        decorationBox = { innerTextField ->
            TextFieldDefaults.DecorationBox(
                value = text,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = false,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
//                // This is not working with current version of compose when combined wiht instricts
//                suffix = {
//                    Text(
//                        text = "zl",
//                        style = PoppinsBold64.ignoreFontPadding(),
//                        color = GrayNo4
//                    )
//                },
                contentPadding = PaddingValues(
                    start = 0.dp,
                    end = 0.dp,
                ),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    // Somehow this is not working, so need to setup color at textStyle as below
                    unfocusedTextColor = Color.Red
                ),
            )
        },
        textStyle = PoppinsBold64.ignoreFontPadding().copy(color = GrayNo4),
        maxLines = 1,
        modifier = modifier.focusRequester(focusRequester),
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
    )
}

class TextOrDefaultVisualTransformation constructor(
    private val defaultText: String,
    private val condition: () -> Boolean
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            text = text.takeIf { condition() } ?: AnnotatedString(defaultText),
            offsetMapping = object : OffsetMapping {

                override fun originalToTransformed(offset: Int): Int = if (condition().not()) 1 else offset

                override fun transformedToOriginal(offset: Int): Int = if (condition().not()) 0 else offset
            }
        )
    }
}

@Preview
@Composable
fun DonateScreenPreview() {
    PhonePreviewAppTheme {
        DonateScreen(
            modifier = Modifier.fillMaxSize(),
            state = DonateScreenState(),
            onBackArrowClick = {},
            onPriceEntered = {},
            onPriceSelected = {},
            onPayClick = {},
            onPaymentCancelled = {},
            onPaymentCompleted = {},
            onPaymentError = {}
        )
    }
}

@Composable
@Preview
fun DonationChipPreview() {
    PhonePreviewAppTheme {
        DonationChip(price = "20 zl", isSelected = true)
    }
}

@Composable
@Preview
fun DonationDogHeadWithPawsPreview() {
    PhonePreviewAppTheme {
        DonationDogHeadWithPaws()
    }
}

@Composable
@Preview
fun MakePaymentComponentPreview() {
    PhonePreviewAppTheme {
        Box(Modifier.fillMaxWidth()) {
            MakePaymentComponent(
                modifier = Modifier
                    .fillMaxWidth(),
                isDonationEnabled = true,
                onPayClick = {}
            )
        }
    }
}
