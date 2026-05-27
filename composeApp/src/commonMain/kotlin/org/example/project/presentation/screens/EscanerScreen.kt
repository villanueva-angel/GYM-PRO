package org.example.project.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import org.example.project.presentation.viewmodels.EscanerViewModel
import qrscanner.QrScanner

// ─── Paleta (consistente con Login y Registro) ────────────────────────────────
private val BackgroundDark    = Color(0xFF0A0E1A)
private val SurfaceDark       = Color(0xFF111827)
private val SurfaceVariant    = Color(0xFF1C2333)
private val ElectricBlue      = Color(0xFF00AAFF)
private val ElectricBlueLight = Color(0xFF00D4FF)
private val TextPrimary       = Color(0xFFE8F0FF)
private val TextSecondary     = Color(0xFF7A8FAE)
private val SuccessGreen      = Color(0xFF00E5A0)
private val SuccessBg         = Color(0xFF003D2A)
private val ErrorRed          = Color(0xFFFF4D6D)
private val ErrorBg           = Color(0xFF3D0010)

class EscanerScreen(val database: GymDatabase) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = remember { EscanerViewModel(database) }
        val uiState by viewModel.uiState.collectAsState()

        var flashlightOn    by remember { mutableStateOf(false) }
        var openImagePicker by remember { mutableStateOf(false) }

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
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                // ── Header ───────────────────────────────────────────────────
                Text(
                    text = "CONTROL DE ACCESO",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "Escanea el código QR del socio",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(28.dp))

                // ════════════════════════════════════════════════════════════
                // ESTADO 1: Cámara activa
                // ════════════════════════════════════════════════════════════
                if (!uiState.mostrarResultado) {

                    // Marco del escáner con borde azul eléctrico
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(ElectricBlue, ElectricBlueLight)
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                    ) {
                        QrScanner(
                            modifier = Modifier.fillMaxSize(),
                            flashlightOn = flashlightOn,
                            openImagePicker = openImagePicker,
                            onCompletion = { result -> viewModel.procesarCodigoQR(result) },
                            imagePickerHandler = { isOpen -> openImagePicker = isOpen },
                            onFailure = { error -> println("Error al escanear: $error") }
                        )

                        // Esquinas decorativas tipo "visor"
                        CornerOverlay()
                    }

                    Spacer(Modifier.height(24.dp))

                    // Instrucción
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ElectricBlueLight)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Apunta la cámara al Código QR",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Botón linterna
                    Button(
                        onClick = { flashlightOn = !flashlightOn },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (flashlightOn)
                                ElectricBlue
                            else
                                SurfaceVariant
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (flashlightOn) "🔦  Apagar linterna" else "🔦  Encender linterna",
                            color = if (flashlightOn) Color.White else TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    // ════════════════════════════════════════════════════════════
                    // ESTADO 2: Resultado del escaneo
                    // ════════════════════════════════════════════════════════════
                } else {
                    val esValido = uiState.accesoPermitido

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (esValido) SuccessBg else ErrorBg
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Ícono grande de resultado
                            Text(
                                text = if (esValido) "✅" else "❌",
                                fontSize = 56.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = if (esValido) "ACCESO PERMITIDO" else "ACCESO DENEGADO",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (esValido) SuccessGreen else ErrorRed,
                                letterSpacing = 2.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = uiState.mensajeResultado,
                                fontSize = 14.sp,
                                color = if (esValido)
                                    SuccessGreen.copy(alpha = 0.75f)
                                else
                                    ErrorRed.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )

                            Spacer(Modifier.height(28.dp))

                            // Línea separadora
                            Divider(
                                color = if (esValido)
                                    SuccessGreen.copy(alpha = 0.2f)
                                else
                                    ErrorRed.copy(alpha = 0.2f),
                                thickness = 1.dp
                            )

                            Spacer(Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    viewModel.limpiarResultado()
                                    flashlightOn = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue
                                )
                            ) {
                                Text(
                                    text = "ESCANEAR SIGUIENTE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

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
    }
}

// ─── Composable auxiliar: esquinas estilo visor ───────────────────────────────
@Composable
private fun CornerOverlay() {
    val cornerColor = Color(0xFF00AAFF)
    val size        = 28.dp
    val thickness   = 3.dp

    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Superior izquierda
        Box(modifier = Modifier.align(Alignment.TopStart)) {
            Box(modifier = Modifier.width(size).height(thickness).background(cornerColor))
            Box(modifier = Modifier.width(thickness).height(size).background(cornerColor))
        }
        // Superior derecha
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            Box(modifier = Modifier.width(size).height(thickness).background(cornerColor))
            Box(modifier = Modifier.width(thickness).height(size).align(Alignment.TopEnd).background(cornerColor))
        }
        // Inferior izquierda
        Box(modifier = Modifier.align(Alignment.BottomStart)) {
            Box(modifier = Modifier.width(size).height(thickness).align(Alignment.BottomStart).background(cornerColor))
            Box(modifier = Modifier.width(thickness).height(size).align(Alignment.BottomStart).background(cornerColor))
        }
        // Inferior derecha
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            Box(modifier = Modifier.width(size).height(thickness).align(Alignment.BottomEnd).background(cornerColor))
            Box(modifier = Modifier.width(thickness).height(size).align(Alignment.BottomEnd).background(cornerColor))
        }
    }
}