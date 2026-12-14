package dev.blakeharris.credential.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.blakeharris.credential.R
import dev.blakeharris.designsystem.component.fab.AppFab
import dev.blakeharris.designsystem.component.topbar.AppTopBar
import dev.blakeharris.designsystem.component.topbar.AppTopBarNavIcons
import dev.blakeharris.designsystem.icon.AppIcons

@Composable
internal fun CredentialScaffold(
    onNavIconClick: () -> Unit,
    onFabClick: () -> Unit,
    fabEnabled: Boolean,
    fabVisible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ((PaddingValues) -> Unit)
) {
    Scaffold(
        modifier = modifier,
        topBar = { CredentialTopBar(onNavIconClick) },
        floatingActionButton = {
            if (fabVisible) {
                ConfirmCredentialFab(
                    onClick = onFabClick,
                    enabled = fabEnabled
                )
            }
        }
    ) { innerPadding -> content(innerPadding) }
}

@Composable
private fun CredentialTopBar(onNavIconClick: () -> Unit) {
    AppTopBar(
        navigationIcon = {
            AppTopBarNavIcons.BackNavIcon(onNavIconClick)
        }
    )
}

@Composable
private fun ConfirmCredentialFab(onClick: () -> Unit, enabled: Boolean = true) {
    AppFab(
        onClick = onClick,
        icon = { Icon(imageVector = AppIcons.Confirm, contentDescription = stringResource(R.string.confirm)) },
        enabled = enabled,
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.ime.exclude(WindowInsets.navigationBars)
        )
    )
}
