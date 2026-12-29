package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrassBorder
import com.example.ui.theme.DialBezelShadow
import com.example.ui.theme.DialCenter
import com.example.ui.theme.DialEdge
import com.example.ui.theme.DialMid
import com.example.ui.theme.DialOuterArc
import com.example.ui.theme.GrillBg
import com.example.ui.theme.GrillBrassLight
import com.example.ui.theme.GrillBrassMid
import com.example.ui.theme.GrillVignette
import com.example.ui.theme.GrillWoodDark
import com.example.ui.theme.GrillWoodMid
import com.example.ui.theme.InkMeter
import com.example.ui.theme.InkTick
import com.example.ui.theme.LampGlowHalo
import com.example.ui.theme.LampOff
import com.example.ui.theme.LampOn
import com.example.ui.theme.MedallionCenter
import com.example.ui.theme.MedallionEdge
import com.example.ui.theme.MedallionIcon
import com.example.ui.theme.NeedleFreq
import com.example.ui.theme.NeedleVu
import com.example.ui.theme.OverloadRed
import com.example.ui.theme.PivotCapRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DialTick(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val label: String? = null,
    val lx: Float = 0f,
    val ly: Float = 0f,
    val isRed: Boolean = false
)

@Composable
fun VuMeterDial(
    level: Float,
    modifier: Modifier = Modifier
) {
    val contentDesc = stringResource(R.string.cd_vu_meter)
    val animatedLevel by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 75),
        label = "vu_level"
    )
    val needleAngle = -48f + animatedLevel * 92f

    val ticks = remember {
        listOf(
            DialTick(38.9f, 66.0f, 33.8f, 61.1f, "20", 28.1f, 55.5f, false),
            DialTick(57.5f, 51.4f, 54.0f, 45.3f, "10", 50.0f, 38.4f, false),
            DialTick(70.9f, 45.1f, 68.5f, 38.5f, "7", 65.8f, 31.0f, false),
            DialTick(83.8f, 41.6f, 82.4f, 34.7f, "5", 80.9f, 26.8f, false),
            DialTick(100.0f, 40.0f, 100.0f, 33.0f, "3", 100.0f, 25.0f, false),
            DialTick(110.4f, 40.6f, 111.2f, 33.7f, "2", 112.2f, 25.7f, false),
            DialTick(120.6f, 42.5f, 122.3f, 35.7f, "1", 124.2f, 28.0f, false),
            DialTick(131.8f, 46.2f, 134.5f, 39.7f, "0", 137.5f, 32.3f, false),
            DialTick(143.8f, 52.1f, 147.4f, 46.1f, "1", 151.5f, 39.3f, true),
            DialTick(153.5f, 58.9f, 157.9f, 53.5f, "2", 162.9f, 47.3f, true),
            DialTick(161.1f, 66.0f, 166.2f, 61.1f, "3", 171.9f, 55.5f, true)
        )
    }

    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = 9.2f
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .border(5.dp, BrassBorder, CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(DialCenter, DialMid, DialEdge)
                )
            )
            .semantics {
                this.role = Role.Image
                this.contentDescription = contentDesc
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle inner bezel shadow ring
            drawCircle(
                color = DialBezelShadow,
                radius = size.minDimension / 2f - 3.dp.toPx(),
                style = Stroke(width = 6.dp.toPx())
            )

            val scale = size.width / 200f
            val offsetY = (size.height - 140f * scale) / 2f

            withTransform({
                translate(left = 0f, top = offsetY)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                // Black main arc: 20 to 0 (-136 deg to -68 deg in Compose 0=3o'clock? Let's compute center (100,125), r=85)
                // atan2(66-125, 38.9-100) = atan2(-59, -61.1) = -136 deg; atan2(46.2-125, 131.8-100) = -68 deg -> sweep 68 deg
                drawArc(
                    color = InkTick,
                    startAngle = -136f,
                    sweepAngle = 68f,
                    useCenter = false,
                    topLeft = Offset(100f - 85f, 125f - 85f),
                    size = Size(170f, 170f),
                    style = Stroke(width = 1.4f)
                )

                // Red overload arc: 0 to +3 (center 100,125, r=87)
                drawArc(
                    color = OverloadRed,
                    startAngle = -68f,
                    sweepAngle = 24f,
                    useCenter = false,
                    topLeft = Offset(100f - 87f, 125f - 87f),
                    size = Size(174f, 174f),
                    style = Stroke(width = 4.5f)
                )

                ticks.forEach { t ->
                    val c = if (t.isRed) OverloadRed else InkTick
                    drawLine(
                        color = c,
                        start = Offset(t.x1, t.y1),
                        end = Offset(t.x2, t.y2),
                        strokeWidth = 1.6f
                    )
                    if (t.label != null) {
                        drawIntoCanvas { canvas ->
                            textPaint.color = c.toArgb()
                            textPaint.textSize = 9.2f
                            canvas.nativeCanvas.drawText(t.label, t.lx, t.ly, textPaint)
                        }
                    }
                }

                drawIntoCanvas { canvas ->
                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 10f
                    canvas.nativeCanvas.drawText("−", 22f, 24f, textPaint)

                    textPaint.color = OverloadRed.toArgb()
                    canvas.nativeCanvas.drawText("+", 178f, 24f, textPaint)

                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 13f
                    canvas.nativeCanvas.drawText("VU", 100f, 78f, textPaint)
                }

                // Needle
                withTransform({
                    rotate(degrees = needleAngle, pivot = Offset(100f, 125f))
                }) {
                    drawLine(
                        color = NeedleVu,
                        start = Offset(100f, 125f),
                        end = Offset(100f, 34f),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(
                    color = InkMeter,
                    radius = 6f,
                    center = Offset(100f, 125f)
                )
            }
        }
    }
}

@Composable
fun SpeakerGrill(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(4.dp, BrassBorder, RoundedCornerShape(12.dp))
            .background(GrillBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 11.dp.toPx()
            val maxDim = size.width + size.height
            // Cross-hatch diagonal brass and walnut weave
            var d = -maxDim
            while (d < maxDim) {
                drawLine(
                    color = GrillWoodMid,
                    start = Offset(d, 0f),
                    end = Offset(d + size.height, size.height),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = GrillBrassLight,
                    start = Offset(d + 2.5.dp.toPx(), 0f),
                    end = Offset(d + 2.5.dp.toPx() + size.height, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = GrillWoodDark,
                    start = Offset(d, size.height),
                    end = Offset(d + size.height, 0f),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = GrillBrassMid,
                    start = Offset(d + 2.5.dp.toPx(), size.height),
                    end = Offset(d + 2.5.dp.toPx() + size.height, 0f),
                    strokeWidth = 1.2.dp.toPx()
                )
                d += step
            }
            // Inner recessed vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, GrillVignette),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.7f
                )
            )
        }

        // Brass center medallion
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .border(3.dp, BrassBorder, CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(MedallionCenter, MedallionEdge)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✥",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MedallionIcon
            )
        }
    }
}

