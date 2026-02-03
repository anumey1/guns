package com.dicereligion.guns.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun ActionButtons(
    modifier: Modifier = Modifier,
    chargeProgress: Float = 0f,
    onAButtonPressed: (Boolean) -> Unit,
    onBButtonPressed: (Boolean) -> Unit
) {
    var isAPressed by remember { mutableStateOf(false) }
    var isBPressed by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // B Button (Run) - on the left
        Canvas(
            modifier = Modifier
                .size(80.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isBPressed = true
                            onBButtonPressed(true)
                            tryAwaitRelease()
                            isBPressed = false
                            onBButtonPressed(false)
                        }
                    )
                }
        ) {
            drawActionButton(
                label = "B",
                isPressed = isBPressed,
                chargeProgress = 0f,
                baseColor = Color(0xFF4CAF50) // Green for run
            )
        }

        // A Button (Shoot) - on the right
        Canvas(
            modifier = Modifier
                .size(80.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isAPressed = true
                            onAButtonPressed(true)
                            tryAwaitRelease()
                            isAPressed = false
                            onAButtonPressed(false)
                        }
                    )
                }
        ) {
            drawActionButton(
                label = "A",
                isPressed = isAPressed,
                chargeProgress = chargeProgress,
                baseColor = Color(0xFFFF5722) // Orange for shoot
            )
        }
    }
}

private fun DrawScope.drawActionButton(
    label: String,
    isPressed: Boolean,
    chargeProgress: Float,
    baseColor: Color
) {
    val centerX = size.width / 2
    val centerY = size.height / 2
    val radius = size.width / 2 - 4

    // Button shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = radius,
        center = Offset(centerX + 3, centerY + 3)
    )

    // Button background
    val bgAlpha = if (isPressed) 0.8f else 0.5f
    drawCircle(
        color = baseColor.copy(alpha = bgAlpha),
        radius = radius,
        center = Offset(centerX, centerY)
    )

    // Charge progress ring (only for A button when charging)
    if (chargeProgress > 0f && label == "A") {
        val sweepAngle = chargeProgress * 360f
        drawArc(
            color = Color.Yellow,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(centerX - radius, centerY - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 8f)
        )

        // Full charge indicator
        if (chargeProgress >= 1f) {
            drawCircle(
                color = Color.Yellow.copy(alpha = 0.3f),
                radius = radius,
                center = Offset(centerX, centerY)
            )
        }
    }

    // Button border
    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = radius,
        center = Offset(centerX, centerY),
        style = Stroke(width = 3f)
    )

    // Label
    val textSize = size.width / 2.5f
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = textSize / 2,
        center = Offset(centerX, centerY)
    )
}

/**
 * New action buttons layout with three buttons:
 * - A: Grenade (hold to show cursor, release to lob)
 * - B: Run (hold to run, enables teleport on double-tap arrows)
 * - C: Charged shot (tap) / AOE attack (hold)
 */
@Composable
fun ActionButtonsWithLabels(
    modifier: Modifier = Modifier,
    chargeProgress: Float = 0f,
    aoeChargeProgress: Float = 0f,
    isGrenadeModeActive: Boolean = false,
    onAButtonPressed: (Boolean) -> Unit,  // Grenade
    onBButtonPressed: (Boolean) -> Unit,  // Run
    onCButtonPressed: (Boolean) -> Unit = {}  // Charged shot / AOE
) {
    var isAPressed by remember { mutableStateOf(false) }
    var isBPressed by remember { mutableStateOf(false) }
    var isCPressed by remember { mutableStateOf(false) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // B Button Column (Run) - leftmost
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NewActionButton(
                label = "B",
                subLabel = "RUN",
                isPressed = isBPressed,
                chargeProgress = 0f,
                baseColor = Color(0xFF4CAF50),  // Green
                onPressChange = { pressed ->
                    isBPressed = pressed
                    onBButtonPressed(pressed)
                }
            )
        }

        // A Button Column (Grenade) - middle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NewActionButton(
                label = "A",
                subLabel = "GREN",
                isPressed = isAPressed,
                chargeProgress = 0f,
                baseColor = Color(0xFFFF9800),  // Orange
                isActive = isGrenadeModeActive,
                onPressChange = { pressed ->
                    isAPressed = pressed
                    onAButtonPressed(pressed)
                }
            )
        }

        // C Button Column (Charged/AOE) - rightmost
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NewActionButton(
                label = "C",
                subLabel = "SHOT",
                isPressed = isCPressed,
                chargeProgress = aoeChargeProgress,
                baseColor = Color(0xFFE91E63),  // Pink/Magenta
                onPressChange = { pressed ->
                    isCPressed = pressed
                    onCButtonPressed(pressed)
                }
            )
        }
    }
}

@Composable
private fun NewActionButton(
    label: String,
    subLabel: String,
    isPressed: Boolean,
    chargeProgress: Float,
    baseColor: Color,
    isActive: Boolean = false,
    onPressChange: (Boolean) -> Unit
) {
    Canvas(
        modifier = Modifier
            .size(85.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPressChange(true)
                        tryAwaitRelease()
                        onPressChange(false)
                    }
                )
            }
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.width / 2 - 6

        // Button shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.4f),
            radius = radius,
            center = Offset(centerX + 4, centerY + 4)
        )

        // Button background
        val bgAlpha = when {
            isActive -> 0.9f
            isPressed -> 0.85f
            else -> 0.55f
        }
        drawCircle(
            color = baseColor.copy(alpha = bgAlpha),
            radius = radius,
            center = Offset(centerX, centerY)
        )

        // Active/pulsing glow for grenade mode
        if (isActive) {
            drawCircle(
                color = baseColor.copy(alpha = 0.3f),
                radius = radius + 8f,
                center = Offset(centerX, centerY)
            )
        }

        // Charge progress ring (for AOE)
        if (chargeProgress > 0f) {
            val sweepAngle = chargeProgress * 360f
            drawArc(
                color = Color.Yellow,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(centerX - radius, centerY - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 10f)
            )

            if (chargeProgress >= 1f) {
                drawCircle(
                    color = Color.Yellow.copy(alpha = 0.4f),
                    radius = radius,
                    center = Offset(centerX, centerY)
                )
            }
        }

        // Button border
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = 4f)
        )

        // Inner circle with label area
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = radius / 2.2f,
            center = Offset(centerX, centerY)
        )

        // Draw label letter indicator
        val letterRadius = radius / 4
        drawCircle(
            color = baseColor,
            radius = letterRadius,
            center = Offset(centerX, centerY)
        )
    }
}
