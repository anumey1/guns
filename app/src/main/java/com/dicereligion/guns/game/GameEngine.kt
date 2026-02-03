package com.dicereligion.guns.game

import kotlin.math.sqrt
import kotlin.random.Random

class GameEngine(private val state: GameState) {

    companion object {
        const val AOE_CHARGE_TIME_MS = 1500L
        const val SPAWN_INTERVAL_MS = 5000L
        const val MELEE_ATTACK_RANGE = 70f
        const val WANDER_INTERVAL_MS = 3000L
        const val GRENADE_TRAVEL_TIME = 20  // frames
    }

    private var activeDirection: Direction? = null
    private var isAButtonPressed = false  // Grenade
    private var isBButtonPressed = false  // Run
    private var isCButtonPressed = false  // Charged shot / AOE
    private var cButtonPressTime = 0L
    private var hasFiredChargedShot = false

    fun setDirectionPressed(direction: Direction) {
        activeDirection = direction
        state.player = state.player.copy(facing = direction)
    }

    fun setDirectionReleased(direction: Direction) {
        if (activeDirection == direction) {
            activeDirection = null
        }
    }

    fun performDash(direction: Direction) {
        if (isBButtonPressed) {
            // Teleport mode (B held + double-tap)
            performTeleport(direction)
        } else {
            // Normal dash
            performNormalDash(direction)
        }
    }

    private fun performNormalDash(direction: Direction) {
        val dashDistance = state.settings.getDashDistance()
        val player = state.player
        var newX = player.x
        var newY = player.y

        // Calculate target position
        when (direction) {
            Direction.UP -> newY -= dashDistance
            Direction.DOWN -> newY += dashDistance
            Direction.LEFT -> newX -= dashDistance
            Direction.RIGHT -> newX += dashDistance
        }

        // Check for obstacles along the path and break rocks
        val stepSize = 64f
        val steps = (dashDistance / stepSize).toInt()
        var finalX = player.x
        var finalY = player.y

        for (i in 1..steps) {
            val checkX = when (direction) {
                Direction.LEFT -> player.x - i * stepSize
                Direction.RIGHT -> player.x + i * stepSize
                else -> player.x
            }
            val checkY = when (direction) {
                Direction.UP -> player.y - i * stepSize
                Direction.DOWN -> player.y + i * stepSize
                else -> player.y
            }

            val tile = getTileAt(checkX + player.width / 2, checkY + player.height / 2)
            if (tile != null) {
                when (tile.type) {
                    TileType.WALL -> break  // Stop at wall
                    TileType.ROCK -> {
                        // Break the rock and stop
                        damageRock(tile, 999)  // Instant destroy
                        finalX = checkX
                        finalY = checkY
                        break
                    }
                    TileType.FLOOR -> {
                        finalX = checkX
                        finalY = checkY
                    }
                }
            } else {
                finalX = checkX
                finalY = checkY
            }
        }

        // Clamp to map bounds
        finalX = finalX.coerceIn(0f, state.mapWidth - player.width)
        finalY = finalY.coerceIn(0f, state.mapHeight - player.height)

        state.player = player.copy(x = finalX, y = finalY, facing = direction)
        state.updateCamera()
    }

    private fun performTeleport(direction: Direction) {
        val teleportDistance = state.settings.getTeleportDistance()
        val player = state.player
        var newX = player.x
        var newY = player.y

        // Teleport goes through obstacles
        when (direction) {
            Direction.UP -> newY -= teleportDistance
            Direction.DOWN -> newY += teleportDistance
            Direction.LEFT -> newX -= teleportDistance
            Direction.RIGHT -> newX += teleportDistance
        }

        // Only check if final destination is valid (not inside a wall)
        val destTile = getTileAt(newX + player.width / 2, newY + player.height / 2)
        if (destTile != null && destTile.type == TileType.WALL) {
            // Can't teleport into a wall, find nearest valid spot
            val stepSize = 64f
            val steps = (teleportDistance / stepSize).toInt()
            for (i in steps downTo 1) {
                val checkX = when (direction) {
                    Direction.LEFT -> player.x - i * stepSize
                    Direction.RIGHT -> player.x + i * stepSize
                    else -> player.x
                }
                val checkY = when (direction) {
                    Direction.UP -> player.y - i * stepSize
                    Direction.DOWN -> player.y + i * stepSize
                    else -> player.y
                }
                val checkTile = getTileAt(checkX + player.width / 2, checkY + player.height / 2)
                if (checkTile == null || checkTile.type != TileType.WALL) {
                    newX = checkX
                    newY = checkY
                    break
                }
            }
        }

        // Clamp to map bounds
        newX = newX.coerceIn(0f, state.mapWidth - player.width)
        newY = newY.coerceIn(0f, state.mapHeight - player.height)

        state.player = player.copy(x = newX, y = newY, facing = direction)
        state.updateCamera()
    }

