package com.dicereligion.guns.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameHUD(
    hp: Int,
    maxHp: Int,
    shield: Int = 0,
    maxShield: Int = 100,
    bullets: Int,
    score: Int,
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Score on left
        ScoreDisplay(score = score)

        // Settings button in center-top
        SettingsButton(onClick = onSettingsClick)

        // HP, Shield and Bullets on right
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HealthBar(hp = hp, maxHp = maxHp)
            if (shield > 0 || maxShield > 0) {
                ShieldBar(shield = shield, maxShield = maxShield)
            }
            BulletCounter(bullets = bullets)
        }
    }
}

@Composable
private fun SettingsButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Simple gear icon using text
        Text(
            text = "\u2699", // Unicode gear symbol
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HealthBar(
    hp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier
) {
    val hpPercentage = hp.toFloat() / maxHp.toFloat()
    val barColor = when {
        hpPercentage > 0.6f -> Color(0xFF4CAF50) // Green
        hpPercentage > 0.3f -> Color(0xFFFFEB3B) // Yellow
        else -> Color(0xFFF44336) // Red
    }

    Column(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "HP: $hp/$maxHp",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Health bar background
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
        ) {
            // Health bar fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(hpPercentage)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun ShieldBar(
    shield: Int,
    maxShield: Int,
    modifier: Modifier = Modifier
) {
    val shieldPercentage = if (maxShield > 0) shield.toFloat() / maxShield.toFloat() else 0f

    Column(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "Shield: $shield/$maxShield",
            color = Color.Cyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Shield bar background
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
        ) {
            // Shield bar fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(shieldPercentage)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF00BCD4)) // Cyan
            )
        }
    }
}

@Composable
private fun BulletCounter(
    bullets: Int,
    modifier: Modifier = Modifier
) {
    val textColor = when {
        bullets > 10 -> Color.White
        bullets > 0 -> Color(0xFFFFEB3B) // Yellow warning
        else -> Color(0xFFF44336) // Red - out of ammo
    }

    Box(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Bullets: $bullets",
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ScoreDisplay(
    score: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Score: $score",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onRestart() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "GAME OVER",
                color = Color.Red,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Final Score: $score",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium
            )

            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFF4CAF50),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TAP TO RESTART",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
