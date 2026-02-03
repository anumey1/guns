package com.dicereligion.guns.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.dicereligion.guns.game.ui.*
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    modifier: Modifier = Modifier
) {
    val gameState = remember { GameState() }
    val gameEngine = remember { GameEngine(gameState) }

    var aoeChargeProgress by remember { mutableStateOf(0f) }
    var showSettings by remember { mutableStateOf(false) }

    // Game loop
    LaunchedEffect(Unit) {
        while (true) {
            if (!gameState.isGameOver && !gameState.isPaused) {
                gameEngine.update()
                aoeChargeProgress = gameEngine.getAoeChargeProgress()
            }
            delay(16) // ~60 FPS
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF2C2C2C))
            .onSizeChanged { size ->
                gameState.screenWidth = size.width.toFloat()
                gameState.screenHeight = size.height.toFloat()
                if (gameState.player.x == 0f && gameState.player.y == 0f) {
                    gameState.reset()
                }
            }
    ) {
        // Game canvas with drag gesture for grenade cursor
        GameCanvas(
            gameState = gameState,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(gameState.isGrenadeModeActive) {
                    if (gameState.isGrenadeModeActive) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                // Convert screen drag to world position
                                val worldPos = gameState.screenToWorld(change.position.x, change.position.y)
                                gameEngine.setGrenadeCursorPosition(worldPos.x, worldPos.y)
                            }
                        )
                    }
                }
        )

        // HUD
        GameHUD(
            hp = gameState.player.hp,
            maxHp = gameState.player.maxHp,
            shield = gameState.player.shield,
            maxShield = gameState.player.maxShield,
            bullets = gameState.player.bullets,
            score = gameState.score,
            onSettingsClick = {
                showSettings = true
                gameState.isPaused = true
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Controls
        if (!gameState.isGameOver) {
            // Arrow Buttons (replaced D-Pad)
            ArrowButtons(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                onDirectionPress = { direction ->
                    gameEngine.setDirectionPressed(direction)
                },
                onDirectionRelease = { direction ->
                    gameEngine.setDirectionReleased(direction)
                },
                onDoubleTap = { direction ->
                    gameEngine.performDash(direction)
                }
            )

            // Action buttons with new layout
            ActionButtonsWithLabels(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                aoeChargeProgress = aoeChargeProgress,
                isGrenadeModeActive = gameState.isGrenadeModeActive,
                onAButtonPressed = { pressed ->
                    gameEngine.setAButtonPressed(pressed)
                },
                onBButtonPressed = { pressed ->
                    gameEngine.setBButtonPressed(pressed)
                },
                onCButtonPressed = { pressed ->
                    gameEngine.setCButtonPressed(pressed)
                }
            )
        }

        // Settings overlay
        if (showSettings) {
            SettingsScreen(
                settings = gameState.settings,
                onSettingsChange = { newSettings ->
                    gameState.settings = newSettings
                },
                onDismiss = {
                    showSettings = false
                    gameState.isPaused = false
                }
            )
        }

        // Game Over overlay
        if (gameState.isGameOver) {
            GameOverOverlay(
                score = gameState.score,
                onRestart = { gameState.reset() }
            )
        }
    }
}

@Composable
private fun GameCanvas(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cameraX = gameState.cameraX
        val cameraY = gameState.cameraY

        // Draw floor/background pattern (with camera offset)
        drawFloorPattern(cameraX, cameraY, gameState.mapWidth, gameState.mapHeight)

        // Draw map tiles (walls and rocks)
        for (tile in gameState.mapTiles) {
            if (isTileVisible(tile, cameraX, cameraY, size.width, size.height)) {
                drawMapTile(tile, cameraX, cameraY)
            }
        }

        // Draw chests
        for (chest in gameState.chests) {
            if (!chest.isOpened) {
                drawChest(chest, cameraX, cameraY)
            }
        }

        // Draw loot drops
        for (loot in gameState.lootDrops) {
            drawLoot(loot, cameraX, cameraY)
        }

        // Draw shield drops
        for (shield in gameState.shieldDrops) {
            drawShieldDrop(shield, cameraX, cameraY)
        }

        // Draw player
        drawPlayer(gameState.player, cameraX, cameraY)

        // Draw AOE charging indicator
        if (gameState.isAoeCharging) {
            drawAoeChargingIndicator(gameState.player, gameState.settings.getAoeRadiusUnits(), cameraX, cameraY)
        }

        // Draw player bullets
        for (bullet in gameState.bullets) {
            drawBullet(bullet, cameraX, cameraY)
        }

        // Draw grenades
        for (grenade in gameState.grenades) {
            drawGrenade(grenade, cameraX, cameraY)
        }

        // Draw ghosts
        for (ghost in gameState.ghosts) {
            drawGhost(ghost, cameraX, cameraY)
        }

        // Draw ghost projectiles
        for (projectile in gameState.ghostProjectiles) {
            drawGhostProjectile(projectile, cameraX, cameraY)
        }

        // Draw grenade cursor if active
        if (gameState.isGrenadeModeActive) {
            drawGrenadeCursor(
                gameState.grenadeCursorX,
                gameState.grenadeCursorY,
                gameState.settings.getGrenadeRadiusUnits(),
                cameraX,
                cameraY
            )
        }
    }
}

