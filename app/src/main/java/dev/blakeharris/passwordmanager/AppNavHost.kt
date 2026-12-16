package dev.blakeharris.passwordmanager

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import dev.blakeharris.credential.CredentialNavigationExt
import dev.blakeharris.credential.add.AddCredentialRoute
import dev.blakeharris.credential.edit.EditCredentialRoute
import dev.blakeharris.credential.view.ViewCredentialRoute
import dev.blakeharris.home.HomeNavigationExt
import dev.blakeharris.home.HomeRoute

@Composable
internal fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = Modifier.fillMaxSize()
    ) {
        with(HomeNavigationExt) {
            configureHomeScreen(
                onAddCredentialClick = { navController.navigate(AddCredentialRoute) },
                onViewCredentialClick = { credentialId ->
                    navController.navigate(ViewCredentialRoute(credentialId))
                },
                onEditCredentialClick = { credentialId ->
                    navController.navigate(EditCredentialRoute(credentialId))
                },
                onDeleteCredentialClick = { },
                onSettingsClick = { }
            )
        }
        with(CredentialNavigationExt) {
            configureCredentialScreens(onBackClick = navController::popBackStack)
        }
    }
}
