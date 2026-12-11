package com.example.kaiju_grupo3.model

data class CuentaDemo(
    val correo: String,
    val clave: String,
    val rol: RolUsuario
)

object ValidacionesLogin {

    const val CORREO_PRUEBA = "prueba@kaiju.cl"
    const val CLAVE_PRUEBA = "kaiju123"

    val cuentasDemo: List<CuentaDemo> = listOf(
        CuentaDemo("admin@kaiju.cl", CLAVE_PRUEBA, RolUsuario.Administrador),
        CuentaDemo("supervisor@kaiju.cl", CLAVE_PRUEBA, RolUsuario.Supervisor),
        CuentaDemo("bodega@kaiju.cl", CLAVE_PRUEBA, RolUsuario.Bodeguero),
        CuentaDemo("consulta@kaiju.cl", CLAVE_PRUEBA, RolUsuario.Consulta)
    )

    val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validar(correo: String, clave: String): LoginErrores = LoginErrores(
        correo = when {
            correo.isBlank() -> "Campo obligatorio"
            !REGEX_CORREO.matches(correo.trim()) -> "Correo inválido"
            else -> null
        },
        clave = when {
            clave.isBlank() -> "Campo obligatorio"
            clave.length < 6 -> "Debe tener al menos 6 caracteres"
            else -> null
        }
    )

    fun existeCorreo(correo: String, registrado: UsuarioUiEstado?): Boolean {
        val c = correo.trim()
        if (c.isBlank()) return false
        if (c.equals(CORREO_PRUEBA, ignoreCase = true)) return true
        if (cuentasDemo.any { it.correo.equals(c, ignoreCase = true) }) return true
        return registrado != null &&
                registrado.correo.isNotBlank() &&
                c.equals(registrado.correo.trim(), ignoreCase = true)
    }

    fun resolverRol(
        correo: String,
        clave: String,
        registrado: UsuarioUiEstado?,
        clavesActualizadas: Map<String, String> = emptyMap()
    ): RolUsuario? {
        val c = correo.trim()
        val claveOverride = clavesActualizadas[c.lowercase()]

        if (c.equals(CORREO_PRUEBA, ignoreCase = true)) {
            val esperada = claveOverride ?: CLAVE_PRUEBA
            return if (clave == esperada) RolUsuario.Administrador else null
        }

        cuentasDemo.firstOrNull { it.correo.equals(c, ignoreCase = true) }?.let { cuenta ->
            val esperada = claveOverride ?: cuenta.clave
            return if (clave == esperada) cuenta.rol else null
        }

        if (registrado != null &&
            registrado.correo.isNotBlank() &&
            c.equals(registrado.correo.trim(), ignoreCase = true)
        ) {
            val esperada = claveOverride ?: registrado.clave
            return if (clave == esperada) registrado.rol else null
        }
        return null
    }

    fun credencialesValidas(
        correo: String,
        clave: String,
        registrado: UsuarioUiEstado?,
        clavesActualizadas: Map<String, String> = emptyMap()
    ): Boolean = resolverRol(correo, clave, registrado, clavesActualizadas) != null
}