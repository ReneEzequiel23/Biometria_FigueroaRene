package figueroa.rene.biometricauth.naavegation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import figueroa.rene.biometricauth.data.DataStoreAuthPreferencesRepository
import figueroa.rene.biometricauth.view.screens.HomeScreen
import figueroa.rene.biometricauth.view.screens.LoginScreen
import figueroa.rene.biometricauth.viewmodel.LoginViewModel
import figueroa.rene.biometricauth.viewmodel.LoginViewModelFactory

@Composable
fun BiometricNavegation(innerPadding: PaddingValues){

    val navController = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    val viewModelFactory = remember(appContext) {
        LoginViewModelFactory(DataStoreAuthPreferencesRepository(appContext))
    }
    val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)

    NavHost(navController, startDestination = Login){
        composable<Login> {
            LoginScreen(
                innerPadding,
                loginViewModel
            ) {
                navController.navigate(Home) { launchSingleTop = true }
            }
        }

        composable<Home>{
            HomeScreen(
                innerPadding = innerPadding,
                userName = loginViewModel.currentUser.substringBefore('@').replace('.', ' '),
                biometricEnabled = loginViewModel.biometricEnabled,
                onBiometricEnabledChange = loginViewModel::updateBiometricEnabled,
                onLogout = {
                    loginViewModel.logout()
                    navController.navigate(Login) {
                        popUpTo<Home> { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }

}