    fun setAButtonPressed(pressed: Boolean) {
        if (pressed && !isAButtonPressed) {
            // Start grenade mode
            state.isGrenadeModeActive = true
            state.grenadeCursorX = state.player.centerX
            state.grenadeCursorY = state.player.centerY
        } else if (!pressed && isAButtonPressed) {
            // Release - lob grenade
            if (state.isGrenadeModeActive) {
                lobGrenade()
            }
            state.isGrenadeModeActive = false
        }
        isAButtonPressed = pressed
    }

    fun setBButtonPressed(pressed: Boolean) {
        isBButtonPressed = pressed
        state.player = state.player.copy(isRunning = pressed)
    }

    fun setCButtonPressed(pressed: Boolean) {
        if (pressed && !isCButtonPressed) {
            // Button just pressed - start AOE charge
            cButtonPressTime = System.currentTimeMillis()
            hasFiredChargedShot = false
            state.isAoeCharging = true
            state.aoeChargeStartTime = cButtonPressTime
        } else if (!pressed && isCButtonPressed) {
            // Button just released
            val holdDuration = System.currentTimeMillis() - cButtonPressTime
            if (holdDuration >= AOE_CHARGE_TIME_MS) {
                performAoeAttack()
            } else if (!hasFiredChargedShot) {
                fireChargedShot()
            }
            state.isAoeCharging = false
        }
        isCButtonPressed = pressed
    }

    fun moveGrenadeCursor(dx: Float, dy: Float) {
        if (!state.isGrenadeModeActive) return
        state.grenadeCursorX = (state.grenadeCursorX + dx).coerceIn(0f, state.mapWidth)
        state.grenadeCursorY = (state.grenadeCursorY + dy).coerceIn(0f, state.mapHeight)
    }

    fun setGrenadeCursorPosition(worldX: Float, worldY: Float) {
        if (!state.isGrenadeModeActive) return
        state.grenadeCursorX = worldX.coerceIn(0f, state.mapWidth)
        state.grenadeCursorY = worldY.coerceIn(0f, state.mapHeight)
    }

    fun getAoeChargeProgress(): Float {
        if (!state.isAoeCharging) return 0f
        val elapsed = System.currentTimeMillis() - state.aoeChargeStartTime
        return (elapsed.toFloat() / AOE_CHARGE_TIME_MS).coerceIn(0f, 1f)
    }

    private fun lobGrenade() {
        val player = state.player
        val grenade = Grenade(
            x = player.centerX,
            y = player.centerY,
            startX = player.centerX,
            startY = player.centerY,
            targetX = state.grenadeCursorX,
            targetY = state.grenadeCursorY,
            radius = state.settings.getGrenadeRadiusUnits(),
            damage = state.settings.grenadeDamage
        )
        state.grenades = state.grenades + grenade
    }

    private fun fireChargedShot() {
        if (state.player.bullets <= 0) return

        val player = state.player
        val bulletX = player.centerX - 12f
        val bulletY = player.centerY - 12f

        val bullet = Bullet(
            x = bulletX,
            y = bulletY,
            direction = player.facing,
            isCharged = true,
            damage = state.settings.chargedShotDamage
        )

        state.bullets = state.bullets + bullet
        state.player = state.player.copy(bullets = state.player.bullets - 1)
        hasFiredChargedShot = true
    }

