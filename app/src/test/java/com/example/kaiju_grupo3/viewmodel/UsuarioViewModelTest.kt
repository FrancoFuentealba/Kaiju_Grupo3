package com.example.kaiju_grupo3.viewmodel

import com.example.kaiju_grupo3.model.RolUsuario
import com.example.kaiju_grupo3.model.ValidacionesLogin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UsuarioViewModelTest {

    private lateinit var vm: UsuarioViewModel

    @Before
    fun setUp() {
        vm = UsuarioViewModel()
    }

    @Test
    fun `validarFormulario detecta campos vacios e invalidos`() {
        assertFalse(vm.validarFormulario())
        val e = vm.estado.value.errores
        assertEquals("Campo obligatorio", e.nombre)
        assertEquals("Correo inválido", e.correo)
        assertEquals("Debe tener al menos 6 caracteres", e.clave)
        assertEquals("Campo obligatorio", e.direccion)
        assertEquals("Debes aceptar los términos", e.terminos)
    }

    @Test
    fun `validarFormulario acepta datos validos y guarda rol elegido`() {
        vm.onNombreChange("Franco")
        vm.onCorreoChange("franco@kaiju.cl")
        vm.onClaveChange("clave123")
        vm.onDireccionChange("Buin 123")
        vm.onRolChange(RolUsuario.Supervisor)
        vm.onAceptarTerminosChange(true)

        assertTrue(vm.validarFormulario())
        assertEquals(RolUsuario.Supervisor, vm.estado.value.rol)
    }

    @Test
    fun `recuperarClave falla si el correo no existe o las claves no coinciden`() {
        vm.onRecuperarCorreoChange("noexiste@kaiju.cl")
        vm.onRecuperarNuevaClaveChange("nueva123")
        vm.onRecuperarConfirmarClaveChange("otra123")

        assertFalse(vm.recuperarClave())
        assertEquals("No existe una cuenta con ese correo", vm.recuperacion.value.errores.correo)
        assertEquals("Las contraseñas no coinciden", vm.recuperacion.value.errores.confirmarClave)
    }

    @Test
    fun `recuperarClave actualiza la contrasena y permite iniciar sesion con ella`() {
        vm.onRecuperarCorreoChange("bodega@kaiju.cl")
        vm.onRecuperarNuevaClaveChange("nueva999")
        vm.onRecuperarConfirmarClaveChange("nueva999")

        assertTrue(vm.recuperarClave())
        assertTrue(vm.recuperacion.value.exito)

        val rol = ValidacionesLogin.resolverRol(
            correo = "bodega@kaiju.cl",
            clave = "nueva999",
            registrado = vm.estado.value,
            clavesActualizadas = vm.clavesActualizadas.value
        )
        assertEquals(RolUsuario.Bodeguero, rol)
        assertNull(
            ValidacionesLogin.resolverRol(
                correo = "bodega@kaiju.cl",
                clave = ValidacionesLogin.CLAVE_PRUEBA,
                registrado = vm.estado.value,
                clavesActualizadas = vm.clavesActualizadas.value
            )
        )
    }
}