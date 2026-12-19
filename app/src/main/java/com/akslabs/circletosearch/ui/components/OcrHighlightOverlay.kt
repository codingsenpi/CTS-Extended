/*
 * Copyright (C) 2025 AKS-Labs (original author)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.akslabs.circletosearch.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import dev.davidv.translator.ui.components.DetectedRegions
import kotlin.math.min

/**
 * Helper to compute ContentScale.Fit mapping between image and view.
 */
private data class FitMapping(val scale: Float, val offsetX: Float, val offsetY: Float) {
    fun mapX(x: Float) = offsetX + x * scale
    fun mapY(y: Float) = offsetY + y * scale
}

private fun computeFitMapping(viewW: Float, viewH: Float, imgW: Int, imgH: Int): FitMapping {
    if (imgW <= 0 || imgH <= 0) return FitMapping(1f, 0f, 0f)
    val scale = min(viewW / imgW, viewH / imgH)
    return FitMapping(scale, (viewW - imgW * scale) / 2f, (viewH - imgH * scale) / 2f)
}

/**
 * OCR scan animation and persistent text highlight overlay.
 *
 * Renders subtle ambient accents and frosted text boxes over detected words
 * as OCR completes, keeping them visible so the user can easily see selectable text.
 */
@Composable
fun OcrHighlightOverlay(
    regions: DetectedRegions?,
    imageWidth: Int,
    imageHeight: Int,
    isReady: Boolean = true,
    modifier: Modifier = Modifier,
) {
    if (regions == null || regions.boxes.isEmpty()) {
        return
    }

    val pulseAnim = remember { Animatable(0f) }
    val fadeInProgress = remember(regions) { Animatable(0f) }
    val readyProgress by animateFloatAsState(
        targetValue = if (isReady) 1f else 0f,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "ocrReadyFill",
    )

    LaunchedEffect(regions) {
        fadeInProgress.snapTo(0f)
        fadeInProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(Unit) {
        pulseAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    Canvas(modifier = modifier) {
        val fade = fadeInProgress.value
        if (fade <= 0f) return@Canvas

        val boxes = regions.boxes
        if (boxes.isEmpty()) return@Canvas

        val pulse = pulseAnim.value

        // Edge ambient accent (8dp top and bottom)
        val edgeH = 8.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.06f * pulse * fade), Color.Transparent),
                startY = 0f,
                endY = edgeH
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, edgeH)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFFE2E8F0).copy(alpha = 0.06f * pulse * fade)),
                startY = size.height - edgeH,
                endY = size.height
            ),
            topLeft = Offset(0f, size.height - edgeH),
            size = Size(size.width, edgeH)
        )

        // Frosted glass text boxes
        val t = computeFitMapping(size.width, size.height, imageWidth, imageHeight)
        val scaleAnim = 0.985f + 0.015f * fade

        for (box in boxes) {
            val cx = t.mapX(box.cx)
            val cy = t.mapY(box.cy)
            val w = box.width * t.scale * scaleAnim
            val h = box.height * t.scale * scaleAnim
            val angleDeg = Math.toDegrees(box.angleRadians.toDouble()).toFloat()

            rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                if (readyProgress > 0.01f) {
                    // Frosted fill (10% - 13% opacity) — fades in smoothly once words are selectable
                    drawRoundRect(
                        color = Color(0xFFF1F5F9).copy(alpha = (0.10f + 0.03f * pulse) * fade * readyProgress),
                        topLeft = Offset(cx - w / 2f, cy - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(h / 3f, h / 3f)
                    )
                }
                // Outline border: subtle scan pulse while recognizing, crisp frosted border when ready
                val borderAlpha = ((0.10f + 0.06f * pulse) * (1f - readyProgress) + (0.13f + 0.03f * pulse) * readyProgress) * fade
                val borderBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF).copy(alpha = borderAlpha),
                        Color(0xFFE2E8F0).copy(alpha = borderAlpha * 0.85f)
                    ),
                    start = Offset(cx - w / 2f, cy - h / 2f),
                    end = Offset(cx + w / 2f, cy + h / 2f)
                )
                drawRoundRect(
                    brush = borderBrush,
                    topLeft = Offset(cx - w / 2f, cy - h / 2f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 3f, h / 3f),
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }
        }
    }
}

