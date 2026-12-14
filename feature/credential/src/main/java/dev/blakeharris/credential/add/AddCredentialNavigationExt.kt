package dev.blakeharris.credential.add

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object AddCredentialNavigationExt {
    fun NavGraphBuilder.configureAddCredentialScreen(onBackClick: () -> Unit) {
        composable<AddCredentialRoute> {
            AddCredentialScreen(
                onBackClick = onBackClick,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
