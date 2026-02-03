package com.dicereligion.guns.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.dicereligion.guns.game.Direction
import kotlinx.coroutines.coroutineScope

private const val DOUBLE_TAP_TIMEOUT_MS = 300L

@Composable
fun ArrowButtons(
    modifier: Modifier = Modifier,
    onDirectionPress: (Direction) -> Unit,
    onDirectionRelease: (Direction) -> Unit,
    onDoubleTap: (Direction) -> Unit
) {
    var currentDirection by remember { mutableStateOf<Direction?>(null) }

    // Track last tap time per direction for double-tap detection
    var lastTapTimes by remember { mutableStateOf(mapOf<Direction, Long>()) }

    val buttonSize = 70.dp
    val buttonSizePx = with(LocalDensity.current) { buttonSize.toPx() }
    val totalSize = buttonSize * 3
    val totalSizePx = with(LocalDensity.current) { totalSize.toPx() }

    // Function to determine which direction based on touch position
    fun getDirectionAt(position: Offset): Direction? {
        val centerX = totalSizePx / 2
        val centerY = totalSizePx / 2

        val dx = position.x - centerX
        val dy = position.y - centerY

        // Dead zone in center (smaller for better responsiveness)
        val deadZoneRadius = buttonSizePx * 0.3f
        if (dx * dx + dy * dy < deadZoneRadius * deadZoneRadius) {
            return null
        }

        // Check if within the control bounds (with some padding)
        if (position.x < -20 || position.x > totalSizePx + 20 ||
            position.y < -20 || position.y > totalSizePx + 20) {
            return null
        }

        // Determine direction based on which quadrant
        val absX = kotlin.math.abs(dx)
        val absY = kotlin.math.abs(dy)

        return if (absX > absY) {
            if (dx > 0) Direction.RIGHT else Direction.LEFT
        } else {
            if (dy > 0) Direction.DOWN else Direction.UP
        }
    }

    Box(
        modifier = modifier
            .size(totalSize)
            .pointerInput(Unit) {
                coroutineScope {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val position = event.changes.firstOrNull()?.position

                            if (position != null) {
                                val isPressed = event.changes.any { it.pressed }

                                if (isPressed) {
                                    val newDirection = getDirectionAt(position)

                                    // Direction changed
                                    if (newDirection != currentDirection) {
                                        // Release old direction
                                        currentDirection?.let { oldDir ->
                                            onDirectionRelease(oldDir)
                                        }

                                        // Press new direction
                                        if (newDirection != null) {
                                            // Check for double-tap
                                            val currentTime = System.currentTimeMillis()
                                            val lastTap = lastTapTimes[newDirection] ?: 0L

                                            if (currentTime - lastTap < DOUBLE_TAP_TIMEOUT_MS) {
                                                onDoubleTap(newDirection)
                                                lastTapTimes = lastTapTimes + (newDirection to 0L)
                                            } else {
                                                lastTapTimes = lastTapTimes + (newDirection to currentTime)
                                            }

                                            onDirectionPress(newDirection)
                                        }

                                        currentDirection = newDirection
                                    }
                                } else {
                                    // Released
                                    currentDirection?.let { dir ->
                                        onDirectionRelease(dir)
                                    }
                                    currentDirection = null
                                }

                                // Consume all changes
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Draw all buttons in a single canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val btnSize = buttonSizePx

            // Background circle
            drawCircle(
                color = Color.Black.copy(alpha = 0.2f),
                radius = size.width / 2,
                center = Offset(centerX, centerY)
            )

            // Up button
            drawArrowButton(
                centerX = centerX,
                centerY = centerY - btnSize,
                buttonRadius = btnSize / 2 - 4,
                direction = Direction.UP,
                isPressed = currentDirection == Direction.UP
            )

            // Down button
            drawArrowButton(
                centerX = centerX,
                centerY = centerY + btnSize,
                buttonRadius = btnSize / 2 - 4,
                direction = Direction.DOWN,
                isPressed = currentDirection == Direction.DOWN
            )

            // Left button
            drawArrowButton(
                centerX = centerX - btnSize,
                centerY = centerY,
                buttonRadius = btnSize / 2 - 4,
                direction = Direction.LEFT,
                isPressed = currentDirection == Direction.LEFT
            )

            // Right button
            drawArrowButton(
                centerX = centerX + btnSize,
                centerY = centerY,
                buttonRadius = btnSize / 2 - 4,
                direction = Direction.RIGHT,
                isPressed = currentDirection == Direction.RIGHT
            )

            // Center circle (decorative)
            drawCircle(
                color = Color.Gray.copy(alpha = 0.3f),
                radius = btnSize * 0.3f,
                center = Offset(centerX, centerY)
            )
        }
    }
}

private fun DrawScope.drawArrowButton(
    centerX: Float,
    centerY: Float,
    buttonRadius: Float,
    direction: Direction,
    isPressed: Boolean
) {
    // Button shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = buttonRadius,
        center = Offset(centerX + 3, centerY + 3)
    )

    // Button background
    val bgColor = if (isPressed) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.4f)
    drawCircle(
        color = bgColor,
        radius = buttonRadius,
        center = Offset(centerX, centerY)
    )

    // Button border
    drawCircle(
        color = Color.White.copy(alpha = 0.8f),
        radius = buttonRadius,
        center = Offset(centerX, centerY),
        style = Stroke(width = 3f)
    )

    // Arrow
    val arrowColor = if (isPressed) Color.Black else Color.DarkGray
    drawArrow(centerX, centerY, buttonRadius * 0.5f, direction, arrowColor)
}

private fun DrawScope.drawArrow(
    centerX: Float,
    centerY: Float,
    arrowSize: Float,
    direction: Direction,
    color: Color
) {
    val path = Path().apply {
        when (direction) {
            Direction.UP -> {
                moveTo(centerX, centerY - arrowSize)
                lineTo(centerX - arrowSize * 0.7f, centerY + arrowSize * 0.4f)
                lineTo(centerX + arrowSize * 0.7f, centerY + arrowSize * 0.4f)
                close()
            }
            Direction.DOWN -> {
                moveTo(centerX, centerY + arrowSize)
                lineTo(centerX - arrowSize * 0.7f, centerY - arrowSize * 0.4f)
                lineTo(centerX + arrowSize * 0.7f, centerY - arrowSize * 0.4f)
                close()
            }
            Direction.LEFT -> {
                moveTo(centerX - arrowSize, centerY)
                lineTo(centerX + arrowSize * 0.4f, centerY - arrowSize * 0.7f)
                lineTo(centerX + arrowSize * 0.4f, centerY + arrowSize * 0.7f)
                close()
            }
            Direction.RIGHT -> {
                moveTo(centerX + arrowSize, centerY)
                lineTo(centerX - arrowSize * 0.4f, centerY - arrowSize * 0.7f)
                lineTo(centerX - arrowSize * 0.4f, centerY + arrowSize * 0.7f)
                close()
            }
        }
    }

    drawPath(
        path = path,
        color = color,
        style = Fill
    )
}
