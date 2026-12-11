package com.example.kaiju_grupo3.model

data class UsuarioUiEstado(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val direccion: String = "",
    val rol: RolUsuario = RolUsuario.Bodeguero,
    val aceptaTerminos: Boolean = false,
    val errores: UsuarioErrores = UsuarioErrores()
)