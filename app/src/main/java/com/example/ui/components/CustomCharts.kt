package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SecondaryMint
import com.example.ui.theme.TertiaryMint

/**
 * Native Area Line Chart showing a gorgeous gradient of financial indicators.
 */
@Composable
fun AnimatedLineChart(
    data: List<Double>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = SecondaryMint,
    gradientColors: List<Color> = listOf(SecondaryMint.copy(alpha = 0.4f), Color.Transparent)
) {
    val animatePct = remember { Animatable(0f) }

    LaunchedEffect(data) {
        animatePct.animateTo(1f, animationSpec = tween(1000))
    }

    if (data.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No data to display in chart", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val maxVal = remember(data) { (data.maxOrNull() ?: 1.0).coerceAtLeast(1.0) }
    val pointsCount = data.size

    val onSurface = MaterialTheme.colorScheme.onSurface
    val textPaintColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    Column(modifier = modifier) {
        Canvas(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val width = size.width
            val height = size.height
            val spacingX = width / (pointsCount - 1).coerceAtLeast(1)
            
            // Draw baseline & axes helper lines
            for (i in 1..3) {
                val yGrid = height * (i / 4f)
                drawLine(
                    color = textPaintColor.copy(alpha = 0.15f),
                    start = Offset(0f, yGrid),
                    end = Offset(width, yGrid),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val path = Path()
            val fillPath = Path()

            data.forEachIndexed { index, value ->
                val x = index * spacingX
                // Inverse coordinate calculation for Canvas space
                val fraction = (value / maxVal) * animatePct.value
                val y = height - (fraction.toFloat() * (height - 30f)) - 15f

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, height)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                    if (index == pointsCount - 1) {
                        fillPath.lineTo(x, height)
                    }
                }

                // Draw bullet circles at key points
                drawCircle(
                    color = lineColor,
                    radius = 4.dp.toPx(),
                    center = Offset(x, y)
                )
            }

            // Draw fluid line
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw filled gradient area below curve
            if (pointsCount > 1) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = gradientColors,
                        startY = 0f,
                        endY = height
                    )
                )
            }
        }

        // Horizontal X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Slick Donut Pie Chart displaying proportions of segments with an elegant layout.
 */
@Composable
fun AnimatedPieChart(
    values: List<Float>,
    colors: List<Color>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val animatePct = remember { Animatable(0f) }

    LaunchedEffect(values) {
        animatePct.animateTo(1f, animationSpec = tween(900))
    }

    val total = remember(values) { values.sum().coerceAtLeast(1f) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Doughnut shape
        Canvas(modifier = Modifier.size(130.dp).padding(8.dp)) {
            val canvasSize = size.minDimension
            val strokeWidthVal = 18.dp.toPx()
            val radius = (canvasSize - strokeWidthVal) / 2
            val centerOffset = Offset(size.width / 2, size.height / 2)

            var startAngle = -90f

            values.forEachIndexed { index, valItem ->
                val sweepAngle = (valItem / total) * 360f
                val color = colors.getOrElse(index) { Color.Gray }

                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle * animatePct.value,
                    useCenter = false,
                    topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidthVal, cap = StrokeCap.Round)
                )

                startAngle += sweepAngle
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Descriptive Color Labels legend
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            values.forEachIndexed { index, value ->
                val label = labels.getOrElse(index) { "" }
                val color = colors.getOrElse(index) { Color.Gray }
                val pct = if (total > 0) ((value / total) * 100).toInt() else 0

                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$label ($pct%)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Column Bar Graph showing targets or volume comparisons.
 */
@Composable
fun AnimatedBarGraph(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barColor: Color = TertiaryMint
) {
    val animatePct = remember { Animatable(0f) }

    LaunchedEffect(values) {
        animatePct.animateTo(1f, animationSpec = tween(1000))
    }

    val maxVal = remember(values) { (values.maxOrNull() ?: 1f).coerceAtLeast(1f) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEachIndexed { index, barValue ->
                val label = labels.getOrElse(index) { "" }
                val fraction = (barValue / maxVal) * animatePct.value
                val barHeightFraction = fraction.coerceIn(0f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight().weight(1f)
                ) {
                    // Numeric value prompt
                    Text(
                        text = barValue.toInt().toString(),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    // Rounded visual column block
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(barHeightFraction.toFloat())
                            .width(18.dp)
                            .background(
                                color = if (index % 2 == 0) barColor else barColor.copy(alpha = 0.7f),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = label,
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
