package dev.blakeharris.designsystem.component.pager

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.blakeharris.designsystem.preview.PreviewContent
import dev.blakeharris.designsystem.theme.AppTheme

@Composable
fun AppPager(steps: List<AppPagerStep>, onComplete: () -> Unit, onExit: () -> Unit, modifier: Modifier = Modifier) {
    require(steps.isNotEmpty()) { "At least one pager step required." }

    val state = rememberAppPagerState(pageCount = steps.size)
    var hasExited by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier) {
        HorizontalPager(
            state = state.state,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { index ->
            AppPagerContent(step = steps[index])
        }
    }
}

@Composable
private fun AppPagerContent(step: AppPagerStep) {
    Column(modifier = Modifier.fillMaxSize()) { step.content() }
}

@Composable
@PreviewContent
internal fun AppPagerPreview() {
    AppTheme {
        AppPager(
            steps = listOf(
                AppPagerStep(
                    { Text(text = "Example step") }
                )
            ),
            onComplete = {},
            onExit = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