    private fun performAoeAttack() {
        val player = state.player
        val radius = state.settings.getAoeRadiusUnits()
        val damage = state.settings.aoeAttackDamage

        // Damage all ghosts in radius
        state.ghosts = state.ghosts.map { ghost ->
            val dx = ghost.centerX - player.centerX
            val dy = ghost.centerY - player.centerY
            val distance = sqrt(dx * dx + dy * dy)

            if (distance <= radius) {
                val newHp = ghost.hp - damage
                if (newHp <= 0) {
                    state.score += when (ghost.type) {
                        GhostType.RANGED -> 100
                        GhostType.MELEE -> 100
                        GhostType.BOSS -> 300
                    }
                    spawnLoot(ghost.centerX, ghost.centerY, ghost.type)
                    ghost.copy(hp = 0, isActive = false)
                } else {
                    ghost.copy(hp = newHp)
                }
            } else {
                ghost
            }
        }.filter { it.isActive }

        // Damage all rocks in radius
        state.mapTiles = state.mapTiles.map { tile ->
            if (tile.type == TileType.ROCK) {
                val dx = tile.centerX - player.centerX
                val dy = tile.centerY - player.centerY
                val distance = sqrt(dx * dx + dy * dy)
                if (distance <= radius) {
                    tile.copy(hp = (tile.hp - damage).coerceAtLeast(0))
                } else {
                    tile
                }
            } else {
                tile
            }
        }
    }

    fun update() {
        if (state.isGameOver || state.isPaused) return

        updatePlayer()
        updateBullets()
        updateGrenades()
        updateGhosts()
        updateGhostProjectiles()
        checkCollisions()
        checkLootPickup()
        checkChestInteraction()
        spawnGhosts()
        spawnChests()
        state.updateCamera()

        if (state.player.hp <= 0) {
            state.isGameOver = true
        }
    }

    private fun updatePlayer() {
        val player = state.player
        var newX = player.x
        var newY = player.y

        activeDirection?.let { dir ->
            when (dir) {
                Direction.UP -> newY -= player.speed
                Direction.DOWN -> newY += player.speed
                Direction.LEFT -> newX -= player.speed
                Direction.RIGHT -> newX += player.speed
            }
        }

        // Check collision with obstacles
        if (!canMoveTo(newX, player.y, player.width, player.height)) {
            newX = player.x
        }
        if (!canMoveTo(player.x, newY, player.width, player.height)) {
            newY = player.y
        }
        // Check diagonal
        if (newX != player.x && newY != player.y) {
            if (!canMoveTo(newX, newY, player.width, player.height)) {
                // Try just X or just Y
                if (canMoveTo(newX, player.y, player.width, player.height)) {
                    newY = player.y
                } else if (canMoveTo(player.x, newY, player.width, player.height)) {
                    newX = player.x
                } else {
                    newX = player.x
                    newY = player.y
                }
            }
        }

        // Keep player within map bounds
        newX = newX.coerceIn(0f, state.mapWidth - player.width)
        newY = newY.coerceIn(0f, state.mapHeight - player.height)

        if (newX != player.x || newY != player.y) {
            state.player = player.copy(x = newX, y = newY)
        }
    }

    private fun canMoveTo(x: Float, y: Float, width: Float, height: Float): Boolean {
        // Check all four corners
        val corners = listOf(
            x to y,
            x + width to y,
            x to y + height,
            x + width to y + height
        )

        for ((cx, cy) in corners) {
            val tile = getTileAt(cx, cy)
            if (tile != null && !tile.isPassable) {
                return false
            }
        }
        return true
    }

    private fun getTileAt(x: Float, y: Float): MapTile? {
        return state.mapTiles.find { tile ->
            x >= tile.x && x < tile.x + tile.width &&
            y >= tile.y && y < tile.y + tile.height
        }
    }

