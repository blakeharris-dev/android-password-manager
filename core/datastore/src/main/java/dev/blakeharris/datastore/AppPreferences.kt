package dev.blakeharris.datastore

enum class ConsentState {
    NotAsked,
    Declined,
    Granted
}

/**
 * The app's saved settings. Read by [AppPreferencesDataSource].
 *
 * @property analyticsConsent Whether the user has agreed to analytics
 */
data class AppPreferences(val analyticsConsent: ConsentState = ConsentState.NotAsked) {
    val isAnalyticsEnabled: Boolean
        get() = analyticsConsent == ConsentState.Granted
}
