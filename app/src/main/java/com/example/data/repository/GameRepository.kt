package com.example.data.repository

import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val gameDao: GameDao) {

    val profileFlow: Flow<GameProfileEntity?> = gameDao.getProfileFlow()
    val cropsFlow: Flow<List<CropStateEntity>> = gameDao.getCropsFlow()
    val animalsFlow: Flow<List<AnimalStateEntity>> = gameDao.getAnimalsFlow()
    val factoriesFlow: Flow<List<FactoryStateEntity>> = gameDao.getFactoriesFlow()
    val upgradesFlow: Flow<List<UpgradeStateEntity>> = gameDao.getUpgradesFlow()
    val missionsFlow: Flow<List<MissionStateEntity>> = gameDao.getMissionsFlow()
    val achievementsFlow: Flow<List<AchievementStateEntity>> = gameDao.getAchievementsFlow()

    suspend fun initializeDatabaseIfEmpty() {
        val existingProfile = gameDao.getProfileDirect()
        if (existingProfile == null) {
            // 1. Initialize Game Profile
            val defaultProfile = GameProfileEntity()
            gameDao.saveProfile(defaultProfile)

            // 2. Initialize Crops (Wheat starts at level 1, others at 0)
            val crops = CropDefs.ALL.map { def ->
                CropStateEntity(
                    cropId = def.id,
                    level = if (def.id == "wheat") 1 else 0,
                    progress = 0.0f
                )
            }
            gameDao.saveCrops(crops)

            // 3. Initialize Animals (All start at level 0/locked)
            val animals = AnimalDefs.ALL.map { def ->
                AnimalStateEntity(
                    animalId = def.id,
                    level = 0
                )
            }
            gameDao.saveAnimals(animals)

            // 4. Initialize Factories (All start at level 0)
            val factories = FactoryDefs.ALL.map { def ->
                FactoryStateEntity(
                    factoryId = def.id,
                    level = 0
                )
            }
            gameDao.saveFactories(factories)

            // 5. Initialize Upgrades (All start at level 0)
            val upgrades = UpgradeDefs.ALL.map { def ->
                UpgradeStateEntity(
                    upgradeId = def.id,
                    level = 0
                )
            }
            gameDao.saveUpgrades(upgrades)

            // 6. Initialize Missions (Daily + Weekly)
            val missions = (MissionDefs.DAILY + MissionDefs.WEEKLY).map { def ->
                MissionStateEntity(
                    missionId = def.id,
                    currentValue = 0,
                    isCompleted = false,
                    isClaimed = false
                )
            }
            gameDao.saveMissions(missions)

            // 7. Initialize Achievements
            val achievements = AchievementDefs.ALL.map { def ->
                AchievementStateEntity(
                    achievementId = def.id,
                    currentValue = 0.0,
                    isCompleted = false,
                    isClaimed = false
                )
            }
            gameDao.saveAchievements(achievements)
        }
    }

    suspend fun getProfileDirect(): GameProfileEntity? = gameDao.getProfileDirect()
    suspend fun saveProfile(profile: GameProfileEntity) = gameDao.saveProfile(profile)

    suspend fun saveCrop(crop: CropStateEntity) = gameDao.saveCrop(crop)
    suspend fun saveCrops(crops: List<CropStateEntity>) = gameDao.saveCrops(crops)

    suspend fun saveAnimal(animal: AnimalStateEntity) = gameDao.saveAnimal(animal)
    suspend fun saveAnimals(animals: List<AnimalStateEntity>) = gameDao.saveAnimals(animals)

    suspend fun saveFactory(factory: FactoryStateEntity) = gameDao.saveFactory(factory)
    suspend fun saveFactories(factories: List<FactoryStateEntity>) = gameDao.saveFactories(factories)

    suspend fun saveUpgrade(upgrade: UpgradeStateEntity) = gameDao.saveUpgrade(upgrade)
    suspend fun saveUpgrades(upgrades: List<UpgradeStateEntity>) = gameDao.saveUpgrades(upgrades)

    suspend fun saveMission(mission: MissionStateEntity) = gameDao.saveMission(mission)
    suspend fun saveMissions(missions: List<MissionStateEntity>) = gameDao.saveMissions(missions)

    suspend fun saveAchievement(achievement: AchievementStateEntity) = gameDao.saveAchievement(achievement)
    suspend fun saveAchievements(achievements: List<AchievementStateEntity>) = gameDao.saveAchievements(achievements)

    // Reset everything for Prestige rebirth
    suspend fun performPrestigeReset(newPrestigePoints: Int) {
        val currentProfile = gameDao.getProfileDirect() ?: return
        
        // Save prestige point additions & clear items
        val updatedProfile = currentProfile.copy(
            coins = 100.0, // Start over with 100 coins
            prestigePoints = currentProfile.prestigePoints + newPrestigePoints,
            prestigeCount = currentProfile.prestigeCount + 1,
            level = 1,
            xp = 0
        )
        gameDao.saveProfile(updatedProfile)

        // Clear or re-initialize crops, animals, factories, upgrades, missions
        gameDao.clearCrops()
        gameDao.clearAnimals()
        gameDao.clearFactories()
        gameDao.clearUpgrades()
        gameDao.clearMissions()

        // Re-populate crops (wheat lvl 1, other lvl 0)
        val crops = CropDefs.ALL.map { def ->
            CropStateEntity(
                cropId = def.id,
                level = if (def.id == "wheat") 1 else 0,
                progress = 0.0f
            )
        }
        gameDao.saveCrops(crops)

        // Re-populate animals (all lvl 0)
        val animals = AnimalDefs.ALL.map { def ->
            AnimalStateEntity(
                animalId = def.id,
                level = 0
            )
        }
        gameDao.saveAnimals(animals)

        // Re-populate factories
        val factories = FactoryDefs.ALL.map { def ->
            FactoryStateEntity(
                factoryId = def.id,
                level = 0
            )
        }
        gameDao.saveFactories(factories)

        // Re-populate upgrades
        val upgrades = UpgradeDefs.ALL.map { def ->
            UpgradeStateEntity(
                upgradeId = def.id,
                level = 0
            )
        }
        gameDao.saveUpgrades(upgrades)

        // Re-populate missions
        val missions = (MissionDefs.DAILY + MissionDefs.WEEKLY).map { def ->
            MissionStateEntity(
                missionId = def.id,
                currentValue = 0,
                isCompleted = false,
                isClaimed = false
            )
        }
        gameDao.saveMissions(missions)
        
        // Note: Achievements are NOT reset upon Prestige Rebirth! That's a core rule in idle games.
    }
}
