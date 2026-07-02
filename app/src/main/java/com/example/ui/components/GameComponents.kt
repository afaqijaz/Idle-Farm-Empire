package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.*
import com.example.data.model.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.pow

// -------------------------------------------------------------
// Wind Sway & Breathing Animations helper
// -------------------------------------------------------------
@Composable
fun rememberWindSway(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "wind_sway")
    return infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wind_angle"
    ).value
}

@Composable
fun rememberBreathingScale(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    return infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    ).value
}

// -------------------------------------------------------------
// Sparkles & Clouds Background
// -------------------------------------------------------------
@Composable
fun AnimatedSkyBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "sky_bg")
    val cloudOffset1 = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_1"
    ).value

    val cloudOffset2 = infiniteTransition.animateFloat(
        initialValue = 200f,
        targetValue = -800f,
        animationSpec = infiniteRepeatable(
            animation = tween(45000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_2"
    ).value

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF29B6F6), // Deep Sky Blue
                        Color(0xFF81D4FA), // Sunny Pastel Blue
                        Color(0xFFE0F7FA)  // Soft Horizon Cyan
                    )
                )
            )
    ) {
        // Draw birds and clouds procedurally
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Cloud 1
            val c1X = (cloudOffset1 % (width + 300f)) - 150f
            drawCircle(Color.White.copy(alpha = 0.8f), radius = 45f, center = Offset(c1X, 60f))
            drawCircle(Color.White.copy(alpha = 0.8f), radius = 60f, center = Offset(c1X + 50f, 70f))
            drawCircle(Color.White.copy(alpha = 0.8f), radius = 40f, center = Offset(c1X + 100f, 75f))

            // Cloud 2
            val c2X = ((cloudOffset2 + width) % (width + 400f)) - 200f
            drawCircle(Color.White.copy(alpha = 0.6f), radius = 35f, center = Offset(c2X, 130f))
            drawCircle(Color.White.copy(alpha = 0.6f), radius = 50f, center = Offset(c2X + 40f, 135f))
            drawCircle(Color.White.copy(alpha = 0.6f), radius = 30f, center = Offset(c2X - 45f, 140f))

            // Animated Birds (Procedural simple V-shapes)
            val birdTime = (cloudOffset1 * 0.05f)
            val bY1 = 80f + sin(birdTime) * 15f
            val bY2 = 110f + cos(birdTime + 1f) * 12f

            // Draw bird 1
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(width * 0.3f, bY1)
                    quadraticTo(width * 0.32f, bY1 - 10f, width * 0.34f, bY1)
                    quadraticTo(width * 0.36f, bY1 - 10f, width * 0.38f, bY1)
                },
                color = Color.White.copy(alpha = 0.7f),
                style = Stroke(width = 3f)
            )

            // Draw bird 2
            drawPath(
                path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(width * 0.65f, bY2)
                    quadraticTo(width * 0.67f, bY2 - 8f, width * 0.69f, bY2)
                    quadraticTo(width * 0.71f, bY2 - 8f, width * 0.73f, bY2)
                },
                color = Color.White.copy(alpha = 0.6f),
                style = Stroke(width = 2.5f)
            )
        }
    }
}

