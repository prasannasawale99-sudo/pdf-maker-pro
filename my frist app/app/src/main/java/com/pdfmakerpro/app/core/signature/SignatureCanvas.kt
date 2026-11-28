package com.pdfmakerpro.app.core.signature

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.pdfmakerpro.app.theme.Slate200
import com.pdfmakerpro.app.theme.Slate50

data class PathPoint(val offset: Offset, val isStart: Boolean = false)

@Composable
fun InteractiveSignatureCanvas(
    modifier: Modifier = Modifier,
    penColor: Color = Color(0xFF1E40AF),
    strokeWidth: Float = 6f,
    onPathUpdated: (List<PathPoint>) -> Unit = {}
) {
    val points = remember { mutableStateListOf<PathPoint>() }

    Box(
        modifier = modifier
            .border(2.dp, Slate200, RoundedCornerShape(12.dp))
            .background(Slate50, RoundedCornerShape(12.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            points.add(PathPoint(offset, isStart = true))
                            onPathUpdated(points)
                        },
                        onDrag = { change, _ ->
                            points.add(PathPoint(change.position, isStart = false))
                            onPathUpdated(points)
                        }
                    )
                }
        ) {
            for (i in 0 until points.size - 1) {
                val p1 = points[i]
                val p2 = points[i + 1]
                if (!p2.isStart) {
                    drawLine(
                        color = penColor,
                        start = p1.offset,
                        end = p2.offset,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

fun exportSignatureBitmap(
    points: List<PathPoint>,
    width: Int = 400,
    height: Int = 200,
    color: Int = android.graphics.Color.rgb(30, 64, 175)
): Bitmap {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        this.color = color
        this.strokeWidth = 6f
        this.style = Paint.Style.STROKE
        this.strokeCap = Paint.Cap.ROUND
        this.strokeJoin = Paint.Join.ROUND
        this.isAntiAlias = true
    }

    for (i in 0 until points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]
        if (!p2.isStart) {
            canvas.drawLine(p1.offset.x, p1.offset.y, p2.offset.x, p2.offset.y, paint)
        }
    }

    return bitmap
}
