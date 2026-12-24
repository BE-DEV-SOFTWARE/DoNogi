package com.bereydev.donogi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bereydev.donogi.ui.theme.fonts.Poppins

val PoppinsRegular = TextStyle(fontFamily = Poppins).ignoreFontPadding()
val PoppinsRegular10 = PoppinsRegular.copy(fontSize = 10.sp)
val PoppinsRegular12 = PoppinsRegular.copy(fontSize = 12.sp)
val PoppinsRegular14 = PoppinsRegular.copy(fontSize = 14.sp)
val PoppinsRegular16 = PoppinsRegular.copy(fontSize = 16.sp)
val PoppinsRegular18 = PoppinsRegular.copy(fontSize = 18.sp)
val PoppinsRegular20 = PoppinsRegular.copy(fontSize = 20.sp)
val PoppinsRegular24 = PoppinsRegular.copy(fontSize = 24.sp)
val PoppinsRegular28 = PoppinsRegular.copy(fontSize = 28.sp)
val PoppinsRegular32 = PoppinsRegular.copy(fontSize = 32.sp)
val PoppinsRegular36 = PoppinsRegular.copy(fontSize = 36.sp)
val PoppinsMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium).ignoreFontPadding()
val PoppinsMedium15 = PoppinsMedium.copy(fontSize = 15.sp)
val PoppinsMedium20 = PoppinsMedium.copy(fontSize = 20.sp)
val PoppinsSemiBold = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold).ignoreFontPadding()
val PoppinsSemiBold16 = PoppinsSemiBold.copy(fontSize = 16.sp)
val PoppinsSemiBold20 = PoppinsSemiBold.copy(fontSize = 20.sp)
val PoppinsBold = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold).ignoreFontPadding()
val PoppinsBold16 = PoppinsBold.copy(fontSize = 16.sp)
val PoppinsBold20 = PoppinsBold.copy(fontSize = 20.sp)
val PoppinsBold24 = PoppinsBold.copy(fontSize = 24.sp)
val PoppinsBold28 = PoppinsBold.copy(fontSize = 28.sp)
val PoppinsBold32 = PoppinsBold.copy(fontSize = 32.sp)
val PoppinsBold36 = PoppinsBold.copy(fontSize = 36.sp)
val PoppinsBold40 = PoppinsBold.copy(fontSize = 40.sp)
val PoppinsBold48 = PoppinsBold.copy(fontSize = 48.sp)
val PoppinsBold64 = PoppinsBold.copy(fontSize = 64.sp)

// Set of Material typography styles to start with
val Typography = Typography(
    titleLarge = PoppinsRegular32,
    headlineLarge = PoppinsRegular24,
    headlineMedium = PoppinsBold20,
    displayLarge = PoppinsRegular16,
    displayMedium = PoppinsRegular14,
    displaySmall = PoppinsRegular12,
    labelLarge = PoppinsRegular10
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

/**
 * PoppinsBold has some wierd padding applied at bottom, making it impossible to center text vertically.
 * This extensions removes padding from font.
 */
fun TextStyle.ignoreFontPadding(): TextStyle {
    return copy(
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
}