    private fun damageRock(tile: MapTile, damage: Int) {
        state.mapTiles = state.mapTiles.map { t ->
            if (t === tile && t.type == TileType.ROCK) {
                t.copy(hp = (t.hp - damage).coerceAtLeast(0))
            } else {
                t
            }
        }
    }

    private fun updateBullets() {
        val remainingBullets = mutableListOf<Bullet>()

        for (bullet in state.bullets) {
            bullet.update()

            // Check if bullet hit a wall or rock
            val tile = getTileAt(bullet.centerX, bullet.centerY)
            if (tile != null && !tile.isPassable) {
                if (tile.type == TileType.ROCK) {
                    damageRock(tile, bullet.damage)
                }
                continue  // Bullet destroyed
            }

            // Remove bullets that are off map
            if (bullet.x < -50 || bullet.x > state.mapWidth + 50 ||
                bullet.y < -50 || bullet.y > state.mapHeight + 50) {
                continue
            }

            remainingBullets.add(bullet)
        }

        state.bullets = remainingBullets
    }

    private fun updateGrenades() {
        val remainingGrenades = mutableListOf<Grenade>()

        for (grenade in state.grenades) {
            val readyToExplode = grenade.update()

            if (readyToExplode) {
                // Explode grenade
                explodeGrenade(grenade)
            } else if (!grenade.isExploded) {
                remainingGrenades.add(grenade)
            }
        }

        state.grenades = remainingGrenades
    }

    private fun explodeGrenade(grenade: Grenade) {
        val radius = grenade.radius
        val damage = grenade.damage

        // Damage all ghosts in radius
        state.ghosts = state.ghosts.map { ghost ->
            val dx = ghost.centerX - grenade.targetX
            val dy = ghost.centerY - grenade.targetY
            val distance = sqrt(dx * dx + dy * dy)

            if (distance <= radius) {
                val newHp = ghost.hp - damage
                if (newHp <= 0) {
                    state.score += when (ghost.type) {
                        GhostType.RANGED -> 100
                        GhostType.MELEE -> 100
                        GhostType.BOSS -> 300
                    }
                    spawnLoot(ghost.centerX, ghost.centerY, ghost.type)
                    ghost.copy(hp = 0, isActive = false)
                } else {
                    ghost.copy(hp = newHp)
                }
            } else {
                ghost
            }
        }.filter { it.isActive }

        // Damage all rocks in radius
        state.mapTiles = state.mapTiles.map { tile ->
            if (tile.type == TileType.ROCK) {
                val dx = tile.centerX - grenade.targetX
                val dy = tile.centerY - grenade.targetY
                val distance = sqrt(dx * dx + dy * dy)
                if (distance <= radius) {
                    tile.copy(hp = (tile.hp - damage).coerceAtLeast(0))
                } else {
                    tile
                }
            } else {
                tile
            }
        }
    }

