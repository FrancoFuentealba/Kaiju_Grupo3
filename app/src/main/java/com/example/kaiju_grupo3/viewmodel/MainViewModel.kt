package com.example.kaiju_grupo3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaiju_grupo3.model.RolUsuario
import com.example.kaiju_grupo3.navigation.NavigationEvent
import com.example.kaiju_grupo3.navigation.Screen
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    private val _rolActual = MutableStateFlow<RolUsuario>(RolUsuario.Consulta)
    val rolActual: StateFlow<RolUsuario> = _rolActual.asStateFlow()

    private val _correoActual = MutableStateFlow("")
    val correoActual: StateFlow<String> = _correoActual.asStateFlow()

    private val _nombreActual = MutableStateFlow("Usuario Kaiju")
    val nombreActual: StateFlow<String> = _nombreActual.asStateFlow()

    private val _direccionActual = MutableStateFlow("Bodega Central")
    val direccionActual: StateFlow<String> = _direccionActual.asStateFlow()

    fun establecerSesion(
        correo: String,
        rol: RolUsuario,
        nombre: String = "Usuario ${rol.nombreVisible}",
        direccion: String = "Bodega Central"
    ) {
        _correoActual.value = correo
        _rolActual.value = rol
        _nombreActual.value = nombre.ifBlank { "Usuario ${rol.nombreVisible}" }
        _direccionActual.value = direccion.ifBlank { "Bodega Central" }
    }

    // Valida y guarda los cambios del perfil; devuelve un mensaje de error o null si todo salió bien.
    fun actualizarPerfil(nombre: String, direccion: String): String? {
        val nombreLimpio = nombre.trim()
        val direccionLimpia = direccion.trim()
        if (nombreLimpio.length < 3) return "El nombre debe tener al menos 3 caracteres"
        if (direccionLimpia.isBlank()) return "La dirección es obligatoria"
        _nombreActual.value = nombreLimpio
        _direccionActual.value = direccionLimpia
        return null
    }

    fun cerrarSesion() {
        _correoActual.value = ""
        _nombreActual.value = "Usuario Kaiju"
        _direccionActual.value = "Bodega Central"
        _rolActual.value = RolUsuario.Consulta
        navigateTo(Screen.Login, popUpTo = Screen.Inventario, inclusive = true)
    }

    fun navigateTo(
        screen: Screen,
        popUpTo: Screen? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = false
    ) {
        viewModelScope.launch {
            _navigationEvents.emit(
                NavigationEvent.NavigateTo(
                    route = screen,
                    popUpToRoute = popUpTo,
                    inclusive = inclusive,
                    singleTop = singleTop
                )
            )
        }
    }

    fun navigationBack() {
        viewModelScope.launch { _navigationEvents.emit(NavigationEvent.PopBackStack) }
    }

    fun navigationUp() {
        viewModelScope.launch { _navigationEvents.emit(NavigationEvent.NavigateUp) }
    }
}