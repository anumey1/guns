package com.dicereligion.guns.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dicereligion.guns.game.GameSettings

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onSettingsChange: (GameSettings) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSettings by remember { mutableStateOf(settings) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable(enabled = false) { }, // Consume clicks
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.85f)
                .background(
                    color = Color(0xFF2C2C2C),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "SETTINGS",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Player Settings
                SettingsCategory(title = "Player") {
                    FloatSliderSetting(
                        label = "Movement Speed",
                        value = currentSettings.playerSpeed,
                        range = 4f..16f,
                        onValueChange = { currentSettings = currentSettings.copy(playerSpeed = it) }
                    )
                    FloatSliderSetting(
                        label = "Run Multiplier",
                        value = currentSettings.playerRunMultiplier,
                        range = 1f..3f,
                        onValueChange = { currentSettings = currentSettings.copy(playerRunMultiplier = it) }
                    )
                    IntSliderSetting(
                        label = "Dash Steps",
                        value = currentSettings.dashSteps,
                        range = 1..10,
                        onValueChange = { currentSettings = currentSettings.copy(dashSteps = it) }
                    )
                    IntSliderSetting(
                        label = "Teleport Steps",
                        value = currentSettings.teleportSteps,
                        range = 1..10,
                        onValueChange = { currentSettings = currentSettings.copy(teleportSteps = it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Combat Settings
                SettingsCategory(title = "Combat") {
                    IntSliderSetting(
                        label = "Normal Shot Damage",
                        value = currentSettings.normalShotDamage,
                        range = 1..20,
                        onValueChange = { currentSettings = currentSettings.copy(normalShotDamage = it) }
                    )
                    IntSliderSetting(
                        label = "Charged Shot Damage",
                        value = currentSettings.chargedShotDamage,
                        range = 5..50,
                        onValueChange = { currentSettings = currentSettings.copy(chargedShotDamage = it) }
                    )
                    IntSliderSetting(
                        label = "Grenade Radius (steps)",
                        value = currentSettings.grenadeRadius,
                        range = 1..10,
                        onValueChange = { currentSettings = currentSettings.copy(grenadeRadius = it) }
                    )
                    IntSliderSetting(
                        label = "Grenade Damage",
                        value = currentSettings.grenadeDamage,
                        range = 5..50,
                        onValueChange = { currentSettings = currentSettings.copy(grenadeDamage = it) }
                    )
                    IntSliderSetting(
                        label = "AOE Attack Damage",
                        value = currentSettings.aoeAttackDamage,
                        range = 10..100,
                        onValueChange = { currentSettings = currentSettings.copy(aoeAttackDamage = it) }
                    )
                    IntSliderSetting(
                        label = "AOE Radius (steps)",
                        value = currentSettings.aoeAttackRadius,
                        range = 1..10,
                        onValueChange = { currentSettings = currentSettings.copy(aoeAttackRadius = it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Enemy Settings
                SettingsCategory(title = "Enemies") {
                    IntSliderSetting(
                        label = "Detection Range (steps)",
                        value = currentSettings.ghostDetectionRange,
                        range = 1..15,
                        onValueChange = { currentSettings = currentSettings.copy(ghostDetectionRange = it) }
                    )
                    IntSliderSetting(
                        label = "Ranged Ghost HP",
                        value = currentSettings.rangedGhostHP,
                        range = 5..50,
                        onValueChange = { currentSettings = currentSettings.copy(rangedGhostHP = it) }
                    )
                    IntSliderSetting(
                        label = "Melee Ghost HP",
                        value = currentSettings.meleeGhostHP,
                        range = 5..50,
                        onValueChange = { currentSettings = currentSettings.copy(meleeGhostHP = it) }
                    )
                    IntSliderSetting(
                        label = "Boss Ghost HP",
                        value = currentSettings.bossGhostHP,
                        range = 10..100,
                        onValueChange = { currentSettings = currentSettings.copy(bossGhostHP = it) }
                    )
                    FloatSliderSetting(
                        label = "Ranged Ghost Speed",
                        value = currentSettings.rangedGhostSpeed,
                        range = 1f..10f,
                        onValueChange = { currentSettings = currentSettings.copy(rangedGhostSpeed = it) }
                    )
                    FloatSliderSetting(
                        label = "Melee Ghost Speed",
                        value = currentSettings.meleeGhostSpeed,
                        range = 1f..12f,
                        onValueChange = { currentSettings = currentSettings.copy(meleeGhostSpeed = it) }
                    )
                    FloatSliderSetting(
                        label = "Boss Ghost Speed",
                        value = currentSettings.bossGhostSpeed,
                        range = 1f..10f,
                        onValueChange = { currentSettings = currentSettings.copy(bossGhostSpeed = it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Drops Settings
                SettingsCategory(title = "Drops") {
                    IntSliderSetting(
                        label = "Bullet Drop Min",
                        value = currentSettings.bulletDropMin,
                        range = 1..30,
                        onValueChange = { currentSettings = currentSettings.copy(bulletDropMin = it) }
                    )
                    IntSliderSetting(
                        label = "Bullet Drop Max",
                        value = currentSettings.bulletDropMax,
                        range = 10..100,
                        onValueChange = { currentSettings = currentSettings.copy(bulletDropMax = it) }
                    )
                    FloatSliderSetting(
                        label = "Shield Drop Chance",
                        value = currentSettings.shieldDropChance,
                        range = 0f..1f,
                        onValueChange = { currentSettings = currentSettings.copy(shieldDropChance = it) }
                    )
                    FloatSliderSetting(
                        label = "Chest Spawn Chance",
                        value = currentSettings.chestSpawnChance,
                        range = 0f..1f,
                        onValueChange = { currentSettings = currentSettings.copy(chestSpawnChance = it) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rocks Settings
                SettingsCategory(title = "Environment") {
                    IntSliderSetting(
                        label = "Rock HP",
                        value = currentSettings.rockHP,
                        range = 5..50,
                        onValueChange = { currentSettings = currentSettings.copy(rockHP = it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Reset button
                Button(
                    onClick = {
                        currentSettings = GameSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF757575)
                    )
                ) {
                    Text("Reset")
                }

                // Save & Resume button
                Button(
                    onClick = {
                        onSettingsChange(currentSettings)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Save & Resume")
                }

                // Cancel button
                Button(
                    onClick = {
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336)
                    )
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
private fun SettingsCategory(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF3D3D3D),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = title,
            color = Color(0xFF90CAF9),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun IntSliderSetting(
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = value.toString(),
                color = Color(0xFFFFEB3B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF2196F3),
                activeTrackColor = Color(0xFF2196F3),
                inactiveTrackColor = Color(0xFF616161)
            )
        )
    }
}

@Composable
private fun FloatSliderSetting(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = String.format("%.2f", value),
                color = Color(0xFFFFEB3B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF2196F3),
                activeTrackColor = Color(0xFF2196F3),
                inactiveTrackColor = Color(0xFF616161)
            )
        )
    }
}
