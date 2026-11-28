package com.pdfmakerpro.app.core.scanner

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF

data class DocumentCorners(
    val topLeft: PointF,
    val topRight: PointF,
    val bottomRight: PointF,
    val bottomLeft: PointF
)

class EdgeDetector {

    fun getDefaultCorners(width: Float, height: Float): DocumentCorners {
        val insetX = width * 0.08f
        val insetY = height * 0.08f
        return DocumentCorners(
            topLeft = PointF(insetX, insetY),
            topRight = PointF(width - insetX, insetY),
            bottomRight = PointF(width - insetX, height - insetY),
            bottomLeft = PointF(insetX, height - insetY)
        )
    }

    fun cropAndRectifyPerspective(
        srcBitmap: Bitmap,
        corners: DocumentCorners
    ): Bitmap {
        // Calculate output dimensions from corner lengths
        val widthTop = Math.hypot(
            (corners.topRight.x - corners.topLeft.x).toDouble(),
            (corners.topRight.y - corners.topLeft.y).toDouble()
        )
        val widthBottom = Math.hypot(
            (corners.bottomRight.x - corners.bottomLeft.x).toDouble(),
            (corners.bottomRight.y - corners.bottomLeft.y).toDouble()
        )
        val targetWidth = Math.max(widthTop, widthBottom).toInt().coerceAtLeast(100)

        val heightLeft = Math.hypot(
            (corners.bottomLeft.x - corners.topLeft.x).toDouble(),
            (corners.bottomLeft.y - corners.topLeft.y).toDouble()
        )
        val heightRight = Math.hypot(
            (corners.bottomRight.x - corners.topRight.x).toDouble(),
            (corners.bottomRight.y - corners.topRight.y).toDouble()
        )
        val targetHeight = Math.max(heightLeft, heightRight).toInt().coerceAtLeast(100)

        val srcPoints = floatArrayOf(
            corners.topLeft.x, corners.topLeft.y,
            corners.topRight.x, corners.topRight.y,
            corners.bottomRight.x, corners.bottomRight.y,
            corners.bottomLeft.x, corners.bottomLeft.y
        )

        val destPoints = floatArrayOf(
            0f, 0f,
            targetWidth.toFloat(), 0f,
            targetWidth.toFloat(), targetHeight.toFloat(),
            0f, targetHeight.toFloat()
        )

        val matrix = Matrix()
        matrix.setPolyToPoly(srcPoints, 0, destPoints, 0, 4)

        val destBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(destBitmap)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(srcBitmap, matrix, paint)

        return destBitmap
    }
}
