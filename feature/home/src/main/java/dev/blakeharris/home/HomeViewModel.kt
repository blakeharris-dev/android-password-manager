package dev.blakeharris.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.blakeharris.analytics.AnalyticsLogger
import dev.blakeharris.domain.credential.observe.ObserveCredentialPreviewsUseCase
import dev.blakeharris.home.HomeAnalytics.logAddCredentialClick
import dev.blakeharris.home.HomeAnalytics.logDeleteCredentialClick
import dev.blakeharris.home.HomeAnalytics.logEditCredentialClick
import dev.blakeharris.home.HomeAnalytics.logHomeScreenViewed
import dev.blakeharris.home.HomeAnalytics.logSettingsClick
import dev.blakeharris.home.HomeAnalytics.logViewCredentialClick
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    observePreviews: ObserveCredentialPreviewsUseCase,
    private val analyticsLogger: AnalyticsLogger
) : ViewModel() {

    val state: StateFlow<HomeUiState> = observePreviews().map { previews ->
        if (previews.isEmpty()) {
            HomeUiState.Empty
        } else {
            HomeUiState.Success(previews)
        }
    }
        .catch {
            emit(HomeUiState.Error)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    fun onScreenViewed() = analyticsLogger.logHomeScreenViewed()
    fun onAddCredentialClicked() = analyticsLogger.logAddCredentialClick()
    fun onViewCredentialClicked() = analyticsLogger.logViewCredentialClick()
    fun onEditCredentialClicked() = analyticsLogger.logEditCredentialClick()
    fun onDeleteCredentialClicked() = analyticsLogger.logDeleteCredentialClick()
    fun onSettingsClicked() = analyticsLogger.logSettingsClick()
}
