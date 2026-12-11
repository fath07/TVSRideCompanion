package dev.tvsopen.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class NavArrow { STRAIGHT, LEFT, RIGHT, SLIGHT_LEFT, SLIGHT_RIGHT, U_TURN }

data class NavPreview(
    val arrow: NavArrow?,
    val distance: String,
    val line1: String,
    val line2: String,
)

data class DashboardState(
    val connected: Boolean = false,
    val connectionLabel: String = "Disconnected",
    val scooterName: String = "Unknown SmartXonnect vehicle",
    val speedKmh: Int? = null,
    val fuelBars: Int? = null,
    val odometerKm: Double? = null,
    val tripKm: Double? = null,
    val engineTempC: Int? = null,
    val engineRpm: Int? = null,
    val nav: NavPreview? = null,
)

private object Wow {
    val bg = Color(0xFF0B0F14)
    val bg2 = Color(0xFF0F1823)
    val card = Color(0xFF141A22)
    val edge = Color(0xFF222B36)
    val text = Color(0xFFE8EEF5)
    val dim = Color(0xFF7D8A99)
    val accent = Color(0xFF00E5A8)
    val accent2 = Color(0xFF3D8BFF)
    val warn = Color(0xFFFFB020)
    val hot = Color(0xFFFF4D5E)
    val lcd = Color(0xFF9FD8A3)
    val lcdBg = Color(0xFF0E1A12)
}

@Composable
fun RideDashboard(state: DashboardState, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Wow.bg, Wow.bg2)))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("TVSRide", color = Wow.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(state.scooterName, color = Wow.dim, fontSize = 13.sp)
            }
            ConnectionPill(state.connected, state.connectionLabel)
        }

        SpeedGauge(
            speedKmh = state.speedKmh,
            modifier = Modifier.fillMaxWidth(0.86f).align(Alignment.CenterHorizontally),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                "Odometer",
                state.odometerKm?.let { String.format(Locale.US, "%.1f km", it) } ?: "—",
                Modifier.weight(1f),
            )
            StatCard(
                "This link",
                state.tripKm?.let { String.format(Locale.US, "%.1f km", it) } ?: "—",
                Modifier.weight(1f),
            )
            StatCard(
                "Engine",
                state.engineTempC?.let { "$it °C" } ?: "—",
                Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val fuelBars = state.fuelBars?.takeIf { it in 0..6 }
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Wow.card)
                    .border(1.dp, Wow.edge, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FuelRing(fuelBars)
                Column {
                    Text("FUEL", color = Wow.dim, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(
                        fuelBars?.let { "$it / 6 bars" } ?: "—",
                        color = Wow.text,
                        fontSize = 14.sp,
                    )
                }
            }
            MetricCard("ENGINE RPM", state.engineRpm?.toString() ?: "—", Modifier.weight(1f))
        }

        SectionLabel("Cluster preview")
        val nav = state.nav
        if (nav != null) {
            ClusterPreview(nav)
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Wow.card)
                    .border(1.dp, Wow.edge, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Start navigation in your maps app\nand the turn shows up here.",
                    color = Wow.dim,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun SpeedGauge(speedKmh: Int?, modifier: Modifier = Modifier, maxSpeed: Int = 120) {
    val target = (speedKmh ?: 0).coerceIn(0, maxSpeed).toFloat() / maxSpeed
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "speed",
    )

    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val dim = size.minDimension
            val sw = dim * 0.07f
            val inset = sw / 2 + dim * 0.04f
            val topLeft = Offset(inset, inset)
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)

            drawArc(
                color = Wow.edge,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(sw, cap = StrokeCap.Round),
            )

            val sweep = 240f * progress
            if (speedKmh != null && sweep > 0.5f) {
                val brush = Brush.sweepGradient(
                    0f to Wow.accent2,
                    0.30f to Wow.accent,
                    0.62f to Wow.warn,
                    0.667f to Wow.hot,
                    1f to Wow.hot,
                )
                rotate(150f) {
                    drawArc(
                        brush = brush,
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        alpha = 0.22f,
                        style = Stroke(sw * 1.9f, cap = StrokeCap.Round),
                    )
                    drawArc(
                        brush = brush,
                        startAngle = 0f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(sw, cap = StrokeCap.Round),
                    )
                }
            }

            val cx = size.width / 2f
            val cy = size.height / 2f
            val outer = (size.minDimension / 2f) - inset - sw * 1.3f
            val inner = outer - dim * 0.035f
            for (i in 0..12) {
                val a = (150f + 240f * i / 12f) * (PI.toFloat() / 180f)
                drawLine(
                    color = if (i % 3 == 0) Wow.dim else Wow.edge,
                    start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                    end = Offset(cx + cos(a) * outer, cy + sin(a) * outer),
                    strokeWidth = if (i % 3 == 0) 3f else 2f,
                    cap = StrokeCap.Round,
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                speedKmh?.toString() ?: "—",
                color = Wow.text,
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
            )
            Text("km/h", color = Wow.dim, fontSize = 14.sp, letterSpacing = 2.sp)
        }
    }
}

