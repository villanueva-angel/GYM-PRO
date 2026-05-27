package org.example.project.presentation.screens

// ADDED
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Strokew

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import qrgenerator.qrkitpainter.rememberQrKitPainter

// ─── Paleta ───────────────────────────────────────────────────────────────────
private val BackgroundDark    = Color(0xFF0A0E1A)
private val SurfaceDark       = Color(0xFF111827)
private val SurfaceVariant    = Color(0xFF1C2333)
private val ElectricBlue      = Color(0xFF00AAFF)
private val ElectricBlueLight = Color(0xFF00D4FF)
private val TextPrimary       = Color(0xFFE8F0FF)
private val TextSecondary     = Color(0xFF7A8FAE)
private val SuccessGreen      = Color(0xFF00E5A0)
private val GoldAccent        = Color(0xFFFFD166)

class DashboardScreen(val database: GymDatabase, val usuarioLogueado: Usuario) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val esAdmin   = usuarioLogueado.id_rol == 1L
        val iniciales = usuarioLogueado.nombre
            .split(" ").take(2)
            .joinToString("") { it.first().uppercase() }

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
                )
        ) {
            // ✅ ScrollableColumn: todo el contenido es scrolleable
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 48.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ── Avatar ───────────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.linearGradient(
                                colors = if (esAdmin)
                                    listOf(GoldAccent, Color(0xFFFFB347))
                                else
                                    listOf(ElectricBlue, ElectricBlueLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = iniciales,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (esAdmin) Color(0xFF1A1200) else Color.White
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text("¡Bienvenido,", fontSize = 14.sp, color = TextSecondary)
                Text(
                    text = usuarioLogueado.nombre,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (esAdmin) GoldAccent.copy(alpha = 0.15f)
                            else ElectricBlue.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (esAdmin) "👑  Administrador" else "🏋️  Socio",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (esAdmin) GoldAccent else ElectricBlueLight
                    )
                }

                Spacer(Modifier.height(32.dp))

                // ════════════════════════════════════════════════════════════
                // VISTA ADMIN
                // ════════════════════════════════════════════════════════════
                if (esAdmin) {
                    Text(
                        text = "PANEL DE CONTROL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { navigator.push(EscanerScreen(database)) },
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        Text(
                            text = "📷  ESCANEAR CÓDIGO QR",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AdminCardButton(
                            emoji    = "👥",
                            label    = "Lista de\nSocios",
                            color    = ElectricBlue,
                            modifier = Modifier.weight(1f),
                            onClick  = { navigator.push(ListaSociosScreen(database)) }
                        )
                        AdminCardButton(
                            emoji    = "📋",
                            label    = "Bitácora\nde Accesos",
                            color    = SuccessGreen,
                            modifier = Modifier.weight(1f),
                            onClick  = { navigator.push(BitacoraScreen(database)) }
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    val todosLosUsuarios = remember {
                        database.gymDatabaseQueries.obtenerTodosLosUsuarios().executeAsList()
                    }

                    EstadisticasSociosChart(usuarios = todosLosUsuarios)
                    // ════════════════════════════════════════════════════════════
                    // VISTA SOCIO
                    // ════════════════════════════════════════════════════════════
                } else {
                    Text(
                        text = "TU PASE DE ACCESO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Muestra este código en la entrada",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(20.dp))

                            // ✅ Tamaño fijo para que no expanda infinito
                            Box(
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val qrPainter = rememberQrKitPainter(
                                    data = usuarioLogueado.qr_token
                                )
                                Image(
                                    painter = qrPainter,
                                    contentDescription = "Código QR del Socio",
                                    modifier = Modifier.size(190.dp)
                                )
                            }

                            Spacer(Modifier.height(20.dp))
                            Divider(color = Color(0xFF1C2333), thickness = 1.dp)
                            Spacer(Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = usuarioLogueado.qr_token,
                                    fontSize = 11.sp,
                                    color = ElectricBlueLight,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(SuccessGreen)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Membresía activa",
                                    fontSize = 12.sp,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // ── Cerrar sesión — siempre visible ─────────────────────────
                Spacer(Modifier.height(32.dp))
                Divider(color = Color(0xFF1C2333), thickness = 1.dp)
                Spacer(Modifier.height(16.dp))

                TextButton(onClick = { navigator.popAll() }) {
                    Text(
                        text = "🚪  Cerrar Sesión",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ─── Card-botón admin ─────────────────────────────────────────────────────────
@Composable
private fun AdminCardButton(
    emoji: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = color,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun EstadisticasSociosChart(
    usuarios: List<Usuario>,
    modifier: Modifier = Modifier
) {
    // Calculamos las estadísticas filtrando la lista
    val totalUsuarios = usuarios.count { it.id_rol != 1L } // Excluimos admins
    val activos = usuarios.count { it.id_rol != 1L && it.id_estado == 1L }
    val vencidos = totalUsuarios - activos

    // Porcentajes
    val pctActivos = if (totalUsuarios > 0) activos.toFloat() / totalUsuarios else 0f

    // Ángulos (360 grados)
    val anguloActivos = pctActivos * 360f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ESTADO DE MEMBRESÍAS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(24.dp))

            if (totalUsuarios == 0) {
                Text(
                    text = "Aún no hay socios registrados.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // ── El Canvas que dibuja el gráfico ──
                    Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(120.dp)) {
                            val strokeWidth = 18.dp.toPx()

                            // 1. Dibujar fondo circular (Vencidos - Gris/Rojo oscuro)
                            drawArc(
                                color = SurfaceVariant,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(strokeWidth, cap = StrokeCap.Round)
                            )

                            // 2. Dibujar el arco de Activos (Verde Éxito) sobre el fondo
                            if (pctActivos > 0f) {
                                drawArc(
                                    color = SuccessGreen,
                                    startAngle = -90f, // Empezar arriba (a las 12 en un reloj)
                                    sweepAngle = anguloActivos,
                                    useCenter = false,
                                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                        }
                        // Texto en el centro del círculo
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$totalUsuarios",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(text = "Total", fontSize = 10.sp, color = TextSecondary)
                        }
                    }

                    // ── Leyenda ──
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LeyendaItem(color = SuccessGreen, titulo = "Activos", cantidad = activos)
                        LeyendaItem(color = SurfaceVariant, titulo = "Vencidos", cantidad = vencidos)
                    }
                }
            }
        }
    }
}

@Composable
private fun LeyendaItem(color: Color, titulo: String, cantidad: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(color))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(text = titulo, fontSize = 12.sp, color = TextSecondary)
            Text(text = "$cantidad socios", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}