    private fun updateGhosts() {
        val currentTime = System.currentTimeMillis()
        val player = state.player
        val detectionRange = state.settings.getDetectionRangeUnits()

        state.ghosts = state.ghosts.map { ghost ->
            if (!ghost.isActive) return@map ghost

            var newX = ghost.x
            var newY = ghost.y
            var newLastAttackTime = ghost.lastAttackTime
            var newWanderTargetX = ghost.wanderTargetX
            var newWanderTargetY = ghost.wanderTargetY
            var newLastWanderTime = ghost.lastWanderTime

            val dx = player.centerX - ghost.centerX
            val dy = player.centerY - ghost.centerY
            val distanceToPlayer = sqrt(dx * dx + dy * dy)
            val playerInRange = distanceToPlayer <= detectionRange

            when (ghost.behavior) {
                GhostBehavior.STATIONARY -> {
                    // Only attack when player in range, don't move
                    if (playerInRange && ghost.type != GhostType.MELEE) {
                        if (currentTime - ghost.lastAttackTime > ghost.attackCooldown) {
                            spawnGhostProjectile(ghost)
                            newLastAttackTime = currentTime
                        }
                    }
                }

                GhostBehavior.PATROL -> {
                    if (playerInRange) {
                        // Chase player when in range
                        if (distanceToPlayer > 0) {
                            val moveX = (dx / distanceToPlayer) * ghost.speed
                            val moveY = (dy / distanceToPlayer) * ghost.speed
                            val targetX = ghost.x + moveX
                            val targetY = ghost.y + moveY
                            if (canGhostMoveTo(targetX, ghost.y, ghost.width, ghost.height)) {
                                newX = targetX
                            }
                            if (canGhostMoveTo(ghost.x, targetY, ghost.width, ghost.height)) {
                                newY = targetY
                            }
                        }
                    } else {
                        // Random wandering
                        if (newWanderTargetX == null || newWanderTargetY == null ||
                            currentTime - newLastWanderTime > WANDER_INTERVAL_MS) {
                            // Pick new wander target
                            val wanderRadius = 128f
                            newWanderTargetX = ghost.x + Random.nextFloat() * wanderRadius * 2 - wanderRadius
                            newWanderTargetY = ghost.y + Random.nextFloat() * wanderRadius * 2 - wanderRadius
                            newWanderTargetX = newWanderTargetX.coerceIn(64f, state.mapWidth - 64f - ghost.width)
                            newWanderTargetY = newWanderTargetY.coerceIn(64f, state.mapHeight - 64f - ghost.height)
                            newLastWanderTime = currentTime
                        }

                        // Move toward wander target
                        val wanderDx = newWanderTargetX!! - ghost.x
                        val wanderDy = newWanderTargetY!! - ghost.y
                        val wanderDist = sqrt(wanderDx * wanderDx + wanderDy * wanderDy)
                        if (wanderDist > 5f) {
                            val moveX = (wanderDx / wanderDist) * ghost.speed * 0.5f  // Slower wander
                            val moveY = (wanderDy / wanderDist) * ghost.speed * 0.5f
                            val targetX = ghost.x + moveX
                            val targetY = ghost.y + moveY
                            if (canGhostMoveTo(targetX, ghost.y, ghost.width, ghost.height)) {
                                newX = targetX
                            }
                            if (canGhostMoveTo(ghost.x, targetY, ghost.width, ghost.height)) {
                                newY = targetY
                            }
                        }
                    }
                }

                GhostBehavior.RANGED_ONLY -> {
                    // Only shoot, never move toward player
                    if (playerInRange) {
                        // Keep distance
                        if (distanceToPlayer < 150f && distanceToPlayer > 0) {
                            // Move away
                            val moveX = -(dx / distanceToPlayer) * ghost.speed
                            val moveY = -(dy / distanceToPlayer) * ghost.speed
                            val targetX = ghost.x + moveX
                            val targetY = ghost.y + moveY
                            if (canGhostMoveTo(targetX, ghost.y, ghost.width, ghost.height)) {
                                newX = targetX
                            }
                            if (canGhostMoveTo(ghost.x, targetY, ghost.width, ghost.height)) {
                                newY = targetY
                            }
                        }

                        // Shoot at player
                        if (currentTime - ghost.lastAttackTime > ghost.attackCooldown) {
                            spawnGhostProjectile(ghost)
                            newLastAttackTime = currentTime
                        }
                    } else {
                        // Slow random wander when player not in range
                        if (newWanderTargetX == null || newWanderTargetY == null ||
                            currentTime - newLastWanderTime > WANDER_INTERVAL_MS * 2) {
                            val wanderRadius = 64f
                            newWanderTargetX = ghost.x + Random.nextFloat() * wanderRadius * 2 - wanderRadius
                            newWanderTargetY = ghost.y + Random.nextFloat() * wanderRadius * 2 - wanderRadius
                            newWanderTargetX = newWanderTargetX.coerceIn(64f, state.mapWidth - 64f - ghost.width)
                            newWanderTargetY = newWanderTargetY.coerceIn(64f, state.mapHeight - 64f - ghost.height)
                            newLastWanderTime = currentTime
                        }

                        val wanderDx = newWanderTargetX!! - ghost.x
                        val wanderDy = newWanderTargetY!! - ghost.y
                        val wanderDist = sqrt(wanderDx * wanderDx + wanderDy * wanderDy)
                        if (wanderDist > 5f) {
                            val moveX = (wanderDx / wanderDist) * ghost.speed * 0.3f
                            val moveY = (wanderDy / wanderDist) * ghost.speed * 0.3f
                            val targetX = ghost.x + moveX
                            val targetY = ghost.y + moveY
                            if (canGhostMoveTo(targetX, ghost.y, ghost.width, ghost.height)) {
                                newX = targetX
                            }
                            if (canGhostMoveTo(ghost.x, targetY, ghost.width, ghost.height)) {
                                newY = targetY
                            }
                        }
                    }
                }
            }

            // Boss special: also shoots when in range
            if (ghost.type == GhostType.BOSS && playerInRange && distanceToPlayer > 100f) {
                if (currentTime - ghost.lastAttackTime > ghost.attackCooldown) {
                    spawnGhostProjectile(ghost)
                    newLastAttackTime = currentTime
                }
            }

            // Clamp to map bounds
            newX = newX.coerceIn(64f, state.mapWidth - 64f - ghost.width)
            newY = newY.coerceIn(64f, state.mapHeight - 64f - ghost.height)

            ghost.copy(
                x = newX,
                y = newY,
                lastAttackTime = newLastAttackTime,
                wanderTargetX = newWanderTargetX,
                wanderTargetY = newWanderTargetY,
                lastWanderTime = newLastWanderTime
            )
        }
    }