@Composable
private fun ConnectionPill(connected: Boolean, label: String) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val a by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot",
    )
    val c = if (connected) Wow.accent else Wow.dim
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = 0.12f))
            .border(1.dp, c.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(c.copy(alpha = if (connected) a else 1f)),
        )
        Spacer(Modifier.width(8.dp))
        Text(label, color = c, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Wow.card)
            .border(1.dp, Wow.edge, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(label.uppercase(), color = Wow.dim, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Wow.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Wow.card)
            .border(1.dp, Wow.edge, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Text(label, color = Wow.dim, fontSize = 11.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = Wow.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FuelRing(fuelBars: Int?, modifier: Modifier = Modifier) {
    val validBars = fuelBars?.takeIf { it in 0..6 }
    val p by animateFloatAsState(
        targetValue = (validBars ?: 0).toFloat() / 6f,
        animationSpec = tween(700),
        label = "fuel",
    )
    val color = when {
        validBars == null -> Wow.dim
        validBars < 2 -> Wow.hot
        validBars < 3 -> Wow.warn
        else -> Wow.accent
    }
    Box(modifier.size(72.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = size.minDimension * 0.12f
            val tl = Offset(sw / 2, sw / 2)
            val sz = Size(size.width - sw, size.height - sw)
            drawArc(
                color = Wow.edge,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = tl,
                size = sz,
                style = Stroke(sw, cap = StrokeCap.Round),
            )
            if (validBars != null) {
                drawArc(
                    color = color,
                    startAngle = 135f,
                    sweepAngle = 270f * p,
                    useCenter = false,
                    topLeft = tl,
                    size = sz,
                    style = Stroke(sw, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            validBars?.let { "$it/6" } ?: "—",
            color = Wow.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text.uppercase(), color = Wow.dim, fontSize = 12.sp, letterSpacing = 1.5.sp)
}

@Composable
fun ClusterPreview(nav: NavPreview, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Wow.lcdBg)
            .border(2.dp, Wow.edge, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            nav.arrow?.let { ArrowGlyph(it, Wow.lcd, Modifier.size(56.dp)) }
            Column(Modifier.weight(1f)) {
                Text(
                    nav.distance.uppercase(),
                    color = Wow.lcd,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    nav.line1.ifBlank { "—" }.uppercase(),
                    color = Wow.lcd,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                )
                Text(
                    nav.line2.ifBlank { "—" }.uppercase(),
                    color = Wow.lcd.copy(alpha = 0.75f),
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
        Text(
            "Phone preview · cluster text layout unverified",
            color = Wow.dim,
            fontSize = 11.sp,
        )
    }
}

@Composable
fun ArrowGlyph(arrow: NavArrow, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val line = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        if (arrow == NavArrow.U_TURN) {
            val shaft = Path().apply {
                moveTo(w * 0.30f, h * 0.90f)
                lineTo(w * 0.30f, h * 0.38f)
                cubicTo(w * 0.30f, h * 0.05f, w * 0.75f, h * 0.05f, w * 0.75f, h * 0.38f)
                lineTo(w * 0.75f, h * 0.60f)
            }
            drawPath(shaft, color, style = line)
            val head = Path().apply {
                moveTo(w * 0.58f, h * 0.56f)
                lineTo(w * 0.92f, h * 0.56f)
                lineTo(w * 0.75f, h * 0.86f)
                close()
            }
            drawPath(head, color)
        } else {
            val deg = when (arrow) {
                NavArrow.STRAIGHT -> 0f
                NavArrow.LEFT -> -90f
                NavArrow.RIGHT -> 90f
                NavArrow.SLIGHT_LEFT -> -40f
                NavArrow.SLIGHT_RIGHT -> 40f
                NavArrow.U_TURN -> 0f
            }
            rotate(deg) {
                drawLine(
                    color,
                    Offset(w * 0.5f, h * 0.92f),
                    Offset(w * 0.5f, h * 0.30f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round,
                )
                val head = Path().apply {
                    moveTo(w * 0.24f, h * 0.40f)
                    lineTo(w * 0.76f, h * 0.40f)
                    lineTo(w * 0.5f, h * 0.06f)
                    close()
                }
                drawPath(head, color)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14, heightDp = 900)
@Composable
private fun PreviewRiding() {
    RideDashboard(
        DashboardState(
            connected = true,
            connectionLabel = "Connected",
            scooterName = "Ntorq 125 Race",
            speedKmh = 64,
            fuelBars = 4,
            odometerKm = 16593.2,
            tripKm = 12.4,
            engineTempC = 88,
            engineRpm = 4100,
            nav = NavPreview(NavArrow.RIGHT, "550 m", "Turn right", "Jalan Besar"),
        ),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0F14, heightDp = 900)
@Composable
private fun PreviewDisconnected() {
    RideDashboard(DashboardState())
}