@Composable
fun FrequencyMeterDial(
    dialProgress: Float,
    isOnAir: Boolean,
    modifier: Modifier = Modifier
) {
    val contentDesc = stringResource(R.string.cd_freq_meter)
    val animatedProgress by animateFloatAsState(
        targetValue = dialProgress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "freq_progress"
    )
    val needleAngle = -48f + animatedProgress * 96f

    val lampColor by animateColorAsState(
        targetValue = if (isOnAir) LampOn else LampOff,
        animationSpec = tween(220),
        label = "on_lamp"
    )

    val dialShape = RoundedCornerShape(
        topStart = CornerSize(54),
        topEnd = CornerSize(54),
        bottomStart = CornerSize(12.dp),
        bottomEnd = CornerSize(12.dp)
    )

    val majorLabels = remember {
        listOf(
            "88" to -50.0,
            "92" to -30.0,
            "96" to -10.0,
            "100" to 10.0,
            "104" to 30.0,
            "108" to 50.0
        )
    }

    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }

    Box(
        modifier = modifier
            .shadow(4.dp, dialShape)
            .clip(dialShape)
            .border(5.dp, BrassBorder, dialShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(DialCenter, DialMid, DialEdge)
                )
            )
            .semantics {
                this.role = Role.Image
                this.contentDescription = contentDesc
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / 200f
            val scaleY = size.height / 130f
            val scale = minOf(scaleX, scaleY)
            val offsetX = (size.width - 200f * scale) / 2f
            val offsetY = (size.height - 130f * scale) / 2f

            withTransform({
                translate(left = offsetX, top = offsetY)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                val cx = 100f
                val cy = 115f
                val r = 72f

                // Outer thick scale arc (-150 deg to -30 deg = sweep 120 deg)
                drawArc(
                    color = DialOuterArc,
                    startAngle = -150f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 4f)
                )

                // 26 minor ticks evenly across -50..+50 deg from straight up (-90)
                for (k in 0..25) {
                    val degFromUp = -50.0 + (k * 4.0)
                    val rad = (degFromUp - 90.0) * PI / 180.0
                    val x1 = cx + (r * cos(rad)).toFloat()
                    val y1 = cy + (r * sin(rad)).toFloat()
                    val x2 = cx + ((r + 4f) * cos(rad)).toFloat()
                    val y2 = cy + ((r + 4f) * sin(rad)).toFloat()
                    drawLine(
                        color = InkTick,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 1.1f
                    )
                }

                // Major ticks + labels
                majorLabels.forEach { (label, degFromUp) ->
                    val rad = (degFromUp - 90.0) * PI / 180.0
                    val x1 = cx + (r * cos(rad)).toFloat()
                    val y1 = cy + (r * sin(rad)).toFloat()
                    val x2 = cx + ((r + 7f) * cos(rad)).toFloat()
                    val y2 = cy + ((r + 7f) * sin(rad)).toFloat()
                    drawLine(
                        color = InkTick,
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 1.7f
                    )
                    val lx = cx + ((r + 14.5f) * cos(rad)).toFloat()
                    val ly = cy + ((r + 14.5f) * sin(rad)).toFloat() + 3f
                    drawIntoCanvas { canvas ->
                        textPaint.color = InkTick.toArgb()
                        textPaint.textSize = 9.2f
                        canvas.nativeCanvas.drawText(label, lx, ly, textPaint)
                    }
                }

                // FM • MHz subtitle
                drawIntoCanvas { canvas ->
                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 11f
                    canvas.nativeCanvas.drawText("FM • MHz", 100f, 88f, textPaint)
                }

                // ON lamp badge
                if (isOnAir) {
                    drawRoundRect(
                        color = LampGlowHalo,
                        topLeft = Offset(157f, 101f),
                        size = Size(36f, 22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                drawRoundRect(
                    color = lampColor,
                    topLeft = Offset(160f, 104f),
                    size = Size(30f, 16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawIntoCanvas { canvas ->
                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 9f
                    canvas.nativeCanvas.drawText("ON", 175f, 115f, textPaint)
                }

                // Frequency needle
                withTransform({
                    rotate(degrees = needleAngle, pivot = Offset(100f, 115f))
                }) {
                    drawLine(
                        color = NeedleFreq,
                        start = Offset(100f, 115f),
                        end = Offset(100f, 40f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }

                // Pivot caps
                drawCircle(color = InkMeter, radius = 7f, center = Offset(100f, 115f))
                drawCircle(color = PivotCapRed, radius = 3f, center = Offset(100f, 115f))
            }
        }
    }
}
