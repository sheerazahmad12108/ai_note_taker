package com.example.ainotetaker.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

class BubbleShape(
    private val centerX: Float,
    private val width: Float,
    private val height: Float,
    private val radius: Float
) : Shape {
    override fun createOutline(
        size: Size, layoutDirection: LayoutDirection, density: Density
    ): Outline {
        val path = Path().apply {
            // Start from left
            moveTo(0f, 0f)
            lineTo(centerX - width / 2f, 0f)
            // Draw curved bubble
            cubicTo(
                centerX - width / 2f, 0f,
                centerX - radius, height,
                centerX, height
            )
            cubicTo(
                centerX + radius, height,
                centerX + width / 2f, 0f,
                centerX + width / 2f, 0f
            )
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}