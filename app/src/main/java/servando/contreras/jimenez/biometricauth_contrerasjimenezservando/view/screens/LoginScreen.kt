package servando.contreras.jimenez.biometricauth_contrerasjimenezservando.view.screens

import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Button
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.viewModel.LoginViewModel

@Composable
fun LoginScreen(
    innerPadding: PaddingValues,
    loginViewModel: LoginViewModel,
    onSuccessfullLogin: () -> Unit
) {
    val user = remember { TextFieldState() }
    val password = remember { TextFieldState() }

    val context = LocalContext.current
    val activity = context as FragmentActivity
    val executor = ContextCompat.getMainExecutor(context)

    val biometricEnabled by loginViewModel.biometricEnabled.collectAsState()
    val savedUser by loginViewModel.savedUser.collectAsState()

    val biometricPrompt = remember(activity) {
        BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                    errorCode != BiometricPrompt.ERROR_USER_CANCELED
                ) {
                    loginViewModel.authStatus = "Error: $errString"
                }
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                loginViewModel.onBiometricSuccess(onSuccessfullLogin)
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                loginViewModel.authStatus = "No se reconoció la huella/rostro"
            }
        })
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Autenticación biométrica")
            .setSubtitle("Usa tu huella digital o reconocimiento facial")
            .setNegativeButtonText("Cancelar")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextField(
            user,
            label = { Text("Correo electronico") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        SecureTextField(
            state = password,
            label = { Text("Contraseña") },
            textObfuscationMode = TextObfuscationMode.RevealLastTyped
        )

        Button(onClick = {
            loginViewModel.login(
                user = user.text.toString(),
                password = password.text.toString(),
                toHome = onSuccessfullLogin,
                requestBiometric = { biometricPrompt.authenticate(promptInfo) }
            )
        }) {
            Text("Iniciar sesión")
        }

        if (biometricEnabled && savedUser != null) {
            Text("Deja los campos vacíos y pulsa \"Iniciar sesión\" para usar tu huella")
        }

        Text(loginViewModel.authStatus)
    }
}