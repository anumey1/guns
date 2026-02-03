package com.dicereligion.guns.game

import android.content.Context
import android.content.SharedPreferences

data class GameSettings(
    // Player
    val playerSpeed: Float = 8f,
    val playerRunMultiplier: Float = 1.75f,
    val dashSteps: Int = 5,
    val teleportSteps: Int = 5,

    // Combat
    val normalShotDamage: Int = 5,
    val chargedShotDamage: Int = 15,
    val grenadeRadius: Int = 5,  // in steps (1 step = 64 units)
    val grenadeDamage: Int = 20,
    val aoeAttackDamage: Int = 50,
    val aoeAttackRadius: Int = 5,  // in steps

    // Enemies
    val ghostDetectionRange: Int = 5,  // in steps
    val rangedGhostHP: Int = 15,
    val meleeGhostHP: Int = 15,
    val bossGhostHP: Int = 30,
    val rangedGhostSpeed: Float = 3f,
    val meleeGhostSpeed: Float = 6f,
    val bossGhostSpeed: Float = 4.5f,

    // Drops
    val bulletDropMin: Int = 10,
    val bulletDropMax: Int = 30,
    val shieldDropChance: Float = 0.2f,
    val chestSpawnChance: Float = 0.1f,

    // Rocks
    val rockHP: Int = 20
) {
    companion object {
        const val STEP_SIZE = 64f  // 1 step = 64 units (player width)
        private const val PREFS_NAME = "game_settings"

        fun stepsToUnits(steps: Int): Float = steps * STEP_SIZE
        fun stepsToUnits(steps: Float): Float = steps * STEP_SIZE

        fun load(context: Context): GameSettings {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return GameSettings(
                playerSpeed = prefs.getFloat("playerSpeed", 8f),
                playerRunMultiplier = prefs.getFloat("playerRunMultiplier", 1.75f),
                dashSteps = prefs.getInt("dashSteps", 5),
                teleportSteps = prefs.getInt("teleportSteps", 5),
                normalShotDamage = prefs.getInt("normalShotDamage", 5),
                chargedShotDamage = prefs.getInt("chargedShotDamage", 15),
                grenadeRadius = prefs.getInt("grenadeRadius", 5),
                grenadeDamage = prefs.getInt("grenadeDamage", 20),
                aoeAttackDamage = prefs.getInt("aoeAttackDamage", 50),
                aoeAttackRadius = prefs.getInt("aoeAttackRadius", 5),
                ghostDetectionRange = prefs.getInt("ghostDetectionRange", 5),
                rangedGhostHP = prefs.getInt("rangedGhostHP", 15),
                meleeGhostHP = prefs.getInt("meleeGhostHP", 15),
                bossGhostHP = prefs.getInt("bossGhostHP", 30),
                rangedGhostSpeed = prefs.getFloat("rangedGhostSpeed", 3f),
                meleeGhostSpeed = prefs.getFloat("meleeGhostSpeed", 6f),
                bossGhostSpeed = prefs.getFloat("bossGhostSpeed", 4.5f),
                bulletDropMin = prefs.getInt("bulletDropMin", 10),
                bulletDropMax = prefs.getInt("bulletDropMax", 30),
                shieldDropChance = prefs.getFloat("shieldDropChance", 0.2f),
                chestSpawnChance = prefs.getFloat("chestSpawnChance", 0.1f),
                rockHP = prefs.getInt("rockHP", 20)
            )
        }
    }

    fun save(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("playerSpeed", playerSpeed)
            putFloat("playerRunMultiplier", playerRunMultiplier)
            putInt("dashSteps", dashSteps)
            putInt("teleportSteps", teleportSteps)
            putInt("normalShotDamage", normalShotDamage)
            putInt("chargedShotDamage", chargedShotDamage)
            putInt("grenadeRadius", grenadeRadius)
            putInt("grenadeDamage", grenadeDamage)
            putInt("aoeAttackDamage", aoeAttackDamage)
            putInt("aoeAttackRadius", aoeAttackRadius)
            putInt("ghostDetectionRange", ghostDetectionRange)
            putInt("rangedGhostHP", rangedGhostHP)
            putInt("meleeGhostHP", meleeGhostHP)
            putInt("bossGhostHP", bossGhostHP)
            putFloat("rangedGhostSpeed", rangedGhostSpeed)
            putFloat("meleeGhostSpeed", meleeGhostSpeed)
            putFloat("bossGhostSpeed", bossGhostSpeed)
            putInt("bulletDropMin", bulletDropMin)
            putInt("bulletDropMax", bulletDropMax)
            putFloat("shieldDropChance", shieldDropChance)
            putFloat("chestSpawnChance", chestSpawnChance)
            putInt("rockHP", rockHP)
            apply()
        }
    }

    // Helper functions to get values in world units
    fun getDashDistance(): Float = stepsToUnits(dashSteps)
    fun getTeleportDistance(): Float = stepsToUnits(teleportSteps)
    fun getGrenadeRadiusUnits(): Float = stepsToUnits(grenadeRadius)
    fun getAoeRadiusUnits(): Float = stepsToUnits(aoeAttackRadius)
    fun getDetectionRangeUnits(): Float = stepsToUnits(ghostDetectionRange)
}
