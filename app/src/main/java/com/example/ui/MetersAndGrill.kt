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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrassBorder
import com.example.ui.theme.BrassBorderDark
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassHighlight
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
import com.example.ui.theme.NameplateBottom
import com.example.ui.theme.NameplateText
import com.example.ui.theme.NameplateTop
import com.example.ui.theme.NeedleFreq
import com.example.ui.theme.NeedleVu
import com.example.ui.theme.OverloadRed
import com.example.ui.theme.PivotCapRed
import com.example.ui.theme.RetroSerifFontFamily
import com.example.ui.theme.WalnutDark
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
fun BrassPowerToggle(
    isPoweredOn: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val powerDesc = stringResource(R.string.cd_power_button)
    val leverPos by animateFloatAsState(
        targetValue = if (isPoweredOn) -1f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "power_lever"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Switch, onClickLabel = powerDesc, onClick = onToggle)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("power_button")
            .semantics { contentDescription = powerDesc },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = stringResource(R.string.power_label),
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.5.sp,
            color = BrassHighlight
        )
        Canvas(modifier = Modifier.size(34.dp, 28.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            // Brass mounting plate
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(BrassHighlight, BrassBorderDark)),
                topLeft = Offset(cx - 12.dp.toPx(), cy - 11.dp.toPx()),
                size = Size(24.dp.toPx(), 22.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            // Hex nut ring
            drawCircle(
                color = BrassBorderDark,
                radius = 7.dp.toPx(),
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(BrassHighlight, BrassGold)),
                radius = 5.5.dp.toPx(),
                center = Offset(cx, cy)
            )
            // Toggle lever
            val tipY = cy + leverPos * 10.dp.toPx()
            drawLine(
                color = WalnutDark,
                start = Offset(cx + 1.dp.toPx(), cy),
                end = Offset(cx + 1.dp.toPx(), tipY),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.horizontalGradient(listOf(BrassHighlight, BrassGold, BrassBorderDark)),
                start = Offset(cx, cy),
                end = Offset(cx, tipY),
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, BrassHighlight, BrassBorder)),
                radius = 3.5.dp.toPx(),
                center = Offset(cx, tipY)
            )
        }
        Text(
            text = stringResource(R.string.power_off_on),
            fontFamily = RetroSerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = BrassHighlight
        )
    }
}

