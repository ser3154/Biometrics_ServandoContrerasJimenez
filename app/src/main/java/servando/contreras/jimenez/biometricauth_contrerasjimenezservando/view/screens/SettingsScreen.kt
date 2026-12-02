package servando.contreras.jimenez.biometricauth_contrerasjimenezservando.view.screens

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.viewModel.LoginViewModel

@Composable
fun SettingsScreen(
    innerPadding: PaddingValues,
    loginViewModel: LoginViewModel,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val savedUser by loginViewModel.savedUser.collectAsState()
    val biometricEnabled by loginViewModel.biometricEnabled.collectAsState()

    val nombre = (savedUser ?: "")
        .substringBefore("@")
        .replaceFirstChar { it.uppercase() }

    Column(
        Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("Hola $nombre", style = MaterialTheme.typography.headlineMedium)

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Autenticación biométrica")
            Switch(
                checked = biometricEnabled,
                onCheckedChange = { enable ->
                    val available = BiometricManager.from(context)
                        .canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
                    if (enable && !available) {
                        Toast.makeText(
                            context,
                            "Este dispositivo no tiene huella o biometría configurada",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        loginViewModel.setBiometricEnabled(enable)
                    }
                }
            )
        }

        Button(onLogout) { Text("Cerrar sesión") }

        TextButton(onBack) { Text("Volver") }
    }
}