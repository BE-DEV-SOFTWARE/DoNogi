package com.bereydev.donogi.ui.profile

import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bereydev.donogi.BuildConfig
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.AnnotatedTextWithoutFontPadding
import com.bereydev.donogi.ui.common.components.CircleImage
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.GradientText
import com.bereydev.donogi.ui.sheets.LanguageBottomSheet
import com.bereydev.donogi.ui.theme.Beige
import com.bereydev.donogi.ui.theme.BeigeShadow
import com.bereydev.donogi.ui.theme.Blue3
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.DynamicBlack
import com.bereydev.donogi.ui.theme.GrayDisabled
import com.bereydev.donogi.ui.theme.GrayNo3
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.IconDimens
import com.bereydev.donogi.ui.theme.MustardBrown
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsBold20
import com.bereydev.donogi.ui.theme.PoppinsBold24
import com.bereydev.donogi.ui.theme.PoppinsBold36
import com.bereydev.donogi.ui.theme.PoppinsBold48
import com.bereydev.donogi.ui.theme.PoppinsRegular14
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular18
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PrimaryGradientBrush
import com.bereydev.donogi.ui.theme.ShapeCornerDimens
import com.bereydev.donogi.ui.theme.Spacing
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme
import com.bereydev.donogi.ui.utils.PreviewConstants
import com.bereydev.donogi.ui.utils.TabletPreviewAppTheme
import java.util.Locale

private val itemsWidthPercent = Percentage.percent_90

private val donateComponentShape = RoundedCornerShape(
    bottomEnd = ShapeCornerDimens.xl_corner,
    bottomStart = ShapeCornerDimens.xl_corner
)

private val accountSettingsItemShape = RoundedCornerShape(
    ShapeCornerDimens.m_corner
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profileState: ProfileState,
    languageState: LanguageSheetState,
    modifier: Modifier = Modifier,
    onFollowUsClick: () -> Unit = {},
    onAdsClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onPrivacySettingsClick: () -> Unit = {},
    onLanguageChangeClick: (LanguageUiModel) -> Unit = {},
    onReportBugClick: () -> Unit = {},
    onContactUsClick: () -> Unit = {},
    onRateUsClick: () -> Unit = {},
    onTermAndConditionsClick: () -> Unit = {},
    onPrivacyPolicyClick: () -> Unit = {},
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showLanguageBottomSheet by remember { mutableStateOf(false) }


    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FollowUsComponent(
                onFollowUsClick = onFollowUsClick,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.spacing12))
            Column(
                modifier = Modifier
                    .fillMaxWidth(itemsWidthPercent)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.spacing04)
            ) {
                ProfileSection(
                    onAdsClick = onAdsClick,
                    onEditProfileClick = onEditProfileClick,
                    onPrivacySettingsClick = onPrivacySettingsClick,
                    onLanguageChangeClick = {
                        showLanguageBottomSheet = true
                    },
                    languageUiModel =  languageState.currentLanguage
                )
                AboutSection(
                    onReportBugClick = onReportBugClick,
                    onContactUsClick = onContactUsClick,
                    onRateUsClick = onRateUsClick,
                    onTermAndConditionsClick = onTermAndConditionsClick,
                    onPrivacyPolicyClick = onPrivacyPolicyClick
                )
            }
            Spacer(modifier = Modifier.height(72.dp))
            if (profileState.isUserLoggedIn) {
                LogoutButton(
                    modifier = Modifier
                        .fillMaxWidth(itemsWidthPercent),
                    onClick = onLogoutClick
                )
                Spacer(modifier = Modifier.height(Spacing.spacing08))
            } else {
                GradientMaterialButtonV2(
                    modifier = Modifier
                        .fillMaxWidth(itemsWidthPercent)
                        .height(59.dp),
                    onClick = onLoginClick
                ) {
                    Text(
                        text = stringResource(R.string.log_in_or_sign_up),
                        style = PoppinsSemiBold20,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.spacing08))
            }
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                thickness = 1.dp,
                color = Blue3
            )
            Spacer(modifier = Modifier.height(Spacing.spacing035))
            Text(
                text = stringResource(id = R.string.app_version, BuildConfig.VERSION_NAME),
                style = PoppinsRegular16,
                color = MustardBrown
            )
            Spacer(modifier = Modifier.height(100.dp))

            if (showLanguageBottomSheet) {
                LanguageBottomSheet(
                    sheetState = sheetState,
                    languages = languageState.availableLanguages,
                    onDismissRequest = {
                        showLanguageBottomSheet = false
                    },
                    onLanguageSelected = onLanguageChangeClick,
                    currentLanguage = languageState.currentLanguage
                )
            }
        }
    }
}

