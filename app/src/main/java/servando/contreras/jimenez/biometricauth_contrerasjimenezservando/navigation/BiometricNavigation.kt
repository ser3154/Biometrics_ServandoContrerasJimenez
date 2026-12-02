package servando.contreras.jimenez.biometricauth_contrerasjimenezservando.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.view.screens.HomeScreen
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.view.screens.LoginScreen
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.view.screens.SettingsScreen
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.viewModel.LoginViewModel

@Composable
fun BiometricNavigation(innerPadding: PaddingValues) {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()

    NavHost(navController, startDestination = Login) {
        composable<Login> {
            LoginScreen(innerPadding, loginViewModel) {
                navController.navigate(Home) {
                    popUpTo<Login> { inclusive = true }
                }
            }
        }

        composable<Home> {
            HomeScreen(innerPadding) { navController.navigate(Settings) }
        }

        composable<Settings> {
            SettingsScreen(
                innerPadding = innerPadding,
                loginViewModel = loginViewModel,
                onBack = { navController.popBackStack() },
                onLogout = {
                    loginViewModel.logout {
                        navController.navigate(Login) {
                            popUpTo<Home> { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}