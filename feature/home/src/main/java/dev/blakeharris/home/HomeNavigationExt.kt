package dev.blakeharris.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object HomeNavigationExt {
    fun NavGraphBuilder.configureHomeScreen(
        onAddCredentialClick: () -> Unit,
        onViewCredentialClick: (id: String) -> Unit,
        onEditCredentialClick: (id: String) -> Unit,
        onDeleteCredentialClick: (id: String) -> Unit,
        onSettingsClick: () -> Unit
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onAddCredentialClick = onAddCredentialClick,
                onViewCredentialClick = onViewCredentialClick,
                onEditCredentialClick = onEditCredentialClick,
                onDeleteCredentialClick = onDeleteCredentialClick,
                onSettingsClick = onSettingsClick,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
