package com.pdfmakerpro.app.core.scanner

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

enum class ScanFilter {
    MAGIC_COLOR,
    BLACK_AND_WHITE,
    GRAYSCALE,
    ORIGINAL
}

class ImageFilterEngine {

    fun applyFilter(src: Bitmap, filter: ScanFilter): Bitmap {
        return when (filter) {
            ScanFilter.ORIGINAL -> src
            ScanFilter.GRAYSCALE -> applyGrayscale(src)
            ScanFilter.MAGIC_COLOR -> applyMagicColor(src)
            ScanFilter.BLACK_AND_WHITE -> applyBlackAndWhite(src)
        }
    }

    private fun applyGrayscale(src: Bitmap): Bitmap {
        val dest = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dest)
        val paint = Paint()
        val cm = ColorMatrix().apply { setSaturation(0f) }
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return dest
    }

    private fun applyMagicColor(src: Bitmap): Bitmap {
        val dest = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dest)
        val paint = Paint()

        // Boost contrast (1.3x) and brightness slightly
        val cm = ColorMatrix(
            floatArrayOf(
                1.35f, 0f, 0f, 0f, 15f,
                0f, 1.35f, 0f, 0f, 15f,
                0f, 0f, 1.35f, 0f, 15f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        return dest
    }

    private fun applyBlackAndWhite(src: Bitmap, threshold: Int = 135): Bitmap {
        val width = src.width
        val height = src.height
        val dest = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(width * height)
        src.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val color = pixels[i]
            val r = (color shr 16) and 0xFF
            val g = (color shr 8) and 0xFF
            val b = color and 0xFF
            val luminance = (0.299 * r + 0.587 * g + 0.114 * b).toInt()

            pixels[i] = if (luminance < threshold) Color.BLACK else Color.WHITE
        }

        dest.setPixels(pixels, 0, width, 0, 0, width, height)
        return dest
    }
}
