package com.dicereligion.guns.game

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

data class Player(
    var x: Float = 0f,
    var y: Float = 0f,
    var hp: Int = 100,
    var maxHp: Int = 100,
    var shield: Int = 0,
    var maxShield: Int = 100,
    var bullets: Int = 30,
    var facing: Direction = Direction.DOWN,
    var isRunning: Boolean = false,
    var isCharging: Boolean = false,
    var chargeStartTime: Long = 0L,
    val width: Float = 64f,
    val height: Float = 64f,
    val baseSpeed: Float = 8f
) {
    val speed: Float
        get() = if (isRunning) baseSpeed * 1.75f else baseSpeed

    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    fun getBounds(): FloatArray = floatArrayOf(x, y, x + width, y + height)
}

data class Bullet(
    var x: Float,
    var y: Float,
    val direction: Direction,
    val isCharged: Boolean = false,
    val damage: Int = if (isCharged) 15 else 5,
    val speed: Float = 15f,
    val width: Float = if (isCharged) 24f else 16f,
    val height: Float = if (isCharged) 24f else 16f,
    var isActive: Boolean = true
) {
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    fun update() {
        when (direction) {
            Direction.UP -> y -= speed
            Direction.DOWN -> y += speed
            Direction.LEFT -> x -= speed
            Direction.RIGHT -> x += speed
        }
    }
}

enum class GhostType {
    RANGED, MELEE, BOSS
}

enum class GhostBehavior {
    STATIONARY,    // Only attacks when player in range
    PATROL,        // Random wandering to nearby valid positions
    RANGED_ONLY    // Only shoots, never moves toward player
}

data class Ghost(
    var x: Float,
    var y: Float,
    val type: GhostType,
    val behavior: GhostBehavior = when (type) {
        GhostType.RANGED -> GhostBehavior.RANGED_ONLY
        GhostType.MELEE -> GhostBehavior.PATROL
        GhostType.BOSS -> GhostBehavior.PATROL
    },
    var hp: Int = when (type) {
        GhostType.RANGED -> 15
        GhostType.MELEE -> 15
        GhostType.BOSS -> 30
    },
    val maxHp: Int = hp,
    val width: Float = if (type == GhostType.BOSS) 96f else 64f,
    val height: Float = if (type == GhostType.BOSS) 96f else 64f,
    var lastAttackTime: Long = 0L,
    var isActive: Boolean = true,
    val detectionRange: Float = GameSettings.stepsToUnits(5),  // 5 steps = 320 units
    // Patrol/wandering state
    var wanderTargetX: Float? = null,
    var wanderTargetY: Float? = null,
    var lastWanderTime: Long = 0L
) {
    val speed: Float
        get() = when (type) {
            GhostType.RANGED -> 3f
            GhostType.MELEE -> 6f
            GhostType.BOSS -> 4.5f
        }

    val attackCooldown: Long
        get() = when (type) {
            GhostType.RANGED -> 2500L
            GhostType.MELEE -> 1000L
            GhostType.BOSS -> 2000L
        }

    val meleeDamage: Int
        get() = when (type) {
            GhostType.RANGED -> 0
            GhostType.MELEE -> 15
            GhostType.BOSS -> 20
        }

    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    fun getBounds(): FloatArray = floatArrayOf(x, y, x + width, y + height)
}

data class GhostProjectile(
    var x: Float,
    var y: Float,
    val targetX: Float,
    val targetY: Float,
    val damage: Int = 10,
    val speed: Float = 10f,
    val width: Float = 20f,
    val height: Float = 20f,
    var isActive: Boolean = true
) {
    private val dx: Float
    private val dy: Float

    init {
        val distance = kotlin.math.sqrt((targetX - x) * (targetX - x) + (targetY - y) * (targetY - y))
        dx = if (distance > 0) (targetX - x) / distance * speed else 0f
        dy = if (distance > 0) (targetY - y) / distance * speed else 0f
    }

    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    fun update() {
        x += dx
        y += dy
    }
}

data class LootDrop(
    val x: Float,
    val y: Float,
    val bulletCount: Int,
    val width: Float = 32f,
    val height: Float = 32f,
    var isActive: Boolean = true
) {
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2
}

data class ShieldDrop(
    val x: Float,
    val y: Float,
    val shieldAmount: Int = 50,
    val width: Float = 32f,
    val height: Float = 32f,
    var isActive: Boolean = true
) {
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2
}

data class Chest(
    val x: Float,
    val y: Float,
    val bulletCount: Int,
    val hasShield: Boolean,
    val shieldAmount: Int = 50,
    var isOpened: Boolean = false,
    val width: Float = 48f,
    val height: Float = 48f
) {
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2
}

data class Grenade(
    var x: Float,
    var y: Float,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val radius: Float,  // AOE radius in world units
    val damage: Int,
    var progress: Float = 0f,  // 0 to 1 for travel animation
    var isExploded: Boolean = false,
    val width: Float = 24f,
    val height: Float = 24f
) {
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2

    fun update(): Boolean {
        if (isExploded) return false
        progress += 0.05f  // Travel speed
        if (progress >= 1f) {
            progress = 1f
            x = targetX - width / 2
            y = targetY - height / 2
            return true  // Ready to explode
        }
        // Parabolic arc
        val t = progress
        x = startX + (targetX - startX) * t - width / 2
        y = startY + (targetY - startY) * t - 100f * t * (1f - t) - height / 2  // Arc height of 100
        return false
    }
}

