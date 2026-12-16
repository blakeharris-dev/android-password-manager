package dev.blakeharris.credential.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object ViewCredentialNavigationExt {
    fun NavGraphBuilder.configureViewCredentialScreen(onBackClick: () -> Unit) {
        composable<ViewCredentialRoute> {
            ViewCredentialScreen(
                onBackClick = onBackClick,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
