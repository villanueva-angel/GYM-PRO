package org.example.project.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.example.project.data.GymDatabase
import org.example.project.presentation.viewmodels.LoginViewModel

// ─── Paleta de colores ───────────────────────────────────────────────────────
private val BackgroundDark    = Color(0xFF0A0E1A)   // Fondo principal casi negro azulado
private val SurfaceDark       = Color(0xFF111827)   // Card / superficie
private val SurfaceVariant    = Color(0xFF1C2333)   // Inputs
private val ElectricBlue      = Color(0xFF00AAFF)   // Acento primario
private val ElectricBlueLight = Color(0xFF00D4FF)   // Acento degradado
private val TextPrimary       = Color(0xFFE8F0FF)   // Texto principal
private val TextSecondary     = Color(0xFF7A8FAE)   // Texto secundario / labels
private val ErrorRed          = Color(0xFFFF4D6D)   // Error

class LoginScreen(val database: GymDatabase) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = remember { LoginViewModel(database) }
        val uiState by viewModel.uiState.collectAsState()

        var usuario by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }

        LaunchedEffect(uiState.usuarioLogueado) {
            if (uiState.usuarioLogueado != null) {
                navigator.push(DashboardScreen(database, uiState.usuarioLogueado!!))
            }
        }

        // ── Fondo con gradiente diagonal ────────────────────────────────────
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

                // ── Logo / Ícono del gym ─────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ElectricBlue, ElectricBlueLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "Gym Icon",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "GYM PRO",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "Acceso al sistema",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(36.dp))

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

                        // ── Campo Usuario ────────────────────────────────────
                        OutlinedTextField(
                            value = usuario,
                            onValueChange = {
                                usuario = it
                                viewModel.limpiarError()
                            },
                            label = { Text("Usuario", color = TextSecondary) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = ElectricBlue
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor     = ElectricBlue,
                                unfocusedBorderColor   = Color(0xFF2A3A52),
                                focusedContainerColor  = SurfaceVariant,
                                unfocusedContainerColor= SurfaceVariant,
                                focusedTextColor       = TextPrimary,
                                unfocusedTextColor     = TextPrimary,
                                cursorColor            = ElectricBlueLight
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
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = ElectricBlue
                                )
                            },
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

                        // ── Botón Ingresar ───────────────────────────────────
                        Button(
                            onClick = { viewModel.verificarLogin(usuario, password) },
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
                                text = "INGRESAR",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = Color.White
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // ── Link de registro ─────────────────────────────────
                        TextButton(onClick = { navigator.push(RegistroScreen(database)) }) {
                            Text(
                                text = "¿No tienes cuenta? ",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Regístrate aquí",
                                color = ElectricBlueLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}