enum class TileType {
    FLOOR, WALL, ROCK
}

data class MapTile(
    val x: Float,
    val y: Float,
    val type: TileType,
    var hp: Int = 20,  // for destructible rocks
    val width: Float = 64f,
    val height: Float = 64f
) {
    val isPassable: Boolean get() = type == TileType.FLOOR || (type == TileType.ROCK && hp <= 0)
    val centerX: Float get() = x + width / 2
    val centerY: Float get() = y + height / 2
}

class GameState {
    var player by mutableStateOf(Player())
    var bullets by mutableStateOf(listOf<Bullet>())
    var ghosts by mutableStateOf(listOf<Ghost>())
    var ghostProjectiles by mutableStateOf(listOf<GhostProjectile>())
    var lootDrops by mutableStateOf(listOf<LootDrop>())
    var shieldDrops by mutableStateOf(listOf<ShieldDrop>())
    var chests by mutableStateOf(listOf<Chest>())
    var grenades by mutableStateOf(listOf<Grenade>())
    var mapTiles by mutableStateOf(listOf<MapTile>())
    var isGameOver by mutableStateOf(false)
    var isPaused by mutableStateOf(false)
    var score by mutableStateOf(0)

    // Screen dimensions (viewport)
    var screenWidth by mutableStateOf(0f)
    var screenHeight by mutableStateOf(0f)

    // World/Map dimensions
    var mapWidth by mutableStateOf(3000f)
    var mapHeight by mutableStateOf(3000f)

    // Camera position (top-left corner of viewport in world coordinates)
    var cameraX by mutableStateOf(0f)
    var cameraY by mutableStateOf(0f)

    // Grenade cursor state
    var isGrenadeModeActive by mutableStateOf(false)
    var grenadeCursorX by mutableStateOf(0f)
    var grenadeCursorY by mutableStateOf(0f)

    // AOE attack state
    var isAoeCharging by mutableStateOf(false)
    var aoeChargeStartTime by mutableStateOf(0L)

    var lastSpawnTime by mutableStateOf(0L)
    var waveNumber by mutableStateOf(1)

    // Settings reference
    var settings by mutableStateOf(GameSettings())

    fun updateCamera() {
        // Center camera on player, clamped to map bounds
        cameraX = (player.centerX - screenWidth / 2).coerceIn(0f, (mapWidth - screenWidth).coerceAtLeast(0f))
        cameraY = (player.centerY - screenHeight / 2).coerceIn(0f, (mapHeight - screenHeight).coerceAtLeast(0f))
    }

    fun worldToScreen(worldX: Float, worldY: Float): Offset {
        return Offset(worldX - cameraX, worldY - cameraY)
    }

    fun screenToWorld(screenX: Float, screenY: Float): Offset {
        return Offset(screenX + cameraX, screenY + cameraY)
    }

    fun generateMap() {
        val tiles = mutableListOf<MapTile>()
        val tileSize = 64f
        val cols = (mapWidth / tileSize).toInt()
        val rows = (mapHeight / tileSize).toInt()

        // Create border walls
        for (col in 0 until cols) {
            // Top wall
            tiles.add(MapTile(col * tileSize, 0f, TileType.WALL))
            // Bottom wall
            tiles.add(MapTile(col * tileSize, (rows - 1) * tileSize, TileType.WALL))
        }
        for (row in 1 until rows - 1) {
            // Left wall
            tiles.add(MapTile(0f, row * tileSize, TileType.WALL))
            // Right wall
            tiles.add(MapTile((cols - 1) * tileSize, row * tileSize, TileType.WALL))
        }

        // Add random rocks and walls inside the map
        val random = kotlin.random.Random
        for (row in 2 until rows - 2) {
            for (col in 2 until cols - 2) {
                val chance = random.nextFloat()
                when {
                    chance < 0.03f -> {
                        // Wall cluster (3% chance)
                        tiles.add(MapTile(col * tileSize, row * tileSize, TileType.WALL))
                    }
                    chance < 0.08f -> {
                        // Rock (5% additional chance)
                        tiles.add(MapTile(col * tileSize, row * tileSize, TileType.ROCK, hp = settings.rockHP))
                    }
                }
            }
        }

        // Ensure spawn area (center) is clear
        val centerCol = cols / 2
        val centerRow = rows / 2
        tiles.removeAll { tile ->
            val tileCol = (tile.x / tileSize).toInt()
            val tileRow = (tile.y / tileSize).toInt()
            tileCol in (centerCol - 3)..(centerCol + 3) && tileRow in (centerRow - 3)..(centerRow + 3)
        }

        mapTiles = tiles
    }

    fun reset() {
        // Generate map first
        generateMap()

        // Spawn player in center of map
        player = Player(
            x = mapWidth / 2 - 32f,
            y = mapHeight / 2 - 32f
        )
        bullets = emptyList()
        ghosts = emptyList()
        ghostProjectiles = emptyList()
        lootDrops = emptyList()
        shieldDrops = emptyList()
        chests = emptyList()
        grenades = emptyList()
        isGameOver = false
        isPaused = false
        score = 0
        lastSpawnTime = 0L
        waveNumber = 1
        isGrenadeModeActive = false
        grenadeCursorX = player.centerX
        grenadeCursorY = player.centerY
        isAoeCharging = false
        aoeChargeStartTime = 0L
        updateCamera()
    }
}
