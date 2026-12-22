package dev.blakeharris.designsystem.component.pager

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

@Immutable
data class AppPagerStep(val content: @Composable () -> Unit)
