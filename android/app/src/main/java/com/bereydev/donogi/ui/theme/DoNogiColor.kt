package com.bereydev.donogi.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// https://colornamer.robertcooper.me/

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0XFF625B71)
val Pink40 = Color(0xFF7D5260)

val MustardBrown = Color(0xFFCC7A00)
val BrownishRed = Color(0xFF9D3C27)
val Tabasco = Color(0xFFA52A10)
val AutumnAvenue = Color(0xFFE3AD5C)
val WildBamboo = Color(0xFFEDC17E)
val Cowpeas = Color(0xFF640C00)
val BurntMaroon = Color(0xFF440800)
val DoombullBrown = Color(0xFF7F1C0B)
val Fulvous = Color(0xFFE28800)
val PrimaryGradientBrush = Brush.horizontalGradient(listOf(Fulvous, BrownishRed))
val Cornsilk = Color(0xFFFFF7DA)
val WhityCornsilk = Color(0xFFFDF8E7)
val Beige = Color(0xFFFFFBEF)
val BeigeShadow = Color(0xFFC5732E)
val CrushedAlmond = Color(0xFFD6CAC5)
val LightStone = Color(0xFFDCD1CB)
val Shimmer = Color(0xFF88C7EA)
val BlueAster = Color(0xFF0080C7)
val Sunrise = Color(0xFFF3C176)
val GreenishBeige = Color(0xFFC5D177)
val FrailFuchsia = Color(0xFFE68CE8)
val ReadingTeaLeavesBackground = Color(0xFFCCA9A9)
val ReadingTeaLeaves = Color(0xFF7D5C5C)

val DynamicBlack = Color(color = 0xFF1D1A1D)

val Gray = Color(0xFFE0E0E0)
val GrayNo1 = Color(0xFFE9E9E9)
val GrayDisabled = Color(0xFFC2BABA)
val GrayNo3 = Color(0xFFA19A97)
val GrayNo4 = Color(0xFF655768)
val GrayNo4_73A = Color(0x73655768)

val Black_10A = Color(0x1A000000)
val Black_30A = Color(0x4D000000)
val Black_35A = Color(0x59000000)
val Black_45A = Color(0x73000000)

val White_30A = Color(0x4DFFFFFF)
val White_45A = Color(0x73FFFFFF)
val White_50A = Color(0x80FFFFFF)
val White_73A = Color(0xBAFFFFFF)
val White_85A = Color(0xD9FFFFFF)

val FemalePetColor = Color(0xFFDD4EC5)
val MalePetColor = Color(0xFF82BBFF)
val UnknownPetColor = Color(0xFF655768)
val Blue3 = Color(color = 0xFFEFD4AB)

object DoNogiColor {
    val Blue = Color(0xFF97D9E1)
    val Beige = Color(0xFFFFFBEF)
    val Green = Color(0xFFBCF375)
    val Yellow = Color(0xFFFFF964)
    val Orange = Color(0xFFFFA756)
    val Red = Color(0xFFF85656)
    val Gray = Color(0xFFE0E0E0)
    val Brown = Color(0xFFCC7A00)
    val Pink = Color(0xFFF856B7)
    val HotLips = Color(0xFFCB2F2F)
    val SplashBackgroundBrush = Brush.verticalGradient(listOf(Color(0xFFffe999), Color(0xFFcd7d01)))
    val TopBackgroundBlurBrush = Brush.verticalGradient(listOf(Cornsilk, Cornsilk.copy(alpha = .7f), Cornsilk.copy(alpha = .0f)))
    val BottomBackgroundBlurBrush = Brush.verticalGradient(listOf(Cornsilk.copy(alpha = .0f), Cornsilk))
    val BottomBackgroundBlurWhiteBrush = Brush.verticalGradient(listOf(Cornsilk.copy(alpha = .0f), Color.White))
    val TopAppBarBrush = Brush.verticalGradient(listOf(Color(0x00E28800), Color(0xFFE28800)))
}
