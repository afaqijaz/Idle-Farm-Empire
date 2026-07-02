package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.*
import com.example.data.model.*
import com.example.ui.components.*
import com.example.viewmodel.CoinAnim
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainGameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val crops by viewModel.cropsState.collectAsStateWithLifecycle()
    val animals by viewModel.animalsState.collectAsStateWithLifecycle()
    val factories by viewModel.factoriesState.collectAsStateWithLifecycle()
    val upgrades by viewModel.upgradesState.collectAsStateWithLifecycle()
    val missions by viewModel.missionsState.collectAsStateWithLifecycle()
    val achievements by viewModel.achievementsState.collectAsStateWithLifecycle()

    val currentTab by viewModel.selectedTab.collectAsStateWithLifecycle()

    // Screen popup triggers
    val showOffline by viewModel.showOfflineEarnings.collectAsStateWithLifecycle()
    val offlineVal by viewModel.offlineEarningsValue.collectAsStateWithLifecycle()
    val offlineSec by viewModel.offlineDurationSeconds.collectAsStateWithLifecycle()

    val showLvlUp by viewModel.showLevelUpDialog.collectAsStateWithLifecycle()
    val lvlUpVal by viewModel.levelUpValue.collectAsStateWithLifecycle()

    val showPrestige by viewModel.showPrestigeDialog.collectAsStateWithLifecycle()
    val showAchievements by viewModel.showAchievementsDialog.collectAsStateWithLifecycle()
    val showDailyRewards by viewModel.showDailyRewardsDialog.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsDialog.collectAsStateWithLifecycle()
    val showChests by viewModel.showChestsDialog.collectAsStateWithLifecycle()

    val coinAnims by viewModel.coinAnimations.collectAsStateWithLifecycle()

    val raining by viewModel.isRaining.collectAsStateWithLifecycle()
    val rainRemain by viewModel.rainRemainingSeconds.collectAsStateWithLifecycle()

    val goldenChicken by viewModel.goldenChickenSpawned.collectAsStateWithLifecycle()
    val tractor by viewModel.tractorSpawned.collectAsStateWithLifecycle()
    val balloon by viewModel.balloonSpawned.collectAsStateWithLifecycle()

    // Screen State for Chest animation
    var activeChestOpeningType by remember { mutableStateOf<String?>(null) } // "wood", "gold", "celestial"
    var chestOpeningResult by remember { mutableStateOf<String?>(null) }
    var chestState by remember { mutableStateOf("closed") } // "closed", "shaking", "open"

    // Dialog state for active missions panel overlay
    var showMissionsDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("main_game_scaffold"),
        bottomBar = {
            // Material 3 Bottom Navigation bar with navigation safe bar padding
            NavigationBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar"),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val tabsList = listOf(
                    Triple("farm", "Farm", "🌾"),
                    Triple("upgrades", "Upgrades", "⚡"),
                    Triple("animals", "Animals", "🐮"),
                    Triple("factories", "Factories", "🏭"),
                    Triple("shop", "Premium", "🛍️"),
                    Triple("profile", "Profile", "👤")
                )

                tabsList.forEach { (route, label, icon) ->
                    val selected = currentTab == route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectedTab.value = route },
                        icon = {
                            Text(
                                text = icon,
                                fontSize = if (selected) 24.sp else 18.sp,
                                modifier = Modifier.scale(if (selected) 1.2f else 1.0f)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main tab layouts switcher
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. TOP STATS HUD CARD
                HudHeaderBlock(
                    profile = profile,
                    onOpenSettings = { viewModel.showSettingsDialog.value = true },
                    onOpenAchievements = { viewModel.showAchievementsDialog.value = true },
                    onOpenDailyRewards = { viewModel.showDailyRewardsDialog.value = true },
                    onOpenPrestige = { viewModel.showPrestigeDialog.value = true }
                )

                // 2. MAIN ACTIVE TAB CONTENT LAYER
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentTab) {
                        "farm" -> {
                            FarmViewTab(
                                crops = crops,
                                profile = profile,
                                raining = raining,
                                rainRemain = rainRemain,
                                goldenChicken = goldenChicken,
                                tractor = tractor,
                                balloon = balloon,
                                coinAnims = coinAnims,
                                onCropBuy = { cropId -> viewModel.purchaseCrop(cropId) },
                                onCropHarvest = { cropId -> viewModel.harvestCrop(cropId) },
                                onTapBackground = { viewModel.tapFarm() },
                                onClickChicken = { viewModel.clickGoldenChicken() },
                                onClickTractor = { viewModel.clickTreasureTractor() },
                                onClickBalloon = { viewModel.clickBalloon() }
                            )
                        }
                        "upgrades" -> {
                            UpgradesViewTab(
                                upgrades = upgrades,
                                playerCoins = profile.coins,
                                onBuyUpgrade = { id -> viewModel.purchaseUpgrade(id) }
                            )
                        }
                        "animals" -> {
                            AnimalsViewTab(
                                animals = animals,
                                playerLevel = profile.level,
                                playerCoins = profile.coins,
                                onBuyAnimal = { id -> viewModel.purchaseAnimal(id) }
                            )
                        }
                        "factories" -> {
                            FactoriesViewTab(
                                factories = factories,
                                playerLevel = profile.level,
                                playerCoins = profile.coins,
                                onBuildFactory = { id -> viewModel.purchaseFactory(id) }
                            )
                        }
                        "shop" -> {
                            ShopViewTab(
                                profile = profile,
                                onBuyProduct = { id -> viewModel.purchaseProduct(id) }
                            )
                        }
                        "profile" -> {
                            ProfileViewTab(
                                profile = profile,
                                crops = crops,
                                animals = animals,
                                factories = factories,
                                onOpenPrestige = { viewModel.showPrestigeDialog.value = true }
                            )
                        }
                    }
                }
            }

            // 3. FLOATING SIDE ACTION OVERLAYS (Chest & Missions Board)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Chest floater
                FloatingActionButton(
                    onClick = { viewModel.showChestsDialog.value = true },
                    containerColor = Color(0xFFFFB74D),
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("chest_fab")
                ) {
                    Text("📦", fontSize = 24.sp)
                }

                // Missions Board Floater
                val activeClaimableMissions = missions.count { it.isCompleted && !it.isClaimed }
                Box {
                    FloatingActionButton(
                        onClick = { showMissionsDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.testTag("missions_fab")
                    ) {
                        Text("📋", fontSize = 24.sp)
                    }
                    if (activeClaimableMissions > 0) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(Color.Red, CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$activeClaimableMissions",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. FLOATING COIN ANIMATIONS DRAWER OVERLAY
            Canvas(modifier = Modifier.fillMaxSize().alpha(0f)) {} // dummy anchor
            coinAnims.forEach { anim ->
                var floatY by remember { mutableStateOf(0f) }
                val alphaVal by animateFloatAsState(
                    targetValue = 0f,
                    animationSpec = tween(1200, easing = EaseOutQuad),
                    label = "float_alpha"
                )
                LaunchedEffect(anim.id) {
                    floatY = 0f
                    // Smoothly animate floating up
                    val startTime = System.currentTimeMillis()
                    while (System.currentTimeMillis() - startTime < 1200) {
                        floatY -= 4f
                        delay(16)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.9f)
                            .align(Alignment.Center)
                    ) {
                        val colorText = if (anim.isCrit) Color(0xFFFFD54F) else if (anim.isDouble) Color(0xFF00E5FF) else Color.White
                        val scaleText = if (anim.isCrit) 1.5f else 1.0f
                        Text(
                            text = anim.label,
                            color = colorText,
                            fontSize = if (anim.isCrit) 20.sp else 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = LocalTextStyle.current.copy(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black,
                                    offset = Offset(3f, 3f),
                                    blurRadius = 4f
                                )
                            ),
                            modifier = Modifier
                                .offset(
                                    x = ((anim.xPercentage / 100f) * 300).dp,
                                    y = (((anim.yPercentage / 100f) * 400).dp + floatY.dp)
                                )
                                .scale(scaleText)
                        )
                    }
                }
            }

            // 5. ALL INTERACTIVE DIALOG MODAL CONTROLLERS
            // Welcome Back Offline Earnings Modal
            if (showOffline) {
                OfflineEarningsDialog(
                    offlineCoins = offlineVal,
                    durationSeconds = offlineSec,
                    onCollect = { double -> viewModel.collectOfflineEarnings(double) }
                )
            }

            // Level Up celebratory Dialog
            if (showLvlUp) {
                LevelUpDialog(
                    level = lvlUpVal,
                    onDismiss = { viewModel.showLevelUpDialog.value = false }
                )
            }

            // Prestige Shop Panel
            if (showPrestige) {
                PrestigeShopDialog(
                    viewModel = viewModel,
                    profile = profile,
                    onDismiss = { viewModel.showPrestigeDialog.value = false }
                )
            }

            // Achievements Panel
            if (showAchievements) {
                AchievementsDialog(
                    achievements = achievements,
                    onClaimReward = { id -> viewModel.claimAchievementReward(id) },
                    onDismiss = { viewModel.showAchievementsDialog.value = false }
                )
            }

            // Daily Login Panel
            if (showDailyRewards) {
                DailyRewardsDialog(
                    viewModel = viewModel,
                    profile = profile,
                    onDismiss = { viewModel.showDailyRewardsDialog.value = false }
                )
            }

            // Settings Board
            if (showSettings) {
                SettingsDialog(
                    viewModel = viewModel,
                    profile = profile,
                    onDismiss = { viewModel.showSettingsDialog.value = false }
                )
            }

            // Chest opening shop popup
            if (showChests) {
                ChestsDialog(
                    viewModel = viewModel,
                    profile = profile,
                    activeOpening = activeChestOpeningType,
                    chestState = chestState,
                    chestResult = chestOpeningResult,
                    onSelectChest = { type ->
                        activeChestOpeningType = type
                        chestState = "closed"
                        chestOpeningResult = null
                    },
                    onTriggerOpen = { cost ->
                        if (profile.gems >= cost) {
                            coroutineScope.launch {
                                chestState = "shaking"
                                delay(1200)
                                chestState = "open"
                                viewModel.purchaseAndOpenChest(activeChestOpeningType ?: "wood", cost) { result ->
                                    chestOpeningResult = result
                                }
                            }
                        }
                    },
                    onDismissChestOpening = {
                        activeChestOpeningType = null
                        chestOpeningResult = null
                        chestState = "closed"
                    },
                    onDismiss = { viewModel.showChestsDialog.value = false }
                )
            }

            // Missions Board Panel overlay
            if (showMissionsDialog) {
                MissionsDialog(
                    missions = missions,
                    onClaimReward = { id -> viewModel.claimMissionReward(id) },
                    onDismiss = { showMissionsDialog = false }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Header HUD Widget
// -------------------------------------------------------------
@Composable
fun HudHeaderBlock(
    profile: GameProfileEntity,
    onOpenSettings: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenPrestige: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)),
        shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            // Title & Quick Control Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🌾 Idle Farm Empire",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                // HUD Action Icons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onOpenPrestige, modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                        Text("🌟", fontSize = 18.sp)
                    }
                    IconButton(onClick = onOpenDailyRewards, modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                        Text("📅", fontSize = 18.sp)
                    }
                    IconButton(onClick = onOpenAchievements, modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                        Text("🏆", fontSize = 18.sp)
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                        Text("⚙️", fontSize = 18.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Resource Banks counters (Coins & Gems side by side)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Coins Card
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🪙", fontSize = 20.sp)
                        Column {
                            Text("COINS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                text = GameFormatter.formatCoins(profile.coins),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFD54F)
                            )
                        }
                    }
                }

                // Gems Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("💎", fontSize = 20.sp)
                        Column {
                            Text("GEMS", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                            Text(
                                text = "${profile.gems}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF00E5FF)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Level XP Progress
            XpProgressBar(level = profile.level, xp = profile.xp)
        }
    }
}

// -------------------------------------------------------------
// TAB 1: Farm View Layout
// -------------------------------------------------------------
@Composable
fun FarmViewTab(
    crops: List<CropStateEntity>,
    profile: GameProfileEntity,
    raining: Boolean,
    rainRemain: Int,
    goldenChicken: Boolean,
    tractor: Boolean,
    balloon: Boolean,
    coinAnims: List<CoinAnim>,
    onCropBuy: (String) -> Unit,
    onCropHarvest: (String) -> Unit,
    onTapBackground: () -> Unit,
    onClickChicken: () -> Unit,
    onClickTractor: () -> Unit,
    onClickBalloon: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onTapBackground() }
    ) {
        // Sky canvas & clouds
        AnimatedSkyBackground(modifier = Modifier.fillMaxWidth().height(220.dp))

        // Rain Overlays Particles
        if (raining) {
            val rainSway = rememberInfiniteTransition(label = "rain").animateFloat(
                initialValue = 0f,
                targetValue = 1000f,
                animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
                label = "rain_y"
            ).value

            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = rainSway % 150f
                for (x in 0..size.width.toInt() step 40) {
                    for (y in 0..size.height.toInt() step 120) {
                        val currentY = (y + step) % size.height
                        drawLine(
                            color = Color(0xFF81D4FA).copy(alpha = 0.6f),
                            start = Offset(x.toFloat(), currentY),
                            end = Offset(x.toFloat() - 10f, currentY + 30f),
                            strokeWidth = 2.5f
                        )
                    }
                }
            }

            // Rain banner
            Box(
                modifier = Modifier
                    .padding(12.dp)
                    .background(Color(0xFF0277BD).copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .align(Alignment.TopCenter)
            ) {
                Text(
                    text = "🌧️ RAIN EFFECT (2x Crop Speed): ${rainRemain}s remaining!",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Crops Scrolling Fields View
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 180.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF81C784).copy(alpha = 0.6f), // Lush grass top
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Active floating Spawners overlay list inside LazyColumn background area
            item {
                RandomEventSpawner(
                    goldenChicken = goldenChicken,
                    tractor = tractor,
                    balloon = balloon,
                    onClickChicken = onClickChicken,
                    onClickTractor = onClickTractor,
                    onClickBalloon = onClickBalloon
                )
            }

            items(CropDefs.ALL) { def ->
                val cropState = crops.find { it.cropId == def.id } ?: CropStateEntity(def.id)
                CropFieldCard(
                    crop = cropState,
                    def = def,
                    playerLevel = profile.level,
                    playerCoins = profile.coins,
                    onBuyUpgrade = { onCropBuy(def.id) },
                    onHarvest = { onCropHarvest(def.id) }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: Upgrades Tab view
// -------------------------------------------------------------
@Composable
fun UpgradesViewTab(
    upgrades: List<UpgradeStateEntity>,
    playerCoins: Double,
    onBuyUpgrade: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        items(UpgradeDefs.ALL) { def ->
            val upgradeState = upgrades.find { it.upgradeId == def.id } ?: UpgradeStateEntity(def.id)
            UpgradeItemCard(
                upgrade = upgradeState,
                def = def,
                playerCoins = playerCoins,
                onBuy = { onBuyUpgrade(def.id) }
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 3: Animals Tab view
// -------------------------------------------------------------
@Composable
fun AnimalsViewTab(
    animals: List<AnimalStateEntity>,
    playerLevel: Int,
    playerCoins: Double,
    onBuyAnimal: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        items(AnimalDefs.ALL) { def ->
            val animalState = animals.find { it.animalId == def.id } ?: AnimalStateEntity(def.id)
            AnimalCard(
                animal = animalState,
                def = def,
                playerLevel = playerLevel,
                playerCoins = playerCoins,
                onBuy = { onBuyAnimal(def.id) }
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 4: Factories Tab view
// -------------------------------------------------------------
@Composable
fun FactoriesViewTab(
    factories: List<FactoryStateEntity>,
    playerLevel: Int,
    playerCoins: Double,
    onBuildFactory: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        items(FactoryDefs.ALL) { def ->
            val factoryState = factories.find { it.factoryId == def.id } ?: FactoryStateEntity(def.id)
            FactoryCardItem(
                factory = factoryState,
                def = def,
                playerLevel = playerLevel,
                playerCoins = playerCoins,
                onBuy = { onBuildFactory(def.id) }
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 5: Shop tab view
// -------------------------------------------------------------
@Composable
fun ShopViewTab(
    profile: GameProfileEntity,
    onBuyProduct: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "🎁 Premium Store",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // Starter pack promo
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD4E157))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🚜 STARTER PACK (70% OFF)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Get 50,000 Coins, 250 Gems, and unlocked VIP Status instantly!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1B5E20)
                        )
                    }
                    Button(
                        onClick = { onBuyProduct("starter_pack") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Buy $0.99", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Double earnings forever
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD54F).copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎟️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Double Profits Forever", fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Multiplies every single item's yield by 2x permanently!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Button(
                        onClick = { onBuyProduct("double_income_forever") },
                        enabled = !profile.doubleIncomeForever
                    ) {
                        Text(if (profile.doubleIncomeForever) "OWNED" else "$1.99")
                    }
                }
            }
        }

        // Gem packages
        item {
            Text("💎 Gem Bundles", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        val gemsList = listOf(
            Triple("gems_small", "Pile of Gems (+100)", "$0.99"),
            Triple("gems_medium", "Sack of Gems (+500)", "$2.99"),
            Triple("gems_large", "Vault of Gems (+2000)", "$9.99")
        )

        items(gemsList) { (id, label, price) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💎", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Button(onClick = { onBuyProduct(id) }) {
                        Text(price, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 6: Player profile view
// -------------------------------------------------------------
@Composable
fun ProfileViewTab(
    profile: GameProfileEntity,
    crops: List<CropStateEntity>,
    animals: List<AnimalStateEntity>,
    factories: List<FactoryStateEntity>,
    onOpenPrestige: () -> Unit
) {
    val totalCropsBought = crops.sumOf { it.level }
    val totalAnimalsUnlocked = animals.count { it.level > 0 }
    val totalFactoriesBuild = factories.count { it.level > 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "👤 Farmer Profile",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("🚜 Farm Statistics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                Divider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Farm Level", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("Level ${profile.level}", fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Fields Upgraded", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("$totalCropsBought Fields", fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Active Animals Raised", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("$totalAnimalsUnlocked Animals", fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Industrial Factories Active", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("$totalFactoriesBuild Factories", fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Rebirths/Prestige Count", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${profile.prestigeCount} Times", fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Prestige Points Banked", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${profile.prestigePoints} Points 🌟", fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                }
            }
        }

        // Rebirth/Prestige promo
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFF9800).copy(alpha = 0.12f))
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌟 Farm Rebirth / Prestige", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = Color(0xFFFF9800))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Sacrifice current farm progression to unlock permanent global earnings multipliers!",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenPrestige,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Prestige Portal", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// POPUP DIALOGS (Offline, Level Up, Prestige, achievements, Daily, Settings, Chests, Missions)
// -------------------------------------------------------------

@Composable
fun OfflineEarningsDialog(
    offlineCoins: Double,
    durationSeconds: Long,
    onCollect: (Boolean) -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🌾 Welcome Back! 🌾", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4CAF50))
                Spacer(modifier = Modifier.height(8.dp))
                
                val durationHrs = durationSeconds / 3600
                val durationMins = (durationSeconds % 3600) / 60
                Text(
                    text = "Your farm generated revenue for $durationHrs hrs $durationMins mins while you were away!",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .background(Color(0xFFFFF9C4), RoundedCornerShape(16.dp))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🪙 YOU EARNED:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF57C00))
                        Text(
                            text = "${GameFormatter.formatCoins(offlineCoins)} Coins",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF57C00)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Double rewards button (Ad simulation is automatic)
                    Button(
                        onClick = { onCollect(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🎬 Watch Ad to Double: ${GameFormatter.formatCoins(offlineCoins * 2.0)}!", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }

                    // Regular collect
                    OutlinedButton(
                        onClick = { onCollect(false) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Collect Regular Value", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LevelUpDialog(
    level: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Celeb text
                Text("🎉 LEVEL UP! 🎉", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color(0xFF81C784), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$level",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Your farm empire scales up! You unlocked higher crop tiers, factories, and received free gems!",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF1B5E20)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFFB3E5FC), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("🎁 Level Reward: +15 💎 Gems!", fontWeight = FontWeight.ExtraBold, color = Color(0xFF0277BD), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("FANTASTIC!", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun PrestigeShopDialog(
    viewModel: GameViewModel,
    profile: GameProfileEntity,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🌟 Prestige Portal", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Stats and Computed prestige points
                val computedPoints = viewModel.getPrestigePointsCalculated()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFF9800).copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Current Coins: ${GameFormatter.formatCoins(profile.coins)}")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PRESTIGE YIELD: +$computedPoints Points 🌟",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE65100),
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.executePrestigeRebirth() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                            enabled = computedPoints > 0
                        ) {
                            Text("REBIRTH NOW", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("🌟 Prestige Shop (Points: ${profile.prestigePoints})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(6.dp))

                // Scroll list of prestige shop items
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState())
                ) {
                    PrestigeShopDefs.ALL.forEach { item ->
                        val claimed = viewModel.isPrestigeShopItemClaimed(item.id)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.emoji, fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(item.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                                Button(
                                    onClick = { viewModel.purchasePrestigeShopItem(item.id) },
                                    enabled = !claimed && profile.prestigePoints >= item.cost,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(if (claimed) "Claimed" else "Cost ${item.cost}🌟", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsDialog(
    achievements: List<AchievementStateEntity>,
    onClaimReward: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🏆 Achievements List", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 350.dp)
                ) {
                    items(AchievementDefs.ALL) { def ->
                        val ach = achievements.find { it.achievementId == def.id } ?: AchievementStateEntity(def.id)
                        val progress = if (def.targetValue > 0) (ach.currentValue / def.targetValue).coerceIn(0.0, 1.0) else 0.0

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(def.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LinearProgressIndicator(
                                            progress = { progress.toFloat() },
                                            modifier = Modifier.weight(1f).height(5.dp).clip(CircleShape),
                                            color = Color(0xFFFFD54F)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${(progress * 100).toInt()}%", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onClaimReward(def.id) },
                                    enabled = ach.isCompleted && !ach.isClaimed,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(if (ach.isClaimed) "Claimed" else if (ach.isCompleted) "Get +${def.gemReward}💎" else "Lock", fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardsDialog(
    viewModel: GameViewModel,
    profile: GameProfileEntity,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📅 Daily Rewards", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Text("Claim beautiful rewards every 24 hours of login!", fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                // Scroll grid of rewards
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyRewardDefs.ALL.forEach { reward ->
                        val isClaimed = profile.lastDailyClaimDay >= reward.dayNumber
                        val isToday = (profile.lastDailyClaimDay % 7) + 1 == reward.dayNumber && viewModel.canClaimDailyReward()

                        Card(
                            modifier = Modifier
                                .width(90.dp)
                                .height(120.dp)
                                .border(
                                    width = if (isToday) 2.dp else 1.dp,
                                    color = if (isToday) Color(0xFF4CAF50) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isClaimed) Color(0xFFC8E6C9) else if (isToday) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Day ${reward.dayNumber}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Text(reward.iconEmoji, fontSize = 28.sp)
                                Text(
                                    text = if (reward.rewardType == "COINS") "+Coins" else if (reward.rewardType == "GEMS") "+${reward.amount.toInt()}💎" else "+🌟",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.claimDailyReward() },
                    enabled = viewModel.canClaimDailyReward(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (viewModel.canClaimDailyReward()) "CLAIM TODAY'S REWARD!" else "NEXT REWARD TOMORROW", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    viewModel: GameViewModel,
    profile: GameProfileEntity,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚙️ Settings", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Divider()

                // Toggles
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Sound FX", fontWeight = FontWeight.Bold)
                    Switch(checked = profile.soundEnabled, onCheckedChange = { viewModel.toggleSound() })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Background Music", fontWeight = FontWeight.Bold)
                    Switch(checked = profile.musicEnabled, onCheckedChange = { viewModel.toggleMusic() })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Cloud Sync Backup", fontWeight = FontWeight.Bold)
                    Button(onClick = { viewModel.saveGameProgressDirect() }, shape = RoundedCornerShape(8.dp)) {
                        Text("SAVE NOW", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider()

                Text("Support & Privacy", fontWeight = FontWeight.Bold)
                Text("Version: 1.0.0 Stable (AI Studio Build)\nPrivacy Policy: Compliant with Google Play Store standards.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun ChestsDialog(
    viewModel: GameViewModel,
    profile: GameProfileEntity,
    activeOpening: String?,
    chestState: String,
    chestResult: String?,
    onSelectChest: (String) -> Unit,
    onTriggerOpen: (Int) -> Unit,
    onDismissChestOpening: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = if (activeOpening == null) onDismiss else onDismissChestOpening) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (activeOpening == null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🎁 Mystery Chests", fontWeight = FontWeight.Black, fontSize = 20.sp)
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }

                    Text("Buy chest with gems and win premium boosters!", fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Wood Chest
                        Card(modifier = Modifier.clickable { onSelectChest("wood") }) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🪵📦", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Wooden Chest", fontWeight = FontWeight.Bold)
                                    Text("Contains basic coins rewards", fontSize = 10.sp)
                                }
                                Button(onClick = { onSelectChest("wood") }) { Text("Cost 10💎", fontSize = 9.sp) }
                            }
                        }

                        // Gold Chest
                        Card(modifier = Modifier.clickable { onSelectChest("gold") }) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("👑📦", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Golden Chest", fontWeight = FontWeight.Bold)
                                    Text("Contains large coins & free gems!", fontSize = 10.sp)
                                }
                                Button(onClick = { onSelectChest("gold") }) { Text("Cost 50💎", fontSize = 9.sp) }
                            }
                        }

                        // Celestial Chest
                        Card(modifier = Modifier.clickable { onSelectChest("celestial") }) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("🌌📦", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Celestial Chest", fontWeight = FontWeight.Bold)
                                    Text("Ultimate coins, gems, and 2x Permanent multi!", fontSize = 10.sp)
                                }
                                Button(onClick = { onSelectChest("celestial") }) { Text("Cost 200💎", fontSize = 9.sp) }
                            }
                        }
                    }
                } else {
                    // Shaking chest animation screen
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${activeOpening.uppercase()} CHEST",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        val shakeAngle by animateFloatAsState(
                            targetValue = if (chestState == "shaking") 15f else 0f,
                            animationSpec = if (chestState == "shaking") {
                                infiniteRepeatable(tween(100, easing = LinearEasing), RepeatMode.Reverse)
                            } else {
                                tween(0)
                            },
                            label = "chest_shake"
                        )

                        Text(
                            text = if (chestState == "open") "🔓🎁" else "🔒📦",
                            fontSize = 80.sp,
                            modifier = Modifier.rotate(shakeAngle)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        if (chestState == "closed") {
                            val cost = if (activeOpening == "wood") 10 else if (activeOpening == "gold") 50 else 200
                            Text("Unlock this chest for $cost Gems?")
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onDismissChestOpening) { Text("Cancel") }
                                Button(onClick = { onTriggerOpen(cost) }, enabled = profile.gems >= cost) { Text("Open Chest") }
                            }
                        } else if (chestState == "shaking") {
                            Text("SHAKING CHEST...", fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                        } else if (chestState == "open") {
                            Text("CHEST UNLOCKED!", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = chestResult ?: "",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onDismissChestOpening) { Text("AWESOME") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionsDialog(
    missions: List<MissionStateEntity>,
    onClaimReward: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📋 Missions Board", fontWeight = FontWeight.Black, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 350.dp)
                ) {
                    items(missions) { mission ->
                        val def = (MissionDefs.DAILY + MissionDefs.WEEKLY).find { it.id == mission.missionId } ?: return@items
                        val progress = if (def.targetValue > 0) (mission.currentValue.toDouble() / def.targetValue.toDouble()).coerceIn(0.0, 1.0) else 0.0

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.description, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LinearProgressIndicator(
                                            progress = { progress.toFloat() },
                                            modifier = Modifier.weight(1f).height(5.dp).clip(CircleShape),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("${mission.currentValue}/${def.targetValue}", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onClaimReward(mission.missionId) },
                                    enabled = mission.isCompleted && !mission.isClaimed,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(if (mission.isClaimed) "Claimed" else if (mission.isCompleted) "Get +${def.rewardGems}💎" else "Active", fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
