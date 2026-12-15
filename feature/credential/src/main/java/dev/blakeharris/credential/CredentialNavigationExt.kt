package dev.blakeharris.credential

import androidx.navigation.NavGraphBuilder
import dev.blakeharris.credential.add.AddCredentialNavigationExt
import dev.blakeharris.credential.edit.EditCredentialNavigationExt

object CredentialNavigationExt {
    fun NavGraphBuilder.configureCredentialScreens(onBackClick: () -> Unit) {
        with(AddCredentialNavigationExt) {
            configureAddCredentialScreen(onBackClick = onBackClick)
        }
        with(EditCredentialNavigationExt) {
            configureEditCredentialScreen(onBackClick = onBackClick)
        }
    }
}
