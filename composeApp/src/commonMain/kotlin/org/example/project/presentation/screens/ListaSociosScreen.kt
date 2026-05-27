package org.example.project.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.data.GymDatabase
import org.example.project.data.Usuario
import org.example.project.presentation.viewmodels.ListaSociosViewModel

// ─── Paleta (consistente con Login, Registro y Escáner) ───────────────────────
private val BackgroundDark    = Color(0xFF0A0E1A)
private val SurfaceDark       = Color(0xFF111827)
private val SurfaceVariant    = Color(0xFF1C2333)
private val ElectricBlue      = Color(0xFF00AAFF)
private val ElectricBlueLight = Color(0xFF00D4FF)
private val TextPrimary       = Color(0xFFE8F0FF)
private val TextSecondary     = Color(0xFF7A8FAE)
private val SuccessGreen      = Color(0xFF00E5A0)
private val WarningYellow     = Color(0xFFFFD166)
private val ErrorRed          = Color(0xFFFF4D6D)
private val ErrorBg           = Color(0xFF3D0010)

class ListaSociosScreen(val database: GymDatabase) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = remember { ListaSociosViewModel(database) }
        val uiState by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) {
            viewModel.cargarUsuarios()
        }

        // ── Fondo ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0A0E1A),
                            Color(0xFF0D1B2E),
                            Color(0xFF0A0E1A)
                        )
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Header ───────────────────────────────────────────────────
                Text(
                    text = "LISTA DE SOCIOS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "Gestión y control de usuarios",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(28.dp))

                // ── Barra de Búsqueda ────────────────────────────────────────
                OutlinedTextField(
                    value = uiState.textoBusqueda,
                    onValueChange = { viewModel.actualizarBusqueda(it) },
                    placeholder = {
                        Text("Buscar por nombre o token QR", color = TextSecondary.copy(alpha = 0.7f))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = SurfaceVariant,
                        cursorColor = ElectricBlue,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceDark,
                        unfocusedContainerColor = SurfaceDark
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ── Lista de Socios ──────────────────────────────────────────
                LazyColumn(modifier = Modifier.weight(1f)) {
                    if (uiState.usuarios.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No se encontraron socios.",
                                    color = TextSecondary,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(uiState.usuarios) { usuario ->
                            TarjetaUsuario(
                                usuario = usuario,
                                onEliminarClick = { viewModel.prepararEliminacion(usuario) },
                                onEditarClick = { navigator.push(EditarSocioScreen(database, usuario)) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Botón regresar ───────────────────────────────────────────
                TextButton(onClick = { navigator.pop() }) {
                    Text(
                        text = "← Regresar al Menú",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // ── Diálogo de Confirmación ──────────────────────────────────────────
        uiState.usuarioAEliminar?.let { usuario ->
            AlertDialog(
                containerColor = SurfaceDark,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary,
                onDismissRequest = { viewModel.cancelarEliminacion() },
                title = {
                    Text("Confirmar Eliminación", fontWeight = FontWeight.Bold)
                },
                text = {
                    Text("¿Estás seguro de que deseas eliminar a ${usuario.nombre}? Esta acción también borrará su historial de accesos y no se puede deshacer.")
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmarEliminacion() },
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelarEliminacion() }) {
                        Text("Cancelar", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
fun TarjetaUsuario(usuario: Usuario, onEliminarClick: () -> Unit, onEditarClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Datos del Usuario
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = usuario.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = if (usuario.id_rol == 1L) "Administrador" else "Socio",
                    fontSize = 12.sp,
                    color = ElectricBlueLight,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(10.dp))

                // Estado con indicador visual
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val (textoEstado, colorEstado) = when(usuario.id_estado) {
                        1L -> "Activo" to SuccessGreen
                        2L -> "Vencido" to ErrorRed
                        3L -> "Suspendido" to WarningYellow
                        else -> "Desconocido" to TextSecondary
                    }

                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(colorEstado, RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = textoEstado,
                        fontSize = 13.sp,
                        color = colorEstado,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Token: ${usuario.qr_token}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            // Botones de acción
            if (usuario.id_rol != 1L) {
                Row {
                    IconButton(
                        onClick = onEditarClick,
                        modifier = Modifier
                            .background(SurfaceVariant, RoundedCornerShape(8.dp))
                            .size(36.dp)
                    ) {
                        Text("✏️", fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    IconButton(
                        onClick = onEliminarClick,
                        modifier = Modifier
                            .background(ErrorBg, RoundedCornerShape(8.dp))
                            .size(36.dp)
                    ) {
                        Text("🗑️", fontSize = 14.sp)
                    }
                }
            }
        }
    }
}