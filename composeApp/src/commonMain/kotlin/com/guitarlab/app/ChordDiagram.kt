package com.guitarlab.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp

@Composable
fun ChordDiagram(shape: ChordShape, hand: Hand, description: String) {
    val ink = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val markerStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onPrimary)
    val labelStyle = MaterialTheme.typography.labelMedium.copy(color = ink)
    val measure = rememberTextMeasurer()
    Canvas(Modifier.widthIn(max = 320.dp).fillMaxWidth().height(208.dp)
        .semantics { contentDescription = description }) {
        val order = shape.stringsInDisplayOrder(hand).toList()
        val dx = size.width / 7
        val top = 36.dp.toPx()
        val rows = maxOf(4, shape.frets.filterNotNull().maxOrNull() ?: 0)
        val dy = (size.height - top - 8.dp.toPx()) / rows
        fun x(column: Int) = dx * (column + 1)
        fun y(fret: Int) = top + (fret - 0.5f) * dy
        for (row in 0..rows) {
            val line = top + row * dy
            drawLine(ink, Offset(x(0), line), Offset(x(5), line), if (row == 0) 4.dp.toPx() else 1.dp.toPx())
        }
        for (column in order.indices) {
            drawLine(ink, Offset(x(column), top), Offset(x(column), top + rows * dy), 1.dp.toPx())
        }
        val radius = minOf(12.dp.toPx(), dx * 0.36f, dy * 0.4f)
        for (finger in 1..4) {
            val columns = order.indices.filter { shape.fingers[6 - order[it]] == finger }
            if (columns.size > 1) {
                val fret = shape.frets[6 - order[columns.first()]]!!
                drawLine(accent, Offset(x(columns.first()), y(fret)), Offset(x(columns.last()), y(fret)),
                    radius * 2, StrokeCap.Round)
            }
        }
        order.forEachIndexed { column, string ->
            val fret = shape.frets[6 - string]
            val pressed = fret != null && fret > 0
            val center = Offset(x(column), if (pressed) y(fret!!) else top / 2)
            val label = when (fret) {
                null -> "×"
                0 -> "○"
                else -> shape.fingers[6 - string].toString()
            }
            if (pressed) drawCircle(accent, radius, center)
            val text = measure.measure(label, style = if (pressed) markerStyle else labelStyle)
            drawText(text, topLeft = center - Offset(text.size.width / 2f, text.size.height / 2f))
        }
    }
}
