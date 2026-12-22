package dev.blakeharris.designsystem.component.topbar

import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.blakeharris.designsystem.R
import dev.blakeharris.designsystem.icon.AppIcons

object AppTopBarNavIcons {
    @Composable
    fun BackNavIcon(onClick: () -> Unit, modifier: Modifier = Modifier) = NavIcon(
        imageVector = AppIcons.Back,
        contentDescription = R.string.designsystem_nav_back_to_previous_screen,
        onClick = onClick,
        modifier = modifier
    )

    @Composable
    fun CloseNavIcon(onClick: () -> Unit, modifier: Modifier = Modifier) = NavIcon(
        imageVector = AppIcons.Close,
        contentDescription = R.string.designsystem_nav_close,
        onClick = onClick,
        modifier = modifier
    )

    @Composable
    fun MenuNavIcon(onClick: () -> Unit, modifier: Modifier = Modifier) = NavIcon(
        imageVector = AppIcons.Menu,
        contentDescription = R.string.designsystem_nav_open_menu,
        onClick = onClick,
        modifier = modifier
    )

    @Composable
    fun SettingsNavIcon(onClick: () -> Unit, modifier: Modifier = Modifier) = NavIcon(
        imageVector = AppIcons.Settings,
        contentDescription = R.string.designsystem_nav_go_to_settings,
        onClick = onClick,
        modifier = modifier
    )

    @Composable
    private fun NavIcon(
        imageVector: ImageVector,
        @StringRes contentDescription: Int,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        IconButton(onClick = onClick, modifier = modifier) {
            Icon(
                imageVector = imageVector,
                contentDescription = stringResource(contentDescription)
            )
        }
    }
}
