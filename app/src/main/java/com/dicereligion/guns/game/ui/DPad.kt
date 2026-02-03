package com.dicereligion.guns.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.dicereligion.guns.game.Direction
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

@Composable
fun DPad(
    modifier: Modifier = Modifier,
    onDirectionChange: (Direction?) -> Unit
) {
    var currentDirection by remember { mutableStateOf<Direction?>(null) }
    var touchPosition by remember { mutableStateOf<Offset?>(null) }

    val dpadSize = 180.dp
    val dpadSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { dpadSize.toPx() }

    Canvas(
        modifier = modifier
            .size(dpadSize)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        touchPosition = offset
                        val dir = calculateDirection(offset, dpadSizePx)
                        currentDirection = dir
                        onDirectionChange(dir)
                    },
                    onDrag = { change, _ ->
                        touchPosition = change.position
                        val dir = calculateDirection(change.position, dpadSizePx)
                        if (dir != currentDirection) {
                            currentDirection = dir
                            onDirectionChange(dir)
                        }
                    },
                    onDragEnd = {
                        touchPosition = null
                        currentDirection = null
                        onDirectionChange(null)
                    },
                    onDragCancel = {
                        touchPosition = null
                        currentDirection = null
                        onDirectionChange(null)
                    }
                )
            }
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val buttonSize = size.width / 3

        // Background circle
        drawCircle(
            color = Color.Black.copy(alpha = 0.3f),
            radius = size.width / 2,
            center = Offset(centerX, centerY)
        )

        // Up button
        drawDpadButton(
            centerX = centerX,
            centerY = centerY - buttonSize,
            buttonSize = buttonSize,
            isPressed = currentDirection == Direction.UP,
            direction = Direction.UP
        )

        // Down button
        drawDpadButton(
            centerX = centerX,
            centerY = centerY + buttonSize,
            buttonSize = buttonSize,
            isPressed = currentDirection == Direction.DOWN,
            direction = Direction.DOWN
        )

        // Left button
        drawDpadButton(
            centerX = centerX - buttonSize,
            centerY = centerY,
            buttonSize = buttonSize,
            isPressed = currentDirection == Direction.LEFT,
            direction = Direction.LEFT
        )

        // Right button
        drawDpadButton(
            centerX = centerX + buttonSize,
            centerY = centerY,
            buttonSize = buttonSize,
            isPressed = currentDirection == Direction.RIGHT,
            direction = Direction.RIGHT
        )

        // Center circle
        drawCircle(
            color = Color.Gray.copy(alpha = 0.5f),
            radius = buttonSize / 2,
            center = Offset(centerX, centerY)
        )
    }
}

private fun calculateDirection(position: Offset, size: Float): Direction? {
    val centerX = size / 2
    val centerY = size / 2

    val dx = position.x - centerX
    val dy = position.y - centerY
    val distance = sqrt(dx * dx + dy * dy)

    // Dead zone in center
    if (distance < size / 6) return null

    // Calculate angle
    val angle = atan2(dy.toDouble(), dx.toDouble())
    val degrees = Math.toDegrees(angle)

    return when {
        degrees >= -45 && degrees < 45 -> Direction.RIGHT
        degrees >= 45 && degrees < 135 -> Direction.DOWN
        degrees >= -135 && degrees < -45 -> Direction.UP
        else -> Direction.LEFT
    }
}

private fun DrawScope.drawDpadButton(
    centerX: Float,
    centerY: Float,
    buttonSize: Float,
    isPressed: Boolean,
    direction: Direction
) {
    val color = if (isPressed) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.4f)
    val arrowColor = if (isPressed) Color.Black else Color.DarkGray

    // Button background
    drawCircle(
        color = color,
        radius = buttonSize / 2.2f,
        center = Offset(centerX, centerY)
    )

    // Arrow
    val arrowSize = buttonSize / 4
    val path = Path().apply {
        when (direction) {
            Direction.UP -> {
                moveTo(centerX, centerY - arrowSize)
                lineTo(centerX - arrowSize, centerY + arrowSize / 2)
                lineTo(centerX + arrowSize, centerY + arrowSize / 2)
                close()
            }
            Direction.DOWN -> {
                moveTo(centerX, centerY + arrowSize)
                lineTo(centerX - arrowSize, centerY - arrowSize / 2)
                lineTo(centerX + arrowSize, centerY - arrowSize / 2)
                close()
            }
            Direction.LEFT -> {
                moveTo(centerX - arrowSize, centerY)
                lineTo(centerX + arrowSize / 2, centerY - arrowSize)
                lineTo(centerX + arrowSize / 2, centerY + arrowSize)
                close()
            }
            Direction.RIGHT -> {
                moveTo(centerX + arrowSize, centerY)
                lineTo(centerX - arrowSize / 2, centerY - arrowSize)
                lineTo(centerX - arrowSize / 2, centerY + arrowSize)
                close()
            }
        }
    }

    drawPath(
        path = path,
        color = arrowColor,
        style = Fill
    )
}
