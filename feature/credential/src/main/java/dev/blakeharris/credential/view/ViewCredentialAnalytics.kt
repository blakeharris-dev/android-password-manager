package dev.blakeharris.credential.view

import dev.blakeharris.analytics.AnalyticsEvent.ScreenView
import dev.blakeharris.analytics.AnalyticsLogger

object ViewCredentialAnalytics {
    internal fun AnalyticsLogger.viewCredentialScreenViewed() = ScreenView(
        screenName = "View credential",
        screenClass = "ViewCredentialScreen"
    ).let(::logEvent)
}