    private fun canGhostMoveTo(x: Float, y: Float, width: Float, height: Float): Boolean {
        val corners = listOf(
            x to y,
            x + width to y,
            x to y + height,
            x + width to y + height
        )

        for ((cx, cy) in corners) {
            val tile = getTileAt(cx, cy)
            if (tile != null && !tile.isPassable) {
                return false
            }
        }
        return true
    }

    private fun spawnGhostProjectile(ghost: Ghost) {
        val projectile = GhostProjectile(
            x = ghost.centerX - 10f,
            y = ghost.centerY - 10f,
            targetX = state.player.centerX,
            targetY = state.player.centerY
        )
        state.ghostProjectiles = state.ghostProjectiles + projectile
    }

    private fun updateGhostProjectiles() {
        state.ghostProjectiles = state.ghostProjectiles.mapNotNull { projectile ->
            projectile.update()

            // Check if projectile hit a wall
            val tile = getTileAt(projectile.centerX, projectile.centerY)
            if (tile != null && !tile.isPassable) {
                return@mapNotNull null
            }

            // Remove projectiles that are off map
            if (projectile.x < -50 || projectile.x > state.mapWidth + 50 ||
                projectile.y < -50 || projectile.y > state.mapHeight + 50) {
                null
            } else {
                projectile
            }
        }
    }