private fun isTileVisible(tile: MapTile, cameraX: Float, cameraY: Float, screenWidth: Float, screenHeight: Float): Boolean {
    val screenX = tile.x - cameraX
    val screenY = tile.y - cameraY
    return screenX + tile.width > 0 && screenX < screenWidth &&
           screenY + tile.height > 0 && screenY < screenHeight
}

private fun DrawScope.drawFloorPattern(cameraX: Float, cameraY: Float, mapWidth: Float, mapHeight: Float) {
    val gridSize = 80f

    // Calculate visible range
    val startCol = ((cameraX / gridSize).toInt() - 1).coerceAtLeast(0)
    val startRow = ((cameraY / gridSize).toInt() - 1).coerceAtLeast(0)
    val endCol = ((cameraX + size.width) / gridSize).toInt() + 1
    val endRow = ((cameraY + size.height) / gridSize).toInt() + 1

    for (row in startRow..endRow) {
        for (col in startCol..endCol) {
            val worldX = col * gridSize
            val worldY = row * gridSize

            if (worldX >= mapWidth || worldY >= mapHeight) continue

            val screenX = worldX - cameraX
            val screenY = worldY - cameraY

            val isEven = (row + col) % 2 == 0
            drawRect(
                color = if (isEven) Color(0xFF3A3A3A) else Color(0xFF2E2E2E),
                topLeft = Offset(screenX, screenY),
                size = Size(gridSize, gridSize)
            )
        }
    }
}

private fun DrawScope.drawMapTile(tile: MapTile, cameraX: Float, cameraY: Float) {
    val screenX = tile.x - cameraX
    val screenY = tile.y - cameraY

    when (tile.type) {
        TileType.WALL -> {
            // Solid wall - dark gray/black
            drawRect(
                color = Color(0xFF1A1A1A),
                topLeft = Offset(screenX, screenY),
                size = Size(tile.width, tile.height)
            )
            drawRect(
                color = Color(0xFF333333),
                topLeft = Offset(screenX, screenY),
                size = Size(tile.width, tile.height),
                style = Stroke(width = 2f)
            )
        }
        TileType.ROCK -> {
            if (tile.hp > 0) {
                // Destructible rock - brown
                drawRect(
                    color = Color(0xFF5D4037),
                    topLeft = Offset(screenX, screenY),
                    size = Size(tile.width, tile.height)
                )
                drawRect(
                    color = Color(0xFF3E2723),
                    topLeft = Offset(screenX, screenY),
                    size = Size(tile.width, tile.height),
                    style = Stroke(width = 3f)
                )
                // Crack indicators based on HP
                val hpPercent = tile.hp.toFloat() / 20f
                if (hpPercent < 0.5f) {
                    // Draw cracks
                    drawLine(
                        color = Color(0xFF3E2723),
                        start = Offset(screenX + 10, screenY + 10),
                        end = Offset(screenX + tile.width - 10, screenY + tile.height - 10),
                        strokeWidth = 2f
                    )
                }
                if (hpPercent < 0.25f) {
                    drawLine(
                        color = Color(0xFF3E2723),
                        start = Offset(screenX + tile.width - 10, screenY + 10),
                        end = Offset(screenX + 10, screenY + tile.height - 10),
                        strokeWidth = 2f
                    )
                }
            }
            // Don't draw destroyed rocks
        }
        TileType.FLOOR -> {
            // Floor tiles are handled by the floor pattern
        }
    }
}

