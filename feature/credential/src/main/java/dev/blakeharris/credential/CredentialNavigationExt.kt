package dev.blakeharris.credential

import androidx.navigation.NavGraphBuilder
import dev.blakeharris.credential.add.AddCredentialNavigationExt

object CredentialNavigationExt {
    fun NavGraphBuilder.configureCredentialScreens(onBackClick: () -> Unit) {
        with(AddCredentialNavigationExt) {
            configureAddCredentialScreen(onBackClick = onBackClick)
        }
    }
}
