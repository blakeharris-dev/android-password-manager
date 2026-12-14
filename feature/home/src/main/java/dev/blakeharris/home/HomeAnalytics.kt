package dev.blakeharris.home

import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick
import dev.blakeharris.analytics.AnalyticsEvent.ButtonClick.ButtonType
import dev.blakeharris.analytics.AnalyticsEvent.ScreenView
import dev.blakeharris.analytics.AnalyticsLogger

internal object HomeAnalytics {
    private const val SCREEN_NAME = "home"
    private const val SCREEN_CLASS = "HomeScreen"

    internal fun AnalyticsLogger.logHomeScreenViewed() = ScreenView(
        screenName = SCREEN_NAME,
        screenClass = SCREEN_CLASS
    ).let(::logEvent)

    internal fun AnalyticsLogger.logSettingsClick() = ButtonClick(
        screenName = SCREEN_NAME,
        buttonText = "settings",
        buttonType = ButtonType.TAB
    ).let(::logEvent)

    internal fun AnalyticsLogger.logAddCredentialClick() = ButtonClick(
        screenName = SCREEN_NAME,
        buttonText = "add credential",
        buttonType = ButtonType.FAB
    ).let(::logEvent)

    internal fun AnalyticsLogger.logViewCredentialClick() = cardButtonEvent(
        buttonName = "view"
    ).let(::logEvent)

    internal fun AnalyticsLogger.logEditCredentialClick() = cardButtonEvent(
        buttonName = "edit"
    ).let(::logEvent)

    internal fun AnalyticsLogger.logDeleteCredentialClick() = cardButtonEvent(
        buttonName = "delete"
    ).let(::logEvent)

    private fun cardButtonEvent(buttonName: String) = ButtonClick(
        screenName = SCREEN_NAME,
        buttonText = buttonName,
        buttonType = ButtonType.MENU_ITEM
    )
}
