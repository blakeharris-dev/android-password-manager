package dev.blakeharris.home.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.blakeharris.designsystem.component.fab.AppFab
import dev.blakeharris.designsystem.component.topbar.AppTopBar
import dev.blakeharris.designsystem.component.topbar.AppTopBarNavIcons
import dev.blakeharris.designsystem.icon.AppIcons
import dev.blakeharris.home.R

@Composable
internal fun HomeScaffold(
    onSettingsClick: () -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ((PaddingValues) -> Unit)
) {
    Scaffold(
        modifier = modifier,
        topBar = { HomeTopBar(onSettingsClick = onSettingsClick) },
        floatingActionButton = { HomeFab(onClick = onFabClick) }
    ) { innerPadding ->
        content(innerPadding)
    }
}

@Composable
private fun HomeTopBar(onSettingsClick: () -> Unit) {
    AppTopBar(
        actions = {
            AppTopBarNavIcons.SettingsNavIcon(onClick = onSettingsClick)
        }
    )
}

@Composable
private fun HomeFab(onClick: () -> Unit) {
    AppFab(
        onClick = onClick,
        icon = {
            Icon(
                imageVector = AppIcons.Add,
                contentDescription = stringResource(R.string.add_new_credential)
            )
        }
    )
}