@Composable
private fun ProfileSection(
    onAdsClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onPrivacySettingsClick: () -> Unit,
    onLanguageChangeClick: () -> Unit,
    languageUiModel: LanguageUiModel?
) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(id = R.string.profile),
        style = PoppinsBold20.copy(
            color = GrayNo4,
            textAlign = TextAlign.Start
        )
    )
    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.dove_regular),
        text = stringResource(R.string.profile_your_ads),
        onClick = onAdsClick
    )

    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.profile_regular),
        text = stringResource(R.string.profile_edit_profile),
        featureDisabledText = stringResource(id = R.string.profile_edit_profile_coming_soon),
        featureEnabled = false,
        onClick = onEditProfileClick
    )

    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.settings_regular),
        text = stringResource(R.string.profile_privacy_settings),
        featureDisabledText = stringResource(id = R.string.profile_more_settings_coming_soon),
        featureEnabled = false,
        onClick = onPrivacySettingsClick
    )
    LanguageSettingsItem(
        flag = languageUiModel?.flagRes ?: R.drawable.flag_gb_regular,
        languageName = languageUiModel?.languageName.orEmpty(),
        onClick = onLanguageChangeClick
    )
}

@Composable
private fun AboutSection(
    onReportBugClick: () -> Unit,
    onContactUsClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onTermAndConditionsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit
) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(R.string.about),
        style = PoppinsBold20.copy(
            color = GrayNo4,
            textAlign = TextAlign.Start
        )
    )
//    AccountSettingsItem(
//        startIconPainter = painterResource(id = R.drawable.bug_solid),
//        text = stringResource(R.string.profile_report_bug),
//        onClick = onReportBugClick
//    )
    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.envelope_regular),
        text = stringResource(R.string.profile_contact_us),
        onClick = onContactUsClick
    )
    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.stars_regular),
        text = stringResource(R.string.profile_review_us),
        onClick = onRateUsClick,
    )
    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.info_regular),
        text = stringResource(R.string.profile_terms_and_conditions),
        onClick = onTermAndConditionsClick
    )
    AccountSettingsItem(
        startIconPainter = painterResource(id = R.drawable.doc_regular),
        text = stringResource(R.string.profile_privacy_policy),
        onClick = onPrivacyPolicyClick
    )
}

@Composable
fun AccountSettingsItem(
    modifier: Modifier = Modifier,
    startIconPainter: Painter,
    contentDescription: String? = null,
    iconTint: Color? = GrayNo4,
    text: String,
    featureDisabledText: String? = null,
    featureEnabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = Dimensions.CommonElevation,
                shape = accountSettingsItemShape,
                spotColor = BeigeShadow,
                ambientColor = BeigeShadow
            )
            .background(
                color = Beige,
                shape = accountSettingsItemShape
            )
            .clickable(enabled = featureEnabled) {
                onClick.invoke()
            }
    ) {
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)) {
            if(featureEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    iconTint?.let {
                        Icon(
                            painter = startIconPainter,
                            contentDescription = contentDescription,
                            tint = iconTint,
                            modifier = Modifier.size(IconDimens.standard)
                        )
                    } ?: run {
                        Image(
                            painter = startIconPainter,
                            contentDescription = contentDescription,
                        )
                    }
                    Text(
                        text = text,
                        style = PoppinsRegular18,
                        color = DynamicBlack,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .weight(1f)
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_front),
                        contentDescription = stringResource(id = R.string.cont_desc_open),
                        tint = GrayNo4
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = GrayDisabled)
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = featureDisabledText?: "",
                        style = PoppinsRegular14,
                        color = DynamicBlack,
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.dog),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(IconDimens.standard)
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                }
            }
        }
    }
}

@Composable
fun LanguageSettingsItem(
    modifier: Modifier = Modifier,
    @DrawableRes flag: Int,
    languageName: String,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = Dimensions.CommonElevation,
                shape = accountSettingsItemShape,
                spotColor = BeigeShadow,
                ambientColor = BeigeShadow
            )
            .background(
                color = Beige,
                shape = accountSettingsItemShape
            )
            .clickable {
                onClick.invoke()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleImage(
                drawableRes = flag,
                contentDescription = "$languageName flag"
            )
            Text(
                text = stringResource(id = R.string.profile_language),
                style = PoppinsRegular18,
                color = DynamicBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .weight(1f)
            )
            Text(
                text = languageName,
                style = PoppinsRegular18,
                color = GrayNo3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Start,
                modifier = Modifier
            )
        }
    }
}

