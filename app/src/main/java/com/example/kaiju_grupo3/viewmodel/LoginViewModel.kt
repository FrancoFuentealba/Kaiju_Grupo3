package com.example.kaiju_grupo3.viewmodel

import androidx.lifecycle.ViewModel
import com.example.kaiju_grupo3.model.LoginEstado
import com.example.kaiju_grupo3.model.RolUsuario
import com.example.kaiju_grupo3.model.UsuarioUiEstado
import com.example.kaiju_grupo3.model.ValidacionesLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {

    private val _estado = MutableStateFlow(LoginEstado())
    val estado: StateFlow<LoginEstado> = _estado.asStateFlow()

    private val _rolAutenticado = MutableStateFlow<RolUsuario?>(null)
    val rolAutenticado: StateFlow<RolUsuario?> = _rolAutenticado.asStateFlow()

    fun onCorreoChange(valor: String) =
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null, general = null)) }

    fun onClaveChange(valor: String) =
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null, general = null)) }

    fun iniciarSesion(
        registrado: UsuarioUiEstado?,
        clavesActualizadas: Map<String, String> = emptyMap()
    ): Boolean {
        val s = _estado.value
        val errores = ValidacionesLogin.validar(s.correo, s.clave)
        if (errores.hayErrores()) {
            _rolAutenticado.value = null
            _estado.update { it.copy(errores = errores) }
            return false
        }
        val rol = ValidacionesLogin.resolverRol(s.correo, s.clave, registrado, clavesActualizadas)
        if (rol == null) {
            _rolAutenticado.value = null
            _estado.update { it.copy(errores = errores.copy(general = "Correo o contraseña incorrectos")) }
            return false
        }
        _rolAutenticado.value = rol
        return true
    }
}