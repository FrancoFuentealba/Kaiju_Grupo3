package com.example.kaiju_grupo3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kaiju_grupo3.model.RolUsuario
import com.example.kaiju_grupo3.model.ValidacionesLogin
import com.example.kaiju_grupo3.navigation.Screen
import com.example.kaiju_grupo3.viewmodel.LoginViewModel
import com.example.kaiju_grupo3.viewmodel.MainViewModel
import com.example.kaiju_grupo3.viewmodel.UsuarioViewModel

@Composable
fun LoginScreen(
    navController: NavController,
    usuarioViewModel: UsuarioViewModel,
    mainViewModel: MainViewModel,
    loginViewModel: LoginViewModel = viewModel()
) {
    val estado by loginViewModel.estado.collectAsStateWithLifecycle()
    val registrado by usuarioViewModel.estado.collectAsStateWithLifecycle()
    val clavesActualizadas by usuarioViewModel.clavesActualizadas.collectAsStateWithLifecycle()

    val tituloVisible = remember { MutableTransitionState(false).apply { targetState = true } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visibleState = tituloVisible,
            enter = fadeIn(animationSpec = tween(700)) +
                    slideInVertically(animationSpec = tween(700), initialOffsetY = { -it })
        ) {
            Text(
                text = "Kaiju",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text("Iniciar sesión", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = estado.correo,
            onValueChange = loginViewModel::onCorreoChange,
            label = { Text("Correo electrónico") },
            isError = estado.errores.correo != null,
            supportingText = { estado.errores.correo?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = estado.clave,
            onValueChange = loginViewModel::onClaveChange,
            label = { Text("Contraseña") },
            isError = estado.errores.clave != null,
            supportingText = { estado.errores.clave?.let { Text(it) } },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = estado.errores.general != null) {
            Text(
                text = estado.errores.general ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = {
                if (loginViewModel.iniciarSesion(registrado, clavesActualizadas)) {
                    val rol = loginViewModel.rolAutenticado.value ?: RolUsuario.Consulta
                    val correo = estado.correo.trim()
                    val esRegistrado = registrado.correo.isNotBlank() &&
                            correo.equals(registrado.correo.trim(), ignoreCase = true)
                    mainViewModel.establecerSesion(
                        correo = correo,
                        rol = rol,
                        nombre = if (esRegistrado) registrado.nombre else "Usuario ${rol.nombreVisible}",
                        direccion = if (esRegistrado) registrado.direccion else "Bodega Central"
                    )
                    navController.navigate(Screen.Inventario.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar")
        }

        TextButton(onClick = { navController.navigate(Screen.Registro.route) }) {
            Text("¿No tienes cuenta? Regístrate")
        }

        TextButton(onClick = { navController.navigate(Screen.RecuperarClave.route) }) {
            Text("¿Olvidaste tu contraseña? Recupérala")
        }
        Text(
            text = "Accesos rápidos por rol (clave: ${ValidacionesLogin.CLAVE_PRUEBA}):",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ValidacionesLogin.cuentasDemo.chunked(2).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fila.forEach { cuenta ->
                    OutlinedButton(
                        onClick = {
                            loginViewModel.onCorreoChange(cuenta.correo)
                            loginViewModel.onClaveChange(cuenta.clave)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(cuenta.rol.nombreVisible)
                    }
                }
            }
        }
    }
}