@Composable
fun FollowUsComponent(
    modifier: Modifier = Modifier,
    onFollowUsClick: () -> Unit
) {
    Column(
        modifier = modifier
            .aspectRatio(Dimensions.ratio1x1)
            .shadow(
                elevation = Dimensions.CommonElevation,
                shape = donateComponentShape
            )
            .clip(shape = donateComponentShape)
            .border(
                border = BorderStroke(2.dp, Color.White),
                shape = donateComponentShape
            )
            .paint(
                painterResource(id = R.drawable.donation_background),
                contentScale = ContentScale.Crop
            ),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GradientText(
            text = stringResource(R.string.profile_follow_us),
            style = PoppinsBold36
        )
        Image(
            painter = painterResource(id = R.drawable.dog_image),
            contentDescription = "dog image",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(160.dp)
                .aspectRatio(Dimensions.ratio4x3)
        )
        GradientMaterialButtonV2(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            enabled = true,
            elevation = Dimensions.CommonElevation,
            onClick = onFollowUsClick
        ) {
            Text(
                text = stringResource(R.string.profile_check_social_media),
                style = PoppinsRegular20,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun DonateComponent(
    modifier: Modifier = Modifier,
    onDonateClick: () -> Unit
) {
    val topLineText = stringResource(R.string.would_you_like_to_support_us_top_label)
    val bottomLineText = stringResource(R.string.would_you_like_to_support_us_bottom_label)
    Column(
        modifier = modifier
            .aspectRatio(Dimensions.ratio1x1)
            .shadow(
                elevation = Dimensions.CommonElevation,
                shape = donateComponentShape
            )
            .clip(shape = donateComponentShape)
            .border(
                border = BorderStroke(2.dp, Color.White),
                shape = donateComponentShape
            )
            .paint(
                painterResource(id = R.drawable.donation_background),
                contentScale = ContentScale.Crop
            ),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnnotatedTextWithoutFontPadding(
            text = buildAnnotatedString {
                withStyle(style = ParagraphStyle(lineHeight = 48.sp)) {
                    withStyle(style = SpanStyle(
                        brush = PrimaryGradientBrush,
                        fontSize = PoppinsBold24.fontSize,
                        fontFamily = PoppinsBold24.fontFamily,
                        fontWeight = PoppinsBold24.fontWeight
                    )) {
                        append(topLineText)
                        withStyle(style = SpanStyle(
                            fontSize = PoppinsBold48.fontSize,
                            fontFamily = PoppinsBold48.fontFamily,
                            fontWeight = PoppinsBold48.fontWeight
                        )) {
                            append(bottomLineText)
                        }
                    }
                }
            }
        )
        Image(
            painter = painterResource(id = R.drawable.dog_image),
            contentDescription = "dog image",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(160.dp)
                .aspectRatio(Dimensions.ratio4x3)
        )
        GradientMaterialButtonV2(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            enabled = true,
            elevation = Dimensions.CommonElevation,
            onClick = onDonateClick
        ) {
            Text(
                text = stringResource(R.string.donate),
                style = PoppinsRegular20,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Preview
@Composable
fun ProfileScreenPreview() {
    PhonePreviewAppTheme(
        previewBackgroundColor = Beige
    ) {
        ProfileScreen(
            profileState = ProfileState(),
            languageState = LanguageSheetState(
                currentLanguage = LanguageUiModel(
                    languageName = "English",
                    flagRes = R.drawable.flag_gb_regular,
                    locale = Locale("en")
                ),
                availableLanguages = listOf(
                    LanguageUiModel(
                        languageName = "English",
                        flagRes = R.drawable.flag_gb_regular,
                        locale = Locale("en")
                    ),
                    LanguageUiModel(
                        languageName = "Polish",
                        flagRes = R.drawable.flag_pl_regular,
                        locale = Locale("pl")
                    )
                )
            ),
            onLoginClick = {},
            onLogoutClick = {},
        )
    }
}

@Preview(
    device = PreviewConstants.TABLET_DEVICE_SPEC
)
@Composable
fun ProfileScreenTabletPreview() {
    TabletPreviewAppTheme(
        previewBackgroundColor = Color.White
    ) {
        ProfileScreen(
            profileState = ProfileState(),
            languageState = LanguageSheetState(
                currentLanguage = LanguageUiModel(
                    languageName = "English",
                    flagRes = R.drawable.flag_gb_regular,
                    locale = Locale("en")
                ),
                availableLanguages = listOf(
                    LanguageUiModel(
                        languageName = "English",
                        flagRes = R.drawable.flag_gb_regular,
                        locale = Locale("en")
                    ),
                    LanguageUiModel(
                        languageName = "Polish",
                        flagRes = R.drawable.flag_pl_regular,
                        locale = Locale("pl")
                    )
                )
            ),
            onLoginClick = {},
            onLogoutClick = {},
        )
    }
}

@Preview
@Composable
fun AccountSettingsItemPreview() {
    PhonePreviewAppTheme {
        AccountSettingsItem(
            startIconPainter = painterResource(id = R.drawable.dove_regular),
            text = stringResource(R.string.profile_your_ads),
            iconTint = null,
            onClick = {}
        )
    }
}

@Preview
@Composable
fun LanguageSettingsItemPreview() {
    PhonePreviewAppTheme {
        LanguageSettingsItem(
            modifier = Modifier,
            flag = R.drawable.flag_gb_regular,
            languageName = "English",
            onClick = {}
        )
    }
}

@Preview
@Composable
fun AccountSettingsDisabledItemPreview() {
    PhonePreviewAppTheme {
        AccountSettingsItem(
            startIconPainter = painterResource(id = R.drawable.dove_regular),
            text = stringResource(R.string.profile_your_ads),
            featureDisabledText = stringResource(id = R.string.profile_more_settings_coming_soon),
            featureEnabled = false,
            iconTint = null,
            onClick = {}
        )
    }
}
