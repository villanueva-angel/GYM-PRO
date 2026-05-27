package org.example.project.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.data.GymDatabase
import org.example.project.presentation.viewmodels.RegistroViewModel

// ─── Paleta (misma que LoginScreen) ──────────────────────────────────────────
private val BackgroundDark     = Color(0xFF0A0E1A)
private val SurfaceDark        = Color(0xFF111827)
private val SurfaceVariant     = Color(0xFF1C2333)
private val ElectricBlue       = Color(0xFF00AAFF)
private val ElectricBlueLight  = Color(0xFF00D4FF)
private val TextPrimary        = Color(0xFFE8F0FF)
private val TextSecondary      = Color(0xFF7A8FAE)
private val ErrorRed           = Color(0xFFFF4D6D)
private val SuccessGreen       = Color(0xFF00E5A0)

class RegistroScreen(val database: GymDatabase) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = remember { RegistroViewModel(database) }
        val uiState by viewModel.uiState.collectAsState()

        var nombre   by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        LaunchedEffect(uiState.registroExitoso) {
            if (uiState.registroExitoso) navigator.pop()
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
                Spacer(Modifier.height(14.dp))
                // ── Encabezado ───────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ElectricBlue, ElectricBlueLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✚",
                        fontSize = 28.sp,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "NUEVO SOCIO",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "Crea tu cuenta para comenzar",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(28.dp))

                // ── Card ─────────────────────────────────────────────────────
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
                            onValueChange = {
                                nombre = it
                                viewModel.limpiarError()
                            },
                            label = { Text("Nombre Completo", color = TextSecondary) },
                            placeholder = { Text("Ej. Juan Pérez", color = TextSecondary.copy(alpha = 0.5f)) },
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
                            onValueChange = {
                                password = it
                                viewModel.limpiarError()
                            },
                            label = { Text("Contraseña", color = TextSecondary) },
                            visualTransformation = PasswordVisualTransformation(),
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

                        // ── Indicador de requisitos ──────────────────────────
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                text = "• Mínimo 6 caracteres",
                                fontSize = 11.sp,
                                color = if (password.length >= 6) SuccessGreen
                                else TextSecondary.copy(alpha = 0.6f)
                            )
                        }

                        // ── Mensaje de error ─────────────────────────────────
                        if (uiState.mensajeError.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ErrorRed.copy(alpha = 0.12f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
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

                        // ── Botón Crear Cuenta ───────────────────────────────
                        Button(
                            onClick = { viewModel.registrarUsuario(nombre, password) },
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
                                text = "CREAR CUENTA",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = Color.White
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // ── Botón Cancelar ───────────────────────────────────
                        OutlinedButton(
                            onClick = { navigator.pop() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                // borde sutil en gris azulado
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextSecondary
                            )
                        ) {
                            Text(
                                text = "Cancelar y Regresar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Footer ───────────────────────────────────────────────────
                Text(
                    text = "Al registrarte aceptas los términos\ndel gimnasio.",
                    fontSize = 11.sp,
                    color = TextSecondary.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }
    }
}