    private fun checkCollisions() {
        val currentTime = System.currentTimeMillis()

        // Bullet vs Ghost collisions
        val remainingBullets = mutableListOf<Bullet>()
        var updatedGhosts = state.ghosts.toMutableList()

        for (bullet in state.bullets) {
            var bulletHit = false

            for (i in updatedGhosts.indices) {
                val ghost = updatedGhosts[i]
                if (!ghost.isActive) continue

                if (checkRectCollision(
                        bullet.x, bullet.y, bullet.width, bullet.height,
                        ghost.x, ghost.y, ghost.width, ghost.height
                    )) {
                    // Hit!
                    val newHp = ghost.hp - bullet.damage
                    if (newHp <= 0) {
                        // Ghost dies
                        updatedGhosts[i] = ghost.copy(hp = 0, isActive = false)
                        state.score += when (ghost.type) {
                            GhostType.RANGED -> 100
                            GhostType.MELEE -> 100
                            GhostType.BOSS -> 300
                        }
                        spawnLoot(ghost.centerX, ghost.centerY, ghost.type)
                    } else {
                        updatedGhosts[i] = ghost.copy(hp = newHp)
                    }
                    bulletHit = true
                    break
                }
            }

            if (!bulletHit) {
                remainingBullets.add(bullet)
            }
        }

        state.bullets = remainingBullets
        state.ghosts = updatedGhosts.filter { it.isActive }

        // Ghost projectile vs Player collisions
        val remainingProjectiles = mutableListOf<GhostProjectile>()
        for (projectile in state.ghostProjectiles) {
            if (checkRectCollision(
                    projectile.x, projectile.y, projectile.width, projectile.height,
                    state.player.x, state.player.y, state.player.width, state.player.height
                )) {
                // Player hit by projectile - damage shield first
                applyDamageToPlayer(projectile.damage)
            } else {
                remainingProjectiles.add(projectile)
            }
        }
        state.ghostProjectiles = remainingProjectiles

        // Melee ghost vs Player collisions
        for (ghost in state.ghosts) {
            if (!ghost.isActive) continue
            if (ghost.type == GhostType.RANGED) continue
            if (ghost.behavior == GhostBehavior.RANGED_ONLY) continue

            val dx = state.player.centerX - ghost.centerX
            val dy = state.player.centerY - ghost.centerY
            val distance = sqrt(dx * dx + dy * dy)

            if (distance < MELEE_ATTACK_RANGE && currentTime - ghost.lastAttackTime > ghost.attackCooldown) {
                applyDamageToPlayer(ghost.meleeDamage)
                // Update ghost's last attack time
                state.ghosts = state.ghosts.map { g ->
                    if (g === ghost) g.copy(lastAttackTime = currentTime) else g
                }
            }
        }
    }

    private fun applyDamageToPlayer(damage: Int) {
        var remainingDamage = damage
        val player = state.player

        // Shield absorbs damage first
        if (player.shield > 0) {
            if (player.shield >= remainingDamage) {
                state.player = player.copy(shield = player.shield - remainingDamage)
                return
            } else {
                remainingDamage -= player.shield
                state.player = state.player.copy(shield = 0)
            }
        }

        // Then apply to HP
        state.player = state.player.copy(hp = (state.player.hp - remainingDamage).coerceAtLeast(0))
    }

    private fun checkRectCollision(
        x1: Float, y1: Float, w1: Float, h1: Float,
        x2: Float, y2: Float, w2: Float, h2: Float
    ): Boolean {
        return x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2
    }

    private fun spawnLoot(x: Float, y: Float, ghostType: GhostType) {
        val settings = state.settings
        val bulletCount = Random.nextInt(settings.bulletDropMin, settings.bulletDropMax + 1)

        // Always drop bullets
        val loot = LootDrop(
            x = x - 16f,
            y = y - 16f,
            bulletCount = bulletCount
        )
        state.lootDrops = state.lootDrops + loot

        // Chance to drop shield
        if (Random.nextFloat() < settings.shieldDropChance) {
            val shield = ShieldDrop(
                x = x + 16f,
                y = y - 16f,
                shieldAmount = 50
            )
            state.shieldDrops = state.shieldDrops + shield
        }
    }

    private fun checkLootPickup() {
        val player = state.player

        // Bullet pickups
        val remainingLoot = mutableListOf<LootDrop>()
        for (loot in state.lootDrops) {
            if (checkRectCollision(
                    player.x, player.y, player.width, player.height,
                    loot.x, loot.y, loot.width, loot.height
                )) {
                state.player = state.player.copy(bullets = state.player.bullets + loot.bulletCount)
            } else {
                remainingLoot.add(loot)
            }
        }
        state.lootDrops = remainingLoot

        // Shield pickups
        val remainingShields = mutableListOf<ShieldDrop>()
        for (shield in state.shieldDrops) {
            if (checkRectCollision(
                    player.x, player.y, player.width, player.height,
                    shield.x, shield.y, shield.width, shield.height
                )) {
                val newShield = (state.player.shield + shield.shieldAmount).coerceAtMost(state.player.maxShield)
                state.player = state.player.copy(shield = newShield)
            } else {
                remainingShields.add(shield)
            }
        }
        state.shieldDrops = remainingShields
    }

