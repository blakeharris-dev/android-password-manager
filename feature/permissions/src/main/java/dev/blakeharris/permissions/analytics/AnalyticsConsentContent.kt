package dev.blakeharris.permissions.analytics

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.blakeharris.designsystem.component.screen.LeftAlignedScreen
import dev.blakeharris.designsystem.component.screen.ScreenAction
import dev.blakeharris.designsystem.component.screen.ScreenBodyItem
import dev.blakeharris.permissions.R

@Composable
internal fun AnalyticsConsentContent(
    onAllowClick: () -> Unit,
    onDenyClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LeftAlignedScreen(
        title = stringResource(R.string.help_us_improve_our_app),
        body = listOf(
            ScreenBodyItem.Paragraph(stringResource(R.string.we_d_like_to_collect_information)),
            ScreenBodyItem.Paragraph(stringResource(R.string.we_will_never_collect_your_passwords)),
            ScreenBodyItem.Paragraph(stringResource(R.string.you_can_change_this_at_any_time_in_settings))
        ),
        modifier = modifier,
        primaryAction = ScreenAction(
            text = stringResource(R.string.allow_analytics),
            onClick = onAllowClick
        ),
        secondaryAction = ScreenAction(
            text = stringResource(R.string.don_t_allow),
            onClick = onDenyClick
        ),
        tertiaryAction = ScreenAction(
            text = stringResource(R.string.read_our_privacy_policy),
            onClick = onPrivacyPolicyClick
        )
    )
}
