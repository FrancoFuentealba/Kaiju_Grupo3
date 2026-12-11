package com.example.kaiju_grupo3.model

data class RecuperarClaveErrores(
    val correo: String? = null,
    val nuevaClave: String? = null,
    val confirmarClave: String? = null
) {
    fun hayErrores(): Boolean =
        correo != null || nuevaClave != null || confirmarClave != null
}

data class RecuperarClaveEstado(
    val correo: String = "",
    val nuevaClave: String = "",
    val confirmarClave: String = "",
    val errores: RecuperarClaveErrores = RecuperarClaveErrores(),
    val exito: Boolean = false
)