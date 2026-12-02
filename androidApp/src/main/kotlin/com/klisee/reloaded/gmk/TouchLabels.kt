package com.klisee.reloaded.gmk

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import java.io.File

object TouchLabels {
    private val LABELS = listOf(
        "1", "2", "3", "4", "5", "6", "7",
        "PKM", "SEL", "ESC", "OK", "C+P",
        "O", "M", "E", "T", "L", "P",
        "Z", "X", "C", "V", "B", "S", "A", "N",
        tr("Girar", "Rotate", "Girar"), "F1",
        "Shift", "Alt", "Ctrl", "D", "F3", "H", "K",
    )

    fun fileName(label: String): String =
        "label_" + label.map { if (it.isLetterOrDigit()) it else '_' }.joinToString("") + ".png"

    fun writeRuntime(root: File) {
        val dir = File(root, "touch-labels").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            color = 0xFFA8A8AA.toInt()
            textAlign = Paint.Align.LEFT
        }
        for (label in LABELS) {
            val bitmap = drawLabel(label, paint) ?: continue
            runCatching { File(dir, fileName(label)).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
            bitmap.recycle()
        }
    }

    private fun drawLabel(label: String, paint: Paint): Bitmap? {
        paint.textSize = 96f
        val bounds = Rect()
        paint.getTextBounds(label, 0, label.length, bounds)
        val pad = 10
        val width = (bounds.width() + pad * 2).coerceAtLeast(1)
        val height = (bounds.height() + pad * 2).coerceAtLeast(1)
        return runCatching {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            Canvas(bitmap).drawText(label, pad.toFloat(), (pad - bounds.top).toFloat(), paint)
            bitmap
        }.getOrNull()
    }
}