// -------------------------------------------------------------
// Crop Graphic drawing (Procedural vector lines)
// -------------------------------------------------------------
@Composable
fun CropCanvasDrawing(
    cropId: String,
    progress: Float,
    colorPrimary: Color,
    colorSecondary: Color,
    swayAngle: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Draw Soil Patch
        drawOval(
            color = Color(0xFF5D4037),
            topLeft = Offset(cx - w * 0.45f, cy + h * 0.15f),
            size = Size(w * 0.9f, h * 0.3f)
        )
        drawOval(
            color = Color(0xFF4E342E),
            topLeft = Offset(cx - w * 0.35f, cy + h * 0.20f),
            size = Size(w * 0.7f, h * 0.2f)
        )

        // Only draw plant if it's bought (progress is updated)
        if (progress > 0.01f) {
            val scale = progress.coerceAtLeast(0.1f)
            withTransform({
                // Sway about the soil attachment point (cx, cy + h*0.2f)
                rotate(swayAngle, pivot = Offset(cx, cy + h * 0.2f))
                scale(scale, scale, pivot = Offset(cx, cy + h * 0.2f))
            }) {
                when (cropId) {
                    "wheat" -> {
                        // Draw Wheat wavy stalks
                        val stalkBrush = Brush.verticalGradient(listOf(colorPrimary, colorSecondary))
                        drawLine(stalkBrush, Offset(cx, cy + h * 0.2f), Offset(cx, cy - h * 0.4f), strokeWidth = 8f)
                        drawLine(stalkBrush, Offset(cx, cy + h * 0.2f), Offset(cx - 20f, cy - h * 0.3f), strokeWidth = 6f)
                        drawLine(stalkBrush, Offset(cx, cy + h * 0.2f), Offset(cx + 20f, cy - h * 0.3f), strokeWidth = 6f)

                        // Grains on main stalk
                        drawOval(colorPrimary, Offset(cx - 10f, cy - h * 0.4f), Size(20f, 30f))
                        drawOval(colorPrimary, Offset(cx - 15f, cy - h * 0.32f), Size(14f, 24f))
                        drawOval(colorPrimary, Offset(cx + 2f, cy - h * 0.32f), Size(14f, 24f))
                        drawOval(colorPrimary, Offset(cx - 15f, cy - h * 0.22f), Size(14f, 24f))
                        drawOval(colorPrimary, Offset(cx + 2f, cy - h * 0.22f), Size(14f, 24f))
                    }
                    "corn" -> {
                        // Thick green stalk with leaves
                        drawLine(Color(0xFF4CAF50), Offset(cx, cy + h * 0.2f), Offset(cx, cy - h * 0.45f), strokeWidth = 12f)
                        // Left leaf
                        drawPath(
                            path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(cx, cy - 10f)
                                quadraticTo(cx - 40f, cy - 50f, cx - 15f, cy + h * 0.1f)
                                close()
                            },
                            color = Color(0xFF388E3C)
                        )
                        // Right leaf
                        drawPath(
                            path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(cx, cy - 30f)
                                quadraticTo(cx + 40f, cy - 70f, cx + 15f, cy)
                                close()
                            },
                            color = Color(0xFF388E3C)
                        )
                        // Corn Cob (Yellow)
                        drawOval(colorPrimary, Offset(cx - 15f, cy - h * 0.25f), Size(30f, 65f))
                        // Husk layers (Light green overlay)
                        drawArc(
                            color = colorSecondary,
                            startAngle = 60f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(cx - 18f, cy - h * 0.22f),
                            size = Size(36f, 60f),
                            style = Stroke(width = 4f)
                        )
                    }
                    "carrots" -> {
                        // Carrot root pushing underground
                        drawPath(
                            path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(cx - 20f, cy + 10f)
                                lineTo(cx + 20f, cy + 10f)
                                lineTo(cx, cy + h * 0.35f)
                                close()
                            },
                            color = colorPrimary
                        )
                        // Green stems/bushy leaves on top
                        drawLine(colorSecondary, Offset(cx, cy + 10f), Offset(cx - 25f, cy - h * 0.35f), strokeWidth = 6f)
                        drawLine(colorSecondary, Offset(cx, cy + 10f), Offset(cx, cy - h * 0.45f), strokeWidth = 7f)
                        drawLine(colorSecondary, Offset(cx, cy + 10f), Offset(cx + 25f, cy - h * 0.35f), strokeWidth = 6f)
                    }
                    "tomatoes" -> {
                        // Vines
                        drawLine(colorSecondary, Offset(cx, cy + h * 0.2f), Offset(cx, cy - h * 0.35f), strokeWidth = 10f)
                        // Rounded Tomatoes
                        drawCircle(colorPrimary, radius = 25f, center = Offset(cx - 25f, cy - 10f))
                        drawCircle(colorPrimary, radius = 22f, center = Offset(cx + 25f, cy - 35f))
                        drawCircle(colorPrimary, radius = 20f, center = Offset(cx - 5f, cy - h * 0.25f))

                        // Green caps
                        drawCircle(colorSecondary, radius = 6f, center = Offset(cx - 25f, cy - 32f))
                        drawCircle(colorSecondary, radius = 5f, center = Offset(cx + 25f, cy - 54f))
                    }
                    "apples" -> {
                        // Miniature Tree
                        // Trunk
                        drawLine(Color(0xFF5D4037), Offset(cx, cy + h * 0.2f), Offset(cx, cy - 15f), strokeWidth = 18f)
                        // Leafy top
                        drawCircle(colorSecondary, radius = 65f, center = Offset(cx, cy - h * 0.15f))
                        // Ripe Red Apples
                        drawCircle(colorPrimary, radius = 12f, center = Offset(cx - 30f, cy - h * 0.18f))
                        drawCircle(colorPrimary, radius = 12f, center = Offset(cx + 25f, cy - h * 0.22f))
                        drawCircle(colorPrimary, radius = 11f, center = Offset(cx + 5f, cy - h * 0.08f))
                    }
                    "lavender" -> {
                        // Wavy purple strands
                        val purpleBrush = Brush.verticalGradient(listOf(colorPrimary, colorSecondary))
                        drawLine(Color(0xFF4CAF50), Offset(cx, cy + h * 0.2f), Offset(cx, cy - h * 0.4f), strokeWidth = 6f)
                        drawLine(Color(0xFF4CAF50), Offset(cx, cy + h * 0.2f), Offset(cx - 20f, cy - h * 0.25f), strokeWidth = 5f)
                        drawLine(Color(0xFF4CAF50), Offset(cx, cy + h * 0.2f), Offset(cx + 20f, cy - h * 0.25f), strokeWidth = 5f)

                        // Lavender flower buds (little circles stacking upward)
                        for (i in 0..5) {
                            val offsetFactor = i * 25f
                            drawCircle(colorPrimary, radius = 10f, center = Offset(cx, cy - h * 0.15f - offsetFactor))
                            drawCircle(colorSecondary, radius = 8f, center = Offset(cx - 10f, cy - h * 0.15f - offsetFactor + 8f))
                            drawCircle(colorSecondary, radius = 8f, center = Offset(cx + 10f, cy - h * 0.15f - offsetFactor + 8f))
                        }
                    }
                    else -> {
                        // Generic beautifully rendered flower/plant
                        drawLine(colorSecondary, Offset(cx, cy + h * 0.2f), Offset(cx, cy - h * 0.35f), strokeWidth = 8f)
                        drawCircle(colorPrimary, radius = 25f, center = Offset(cx, cy - h * 0.35f))
                        drawCircle(Color(0xFFFFD54F), radius = 10f, center = Offset(cx, cy - h * 0.35f)) // Center yellow bulb
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Crop Card Item
// -------------------------------------------------------------
@Composable
fun CropFieldCard(
    crop: CropStateEntity,
    def: CropDef,
    playerLevel: Int,
    playerCoins: Double,
    onBuyUpgrade: () -> Unit,
    onHarvest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sway = rememberWindSway()
    val isUnlocked = crop.level > 0
    val levelCost = if (isUnlocked) {
        val currentLvl = crop.level
        def.baseCost * (1.15.pow(currentLvl))
    } else {
        def.baseCost
    }
    val playerCanAfford = playerCoins >= levelCost
    val levelMeet = playerLevel >= def.unlockLevel

    val cardBg = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("crop_card_${def.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Crop Visual Area (Tap to harvest if ready, or shows locked)
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(def.colorSecondary).copy(alpha = 0.3f),
                                Color(def.colorPrimary).copy(alpha = 0.05f)
                            )
                        )
                    )
                    .clickable(
                        enabled = isUnlocked && crop.progress >= 0.99f,
                        onClick = onHarvest
                    ),
                contentAlignment = Alignment.Center
            ) {
                CropCanvasDrawing(
                    cropId = def.id,
                    progress = if (isUnlocked) crop.progress else 0.0f,
                    colorPrimary = Color(def.colorPrimary),
                    colorSecondary = Color(def.colorSecondary),
                    swayAngle = sway,
                    modifier = Modifier.fillMaxSize()
                )

                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (levelMeet) {
                            Text(
                                text = "TAP TO\nBUY",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Lvl ${def.unlockLevel}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else if (crop.progress >= 0.99f) {
                    // Ready to Harvest satisfies bubble!
                    val scaleAnim = rememberInfiniteTransition(label = "harvest_bubble").animateFloat(
                        initialValue = 0.9f,
                        targetValue = 1.1f,
                        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                        label = "harvest_pulse"
                    ).value

                    Box(
                        modifier = Modifier
                            .scale(scaleAnim)
                            .background(Color(0xFFE53935), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = (-6).dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "READY",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Info Content Block
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    if (isUnlocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Lvl ${crop.level}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                if (isUnlocked) {
                    Spacer(modifier = Modifier.height(4.dp))
                    // Income rate
                    Text(
                        text = "Yield: +${GameFormatter.formatCoins(def.baseIncome * crop.level)} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )

                    // Progress Bar
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { crop.progress },
                            color = Color(def.colorPrimary),
                            trackColor = Color(def.colorSecondary).copy(alpha = 0.2f),
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(crop.progress * 100).toInt()}%",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cost: ${GameFormatter.formatCoins(def.baseCost)} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playerCanAfford) MaterialTheme.colorScheme.primary else Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Button Area (Buy or Upgrade)
            if (levelMeet || isUnlocked) {
                Button(
                    onClick = onBuyUpgrade,
                    enabled = playerCanAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isUnlocked) MaterialTheme.colorScheme.primary else Color(0xFFFF9800),
                        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .widthIn(min = 85.dp)
                        .testTag("crop_buy_btn_${def.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isUnlocked) "UPGRADE" else "BUY FIELD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = GameFormatter.formatCoins(levelCost),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // Shows Lock indicator
                Box(
                    modifier = Modifier
                        .size(45.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Animal Pasture Card
// -------------------------------------------------------------
@Composable
fun AnimalCard(
    animal: AnimalStateEntity,
    def: AnimalDef,
    playerLevel: Int,
    playerCoins: Double,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlocked = animal.level > 0
    val levelCost = def.baseCost * (1.30.pow(animal.level))
    val playerCanAfford = playerCoins >= levelCost
    val levelMeet = playerLevel >= def.unlockLevel
    val scale = rememberBreathingScale()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("animal_card_${def.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animal pasture circle view
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(def.color).copy(alpha = 0.25f))
                    .border(2.dp, Color(def.color).copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Pulsing animal emoji
                Text(
                    text = def.emoji,
                    fontSize = 36.sp,
                    modifier = Modifier.scale(if (isUnlocked) scale else 0.85f)
                )

                if (!isUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    if (isUnlocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = Color(def.color).copy(alpha = 0.2f), contentColor = Color(def.color)) {
                            Text("Lvl ${animal.level}", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }

                if (isUnlocked) {
                    Text(
                        text = "${def.soundLabel} Generates coins passively.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yield: +${GameFormatter.formatCoins(def.baseIncome * animal.level)}/sec",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                } else {
                    Text(
                        text = "Unlocks at Farm Level ${def.unlockLevel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cost: ${GameFormatter.formatCoins(def.baseCost)} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playerCanAfford) MaterialTheme.colorScheme.primary else Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (levelMeet || isUnlocked) {
                Button(
                    onClick = onBuy,
                    enabled = playerCanAfford,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.widthIn(min = 80.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isUnlocked) "UPGRADE" else "BUY ANIMAL",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = GameFormatter.formatCoins(levelCost),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Factory Card Component
// -------------------------------------------------------------
@Composable
fun FactoryCardItem(
    factory: FactoryStateEntity,
    def: FactoryDef,
    playerLevel: Int,
    playerCoins: Double,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlocked = factory.level > 0
    val levelCost = def.baseCost * (1.60.pow(factory.level))
    val playerCanAfford = playerCoins >= levelCost
    val levelMeet = playerLevel >= def.unlockLevel

    // Rotate gear animation for factories
    val infiniteTransition = rememberInfiniteTransition(label = "factory_gear")
    val gearRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
        label = "gear_rot"
    ).value

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("factory_card_${def.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Factory image with rotating gear overlay
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(def.color).copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = def.emoji,
                    fontSize = 34.sp,
                )

                if (isUnlocked) {
                    // Small industrial gear drawn on top corner
                    Canvas(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .rotate(gearRotation)
                    ) {
                        drawCircle(Color(0xFF78909C), radius = size.width / 2.3f)
                        drawCircle(Color.White, radius = size.width / 6f)
                        // Teeth
                        for (i in 0..7) {
                            val angle = i * 45f * (Math.PI / 180f).toFloat()
                            val rx = size.width / 2f + cos(angle) * 8f
                            val ry = size.height / 2f + sin(angle) * 8f
                            drawCircle(Color(0xFF78909C), radius = 3.5f, center = Offset(rx, ry))
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    if (isUnlocked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = Color(def.color).copy(alpha = 0.2f), contentColor = Color(def.color)) {
                            Text("Lvl ${factory.level}", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }

                if (isUnlocked) {
                    Text(
                        text = "Multiplies yields of: ${def.targetDetails}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Boost: +${(def.multiplier * factory.level.toDouble() * 100.0).toInt()}% multiplier!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF9800)
                    )
                } else {
                    Text(
                        text = "Multiplies yields of: ${def.targetDetails}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cost: ${GameFormatter.formatCoins(def.baseCost)} Coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (playerCanAfford) MaterialTheme.colorScheme.primary else Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (levelMeet || isUnlocked) {
                Button(
                    onClick = onBuy,
                    enabled = playerCanAfford,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.widthIn(min = 80.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isUnlocked) "UPGRADE" else "BUILD FACTORY",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = GameFormatter.formatCoins(levelCost),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Upgrades Card Component
// -------------------------------------------------------------
@Composable
fun UpgradeItemCard(
    upgrade: UpgradeStateEntity,
    def: UpgradeDef,
    playerCoins: Double,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val levelCost = def.baseCost * (def.costMultiplier.pow(upgrade.level))
    val playerCanAfford = playerCoins >= levelCost

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("upgrade_card_${def.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(def.iconEmoji, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.primary) {
                        Text("Lvl ${upgrade.level}", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onBuy,
                enabled = playerCanAfford,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.widthIn(min = 75.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("UPGRADE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = GameFormatter.formatCoins(levelCost),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Spawners (Golden Chicken, Tractor, Balloon)
// -------------------------------------------------------------
@Composable
fun RandomEventSpawner(
    goldenChicken: Boolean,
    tractor: Boolean,
    balloon: Boolean,
    onClickChicken: () -> Unit,
    onClickTractor: () -> Unit,
    onClickBalloon: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().height(100.dp)) {
        // Floating Golden Chicken
        if (goldenChicken) {
            val chickenOffset = rememberInfiniteTransition(label = "chicken_bounce").animateFloat(
                initialValue = 0f,
                targetValue = -15f,
                animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "chicken_y"
            ).value

            Box(
                modifier = Modifier
                    .offset(x = 40.dp, y = (40.dp + chickenOffset.dp))
                    .shadow(8.dp, CircleShape)
                    .background(Color(0xFFFFD54F), CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { onClickChicken() }
                    .padding(8.dp)
                    .testTag("golden_chicken"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑🐔", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("BOOST!", color = Color(0xFFE65100), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Drifting Tractor
        if (tractor) {
            val infiniteTransition = rememberInfiniteTransition(label = "tractor_drive")
            val tractorProgress = infiniteTransition.animateFloat(
                initialValue = -100f,
                targetValue = 600f,
                animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Restart),
                label = "tractor_x"
            ).value

            Box(
                modifier = Modifier
                    .offset(x = tractorProgress.dp, y = 15.dp)
                    .shadow(10.dp, RoundedCornerShape(12.dp))
                    .background(Color(0xFF2E7D32), RoundedCornerShape(12.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                    .clickable { onClickTractor() }
                    .padding(8.dp)
                    .testTag("treasure_tractor"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚜💎", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("TAP ME", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Flying Balloon
        if (balloon) {
            val balloonBob = rememberInfiniteTransition(label = "balloon_bob").animateFloat(
                initialValue = 0f,
                targetValue = -25f,
                animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "balloon_y"
            ).value

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-30).dp, y = balloonBob.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Color(0xFFE53935), RoundedCornerShape(16.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                    .clickable { onClickBalloon() }
                    .padding(8.dp)
                    .testTag("flying_balloon"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎈🎁", fontSize = 22.sp)
                    Text("FREE GIFT", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// XP Level Indicator progress bar
// -------------------------------------------------------------
@Composable
fun XpProgressBar(
    level: Int,
    xp: Int,
    modifier: Modifier = Modifier
) {
    val xpRequired = level * 120
    val progress = if (xpRequired > 0) xp.toFloat() / xpRequired.toFloat() else 0f

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = "Level", tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Level $level",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                text = "$xp / $xpRequired XP",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = Color(0xFFFFD54F),
            trackColor = Color.White.copy(alpha = 0.3f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
        )
    }
}
