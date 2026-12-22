package dev.blakeharris.designsystem.component.pager

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class AppPagerState(val state: PagerState, private val scope: CoroutineScope) {
    private var isAnimating by mutableStateOf(false)

    val page: Int get() = state.settledPage
    val isFirstPage: Boolean get() = page == 0
    val isLastPage: Boolean get() = page == state.pageCount - 1

    val isTransitioning: Boolean by derivedStateOf {
        isAnimating ||
            state.currentPage != state.settledPage ||
            state.currentPageOffsetFraction != 0f
    }

    fun back() {
        if (!isFirstPage) goToPage(page - 1)
    }

    fun next() {
        if (!isLastPage) goToPage(page + 1)
    }

    private fun goToPage(target: Int) {
        if (isTransitioning) return
        isAnimating = true
        scope.launch {
            try {
                state.animateScrollToPage(target)
            } finally {
                isAnimating = false
            }
        }
    }
}

@Composable
fun rememberAppPagerState(pageCount: Int): AppPagerState {
    var savedPage by rememberSaveable { mutableIntStateOf(0) }
    val pagerState = remember { PagerState(currentPage = savedPage) { pageCount } }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { savedPage = it }
    }

    return remember(pagerState, scope) { AppPagerState(pagerState, scope) }
}