private fun DrawScope.drawChest(chest: Chest, cameraX: Float, cameraY: Float) {
    val screenX = chest.x - cameraX
    val screenY = chest.y - cameraY

    // Chest glow
    drawCircle(
        color = Color(0xFFFFD700).copy(alpha = 0.3f),
        radius = chest.width,
        center = Offset(screenX + chest.width / 2, screenY + chest.height / 2)
    )

    // Chest body
    drawRect(
        color = Color(0xFF8B4513),
        topLeft = Offset(screenX, screenY),
        size = Size(chest.width, chest.height)
    )

    // Chest lid
    drawRect(
        color = Color(0xFFD4A574),
        topLeft = Offset(screenX, screenY),
        size = Size(chest.width, chest.height / 3)
    )

    // Chest lock/clasp
    drawCircle(
        color = Color(0xFFFFD700),
        radius = 6f,
        center = Offset(screenX + chest.width / 2, screenY + chest.height / 2)
    )

    // Border
    drawRect(
        color = Color(0xFF5D3A1A),
        topLeft = Offset(screenX, screenY),
        size = Size(chest.width, chest.height),
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawShieldDrop(shield: ShieldDrop, cameraX: Float, cameraY: Float) {
    val screenX = shield.x - cameraX
    val screenY = shield.y - cameraY

    // Shield glow
    drawCircle(
        color = Color.Cyan.copy(alpha = 0.3f),
        radius = shield.width,
        center = Offset(screenX + shield.width / 2, screenY + shield.height / 2)
    )

    // Shield icon (diamond shape)
    val centerX = screenX + shield.width / 2
    val centerY = screenY + shield.height / 2
    val shieldPath = androidx.compose.ui.graphics.Path().apply {
        moveTo(centerX, centerY - shield.height / 2 + 4)
        lineTo(centerX + shield.width / 2 - 4, centerY)
        lineTo(centerX, centerY + shield.height / 2 - 4)
        lineTo(centerX - shield.width / 2 + 4, centerY)
        close()
    }

    drawPath(
        path = shieldPath,
        color = Color(0xFF00BCD4)
    )
    drawPath(
        path = shieldPath,
        color = Color.Cyan,
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawGrenade(grenade: Grenade, cameraX: Float, cameraY: Float) {
    val screenX = grenade.x - cameraX
    val screenY = grenade.y - cameraY

    // Grenade shadow on ground (gets larger as grenade is higher)
    val shadowScale = 1f + grenade.progress * (1f - grenade.progress) * 2f
    drawOval(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(
            screenX + grenade.width / 2 - 8 * shadowScale,
            screenY + grenade.height + 4
        ),
        size = Size(16 * shadowScale, 8 * shadowScale)
    )

    // Grenade body
    drawCircle(
        color = Color(0xFF2E7D32),
        radius = grenade.width / 2,
        center = Offset(screenX + grenade.width / 2, screenY + grenade.height / 2)
    )

    // Grenade highlight
    drawCircle(
        color = Color(0xFF4CAF50),
        radius = grenade.width / 4,
        center = Offset(screenX + grenade.width / 2 - 4, screenY + grenade.height / 2 - 4)
    )
}

private fun DrawScope.drawGrenadeCursor(worldX: Float, worldY: Float, radius: Float, cameraX: Float, cameraY: Float) {
    val screenX = worldX - cameraX
    val screenY = worldY - cameraY

    // AOE radius preview circle
    drawCircle(
        color = Color.Red.copy(alpha = 0.2f),
        radius = radius,
        center = Offset(screenX, screenY)
    )
    drawCircle(
        color = Color.Red.copy(alpha = 0.5f),
        radius = radius,
        center = Offset(screenX, screenY),
        style = Stroke(width = 3f)
    )

    // Crosshair
    val crosshairSize = 20f
    drawLine(
        color = Color.Red,
        start = Offset(screenX - crosshairSize, screenY),
        end = Offset(screenX + crosshairSize, screenY),
        strokeWidth = 3f
    )
    drawLine(
        color = Color.Red,
        start = Offset(screenX, screenY - crosshairSize),
        end = Offset(screenX, screenY + crosshairSize),
        strokeWidth = 3f
    )

    // Center dot
    drawCircle(
        color = Color.Red,
        radius = 5f,
        center = Offset(screenX, screenY)
    )
}

private fun DrawScope.drawAoeChargingIndicator(player: Player, radius: Float, cameraX: Float, cameraY: Float) {
    val screenX = player.centerX - cameraX
    val screenY = player.centerY - cameraY

    // Pulsing AOE radius preview
    drawCircle(
        color = Color.Yellow.copy(alpha = 0.15f),
        radius = radius,
        center = Offset(screenX, screenY)
    )
    drawCircle(
        color = Color.Yellow.copy(alpha = 0.4f),
        radius = radius,
        center = Offset(screenX, screenY),
        style = Stroke(width = 4f)
    )
}

private fun DrawScope.drawPlayer(player: Player, cameraX: Float, cameraY: Float) {
    val screenX = player.x - cameraX
    val screenY = player.y - cameraY

    // Player body
    drawRect(
        color = Color(0xFF2196F3), // Blue
        topLeft = Offset(screenX, screenY),
        size = Size(player.width, player.height)
    )

    // Player border
    drawRect(
        color = Color(0xFF1565C0),
        topLeft = Offset(screenX, screenY),
        size = Size(player.width, player.height),
        style = Stroke(width = 4f)
    )

    // Direction indicator (eyes/front)
    val indicatorSize = 12f
    val (eyeX, eyeY) = when (player.facing) {
        Direction.UP -> (screenX + player.width / 2 - indicatorSize / 2) to (screenY + 8f)
        Direction.DOWN -> (screenX + player.width / 2 - indicatorSize / 2) to (screenY + player.height - 20f)
        Direction.LEFT -> (screenX + 8f) to (screenY + player.height / 2 - indicatorSize / 2)
        Direction.RIGHT -> (screenX + player.width - 20f) to (screenY + player.height / 2 - indicatorSize / 2)
    }

    drawCircle(
        color = Color.White,
        radius = indicatorSize / 2,
        center = Offset(eyeX + indicatorSize / 2, eyeY + indicatorSize / 2)
    )

    // Running indicator (glow effect)
    if (player.isRunning) {
        drawRect(
            color = Color.Cyan.copy(alpha = 0.3f),
            topLeft = Offset(screenX - 4f, screenY - 4f),
            size = Size(player.width + 8f, player.height + 8f)
        )
    }

    // Shield indicator
    if (player.shield > 0) {
        drawRect(
            color = Color.Cyan.copy(alpha = 0.4f),
            topLeft = Offset(screenX - 2f, screenY - 2f),
            size = Size(player.width + 4f, player.height + 4f),
            style = Stroke(width = 3f)
        )
    }
}

private fun DrawScope.drawBullet(bullet: Bullet, cameraX: Float, cameraY: Float) {
    val screenX = bullet.x - cameraX
    val screenY = bullet.y - cameraY

    val color = if (bullet.isCharged) Color(0xFFFFEB3B) else Color(0xFFFF9800) // Yellow or Orange

    // Bullet glow (for charged)
    if (bullet.isCharged) {
        drawCircle(
            color = Color.Yellow.copy(alpha = 0.5f),
            radius = bullet.width,
            center = Offset(screenX + bullet.width / 2, screenY + bullet.height / 2)
        )
    }

    // Bullet body
    drawCircle(
        color = color,
        radius = bullet.width / 2,
        center = Offset(screenX + bullet.width / 2, screenY + bullet.height / 2)
    )

    // Bullet highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.7f),
        radius = bullet.width / 4,
        center = Offset(screenX + bullet.width / 2 - 2f, screenY + bullet.height / 2 - 2f)
    )
}

private fun DrawScope.drawGhost(ghost: Ghost, cameraX: Float, cameraY: Float) {
    val screenX = ghost.x - cameraX
    val screenY = ghost.y - cameraY

    val (bodyColor, borderColor) = when (ghost.type) {
        GhostType.RANGED -> Color(0xFF9C27B0) to Color(0xFF6A1B9A) // Purple
        GhostType.MELEE -> Color(0xFFF44336) to Color(0xFFC62828) // Red
        GhostType.BOSS -> Color(0xFF212121) to Color(0xFF000000) // Dark/Black
    }

    // Ghost shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(screenX + 8f, screenY + ghost.height - 12f),
        size = Size(ghost.width - 16f, 16f)
    )

    // Ghost body (oval shape for ghost-like appearance)
    drawOval(
        color = bodyColor,
        topLeft = Offset(screenX, screenY),
        size = Size(ghost.width, ghost.height)
    )

    // Ghost border
    drawOval(
        color = borderColor,
        topLeft = Offset(screenX, screenY),
        size = Size(ghost.width, ghost.height),
        style = Stroke(width = 3f)
    )

    // Ghost eyes
    val eyeOffsetY = ghost.height * 0.3f
    val eyeSpacing = ghost.width * 0.2f
    val eyeSize = ghost.width * 0.12f
    val centerX = screenX + ghost.width / 2

    // Left eye
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = Offset(centerX - eyeSpacing, screenY + eyeOffsetY)
    )
    drawCircle(
        color = Color.Black,
        radius = eyeSize / 2,
        center = Offset(centerX - eyeSpacing, screenY + eyeOffsetY)
    )

    // Right eye
    drawCircle(
        color = Color.White,
        radius = eyeSize,
        center = Offset(centerX + eyeSpacing, screenY + eyeOffsetY)
    )
    drawCircle(
        color = Color.Black,
        radius = eyeSize / 2,
        center = Offset(centerX + eyeSpacing, screenY + eyeOffsetY)
    )

    // Boss glow effect
    if (ghost.type == GhostType.BOSS) {
        drawOval(
            color = Color.Red.copy(alpha = 0.2f),
            topLeft = Offset(screenX - 8f, screenY - 8f),
            size = Size(ghost.width + 16f, ghost.height + 16f)
        )
    }

    // HP bar above ghost
    drawGhostHealthBar(ghost, screenX, screenY)
}

private fun DrawScope.drawGhostHealthBar(ghost: Ghost, screenX: Float, screenY: Float) {
    val barWidth = ghost.width * 0.8f
    val barHeight = 8f
    val barX = screenX + ghost.width / 2 - barWidth / 2
    val barY = screenY - 16f

    val hpPercentage = ghost.hp.toFloat() / ghost.maxHp.toFloat()
    val barColor = when {
        hpPercentage > 0.6f -> Color(0xFF4CAF50) // Green
        hpPercentage > 0.3f -> Color(0xFFFFEB3B) // Yellow
        else -> Color(0xFFF44336) // Red
    }

    // Background
    drawRect(
        color = Color.DarkGray,
        topLeft = Offset(barX, barY),
        size = Size(barWidth, barHeight)
    )

    // HP fill
    drawRect(
        color = barColor,
        topLeft = Offset(barX, barY),
        size = Size(barWidth * hpPercentage, barHeight)
    )

    // Border
    drawRect(
        color = Color.Black,
        topLeft = Offset(barX, barY),
        size = Size(barWidth, barHeight),
        style = Stroke(width = 1f)
    )
}

private fun DrawScope.drawGhostProjectile(projectile: GhostProjectile, cameraX: Float, cameraY: Float) {
    val screenX = projectile.x - cameraX
    val screenY = projectile.y - cameraY

    // Projectile glow
    drawCircle(
        color = Color.Red.copy(alpha = 0.4f),
        radius = projectile.width,
        center = Offset(screenX + projectile.width / 2, screenY + projectile.height / 2)
    )

    // Projectile body
    drawCircle(
        color = Color(0xFFE91E63), // Pink/magenta
        radius = projectile.width / 2,
        center = Offset(screenX + projectile.width / 2, screenY + projectile.height / 2)
    )

    // Inner highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = projectile.width / 4,
        center = Offset(screenX + projectile.width / 2 - 2f, screenY + projectile.height / 2 - 2f)
    )
}

private fun DrawScope.drawLoot(loot: LootDrop, cameraX: Float, cameraY: Float) {
    val screenX = loot.x - cameraX
    val screenY = loot.y - cameraY

    // Loot glow
    drawCircle(
        color = Color.Yellow.copy(alpha = 0.3f),
        radius = loot.width,
        center = Offset(screenX + loot.width / 2, screenY + loot.height / 2)
    )

    // Loot box
    drawRect(
        color = Color(0xFFFFD700), // Gold
        topLeft = Offset(screenX, screenY),
        size = Size(loot.width, loot.height)
    )

    // Loot border
    drawRect(
        color = Color(0xFFFF8C00), // Dark orange
        topLeft = Offset(screenX, screenY),
        size = Size(loot.width, loot.height),
        style = Stroke(width = 2f)
    )

    // Bullet icon representation
    drawCircle(
        color = Color(0xFF8B4513), // Brown
        radius = 6f,
        center = Offset(screenX + loot.width / 2, screenY + loot.height / 2)
    )
}
