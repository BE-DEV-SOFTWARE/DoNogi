package com.bereydev.donogi.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.bereydev.donogi.ui.common.screens.ErrorComponent
import com.bereydev.donogi.ui.common.screens.MaintenanceScreen
import com.bereydev.donogi.ui.common.screens.NotRegisteredErrorScreen
import com.bereydev.donogi.ui.theme.DoombullBrown
import com.bereydev.donogi.ui.theme.GrayNo4_73A
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

@Composable
fun DoNogiGlobalStateScreenWrapper(
    modifier: Modifier = Modifier,
    showLoading: Boolean = false,
    showError: Boolean = false,
    showAuthError: Boolean = false,
    showMaintenanceOverlay: Boolean = false,
    backButtonVisible: Boolean = true,
    navBarShown: Boolean = false,
    onBackButtonClick: () -> Unit = {},
    onCreateAccountClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    doExtraOnError: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    when {
        showError -> {
            ErrorComponent(
                modifier = Modifier.fillMaxSize().then(modifier),
                backButtonVisible = backButtonVisible,
                onBackButtonClicked = onBackButtonClick
            )
            doExtraOnError.invoke()
        }
        showAuthError -> {
            NotRegisteredErrorScreen(
                modifier = Modifier.fillMaxSize(),
                navBarShown = navBarShown,
                onCreateAccountClick = onCreateAccountClick,
                onLoginClick = onLoginClick,
                onBackButtonClick = onBackButtonClick
            )
        }
        showMaintenanceOverlay -> {
            MaintenanceScreen()
        }
        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                content(this)
                if (showLoading) {
                    FullscreenLoadingOverlayComponent()
                }
            }
        }
    }
}

@Composable
fun BoxScope.FullscreenLoadingOverlayComponent() {
    Surface(
        modifier = Modifier
            .fillMaxSize(),
        color = GrayNo4_73A
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center), color = DoombullBrown
            )
        }
    }
}

@Composable
@Preview
fun DoNogiGlobalStateScreenWrapperErrorPreview() {
    PhonePreviewAppTheme {
        DoNogiGlobalStateScreenWrapper(
            showLoading = false,
            showError = true,
            showAuthError = false
        ) {
            PreviewContentComposable()
        }
    }
}

@Composable
@Preview
fun DoNogiGlobalStateScreenWrapperAuthErrorPreview() {
    PhonePreviewAppTheme {
        DoNogiGlobalStateScreenWrapper(
            showLoading = false,
            showError = false,
            showAuthError = true
        ) {
            PreviewContentComposable()
        }
    }
}

@Composable
@Preview
fun DoNogiGlobalStateScreenWrapperLoadingPreview() {
    PhonePreviewAppTheme {
        DoNogiGlobalStateScreenWrapper(
            showLoading = true,
            showError = false,
            showAuthError = false
        ) {
            PreviewContentComposable()
        }
    }
}

@Composable
private fun PreviewContentComposable() {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val textValue = remember { mutableStateOf("text1") }
        Text(text = textValue.value, color = Color.Black)
        Button(onClick = {
            textValue.value = "New tet"
        }) {
            Text(text = "Click me", color = Color.Black)
        }
    }
}
