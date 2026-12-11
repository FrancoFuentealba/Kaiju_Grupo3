package com.example.kaiju_grupo3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kaiju_grupo3.navigation.Screen
import com.example.kaiju_grupo3.ui.components.KaijuTabScaffold
import com.example.kaiju_grupo3.viewmodel.MainViewModel

@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val nombreActual by viewModel.nombreActual.collectAsStateWithLifecycle()
    val correoActual by viewModel.correoActual.collectAsStateWithLifecycle()
    val direccionActual by viewModel.direccionActual.collectAsStateWithLifecycle()
    val rolActual by viewModel.rolActual.collectAsStateWithLifecycle()

    var editando by remember { mutableStateOf(false) }
    var nombreEdit by remember(nombreActual) { mutableStateOf(nombreActual) }
    var direccionEdit by remember(direccionActual) { mutableStateOf(direccionActual) }
    var errorPerfil by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    KaijuTabScaffold(
        titulo = "Perfil",
        tabActual = Screen.Profile,
        viewModel = viewModel
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Foto de perfil",
                modifier = Modifier.size(88.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(nombreActual, style = MaterialTheme.typography.headlineSmall)
            if (correoActual.isNotBlank()) {
                Text(
                    text = correoActual,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Dirección: $direccionActual",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rol: ${rolActual.nombreVisible} (${rolActual.codigo})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = rolActual.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    editando = !editando
                    errorPerfil = null
                    mensajeExito = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(if (editando) "Cancelar edición" else "Modificar perfil")
            }

            AnimatedVisibility(visible = editando) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nombreEdit,
                            onValueChange = {
                                nombreEdit = it
                                errorPerfil = null
                            },
                            label = { Text("Nombre") },
                            isError = errorPerfil != null && nombreEdit.trim().length < 3,
                            trailingIcon = {
                                if (errorPerfil != null && nombreEdit.trim().length < 3) {
                                    Icon(Icons.Filled.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = direccionEdit,
                            onValueChange = {
                                direccionEdit = it
                                errorPerfil = null
                            },
                            label = { Text("Dirección") },
                            isError = errorPerfil != null && direccionEdit.trim().isBlank(),
                            trailingIcon = {
                                if (errorPerfil != null && direccionEdit.trim().isBlank()) {
                                    Icon(Icons.Filled.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        errorPerfil?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                val error = viewModel.actualizarPerfil(nombreEdit, direccionEdit)
                                if (error == null) {
                                    editando = false
                                    mensajeExito = "Perfil actualizado correctamente"
                                } else {
                                    errorPerfil = error
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Guardar cambios")
                        }
                    }
                }
            }

            AnimatedVisibility(visible = mensajeExito != null) {
                Text(
                    text = mensajeExito.orEmpty(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.navigateTo(Screen.Settings) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Configuración")
            }

            Button(
                onClick = { viewModel.navigateTo(Screen.Posts) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver posts (API)")
            }

            OutlinedButton(
                onClick = { viewModel.cerrarSesion() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}