package dev.blakeharris.credential.add

import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick
import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick.ButtonType
import dev.blakeharris.analytics.AnalyticsEvent.ScreenView
import dev.blakeharris.analytics.AnalyticsLogger

internal object AddCredentialAnalytics {
    private const val SCREEN_NAME = "Add credential"
    private const val SCREEN_CLASS = "AddCredentialScreen"

    internal fun AnalyticsLogger.addCredentialScreenViewed() = ScreenView(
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