@Composable
fun RadioEmblemBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Circular radio waves emblem
        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .border(2.5.dp, BrassHighlight, CircleShape)
                .background(
                    Brush.radialGradient(listOf(BrassHighlight, BrassBorderDark))
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(color = WalnutDark, radius = size.minDimension * 0.36f)
                drawCircle(
                    color = BrassHighlight,
                    radius = size.minDimension * 0.25f,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = BrassGold,
                    radius = size.minDimension * 0.14f,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                drawCircle(color = BrassHighlight, radius = 2.5.dp.toPx(), center = c)
            }
        }

        // Embossed brass nameplate
        Box(
            modifier = Modifier
                .padding(start = 6.dp)
                .shadow(4.dp, RoundedCornerShape(7.dp))
                .clip(RoundedCornerShape(7.dp))
                .border(2.dp, BrassGold, RoundedCornerShape(7.dp))
                .background(
                    Brush.verticalGradient(listOf(NameplateTop, NameplateBottom))
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.header_title),
                fontFamily = RetroSerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = 1.1.sp,
                color = NameplateText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VuMeterDial(
    level: Float,
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    val contentDesc = stringResource(R.string.cd_vu_meter)
    val animatedLevel by animateFloatAsState(
        targetValue = level.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 95),
        label = "vu_level"
    )
    val needleAngle = -48f + animatedLevel * 92f

    val ticks = remember {
        listOf(
            DialTick(38.9f, 66.0f, 33.8f, 61.1f, "-20", 26.5f, 55.5f, false),
            DialTick(57.5f, 51.4f, 54.0f, 45.3f, "10", 50.0f, 38.4f, false),
            DialTick(70.9f, 45.1f, 68.5f, 38.5f, "7", 65.8f, 31.0f, false),
            DialTick(83.8f, 41.6f, 82.4f, 34.7f, "5", 80.9f, 26.8f, false),
            DialTick(100.0f, 40.0f, 100.0f, 33.0f, "3", 100.0f, 25.0f, false),
            DialTick(110.4f, 40.6f, 111.2f, 33.7f, "2", 112.2f, 25.7f, false),
            DialTick(120.6f, 42.5f, 122.3f, 35.7f, "1", 124.2f, 28.0f, false),
            DialTick(131.8f, 46.2f, 134.5f, 39.7f, "0", 137.5f, 32.3f, false),
            DialTick(143.8f, 52.1f, 147.4f, 46.1f, "+1", 152.5f, 39.3f, true),
            DialTick(153.5f, 58.9f, 157.9f, 53.5f, "+2", 163.8f, 47.3f, true),
            DialTick(161.1f, 66.0f, 166.2f, 61.1f, "+3", 173.0f, 55.5f, true)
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
            .aspectRatio(1f)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .border(3.5.dp, BrassBorderDark, CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .border(3.dp, BrassHighlight, CircleShape)
            .background(
                Brush.radialGradient(colors = listOf(DialCenter, DialMid, DialEdge))
            )
            .semantics {
                this.role = Role.Image
                this.contentDescription = contentDesc
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = DialBezelShadow,
                radius = size.minDimension / 2f - 2.dp.toPx(),
                style = Stroke(width = 5.dp.toPx())
            )

            val scale = size.width / 200f
            val offsetY = (size.height - 154f * scale) / 2f

            withTransform({
                translate(left = 0f, top = offsetY)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                // Main black arc
                drawArc(
                    color = InkTick,
                    startAngle = -136f,
                    sweepAngle = 68f,
                    useCenter = false,
                    topLeft = Offset(100f - 85f, 125f - 85f),
                    size = Size(170f, 170f),
                    style = Stroke(width = 1.4f)
                )

                // Red overload arc
                drawArc(
                    color = OverloadRed,
                    startAngle = -68f,
                    sweepAngle = 24f,
                    useCenter = false,
                    topLeft = Offset(100f - 87f, 125f - 87f),
                    size = Size(174f, 174f),
                    style = Stroke(width = 4.2f)
                )

                // Inner percentage scale arc + labels (20 40 60 80 100)
                drawArc(
                    color = Color(0x8838230F),
                    startAngle = -132f,
                    sweepAngle = 74f,
                    useCenter = false,
                    topLeft = Offset(100f - 68f, 125f - 68f),
                    size = Size(136f, 136f),
                    style = Stroke(width = 0.8f)
                )

                val pctLabels = listOf("20" to -40.0, "40" to -25.0, "60" to -10.0, "80" to 5.0, "100" to 22.0)
                pctLabels.forEach { (txt, degFromUp) ->
                    val rad = (degFromUp - 90.0) * PI / 180.0
                    val lx = 100f + (58f * cos(rad)).toFloat()
                    val ly = 125f + (58f * sin(rad)).toFloat() + 2f
                    drawIntoCanvas { canvas ->
                        textPaint.color = InkMeter.toArgb()
                        textPaint.textSize = 7.2f
                        canvas.nativeCanvas.drawText(txt, lx, ly, textPaint)
                    }
                }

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
                            textPaint.textSize = 9.0f
                            canvas.nativeCanvas.drawText(t.label, t.lx, t.ly, textPaint)
                        }
                    }
                }

                // Status + VU label inside dial
                drawIntoCanvas { canvas ->
                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 8.4f
                    canvas.nativeCanvas.drawText(statusLabel.take(15), 84f, 94f, textPaint)

                    textPaint.textSize = 12.5f
                    canvas.nativeCanvas.drawText("VU", 142f, 95f, textPaint)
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

                // Bottom walnut pivot housing + screw matching reference photo
                drawArc(
                    color = WalnutDark,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset(34f, 95f),
                    size = Size(132f, 64f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(BrassHighlight, BrassBorderDark)),
                    topLeft = Offset(66f, 114f),
                    size = Size(68f, 15f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawCircle(color = InkMeter, radius = 9f, center = Offset(100f, 120f))
                drawCircle(color = BrassGold, radius = 5f, center = Offset(100f, 120f))

                // Bottom slotted screw
                drawCircle(
                    brush = Brush.radialGradient(listOf(BrassHighlight, BrassBorderDark)),
                    radius = 8f,
                    center = Offset(100f, 140f)
                )
                drawLine(
                    color = WalnutDark,
                    start = Offset(95f, 144f),
                    end = Offset(105f, 136f),
                    strokeWidth = 1.6f
                )
            }
        }
    }
}

@Composable
fun SpeakerGrillWithMedallion(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(3.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .border(3.5.dp, BrassBorder, RoundedCornerShape(10.dp))
            .background(GrillBg),
        contentAlignment = Alignment.CenterEnd
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 7.dp.toPx()
            // Woven basketweave texture matching reference image
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = GrillWoodDark,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 3.dp.toPx()
                )
                drawLine(
                    color = GrillBrassMid,
                    start = Offset(x + 2.dp.toPx(), 0f),
                    end = Offset(x + 2.dp.toPx(), size.height),
                    strokeWidth = 1.4.dp.toPx()
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = GrillWoodMid,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 2.6.dp.toPx()
                )
                drawLine(
                    color = GrillBrassLight,
                    start = Offset(0f, y + 1.8.dp.toPx()),
                    end = Offset(size.width, y + 1.8.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )
                y += step
            }
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, GrillVignette),
                    center = Offset(size.width * 0.6f, size.height / 2f),
                    radius = size.maxDimension * 0.7f
                )
            )
        }

        // 8-point brass compass medallion on right side of grill
        Box(
            modifier = Modifier
                .padding(end = 10.dp)
                .size(44.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .border(2.5.dp, BrassHighlight, CircleShape)
                .background(
                    Brush.radialGradient(colors = listOf(MedallionCenter, MedallionEdge))
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension * 0.40f
                val innerR = size.minDimension * 0.14f
                drawCircle(
                    color = MedallionIcon,
                    radius = outerR * 0.88f,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                val path = Path()
                for (i in 0 until 16) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val rad = (i * 22.5) * PI / 180.0
                    val px = c.x + (r * cos(rad)).toFloat()
                    val py = c.y + (r * sin(rad)).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color = MedallionIcon)
                drawCircle(color = MedallionCenter, radius = 2.5.dp.toPx(), center = c)
            }
        }
    }
}

