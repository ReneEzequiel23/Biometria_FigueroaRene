package figueroa.rene.biometricauth.view.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Button
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import figueroa.rene.biometricauth.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    innerPadding: PaddingValues,
    loginViewModel: LoginViewModel,
    onSuccess: () -> Unit
) {
    val user = remember { TextFieldState() }
    val password = remember { TextFieldState() }
    val context = LocalContext.current
    var isBiometricAvailable by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        val biometricManager = BiometricManager.from(context)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> isBiometricAvailable = true
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                loginViewModel.authStatus = "El dispositivo no tiene sensor biométrico"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                loginViewModel.authStatus = "La biometría no está disponible"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                loginViewModel.authStatus = "No hay datos biométricos registrados. Ve a configuración."
        }
    }

    val activity = context as FragmentActivity
    val executor = remember(context) { ContextCompat.getMainExecutor(context) }
    val biometricPrompt = remember(activity) {
        BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                loginViewModel.authStatus = "Error: $errString"
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                loginViewModel.onBiometricAuthenticated(onSuccess)
            }

            override fun onAuthenticationFailed() {
                loginViewModel.authStatus = "No se pudo verificar la identidad"
            }
        })
    }
    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Autenticación")
            .setSubtitle("Usa tu huella o reconocimiento facial")
            .setDescription("Confirma tu identidad para iniciar sesión")
            .setNegativeButtonText("Cancelar")
            .build()
    }
    val requestBiometric = { biometricPrompt.authenticate(promptInfo) }

    Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        TextField(
            state = user,
            label = { Text("Correo electrónico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        SecureTextField(
            state = password,
            label = { Text("Contraseña") },
            textObfuscationMode = TextObfuscationMode.RevealLastTyped
        )

        Button(onClick = {
            loginViewModel.login(user.text.toString(), password.text.toString(), requestBiometric, onSuccess)
        }) {
            Text("Iniciar sesión")
        }

        Text(loginViewModel.authStatus)
        Spacer(Modifier.size(4.dp))

        Button(
            onClick = requestBiometric,
            enabled = isBiometricAvailable && loginViewModel.biometricEnabled && loginViewModel.savedUser.isNotBlank()
        ) {
            Text("Ingresar con biometría")
        }
    }
}
