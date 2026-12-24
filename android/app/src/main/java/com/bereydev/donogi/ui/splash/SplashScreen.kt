package com.bereydev.donogi.ui.splash

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.theme.DoNogiColor
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun SplashScreen(
    state: SplashState
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = DoNogiColor.SplashBackgroundBrush)
    ) {
        Image(
            modifier = Modifier.padding(start = 127.dp, top = 25.dp),
            painter = painterResource(id = R.drawable.paw_0),
            contentDescription = null
        )
        Image(
            modifier = Modifier.padding(start = 222.dp, top = 20.dp),
            painter = painterResource(id = R.drawable.paw_1),
            contentDescription = null
        )
        Image(
            modifier = Modifier.padding(start = 216.dp, top = 131.dp),
            painter = painterResource(id = R.drawable.paw_2),
            contentDescription = null
        )
        Image(
            modifier = Modifier.padding(start = 334.dp, top = 110.dp),
            painter = painterResource(id = R.drawable.paw_3),
            contentDescription = null
        )
        Image(
            modifier = Modifier.padding(start = 302.dp, top = 240.dp),
            painter = painterResource(id = R.drawable.paw_4),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 379.dp),
            painter = painterResource(id = R.drawable.paw_5),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 236.dp),
            painter = painterResource(id = R.drawable.paw_6),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 56.dp, bottom = 241.dp),
            painter = painterResource(id = R.drawable.paw_7),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 55.dp, bottom = 118.dp),
            painter = painterResource(id = R.drawable.paw_8),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 168.dp, bottom = 152.dp),
            painter = painterResource(id = R.drawable.paw_9),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 142.dp, bottom = 21.dp),
            painter = painterResource(id = R.drawable.paw_10),
            contentDescription = null
        )
        Image(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 271.dp, bottom = 24.dp),
            painter = painterResource(id = R.drawable.paw_11),
            contentDescription = null
        )
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.donogi_logo),
                contentDescription = null
            )
            Spacer(modifier = Modifier.height(35.dp))
            Image(
                painter = painterResource(id = R.drawable.splash_text),
                contentDescription = null
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun SplashScreenPreview() {
    PhonePreviewAppTheme {
        SplashScreen(
            state = SplashState()
        )
    }
}
