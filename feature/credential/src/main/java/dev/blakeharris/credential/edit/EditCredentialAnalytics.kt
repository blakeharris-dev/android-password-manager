package dev.blakeharris.credential.edit

import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick
import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick.ButtonType
import dev.blakeharris.analytics.AnalyticsEvent.ScreenView
import dev.blakeharris.analytics.AnalyticsLogger

internal object EditCredentialAnalytics {
    private const val SCREEN_NAME = "Edit Credential"
    private const val SCREEN_CLASS = "EditCredentialScreen"

    internal fun AnalyticsLogger.editCredentialScreenViewed() = ScreenView(
        screenName = SCREEN_NAME,
        screenClass = SCREEN_CLASS
    ).let(::logEvent)

    internal fun AnalyticsLogger.confirmButtonClicked() = ButtonClick(
        screenName = SCREEN_NAME,
        buttonText = "confirm",
        buttonType = ButtonType.FAB
    ).let(::logEvent)

    internal fun AnalyticsLogger.backButtonClicked() = ButtonClick(
        screenName = SCREEN_NAME,
        buttonText = "back",
        buttonType = ButtonType.ICON_BUTTON
    ).let(::logEvent)
}