@Composable
fun FrequencyMeterDial(
    dialProgress: Float,
    isOnAir: Boolean,
    leftCaption: String,
    rightCaption: String,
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
        bottomStart = CornerSize(10.dp),
        bottomEnd = CornerSize(10.dp)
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
            .border(3.dp, BrassBorderDark, dialShape)
            .padding(1.5.dp)
            .clip(dialShape)
            .border(2.5.dp, BrassHighlight, dialShape)
            .background(
                Brush.radialGradient(colors = listOf(DialCenter, DialMid, DialEdge))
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

                // Scale arc
                drawArc(
                    color = DialOuterArc,
                    startAngle = -150f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.5f)
                )

                // Minor ticks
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

                // ON lamp box
                if (isOnAir) {
                    drawRoundRect(
                        color = LampGlowHalo,
                        topLeft = Offset(149f, 80f),
                        size = Size(38f, 22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                drawRoundRect(
                    color = lampColor,
                    topLeft = Offset(152f, 83f),
                    size = Size(32f, 16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = DialOuterArc,
                    topLeft = Offset(152f, 83f),
                    size = Size(32f, 16f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.2f)
                )
                drawIntoCanvas { canvas ->
                    textPaint.color = InkMeter.toArgb()
                    textPaint.textSize = 9f
                    canvas.nativeCanvas.drawText("ON", 168f, 94.5f, textPaint)

                    // Bottom left & right captions
                    textPaint.textSize = 9.5f
                    canvas.nativeCanvas.drawText(leftCaption.take(9), 44f, 118f, textPaint)
                    canvas.nativeCanvas.drawText(rightCaption.take(9), 156f, 118f, textPaint)
                }

                // Needle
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

                // Center brass bezel knob
                drawCircle(
                    brush = Brush.radialGradient(listOf(BrassHighlight, BrassBorderDark)),
                    radius = 12f,
                    center = Offset(100f, 115f)
                )
                drawCircle(color = InkMeter, radius = 6f, center = Offset(100f, 115f))
                drawCircle(color = PivotCapRed, radius = 2.5f, center = Offset(100f, 115f))
            }
        }
    }
}
