package com.seatech.mybudgettracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seatech.mybudgettracker.domain.model.CategoryShare
import com.seatech.mybudgettracker.presentation.theme.AppColors
import com.seatech.mybudgettracker.utils.CurrencyFormatter
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class ChartItem(val label: String, val incomeCents: Long, val expenseCents: Long, val netCents: Long)
data class ChartPoint(val label: String, val valueCents: Long)

private val categoryPalette = listOf(
    Color(0xFF16865B), Color(0xFF2F6FB0), Color(0xFFE08A2E), Color(0xFFD64545),
    Color(0xFF8E5FC7), Color(0xFF0E9AA7), Color(0xFFC2537D), Color(0xFF6E8B3D),
    Color(0xFFB07A2E), Color(0xFF4C6EF5)
)

/** Interactive grouped bar chart: income, expense and net per period. */
@Composable
fun FinancialBarChart(
    items: List<ChartItem>,
    currencyCode: String,
    modifier: Modifier = Modifier,
    chartHeight: androidx.compose.ui.unit.Dp = 200.dp
) {
    if (items.isEmpty()) {
        EmptyState("No data for this period", modifier = modifier)
        return
    }
    val selected = remember { mutableStateOf<Int?>(null) }
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val maxValue = items.maxOf { maxOf(it.incomeCents, it.expenseCents, abs(it.netCents), 1L) }.toFloat()
    val minValue = items.minOf { minOf(0L, it.netCents) }.toFloat()
    val span = (maxValue - minValue).takeIf { it > 0f } ?: 1f

    Column(modifier = modifier.fillMaxWidth()) {
        val index = selected.value
        if (index != null && index in items.indices) {
            val item = items[index]
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.label, style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Spacer(Modifier.width(12.dp))
                Text("In ${CurrencyFormatter.compact(item.incomeCents, currencyCode)}", color = AppColors.Income, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text("Out ${CurrencyFormatter.compact(item.expenseCents, currencyCode)}", color = AppColors.Expense, fontSize = 11.sp)
            }
        } else {
            Text(
                "Tap a bar for details",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .pointerInput(items.size) {
                    detectTapGestures { offset ->
                        val group = size.width / items.size
                        selected.value = (offset.x / group).toInt().coerceIn(0, items.size - 1)
                    }
                }
        ) {
            val top = 8.dp.toPx()
            val bottom = size.height - 8.dp.toPx()
            val usable = bottom - top
            fun y(value: Float): Float = top + (maxValue - value) / span * usable
            val zeroY = y(0f)

            // grid lines
            for (i in 0..3) {
                val gy = top + usable * i / 3f
                drawLine(axisColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
            }
            drawLine(axisColor.copy(alpha = 0.7f), Offset(0f, zeroY), Offset(size.width, zeroY), strokeWidth = 1.5f)

            val groupWidth = size.width / items.size
            val barWidth = (groupWidth / 4.4f).coerceAtMost(22.dp.toPx())
            items.forEachIndexed { index, item ->
                val center = groupWidth * index + groupWidth / 2f
                val dim = selected.value != null && selected.value != index
                val alpha = if (dim) 0.45f else 1f
                val values = listOf(
                    Triple(item.incomeCents.toFloat(), AppColors.Income.copy(alpha = alpha), -1.5f),
                    Triple(item.expenseCents.toFloat(), AppColors.Expense.copy(alpha = alpha), -0.5f),
                    Triple(item.netCents.toFloat(), AppColors.Savings.copy(alpha = alpha), 0.5f)
                )
                values.forEach { (raw, color, offsetMultiplier) ->
                    val valueY = y(raw)
                    val startY = minOf(valueY, zeroY)
                    val height = maxOf(abs(valueY - zeroY), 1f)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(center + offsetMultiplier * barWidth - barWidth / 2f, startY),
                        size = Size(barWidth, height),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                    )
                }
                if (selected.value == index) {
                    drawRect(
                        color = highlightColor,
                        topLeft = Offset(groupWidth * index, 0f),
                        size = Size(groupWidth, size.height)
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            items.forEach {
                Text(
                    it.label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/** Interactive donut chart for expense category distribution. */
@Composable
fun DonutChart(
    shares: List<CategoryShare>,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    if (shares.isEmpty()) {
        EmptyState("No expenses to chart", modifier = modifier)
        return
    }
    val selected = remember { mutableStateOf<Int?>(null) }
    val total = shares.sumOf { it.amountCents }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(shares.size) { detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val angle = (Math.toDegrees(kotlin.math.atan2(offset.y - center.y, offset.x - center.x).toDouble()) + 450) % 360
                    var cumulative = 0f
                    var found: Int? = null
                    shares.forEachIndexed { i, share ->
                        val sweep = share.percent * 3.6f
                        if (angle >= cumulative && angle < cumulative + sweep) found = i
                        cumulative += sweep
                    }
                    selected.value = found ?: selected.value
                } }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val diameter = minOf(size.width, size.height) - 16.dp.toPx()
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                var start = -90f
                shares.forEachIndexed { index, share ->
                    val sweep = share.percent * 3.6f
                    val color = categoryPalette[index % categoryPalette.size]
                    val dim = selected.value != null && selected.value != index
                    drawArc(
                        color = color.copy(alpha = if (dim) 0.35f else 1f),
                        startAngle = start + 1f,
                        sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = 34.dp.toPx())
                    )
                    start += sweep
                }
            }
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                val idx = selected.value
                if (idx != null && idx in shares.indices) {
                    Text(shares[idx].category, style = MaterialTheme.typography.labelMedium)
                    Text("${shares[idx].percent.toInt()}%", style = MaterialTheme.typography.headlineSmall, color = categoryPalette[idx % categoryPalette.size])
                    Text(CurrencyFormatter.compact(shares[idx].amountCents, currencyCode), fontSize = 11.sp)
                } else {
                    Text("Total", style = MaterialTheme.typography.labelMedium)
                    Text(CurrencyFormatter.compact(total, currencyCode), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        shares.take(8).forEachIndexed { index, share ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.size(11.dp).background(categoryPalette[index % categoryPalette.size]))
                Spacer(Modifier.width(8.dp))
                Text(share.category, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Text("${share.percent.toInt()}%  ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(CurrencyFormatter.compact(share.amountCents, currencyCode), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Interactive line chart with gradient area (used for savings growth). */
@Composable
fun TrendLineChart(
    points: List<ChartPoint>,
    currencyCode: String,
    modifier: Modifier = Modifier,
    lineColor: Color = AppColors.Savings,
    chartHeight: androidx.compose.ui.unit.Dp = 200.dp
) {
    if (points.isEmpty()) {
        EmptyState("No data for this period", modifier = modifier)
        return
    }
    val selected = remember { mutableStateOf<Int?>(null) }
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val maxValue = points.maxOf { maxOf(0L, it.valueCents) }.toFloat().takeIf { it > 0f } ?: 1f
    val minValue = points.minOf { minOf(0L, it.valueCents) }.toFloat()
    val span = (maxValue - minValue).takeIf { it > 0f } ?: 1f

    Column(modifier.fillMaxWidth()) {
        val idx = selected.value
        if (idx != null && idx in points.indices) {
            Text(
                "${points[idx].label}: ${CurrencyFormatter.format(points[idx].valueCents, currencyCode)}",
                style = MaterialTheme.typography.labelMedium,
                color = lineColor,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .pointerInput(points.size) { detectTapGestures { offset ->
                    val step = size.width / points.size.coerceAtLeast(1)
                    selected.value = ((offset.x / step).toInt()).coerceIn(0, points.size - 1)
                } }
        ) {
            val top = 10.dp.toPx()
            val bottom = size.height - 10.dp.toPx()
            val usable = bottom - top
            fun y(value: Long): Float = top + (maxValue - value) / span * usable
            for (i in 0..3) {
                val gy = top + usable * i / 3f
                drawLine(axisColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
            }
            val stepX = size.width / points.size
            val coords = points.mapIndexed { index, point ->
                Offset(stepX * index + stepX / 2f, y(point.valueCents))
            }
            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                coords.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val fillPath = Path().apply {
                moveTo(coords.first().x, size.height)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, size.height)
                close()
            }
            drawPath(
                fillPath,
                brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
            )
            drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx()))
            coords.forEach { drawCircle(Color.White, radius = 4.dp.toPx(), center = it) }
            val chosen = selected.value
            if (chosen != null && chosen in coords.indices) {
                drawCircle(lineColor, radius = 7.dp.toPx(), center = coords[chosen], alpha = 0.25f)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            points.forEach {
                Text(
                    it.label, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    fontSize = 9.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

