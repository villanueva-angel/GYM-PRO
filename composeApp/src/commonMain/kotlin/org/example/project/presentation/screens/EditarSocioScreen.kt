package org.example.project.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import org.example.project.presentation.viewmodels.EditarSocioViewModel

// ─── Paleta ───────────────────────────────────────────────────────────────────
private val BackgroundDark    = Color(0xFF0A0E1A)
private val SurfaceDark       = Color(0xFF111827)
private val SurfaceVariant    = Color(0xFF1C2333)
private val ElectricBlue      = Color(0xFF00AAFF)
private val ElectricBlueLight = Color(0xFF00D4FF)
private val TextPrimary       = Color(0xFFE8F0FF)
private val TextSecondary     = Color(0xFF7A8FAE)
private val ErrorRed          = Color(0xFFFF4D6D)
private val SuccessGreen      = Color(0xFF00E5A0)
private val WarningAmber      = Color(0xFFFFB347)

class EditarSocioScreen(val database: GymDatabase, val usuario: Usuario) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = remember { EditarSocioViewModel(database) }
        val uiState by viewModel.uiState.collectAsState()

        var nombre   by remember { mutableStateOf(usuario.nombre) }
        var password by remember { mutableStateOf(usuario.password) }
        var idEstado by remember { mutableStateOf(usuario.id_estado) }

        LaunchedEffect(uiState.actualizacionExitosa) {
            if (uiState.actualizacionExitosa) navigator.pop()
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
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ── Header ───────────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ElectricBlue, ElectricBlueLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✏️", fontSize = 26.sp)
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "EDITAR SOCIO",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 3.sp
                )

                Spacer(Modifier.height(6.dp))

                // Badge del token QR
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "🔑 Token QR: ${usuario.qr_token}",
                        fontSize = 11.sp,
                        color = ElectricBlueLight,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(Modifier.height(24.dp))

                // ── Card principal ───────────────────────────────────────────
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // ── Campo Nombre ─────────────────────────────────────
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it; viewModel.limpiarError() },
                            label = { Text("Nombre Completo", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = ElectricBlue,
                                unfocusedBorderColor    = Color(0xFF2A3A52),
                                focusedContainerColor   = SurfaceVariant,
                                unfocusedContainerColor = SurfaceVariant,
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = TextPrimary,
                                cursorColor             = ElectricBlueLight
                            )
                        )

                        Spacer(Modifier.height(16.dp))

                        // ── Campo Contraseña ─────────────────────────────────
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; viewModel.limpiarError() },
                            label = { Text("Contraseña", color = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor      = ElectricBlue,
                                unfocusedBorderColor    = Color(0xFF2A3A52),
                                focusedContainerColor   = SurfaceVariant,
                                unfocusedContainerColor = SurfaceVariant,
                                focusedTextColor        = TextPrimary,
                                unfocusedTextColor      = TextPrimary,
                                cursorColor             = ElectricBlueLight
                            )
                        )

                        Spacer(Modifier.height(24.dp))

                        // ── Selector de estado (Chips) ───────────────────────
                        Text(
                            text = "ESTADO DE MEMBRESÍA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 2.sp,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EstadoChip(
                                label    = "Activo",
                                emoji    = "🟢",
                                selected = idEstado == 1L,
                                color    = SuccessGreen,
                                modifier = Modifier.weight(1f),
                                onClick  = { idEstado = 1L }
                            )
                            EstadoChip(
                                label    = "Vencido",
                                emoji    = "🟡",
                                selected = idEstado == 2L,
                                color    = WarningAmber,
                                modifier = Modifier.weight(1f),
                                onClick  = { idEstado = 2L }
                            )
                            EstadoChip(
                                label    = "Suspendido",
                                emoji    = "🔴",
                                selected = idEstado == 3L,
                                color    = ErrorRed,
                                modifier = Modifier.weight(1f),
                                onClick  = { idEstado = 3L }
                            )
                        }

                        // ── Error ────────────────────────────────────────────
                        if (uiState.mensajeError.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ErrorRed.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "⚠ ${uiState.mensajeError}",
                                    color = ErrorRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        // ── Botón Guardar ────────────────────────────────────
                        Button(
                            onClick = {
                                viewModel.actualizarUsuario(
                                    usuario.id_usuario, nombre, password, idEstado
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp
                            )
                        ) {
                            Text(
                                text = "GUARDAR CAMBIOS",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = Color.White
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        TextButton(onClick = { navigator.pop() }) {
                            Text(
                                text = "Cancelar",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Chip de estado de membresía ──────────────────────────────────────────────
@Composable
private fun EstadoChip(
    label: String,
    emoji: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor     = if (selected) color.copy(alpha = 0.15f) else Color(0xFF1C2333)
    val borderColor = if (selected) color else Color(0xFF2A3A52)
    val textColor   = if (selected) color else Color(0xFF7A8FAE)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = emoji, fontSize = 16.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }
    }
}