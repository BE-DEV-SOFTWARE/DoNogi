package com.bereydev.donogi.ui.theme

import androidx.compose.ui.unit.dp

object Dimensions {

    val SmallCommonElevation = 5.dp
    val CommonElevation = 11.dp

    val NavigationBarFullHeight = 110.dp
    val NavigationBarHeight = 70.dp

    const val ratio1x1 = 1f
    const val ratio4x3 = 4f/3f // 75%
    const val ratio16x9 = 16f/9f // ~1.7
}

// x4
object Spacing {
    val spacing01 = 4.dp
    val spacing02 = 8.dp
    val spacing03 = 12.dp
    val spacing035 = 14.dp
    val spacing04 = 16.dp
    val spacing05 = 20.dp
    val spacing06 = 24.dp
    val spacing07 = 28.dp
    val spacing08 = 32.dp
    val spacing11 = 44.dp
    val spacing12 = 48.dp
}

object ShapeCornerDimens {
    val m_corner = 15.dp
    val l_corner = 20.dp
    val xl_corner = 30.dp
    val xxl_corner = 36.dp
}
object IconDimens {
    val standard = 24.dp
    val m_size = 30.dp
    val l_size = 32.dp
    val xl_size = 36.dp
}

object Percentage {
    val percent_80 = 0.8f
    val percent_90 = 0.9f
}

//val shapes = Shapes().apply {
//    test = RoundedCornerShape(16.dp)
//}
//
//var Shapes.test: CornerBasedShape
//
//@Composable
//fun test() {
//    MaterialTheme.shapes.test
//}