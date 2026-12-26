package de.nest84.digitaltacho.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private const val MAX_SPEED = 100
private const val START_ANGLE = 135f
private const val SWEEP_ANGLE = 270f

@Composable
fun AnalogTacho(
    speed: Int,
    nightMode: Boolean
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Platz für Kopfzeile sowie Fahrzeug- und Tripanzeige freihalten.
        val dialSize = minOf(
            maxWidth * 0.62f,
            maxHeight * 0.70f
        )
        Canvas(
            modifier = Modifier.size(dialSize)
        ) {
            val radius = size.minDimension / 2f
            val chrome = Color(0xFFC7C7C7)
            val ivory = if (nightMode) Color(0xFFFFB04A) else Color(0xFFF2EBDD)
            val red = if (nightMode) Color(0xFFFF6B35) else Color(0xFFD5232A)
            val dialBlack = Color(0xFF090909)

            // Gehäuse und Chromring eines klassischen Rundtachos.
            drawCircle(
                color = Color(0xFF292929),
                radius = radius
            )
            drawCircle(
                color = chrome,
                radius = radius - 2.dp.toPx(),
                style = Stroke(width = 7.dp.toPx())
            )
            drawCircle(
                color = dialBlack,
                radius = radius - 10.dp.toPx()
            )
            drawCircle(
                color = Color(0xFF686868),
                radius = radius - 13.dp.toPx(),
                style = Stroke(width = 1.dp.toPx())
            )

            // Feine Teilstriche alle 2 km/h, lange Striche alle 10 km/h.
            for (value in 0..MAX_SPEED step 2) {
                val angle = angleForSpeed(value)
                val isTwenty = value % 20 == 0
                val isTen = value % 10 == 0
                val outerRadius = radius - 20.dp.toPx()
                val tickLength = when {
                    isTwenty -> 22.dp.toPx()
                    isTen -> 16.dp.toPx()
                    else -> 8.dp.toPx()
                }

                drawLine(
                    color = if (value >= 90) red else ivory,
                    start = pointOnCircle(center, outerRadius - tickLength, angle),
                    end = pointOnCircle(center, outerRadius, angle),
                    strokeWidth = when {
                        isTwenty -> 3.dp.toPx()
                        isTen -> 2.dp.toPx()
                        else -> 1.dp.toPx()
                    },
                    cap = StrokeCap.Round
                )
            }

            val numberPaint = Paint().apply {
                isAntiAlias = true
                color = if (nightMode) {
                    android.graphics.Color.rgb(255, 176, 74)
                } else {
                    android.graphics.Color.rgb(242, 235, 221)
                }
                textAlign = Paint.Align.CENTER
                textSize = minOf(radius * 0.17f, 19.dp.toPx())
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val smallPaint = Paint().apply {
                isAntiAlias = true
                color = if (nightMode) {
                    android.graphics.Color.rgb(220, 135, 50)
                } else {
                    android.graphics.Color.rgb(205, 205, 195)
                }
                textAlign = Paint.Align.CENTER
                textSize = minOf(radius * 0.09f, 10.dp.toPx())
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val logoPaint = Paint().apply {
                isAntiAlias = true
                color = if (nightMode) {
                    android.graphics.Color.rgb(255, 176, 74)
                } else {
                    android.graphics.Color.WHITE
                }
                textAlign = Paint.Align.CENTER
                textSize = minOf(radius * 0.11f, 14.dp.toPx())
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            }

            drawIntoCanvas { canvas ->
                for (value in 0..MAX_SPEED step 20) {
                    val point = pointOnCircle(
                        center = center,
                        radius = radius - 55.dp.toPx(),
                        angleDegrees = angleForSpeed(value)
                    )
                    // Paint positioniert Text über der Grundlinie, daher die kleine Korrektur.
                    canvas.nativeCanvas.drawText(
                        value.toString(),
                        point.x,
                        point.y - (numberPaint.ascent() + numberPaint.descent()) / 2f,
                        numberPaint
                    )
                }

                canvas.nativeCanvas.drawText(
                    "Digital",
                    center.x,
                    center.y - radius * 0.18f,
                    logoPaint
                )
                canvas.nativeCanvas.drawText(
                    "km/h",
                    center.x,
                    center.y + radius * 0.45f,
                    smallPaint
                )
                canvas.nativeCanvas.drawText(
                    "MADE IN GDR",
                    center.x,
                    center.y + radius * 0.62f,
                    smallPaint
                )
            }

            // Nadel: Geschwindigkeit wird auf exakt denselben Bogen wie die Skala gelegt.
            val needleAngle = angleForSpeed(speed.coerceIn(0, MAX_SPEED))
            val needleTip = pointOnCircle(
                center,
                radius - 58.dp.toPx(),
                needleAngle
            )
            val needleTail = pointOnCircle(
                center,
                18.dp.toPx(),
                needleAngle + 180f
            )

            drawLine(
                color = Color(0xFF55090B),
                start = needleTail,
                end = needleTip,
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = red,
                start = needleTail,
                end = needleTip,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = chrome,
                radius = 13.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color(0xFF202020),
                radius = 9.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color(0xFF707070),
                radius = 3.dp.toPx(),
                center = center
            )
        }
    }
}

private fun angleForSpeed(speed: Int): Float =
    START_ANGLE + speed.coerceIn(0, MAX_SPEED) * SWEEP_ANGLE / MAX_SPEED

private fun pointOnCircle(
    center: Offset,
    radius: Float,
    angleDegrees: Float
): Offset {
    val angleRadians = Math.toRadians(angleDegrees.toDouble())
    return Offset(
        x = center.x + cos(angleRadians).toFloat() * radius,
        y = center.y + sin(angleRadians).toFloat() * radius
    )
}
