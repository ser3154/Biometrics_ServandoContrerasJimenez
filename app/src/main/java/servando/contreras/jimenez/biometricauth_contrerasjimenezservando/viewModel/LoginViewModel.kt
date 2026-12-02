package servando.contreras.jimenez.biometricauth_contrerasjimenezservando.viewModel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.data.UserStore
import servando.contreras.jimenez.biometricauth_contrerasjimenezservando.data.authenticate

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val store = UserStore(app)

    var authStatus by mutableStateOf("")

    val savedUser: StateFlow<String?> =
        store.user.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val biometricEnabled: StateFlow<Boolean> =
        store.biometricEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun login(
        user: String,
        password: String,
        toHome: () -> Unit,
        requestBiometric: () -> Unit
    ) {
        if (user.isBlank() && password.isBlank()) {
            viewModelScope.launch {
                val enabled = store.biometricEnabled.first()
                val hasUser = store.user.first() != null
                when {
                    enabled && hasUser -> requestBiometric()
                    enabled -> authStatus = "Inicia sesión una vez con tu correo y contraseña"
                    else -> authStatus = "Llena todos los campos"
                }
            }
            return
        }

        if (authenticate(user.trim(), password)) {
            viewModelScope.launch {
                store.saveUser(user.trim())
                authStatus = ""
                toHome()
            }
        } else {
            authStatus = "Credenciales inválidas"
        }
    }

    fun onBiometricSuccess(toHome: () -> Unit) {
        viewModelScope.launch {
            if (store.user.first() != null) {
                authStatus = ""
                toHome()
            } else {
                authStatus = "No hay un usuario guardado"
            }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { store.setBiometricEnabled(enabled) }
    }

    fun logout(toLogin: () -> Unit) {
        viewModelScope.launch {
            if (!store.biometricEnabled.first()) store.clearUser()
            authStatus = ""
            toLogin()
        }
    }
}