    private fun checkChestInteraction() {
        val player = state.player

        state.chests = state.chests.map { chest ->
            if (!chest.isOpened && checkRectCollision(
                    player.x, player.y, player.width, player.height,
                    chest.x, chest.y, chest.width, chest.height
                )) {
                // Open chest
                state.player = state.player.copy(bullets = state.player.bullets + chest.bulletCount)
                if (chest.hasShield) {
                    val newShield = (state.player.shield + chest.shieldAmount).coerceAtMost(state.player.maxShield)
                    state.player = state.player.copy(shield = newShield)
                }
                chest.copy(isOpened = true)
            } else {
                chest
            }
        }

        // Remove opened chests after a delay (or keep them as visual)
        state.chests = state.chests.filter { !it.isOpened }
    }

    private fun spawnChests() {
        // Random chance to spawn chest near player
        if (Random.nextFloat() < state.settings.chestSpawnChance / 100f) {  // Very low chance per frame
            val player = state.player
            val spawnRadius = 500f
            val angle = Random.nextFloat() * 2 * Math.PI.toFloat()
            val distance = Random.nextFloat() * spawnRadius + 200f

            val chestX = (player.centerX + kotlin.math.cos(angle) * distance)
                .coerceIn(100f, state.mapWidth - 100f)
            val chestY = (player.centerY + kotlin.math.sin(angle) * distance)
                .coerceIn(100f, state.mapHeight - 100f)

            // Don't spawn inside walls or rocks
            val tile = getTileAt(chestX, chestY)
            if (tile == null || tile.isPassable) {
                val chest = Chest(
                    x = chestX - 24f,
                    y = chestY - 24f,
                    bulletCount = Random.nextInt(20, 51),
                    hasShield = Random.nextFloat() < 0.5f
                )
                state.chests = state.chests + chest
            }
        }
    }

    private fun spawnGhosts() {
        val currentTime = System.currentTimeMillis()

        if (currentTime - state.lastSpawnTime < SPAWN_INTERVAL_MS) return
        if (state.ghosts.size >= 15) return // Max ghosts on map

        state.lastSpawnTime = currentTime

        // Spawn 1-3 ghosts based on wave
        val spawnCount = minOf(state.waveNumber, 3)
        val player = state.player

        repeat(spawnCount) {
            val type = when {
                state.waveNumber >= 5 && Random.nextFloat() < 0.2f -> GhostType.BOSS
                Random.nextBoolean() -> GhostType.RANGED
                else -> GhostType.MELEE
            }

            val behavior = when (type) {
                GhostType.RANGED -> if (Random.nextFloat() < 0.3f) GhostBehavior.STATIONARY else GhostBehavior.RANGED_ONLY
                GhostType.MELEE -> GhostBehavior.PATROL
                GhostType.BOSS -> GhostBehavior.PATROL
            }

            // Spawn at edge of screen/detection range from player
            val spawnDistance = 400f + Random.nextFloat() * 200f
            val angle = Random.nextFloat() * 2 * Math.PI.toFloat()
            var spawnX = player.centerX + kotlin.math.cos(angle) * spawnDistance
            var spawnY = player.centerY + kotlin.math.sin(angle) * spawnDistance

            // Clamp to map bounds
            spawnX = spawnX.coerceIn(100f, state.mapWidth - 100f)
            spawnY = spawnY.coerceIn(100f, state.mapHeight - 100f)

            // Don't spawn inside walls
            val tile = getTileAt(spawnX, spawnY)
            if (tile != null && !tile.isPassable) {
                return@repeat  // Skip this spawn
            }

            val hp = when (type) {
                GhostType.RANGED -> state.settings.rangedGhostHP
                GhostType.MELEE -> state.settings.meleeGhostHP
                GhostType.BOSS -> state.settings.bossGhostHP
            }

            val ghost = Ghost(
                x = spawnX,
                y = spawnY,
                type = type,
                behavior = behavior,
                hp = hp,
                detectionRange = state.settings.getDetectionRangeUnits()
            )
            state.ghosts = state.ghosts + ghost
        }

        // Increase wave every few kills
        if (state.score > state.waveNumber * 200) {
            state.waveNumber++
        }
    }
}
