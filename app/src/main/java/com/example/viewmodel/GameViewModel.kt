package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.database.*
import com.example.data.model.*
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database: GameDatabase by lazy {
        Room.databaseBuilder(
            application.applicationContext,
            GameDatabase::class.java,
            "idle_farm_empire_db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository: GameRepository by lazy {
        GameRepository(database.gameDao())
    }

    // -------------------------------------------------------------
    // UI State Observables
    // -------------------------------------------------------------
    private val _profileState = MutableStateFlow(GameProfileEntity())
    val profileState: StateFlow<GameProfileEntity> = _profileState.asStateFlow()

    private val _cropsState = MutableStateFlow<List<CropStateEntity>>(emptyList())
    val cropsState: StateFlow<List<CropStateEntity>> = _cropsState.asStateFlow()

    private val _animalsState = MutableStateFlow<List<AnimalStateEntity>>(emptyList())
    val animalsState: StateFlow<List<AnimalStateEntity>> = _animalsState.asStateFlow()

    private val _factoriesState = MutableStateFlow<List<FactoryStateEntity>>(emptyList())
    val factoriesState: StateFlow<List<FactoryStateEntity>> = _factoriesState.asStateFlow()

    private val _upgradesState = MutableStateFlow<List<UpgradeStateEntity>>(emptyList())
    val upgradesState: StateFlow<List<UpgradeStateEntity>> = _upgradesState.asStateFlow()

    private val _missionsState = MutableStateFlow<List<MissionStateEntity>>(emptyList())
    val missionsState: StateFlow<List<MissionStateEntity>> = _missionsState.asStateFlow()

    private val _achievementsState = MutableStateFlow<List<AchievementStateEntity>>(emptyList())
    val achievementsState: StateFlow<List<AchievementStateEntity>> = _achievementsState.asStateFlow()

    // -------------------------------------------------------------
    // Temporary Game Screen States
    // -------------------------------------------------------------
    var selectedTab = MutableStateFlow("farm") // "farm", "upgrades", "animals", "factories", "shop", "profile"
    
    // Dialog / Overlay triggers
    val showOfflineEarnings = MutableStateFlow(false)
    val offlineEarningsValue = MutableStateFlow(0.0)
    val offlineDurationSeconds = MutableStateFlow(0L)

    val showLevelUpDialog = MutableStateFlow(false)
    val levelUpValue = MutableStateFlow(1)

    val showPrestigeDialog = MutableStateFlow(false)
    val showAchievementsDialog = MutableStateFlow(false)
    val showDailyRewardsDialog = MutableStateFlow(false)
    val showSettingsDialog = MutableStateFlow(false)
    val showChestsDialog = MutableStateFlow(false)

    // Floating Coins Animation Triggers
    // Holds screen-space coordinate or indicator to render floating coin text animation
    val coinAnimations = MutableStateFlow<List<CoinAnim>>(emptyList())

    // Active Random Events
    val isRaining = MutableStateFlow(false)
    var rainRemainingSeconds = MutableStateFlow(0)

    val goldenChickenSpawned = MutableStateFlow(false)
    val tractorSpawned = MutableStateFlow(false)
    val balloonSpawned = MutableStateFlow(false)

    // Game Engine Ticker Job
    private var tickerJob: Job? = null
    private var autosaveJob: Job? = null

    init {
        loadAndInitializeGame()
    }

    private fun loadAndInitializeGame() {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()

            // Connect database Flows to memory StateFlows
            launch {
                repository.profileFlow.filterNotNull().collect {
                    _profileState.value = it
                }
            }
            launch {
                repository.cropsFlow.collect {
                    _cropsState.value = it
                }
            }
            launch {
                repository.animalsFlow.collect {
                    _animalsState.value = it
                }
            }
            launch {
                repository.factoriesFlow.collect {
                    _factoriesState.value = it
                }
            }
            launch {
                repository.upgradesFlow.collect {
                    _upgradesState.value = it
                }
            }
            launch {
                repository.missionsFlow.collect {
                    _missionsState.value = it
                }
            }
            launch {
                repository.achievementsFlow.collect {
                    _achievementsState.value = it
                }
            }

            // Give a short delay for DB flow connection before running offline calculation
            delay(300)

            calculateOfflineEarnings()
            startTicker()
            startAutosave()
        }
    }

    // -------------------------------------------------------------
    // Game Loop (Ticking 10 times a second / 100ms interval)
    // -------------------------------------------------------------
    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var secondCounter = 0
            while (true) {
                delay(100)
                secondCounter += 100

                // 1. Process Crop Growing Ticks
                tickCrops(0.1f)

                // 2. Process Passive Generation (once per second)
                if (secondCounter >= 1000) {
                    secondCounter = 0
                    tickPassiveIncome()
                    tickActiveEvents()
                }
            }
        }
    }

    private fun startAutosave() {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            while (true) {
                delay(8000) // Autosave every 8 seconds
                saveGameProgressDirect()
            }
        }
    }

    private fun tickCrops(deltaSeconds: Float) {
        val crops = _cropsState.value.toMutableList()
        val profile = _profileState.value
        val speedLvl = getUpgradeLevel("crop_speed")
        val autoCollectLvl = getUpgradeLevel("auto_collect")

        // Rain boost gives 2x growth speed
        val rainMultiplier = if (isRaining.value) 2.0f else 1.0f
        // Base upgrade speed: reduces growth time by 3% per level
        val upgradeSpeedReduction = (1.0f - (speedLvl * 0.03f)).coerceAtLeast(0.3f)

        var changed = false
        val updatedCrops = crops.map { crop ->
            if (crop.level > 0 && crop.progress < 1.0f) {
                val cropDef = CropDefs.ALL.find { it.id == crop.cropId }
                if (cropDef != null) {
                    val actualDuration = cropDef.growthDurationSeconds * upgradeSpeedReduction
                    val increment = (deltaSeconds / actualDuration) * rainMultiplier
                    val nextProgress = (crop.progress + increment).coerceAtMost(1.0f)
                    
                    changed = true
                    val updatedCrop = crop.copy(progress = nextProgress)

                    // Auto collect if fully grown
                    if (nextProgress >= 1.0f && autoCollectLvl > 0) {
                        viewModelScope.launch {
                            harvestCrop(crop.cropId, isAuto = true)
                        }
                    }
                    updatedCrop
                } else crop
            } else crop
        }

        if (changed) {
            _cropsState.value = updatedCrops
        }
    }

    private fun tickPassiveIncome() {
        // Animals generate income passively every second
        var passiveGains = 0.0
        val animals = _animalsState.value
        val factories = _factoriesState.value
        val profile = _profileState.value

        animals.forEach { animal ->
            if (animal.level > 0) {
                val def = AnimalDefs.ALL.find { it.id == animal.animalId }
                if (def != null) {
                    var animalIncome = def.baseIncome * animal.level

                    // Apply factory multipliers
                    factories.forEach { factory ->
                        if (factory.level > 0) {
                            val factDef = FactoryDefs.ALL.find { it.id == factory.factoryId }
                            if (factDef != null && factDef.targetType == "animal" && factDef.targetDetails.contains(animal.animalId)) {
                                animalIncome *= (factDef.multiplier * factory.level)
                            }
                        }
                    }

                    // Apply Prestige items multiplier
                    val prestigeBonus = 1.0 + (profile.prestigePoints * 0.20)
                    val shopBonus = getPrestigeShopMultiplier()
                    val doubleForever = if (profile.doubleIncomeForever) 2.0 else 1.0

                    animalIncome *= prestigeBonus * shopBonus * doubleForever
                    passiveGains += animalIncome
                }
            }
        }

        if (passiveGains > 0) {
            addCoins(passiveGains)
            updateMissionsProgress("collect", passiveGains.toLong())
            updateAchievementsProgress("coins", passiveGains)
        }
    }

    private fun tickActiveEvents() {
        // Rain ticker
        if (isRaining.value) {
            val remain = rainRemainingSeconds.value - 1
            if (remain <= 0) {
                isRaining.value = false
                rainRemainingSeconds.value = 0
            } else {
                rainRemainingSeconds.value = remain
            }
        } else {
            // 2% chance per second to trigger Rain
            if (Random.nextFloat() < 0.015f) {
                isRaining.value = true
                rainRemainingSeconds.value = 30 // 30 seconds of rain
            }
        }

        // 1% chance per second to spawn Golden Chicken
        if (!goldenChickenSpawned.value && Random.nextFloat() < 0.012f) {
            goldenChickenSpawned.value = true
        }

        // 1% chance per second to spawn Treasure Tractor
        if (!tractorSpawned.value && Random.nextFloat() < 0.008f) {
            tractorSpawned.value = true
        }

        // 1.5% chance per second to spawn Balloon
        if (!balloonSpawned.value && Random.nextFloat() < 0.015f) {
            balloonSpawned.value = true
        }
    }

    // -------------------------------------------------------------
    // Tap to Earn Logic
    // -------------------------------------------------------------
    fun tapFarm() {
        val profile = _profileState.value
        val farmerSpeedLvl = getUpgradeLevel("farmer_speed")
        val doubleTapLvl = getUpgradeLevel("double_coins")

        // Tap formula: 1 coin base + 1.5 per level of farmer speed upgrade
        var tapEarnings = (1.0 + (profile.level * 0.5)) * (1.0 + (farmerSpeedLvl * 0.15))

        // Check for Double Tap chance
        val doubleChance = doubleTapLvl * 0.02 // 2% per level
        var isDouble = false
        if (Random.nextDouble() < doubleChance) {
            tapEarnings *= 2.0
            isDouble = true
        }

        // Apply global permanent modifiers
        val prestigeBonus = 1.0 + (profile.prestigePoints * 0.20)
        val shopBonus = getPrestigeShopMultiplier()
        val doubleForever = if (profile.doubleIncomeForever) 2.0 else 1.0

        tapEarnings *= prestigeBonus * shopBonus * doubleForever

        addCoins(tapEarnings)
        addXp(1)

        // Spawn a coin float text animation
        val randomX = Random.nextInt(20, 80)
        val randomY = Random.nextInt(40, 60)
        val anim = CoinAnim(
            id = System.currentTimeMillis() + Random.nextLong(0, 10000),
            label = "+${GameFormatter.formatCoins(tapEarnings)}",
            xPercentage = randomX,
            yPercentage = randomY,
            isDouble = isDouble
        )
        coinAnimations.value = coinAnimations.value + anim
        viewModelScope.launch {
            delay(1200)
            coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
        }

        // Check Missions & Achievements
        updateMissionsProgress("tap", 1)
    }

    // -------------------------------------------------------------
    // Harvesting Crops
    // -------------------------------------------------------------
    fun harvestCrop(cropId: String, isAuto: Boolean = false) {
        val cropList = _cropsState.value
        val index = cropList.indexOfFirst { it.cropId == cropId }
        if (index == -1) return

        val crop = cropList[index]
        if (crop.level <= 0 || crop.progress < 1.0f) return

        val def = CropDefs.ALL.find { it.id == cropId } ?: return

        // 1. Calculate Crop Value
        val valLvl = getUpgradeLevel("crop_value")
        val sizeLvl = getUpgradeLevel("harvest_size")
        val critLvl = getUpgradeLevel("critical_harvest")

        // Growth value: baseIncome * level
        var baseRevenue = def.baseIncome * crop.level
        // Value upgrade adds +10% revenue per level
        baseRevenue *= (1.0 + (valLvl * 0.10))
        // Harvest size adds +5% per level
        baseRevenue *= (1.0 + (sizeLvl * 0.05))

        // Apply factory multipliers
        val factories = _factoriesState.value
        factories.forEach { factory ->
            if (factory.level > 0) {
                val factDef = FactoryDefs.ALL.find { id -> id.id == factory.factoryId }
                if (factDef != null && factDef.targetType == "crop" && factDef.targetDetails.contains(cropId)) {
                    baseRevenue *= (factDef.multiplier * factory.level)
                }
            }
        }

        // Crit harvest chance (1.5% per level) to get 5x coins
        val critChance = critLvl * 0.015
        var isCrit = false
        if (Random.nextDouble() < critChance) {
            baseRevenue *= 5.0
            isCrit = true
        }

        // Apply Prestige modifiers
        val profile = _profileState.value
        val prestigeBonus = 1.0 + (profile.prestigePoints * 0.20)
        val shopBonus = getPrestigeShopMultiplier()
        val doubleForever = if (profile.doubleIncomeForever) 2.0 else 1.0

        baseRevenue *= prestigeBonus * shopBonus * doubleForever

        // Give coins
        addCoins(baseRevenue)
        // Give XP (crops give XP based on tier)
        val tierIndex = CropDefs.ALL.indexOf(def) + 1
        addXp(tierIndex * crop.level)

        // Reset Crop Progress
        val updatedCrops = cropList.toMutableList()
        updatedCrops[index] = crop.copy(progress = 0.0f)
        _cropsState.value = updatedCrops

        // Trigger float text animation
        val randomX = Random.nextInt(15, 85)
        val randomY = Random.nextInt(35, 55)
        val anim = CoinAnim(
            id = System.currentTimeMillis() + Random.nextLong(0, 100000),
            label = "+${GameFormatter.formatCoins(baseRevenue)}",
            xPercentage = randomX,
            yPercentage = randomY,
            isCrit = isCrit,
            cropEmoji = if (isCrit) def.name else null
        )
        coinAnimations.value = coinAnimations.value + anim
        viewModelScope.launch {
            delay(1200)
            coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
        }

        // Update Missions & Achievements
        updateMissionsProgress("harvest", 1)
        updateAchievementsProgress("harvest", 1.0)
        updateAchievementsProgress("coins", baseRevenue)
    }

    // -------------------------------------------------------------
    // Economy Purchasing: Crops, Animals, Factories, Upgrades
    // -------------------------------------------------------------
    fun purchaseCrop(cropId: String) {
        val profile = _profileState.value
        val crops = _cropsState.value
        val index = crops.indexOfFirst { it.cropId == cropId }
        if (index == -1) return

        val crop = crops[index]
        val def = CropDefs.ALL.find { it.id == cropId } ?: return

        if (profile.level < def.unlockLevel) return

        val cost = getCropCost(cropId, crop.level)
        if (profile.coins >= cost) {
            deductCoins(cost)
            
            val updatedCrops = crops.toMutableList()
            updatedCrops[index] = crop.copy(level = crop.level + 1)
            _cropsState.value = updatedCrops

            addXp(10)
            updateMissionsProgress("upgrade", 1)
            
            // Trigger auto-save on major purchase
            saveGameProgressDirect()
        }
    }

    fun purchaseAnimal(animalId: String) {
        val profile = _profileState.value
        val animals = _animalsState.value
        val index = animals.indexOfFirst { it.animalId == animalId }
        if (index == -1) return

        val animal = animals[index]
        val def = AnimalDefs.ALL.find { it.id == animalId } ?: return

        if (profile.level < def.unlockLevel) return

        val cost = getAnimalCost(animalId, animal.level)
        if (profile.coins >= cost) {
            deductCoins(cost)

            val updatedAnimals = animals.toMutableList()
            updatedAnimals[index] = animal.copy(level = animal.level + 1)
            _animalsState.value = updatedAnimals

            addXp(30)
            
            if (animalId == "cow" && animal.level == 0) {
                updateMissionsProgress("unlock_cow", 1)
            }
            
            // Count unique unlocked animals
            val uniqueUnlockedCount = updatedAnimals.count { it.level > 0 }
            updateAchievementsProgress("animals", uniqueUnlockedCount.toDouble())

            saveGameProgressDirect()
        }
    }

    fun purchaseFactory(factoryId: String) {
        val profile = _profileState.value
        val factories = _factoriesState.value
        val index = factories.indexOfFirst { it.factoryId == factoryId }
        if (index == -1) return

        val factory = factories[index]
        val def = FactoryDefs.ALL.find { it.id == factoryId } ?: return

        if (profile.level < def.unlockLevel) return

        val cost = getFactoryCost(factoryId, factory.level)
        if (profile.coins >= cost) {
            deductCoins(cost)

            val updatedFactories = factories.toMutableList()
            updatedFactories[index] = factory.copy(level = factory.level + 1)
            _factoriesState.value = updatedFactories

            addXp(100)
            updateMissionsProgress("build_factory", 1)

            val uniqueUnlockedCount = updatedFactories.count { it.level > 0 }
            updateAchievementsProgress("factories", uniqueUnlockedCount.toDouble())

            saveGameProgressDirect()
        }
    }

    fun purchaseUpgrade(upgradeId: String) {
        val profile = _profileState.value
        val upgrades = _upgradesState.value
        val index = upgrades.indexOfFirst { it.upgradeId == upgradeId }
        if (index == -1) return

        val upgrade = upgrades[index]
        val def = UpgradeDefs.ALL.find { it.id == upgradeId } ?: return

        val cost = getUpgradeCost(upgradeId, upgrade.level)
        if (profile.coins >= cost) {
            deductCoins(cost)

            val updatedUpgrades = upgrades.toMutableList()
            updatedUpgrades[index] = upgrade.copy(level = upgrade.level + 1)
            _upgradesState.value = updatedUpgrades

            saveGameProgressDirect()
        }
    }

    // -------------------------------------------------------------
    // Formulas
    // -------------------------------------------------------------
    fun getCropCost(cropId: String, currentLevel: Int): Double {
        val def = CropDefs.ALL.find { it.id == cropId } ?: return 0.0
        return def.baseCost * (1.15.pow(currentLevel))
    }

    fun getAnimalCost(animalId: String, currentLevel: Int): Double {
        val def = AnimalDefs.ALL.find { it.id == animalId } ?: return 0.0
        return def.baseCost * (1.30.pow(currentLevel))
    }

    fun getFactoryCost(factoryId: String, currentLevel: Int): Double {
        val def = FactoryDefs.ALL.find { it.id == factoryId } ?: return 0.0
        return def.baseCost * (1.60.pow(currentLevel))
    }

    fun getUpgradeCost(upgradeId: String, currentLevel: Int): Double {
        val def = UpgradeDefs.ALL.find { it.id == upgradeId } ?: return 0.0
        return def.baseCost * (def.costMultiplier.pow(currentLevel))
    }

    private fun getUpgradeLevel(id: String): Int {
        return _upgradesState.value.find { it.upgradeId == id }?.level ?: 0
    }

    // -------------------------------------------------------------
    // Active Spawners Event Click Logic
    // -------------------------------------------------------------
    fun clickGoldenChicken() {
        if (!goldenChickenSpawned.value) return
        goldenChickenSpawned.value = false

        // Spawns 10x level coin tap value
        val profile = _profileState.value
        val farmerSpeedLvl = getUpgradeLevel("farmer_speed")
        var bonus = (1.0 + (profile.level * 0.5)) * (1.0 + (farmerSpeedLvl * 0.15)) * 12.0
        
        val prestigeBonus = 1.0 + (profile.prestigePoints * 0.20)
        val shopBonus = getPrestigeShopMultiplier()
        bonus *= prestigeBonus * shopBonus

        addCoins(bonus)
        
        // Floating Anim
        val anim = CoinAnim(
            id = System.currentTimeMillis(),
            label = "🐔 GOLDEN CHICKEN BOOST: +${GameFormatter.formatCoins(bonus)}!",
            xPercentage = 50,
            yPercentage = 40,
            isCrit = true
        )
        coinAnimations.value = coinAnimations.value + anim
        viewModelScope.launch {
            delay(1500)
            coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
        }
    }

    fun clickTreasureTractor() {
        if (!tractorSpawned.value) return
        tractorSpawned.value = false

        // Drops 15 - 35 hard Gems!
        val rewardGems = Random.nextInt(15, 36)
        _profileState.value = _profileState.value.copy(
            gems = _profileState.value.gems + rewardGems
        )

        // Floating Anim
        val anim = CoinAnim(
            id = System.currentTimeMillis(),
            label = "🚜 TRACTOR TREASURE: +$rewardGems 💎!",
            xPercentage = 50,
            yPercentage = 40,
            isCrit = true
        )
        coinAnimations.value = coinAnimations.value + anim
        viewModelScope.launch {
            delay(1500)
            coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
        }
    }

    fun clickBalloon() {
        if (!balloonSpawned.value) return
        balloonSpawned.value = false

        // Balloon drops a randomized booster: either coins or gems
        val isCoins = Random.nextBoolean()
        val profile = _profileState.value
        if (isCoins) {
            val boost = (1.0 + profile.level * 3.0) * 1000.0 * (1.0 + profile.prestigePoints * 0.20)
            addCoins(boost)
            val anim = CoinAnim(
                id = System.currentTimeMillis(),
                label = "🎈 BALLOON DROP: +${GameFormatter.formatCoins(boost)} 🪙!",
                xPercentage = 50,
                yPercentage = 45,
                isCrit = true
            )
            coinAnimations.value = coinAnimations.value + anim
            viewModelScope.launch {
                delay(1500)
                coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
            }
        } else {
            val rewardGems = Random.nextInt(5, 16)
            _profileState.value = _profileState.value.copy(
                gems = _profileState.value.gems + rewardGems
            )
            val anim = CoinAnim(
                id = System.currentTimeMillis(),
                label = "🎈 BALLOON DROP: +$rewardGems 💎!",
                xPercentage = 50,
                yPercentage = 45,
                isCrit = true
            )
            coinAnimations.value = coinAnimations.value + anim
            viewModelScope.launch {
                delay(1500)
                coinAnimations.value = coinAnimations.value.filter { it.id != anim.id }
            }
        }
    }

    // -------------------------------------------------------------
    // Coin and Level modifiers
    // -------------------------------------------------------------
    private fun addCoins(amount: Double) {
        _profileState.value = _profileState.value.copy(
            coins = _profileState.value.coins + amount
        )
    }

    private fun deductCoins(amount: Double) {
        _profileState.value = _profileState.value.copy(
            coins = max(0.0, _profileState.value.coins - amount)
        )
    }

    private fun addXp(amount: Int) {
        val currentProfile = _profileState.value
        var newXp = currentProfile.xp + amount
        var currentLevel = currentProfile.level
        var xpRequired = getXpRequired(currentLevel)

        var leveledUp = false
        while (newXp >= xpRequired) {
            newXp -= xpRequired
            currentLevel += 1
            xpRequired = getXpRequired(currentLevel)
            leveledUp = true
        }

        if (leveledUp) {
            levelUpValue.value = currentLevel
            showLevelUpDialog.value = true
            _profileState.value = currentProfile.copy(
                level = currentLevel,
                xp = newXp,
                gems = currentProfile.gems + 15 // 15 Gems reward on Level Up!
            )
            
            // Check level missions
            updateMissionsProgress("level", currentLevel.toLong())
        } else {
            _profileState.value = currentProfile.copy(xp = newXp)
        }
    }

    private fun getXpRequired(lvl: Int): Int {
        return lvl * 120
    }

    // -------------------------------------------------------------
    // Mission Progression Tracking
    // -------------------------------------------------------------
    fun updateMissionsProgress(type: String, addition: Long) {
        val missions = _missionsState.value.toMutableList()
        var changed = false
        val updatedMissions = missions.map { mission ->
            val def = (MissionDefs.DAILY + MissionDefs.WEEKLY).find { it.id == mission.missionId }
            if (def != null && def.targetType == type && !mission.isCompleted) {
                val nextVal = mission.currentValue + addition
                val completed = nextVal >= def.targetValue
                changed = true
                mission.copy(
                    currentValue = nextVal,
                    isCompleted = completed
                )
            } else {
                mission
            }
        }
        if (changed) {
            _missionsState.value = updatedMissions
            viewModelScope.launch {
                repository.saveMissions(updatedMissions)
            }
        }
    }

    fun claimMissionReward(missionId: String) {
        val missions = _missionsState.value
        val index = missions.indexOfFirst { it.missionId == missionId }
        if (index == -1) return

        val mission = missions[index]
        val def = (MissionDefs.DAILY + MissionDefs.WEEKLY).find { it.id == missionId } ?: return

        if (mission.isCompleted && !mission.isClaimed) {
            // Update Profile Rewards
            val profile = _profileState.value
            _profileState.value = profile.copy(
                gems = profile.gems + def.rewardGems,
                coins = profile.coins + def.rewardCoins
            )

            val updatedMissions = missions.toMutableList()
            updatedMissions[index] = mission.copy(isClaimed = true)
            _missionsState.value = updatedMissions

            viewModelScope.launch {
                repository.saveMission(updatedMissions[index])
            }
        }
    }

    // -------------------------------------------------------------
    // Achievement Progression Tracking
    // -------------------------------------------------------------
    fun updateAchievementsProgress(type: String, value: Double) {
        val achievements = _achievementsState.value.toMutableList()
        var changed = false
        val updatedAchievements = achievements.map { ach ->
            val def = AchievementDefs.ALL.find { it.id == ach.achievementId }
            if (def != null && def.targetType == type && !ach.isCompleted) {
                // If the target type is incremental, add it (like crops), else set (like total coins or animals)
                val nextVal = if (type == "harvest" || type == "prestige") ach.currentValue + value else max(ach.currentValue, value)
                val completed = nextVal >= def.targetValue
                changed = true
                ach.copy(
                    currentValue = nextVal,
                    isCompleted = completed
                )
            } else {
                ach
            }
        }
        if (changed) {
            _achievementsState.value = updatedAchievements
            viewModelScope.launch {
                repository.saveAchievements(updatedAchievements)
            }
        }
    }

    fun claimAchievementReward(achId: String) {
        val achievements = _achievementsState.value
        val index = achievements.indexOfFirst { it.achievementId == achId }
        if (index == -1) return

        val ach = achievements[index]
        val def = AchievementDefs.ALL.find { it.id == achId } ?: return

        if (ach.isCompleted && !ach.isClaimed) {
            val profile = _profileState.value
            _profileState.value = profile.copy(
                gems = profile.gems + def.gemReward
            )

            val updatedAchievements = achievements.toMutableList()
            updatedAchievements[index] = ach.copy(isClaimed = true)
            _achievementsState.value = updatedAchievements

            viewModelScope.launch {
                repository.saveAchievement(updatedAchievements[index])
            }
        }
    }

    // -------------------------------------------------------------
    // Offline Earnings System (Max 12 hours)
    // -------------------------------------------------------------
    private fun calculateOfflineEarnings() {
        val profile = _profileState.value
        val timeNow = System.currentTimeMillis()
        val elapsedSeconds = (timeNow - profile.lastSavedTime) / 1000L

        // Skip if elapsed time is extremely tiny (under 10 seconds)
        if (elapsedSeconds < 10) return

        // Calculate maximum offline duration limit based on storage upgrades (base 2 hours, +30 mins per storage level)
        val storageLvl = getUpgradeLevel("storage_capacity")
        val maxDurationSeconds = (120L + (storageLvl * 30L)) * 60L // base 2 hours, capping up to 12 hours maximum
        val actualElapsed = elapsedSeconds.coerceAtMost(maxDurationSeconds.coerceAtMost(43200L)) // strict max 12 hours (43200s)

        // Passive Generation per second calculation:
        var passivePerSec = 0.0

        // 1. Animals passive income
        val animals = _animalsState.value
        val factories = _factoriesState.value
        animals.forEach { animal ->
            if (animal.level > 0) {
                val def = AnimalDefs.ALL.find { it.id == animal.animalId }
                if (def != null) {
                    var animalInc = def.baseIncome * animal.level

                    factories.forEach { factory ->
                        if (factory.level > 0) {
                            val factDef = FactoryDefs.ALL.find { it.id == factory.factoryId }
                            if (factDef != null && factDef.targetType == "animal" && factDef.targetDetails.contains(animal.animalId)) {
                                animalInc *= (factDef.multiplier * factory.level)
                            }
                        }
                    }
                    passivePerSec += animalInc
                }
            }
        }

        // 2. Automated Crop harvesting passive estimation (if Auto Collect is enabled, assume crops generate passive over time)
        val autoCollectLvl = getUpgradeLevel("auto_collect")
        if (autoCollectLvl > 0) {
            val crops = _cropsState.value
            val valLvl = getUpgradeLevel("crop_value")
            val sizeLvl = getUpgradeLevel("harvest_size")
            val speedLvl = getUpgradeLevel("crop_speed")
            val upgradeSpeedReduction = (1.0f - (speedLvl * 0.03f)).coerceAtLeast(0.3f)

            crops.forEach { crop ->
                if (crop.level > 0) {
                    val def = CropDefs.ALL.find { it.id == crop.cropId }
                    if (def != null) {
                        var cropInc = def.baseIncome * crop.level
                        cropInc *= (1.0 + (valLvl * 0.10))
                        cropInc *= (1.0 + (sizeLvl * 0.05))

                        factories.forEach { factory ->
                            if (factory.level > 0) {
                                val factDef = FactoryDefs.ALL.find { it.id == factory.factoryId }
                                if (factDef != null && factDef.targetType == "crop" && factDef.targetDetails.contains(crop.cropId)) {
                                    cropInc *= (factDef.multiplier * factory.level)
                                }
                            }
                        }

                        val duration = def.growthDurationSeconds * upgradeSpeedReduction
                        // Passive rate per second for this crop: income / growth duration
                        val cropPassivePerSec = cropInc / duration
                        passivePerSec += cropPassivePerSec
                    }
                }
            }
        }

        // Multipliers
        val prestigeBonus = 1.0 + (profile.prestigePoints * 0.20)
        val shopBonus = getPrestigeShopMultiplier()
        val doubleForever = if (profile.doubleIncomeForever) 2.0 else 1.0

        passivePerSec *= prestigeBonus * shopBonus * doubleForever

        val totalOfflineGains = passivePerSec * actualElapsed

        if (totalOfflineGains >= 1.0) {
            offlineEarningsValue.value = totalOfflineGains
            offlineDurationSeconds.value = actualElapsed
            showOfflineEarnings.value = true
        }
    }

    fun collectOfflineEarnings(doubleBonus: Boolean) {
        var collected = offlineEarningsValue.value
        if (doubleBonus) {
            // Check if player has gems to double, or if they watched an ad
            // In modern offline format, watching a rewarded ad doubles it for free! We double it directly.
            collected *= 2.0
        }

        addCoins(collected)
        showOfflineEarnings.value = false
        saveGameProgressDirect()
    }

    // -------------------------------------------------------------
    // Prestige & Rebirth Shop
    // -------------------------------------------------------------
    fun getPrestigePointsCalculated(): Int {
        val coinsEarned = _profileState.value.coins
        if (coinsEarned < 100000.0) return 0
        // Scale based on coin size: points = log10(coins / 100k) * 5 + 1
        val points = (log10(coinsEarned / 100000.0) * 8.0 + 1.0).toInt()
        return points.coerceAtLeast(1)
    }

    fun executePrestigeRebirth() {
        val points = getPrestigePointsCalculated()
        if (points <= 0) return

        viewModelScope.launch {
            repository.performPrestigeReset(points)
            showPrestigeDialog.value = false
            
            // Increment prestige achievement
            updateAchievementsProgress("prestige", 1.0)
            
            // Reload states
            loadAndInitializeGame()
        }
    }

    fun purchasePrestigeShopItem(itemId: String) {
        val profile = _profileState.value
        val shopItem = PrestigeShopDefs.ALL.find { it.id == itemId } ?: return

        // Check if already claimed
        val claimedList = profile.claimedPrestigeItems.split(",").filter { it.isNotEmpty() }
        if (claimedList.contains(itemId)) return

        if (profile.prestigePoints >= shopItem.cost) {
            val updatedClaimed = (claimedList + itemId).joinToString(",")
            val nextProfile = profile.copy(
                prestigePoints = profile.prestigePoints - shopItem.cost,
                claimedPrestigeItems = updatedClaimed
            )
            _profileState.value = nextProfile
            viewModelScope.launch {
                repository.saveProfile(nextProfile)
            }
        }
    }

    private fun getPrestigeShopMultiplier(): Double {
        var multiplier = 1.0
        val profile = _profileState.value
        val claimed = profile.claimedPrestigeItems.split(",").filter { it.isNotEmpty() }
        
        claimed.forEach { itemId ->
            val item = PrestigeShopDefs.ALL.find { it.id == itemId }
            if (item != null) {
                multiplier *= item.multiplier
            }
        }
        return multiplier
    }

    fun isPrestigeShopItemClaimed(itemId: String): Boolean {
        return _profileState.value.claimedPrestigeItems.split(",").contains(itemId)
    }

    // -------------------------------------------------------------
    // Daily Login Rewards
    // -------------------------------------------------------------
    fun canClaimDailyReward(): Boolean {
        val profile = _profileState.value
        val lastClaimTime = profile.lastDailyClaimTime
        val oneDayMs = 24 * 60 * 60 * 1000L
        return System.currentTimeMillis() - lastClaimTime >= oneDayMs || lastClaimTime == 0L
    }

    fun claimDailyReward() {
        if (!canClaimDailyReward()) return
        val profile = _profileState.value

        val nextDay = (profile.lastDailyClaimDay % 7) + 1
        val rewardDef = DailyRewardDefs.ALL.find { it.dayNumber == nextDay } ?: return

        var nextProfile = profile.copy(
            lastDailyClaimDay = nextDay,
            lastDailyClaimTime = System.currentTimeMillis()
        )

        when (rewardDef.rewardType) {
            "COINS" -> {
                val coinsGain = rewardDef.amount * (1.0 + profile.level * 0.5)
                nextProfile = nextProfile.copy(coins = nextProfile.coins + coinsGain)
            }
            "GEMS" -> {
                nextProfile = nextProfile.copy(gems = nextProfile.gems + rewardDef.amount.toInt())
            }
            "PRESTIGE_POINTS" -> {
                nextProfile = nextProfile.copy(prestigePoints = nextProfile.prestigePoints + rewardDef.amount.toInt())
            }
            "GOLDEN_TICKETS" -> {
                // Instantly double profits forever
                nextProfile = nextProfile.copy(doubleIncomeForever = true)
            }
        }

        _profileState.value = nextProfile
        viewModelScope.launch {
            repository.saveProfile(nextProfile)
        }
    }

    // -------------------------------------------------------------
    // Hard Currency Shop Mechanics & Premium Products
    // -------------------------------------------------------------
    fun purchaseProduct(productId: String) {
        val profile = _profileState.value
        when (productId) {
            "starter_pack" -> {
                // Starter pack grants 50,000 coins and 250 Gems
                _profileState.value = profile.copy(
                    coins = profile.coins + 50000.0,
                    gems = profile.gems + 250,
                    vipUnlocked = true
                )
            }
            "gems_small" -> {
                _profileState.value = profile.copy(gems = profile.gems + 100)
            }
            "gems_medium" -> {
                _profileState.value = profile.copy(gems = profile.gems + 500)
            }
            "gems_large" -> {
                _profileState.value = profile.copy(gems = profile.gems + 2000)
            }
            "no_ads" -> {
                _profileState.value = profile.copy(noAdsUnlocked = true)
            }
            "vip_membership" -> {
                _profileState.value = profile.copy(
                    vipUnlocked = true,
                    gems = profile.gems + 500,
                    doubleIncomeForever = true
                )
            }
            "double_income_forever" -> {
                _profileState.value = profile.copy(doubleIncomeForever = true)
            }
        }
        viewModelScope.launch {
            repository.saveProfile(_profileState.value)
        }
    }

    fun purchaseAndOpenChest(chestType: String, cost: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val currentProf = _profileState.value
            if (currentProf.gems >= cost) {
                // Deduct gems
                val gemsDeducted = currentProf.gems - cost
                _profileState.value = currentProf.copy(gems = gemsDeducted)
                
                // Generate rewards
                val resultText = when (chestType) {
                    "wood" -> {
                        val coinsGained = (1.0 + currentProf.level * 2.0) * 800.0
                        _profileState.value = _profileState.value.copy(coins = _profileState.value.coins + coinsGained)
                        "+${GameFormatter.formatCoins(coinsGained)} Coins 🪙"
                    }
                    "gold" -> {
                        val coinsGained = (1.0 + currentProf.level * 3.0) * 8000.0
                        val gemsGained = Random.nextInt(20, 51)
                        _profileState.value = _profileState.value.copy(
                            coins = _profileState.value.coins + coinsGained,
                            gems = _profileState.value.gems + gemsGained
                        )
                        "+${GameFormatter.formatCoins(coinsGained)} Coins & +$gemsGained Gems! 💎"
                    }
                    "celestial" -> {
                        val coinsGained = (1.0 + currentProf.level * 5.0) * 120000.0
                        val gemsGained = Random.nextInt(100, 251)
                        _profileState.value = _profileState.value.copy(
                            coins = _profileState.value.coins + coinsGained,
                            gems = _profileState.value.gems + gemsGained,
                            doubleIncomeForever = true
                        )
                        "CELESTIAL REWARD:\n+${GameFormatter.formatCoins(coinsGained)} Coins, +$gemsGained Gems, and permanent 2x BOOST TICK! 🎟️"
                    }
                    else -> ""
                }
                
                repository.saveProfile(_profileState.value)
                onResult(resultText)
            }
        }
    }

    // -------------------------------------------------------------
    // Settings toggles
    // -------------------------------------------------------------
    fun toggleSound() {
        _profileState.value = _profileState.value.copy(soundEnabled = !_profileState.value.soundEnabled)
        viewModelScope.launch { repository.saveProfile(_profileState.value) }
    }

    fun toggleMusic() {
        _profileState.value = _profileState.value.copy(musicEnabled = !_profileState.value.musicEnabled)
        viewModelScope.launch { repository.saveProfile(_profileState.value) }
    }

    // -------------------------------------------------------------
    // Save state on shutdown / background
    // -------------------------------------------------------------
    fun saveGameProgressDirect() {
        viewModelScope.launch {
            // Update last saved timestamp
            val updatedProfile = _profileState.value.copy(lastSavedTime = System.currentTimeMillis())
            repository.saveProfile(updatedProfile)

            // Save crops
            repository.saveCrops(_cropsState.value)

            // Save animals
            repository.saveAnimals(_animalsState.value)

            // Save factories
            repository.saveFactories(_factoriesState.value)

            // Save upgrades
            repository.saveUpgrades(_upgradesState.value)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        autosaveJob?.cancel()
    }
}

// -------------------------------------------------------------
// Helper Data Classes for Animations
// -------------------------------------------------------------
data class CoinAnim(
    val id: Long,
    val label: String,
    val xPercentage: Int, // 0 - 100 across screen width
    val yPercentage: Int, // 0 - 100 across screen height
    val isCrit: Boolean = false,
    val isDouble: Boolean = false,
    val cropEmoji: String? = null
)
