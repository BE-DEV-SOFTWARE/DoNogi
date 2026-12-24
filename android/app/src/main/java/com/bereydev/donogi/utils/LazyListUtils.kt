package com.bereydev.donogi.utils

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun LazyListState.isItemVisible(lazyListState: LazyListState, key: Any?): State<Boolean> {
    val isVisible = remember {
        mutableStateOf(layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } != null)
    }
    LaunchedEffect(lazyListState, key) {
        snapshotFlow {
            layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } != null
        }.distinctUntilChanged()
            .collect {
                isVisible.value = it
            }
    }
    return isVisible
}