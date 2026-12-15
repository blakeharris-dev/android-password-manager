package dev.blakeharris.credential.edit

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

internal object EditCredentialNavigationExt {
    fun NavGraphBuilder.configureEditCredentialScreen(onBackClick: () -> Unit) {
        composable<EditCredentialRoute> {
            EditCredentialScreen(
                onBackClick = onBackClick,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
