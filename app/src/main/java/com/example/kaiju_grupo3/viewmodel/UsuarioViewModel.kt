package com.example.kaiju_grupo3.viewmodel

import androidx.lifecycle.ViewModel
import com.example.kaiju_grupo3.model.RecuperarClaveErrores
import com.example.kaiju_grupo3.model.RecuperarClaveEstado
import com.example.kaiju_grupo3.model.RolUsuario
import com.example.kaiju_grupo3.model.UsuarioErrores
import com.example.kaiju_grupo3.model.UsuarioUiEstado
import com.example.kaiju_grupo3.model.ValidacionesLogin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UsuarioViewModel : ViewModel() {

    private val _estado = MutableStateFlow(UsuarioUiEstado())
    val estado: StateFlow<UsuarioUiEstado> = _estado.asStateFlow()

    private val _recuperacion = MutableStateFlow(RecuperarClaveEstado())
    val recuperacion: StateFlow<RecuperarClaveEstado> = _recuperacion.asStateFlow()

    private val _clavesActualizadas = MutableStateFlow(emptyMap<String, String>())
    val clavesActualizadas = _clavesActualizadas.asStateFlow()

    // --- Registro ---
    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errores = it.errores.copy(clave = null)) }
    }

    fun onDireccionChange(valor: String) {
        _estado.update { it.copy(direccion = valor, errores = it.errores.copy(direccion = null)) }
    }

    fun onRolChange(valor: RolUsuario) {
        _estado.update { it.copy(rol = valor) }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null)) }
    }

    fun validarFormulario(): Boolean {
        val s = _estado.value
        val errores = UsuarioErrores(
            nombre = if (s.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!ValidacionesLogin.REGEX_CORREO.matches(s.correo.trim())) "Correo inválido" else null,
            clave = if (s.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (s.direccion.isBlank()) "Campo obligatorio" else null,
            terminos = if (!s.aceptaTerminos) "Debes aceptar los términos" else null
        )
        val hayErrores = listOfNotNull(
            errores.nombre, errores.correo, errores.clave, errores.direccion, errores.terminos
        ).isNotEmpty()

        _estado.update { it.copy(errores = errores) }
        return !hayErrores
    }

    // --- Recuperación de contraseña ---
    fun onRecuperarCorreoChange(valor: String) {
        _recuperacion.update {
            it.copy(correo = valor, exito = false, errores = it.errores.copy(correo = null))
        }
    }

    fun onRecuperarNuevaClaveChange(valor: String) {
        _recuperacion.update {
            it.copy(nuevaClave = valor, exito = false, errores = it.errores.copy(nuevaClave = null))
        }
    }

    fun onRecuperarConfirmarClaveChange(valor: String) {
        _recuperacion.update {
            it.copy(confirmarClave = valor, exito = false, errores = it.errores.copy(confirmarClave = null))
        }
    }

    fun recuperarClave(): Boolean {
        val r = _recuperacion.value
        val correoLimpio = r.correo.trim()
        val errores = RecuperarClaveErrores(
            correo = when {
                correoLimpio.isBlank() -> "Campo obligatorio"
                !ValidacionesLogin.REGEX_CORREO.matches(correoLimpio) -> "Correo inválido"
                !ValidacionesLogin.existeCorreo(correoLimpio, _estado.value) -> "No existe una cuenta con ese correo"
                else -> null
            },
            nuevaClave = when {
                r.nuevaClave.isBlank() -> "Campo obligatorio"
                r.nuevaClave.length < 6 -> "Debe tener al menos 6 caracteres"
                else -> null
            },
            confirmarClave = when {
                r.confirmarClave.isBlank() -> "Confirma la nueva contraseña"
                r.confirmarClave != r.nuevaClave -> "Las contraseñas no coinciden"
                else -> null
            }
        )
        if (errores.hayErrores()) {
            _recuperacion.update { it.copy(errores = errores, exito = false) }
            return false
        }
        _clavesActualizadas.update { it + (correoLimpio.lowercase() to r.nuevaClave) }
        _recuperacion.update { it.copy(errores = RecuperarClaveErrores(), exito = true) }
        return true
    }

    fun limpiarRecuperacion() {
        _recuperacion.value = RecuperarClaveEstado()
    }
}