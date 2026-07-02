package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// -------------------------------------------------------------
// Room Entities
// -------------------------------------------------------------

@Entity(tableName = "game_profile")
data class GameProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Double = 100.0,
    val gems: Int = 10,
    val prestigePoints: Int = 0,
    val prestigeCount: Int = 0,
    val level: Int = 1,
    val xp: Int = 0,
    val lastSavedTime: Long = System.currentTimeMillis(),
    val lastDailyClaimDay: Int = 0,
    val lastDailyClaimTime: Long = 0,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val noAdsUnlocked: Boolean = false,
    val vipUnlocked: Boolean = false,
    val doubleIncomeForever: Boolean = false,
    val farmerSkinId: String = "default",
    val themeId: String = "default",
    val claimedPrestigeItems: String = "" // Comma-separated purchased prestige item IDs
)

@Entity(tableName = "crop_states")
data class CropStateEntity(
    @PrimaryKey val cropId: String,
    val level: Int = 0, // 0 means locked (except wheat which is initialized at 1), 1+ is current level
    val progress: Float = 0.0f
)

@Entity(tableName = "animal_states")
data class AnimalStateEntity(
    @PrimaryKey val animalId: String,
    val level: Int = 0 // 0 = locked, 1+ = level
)

@Entity(tableName = "factory_states")
data class FactoryStateEntity(
    @PrimaryKey val factoryId: String,
    val level: Int = 0 // 0 = locked, 1+ = level
)

@Entity(tableName = "upgrade_states")
data class UpgradeStateEntity(
    @PrimaryKey val upgradeId: String,
    val level: Int = 0
)

@Entity(tableName = "mission_states")
data class MissionStateEntity(
    @PrimaryKey val missionId: String,
    val currentValue: Long = 0,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)

@Entity(tableName = "achievement_states")
data class AchievementStateEntity(
    @PrimaryKey val achievementId: String,
    val currentValue: Double = 0.0,
    val isCompleted: Boolean = false,
    val isClaimed: Boolean = false
)

// -------------------------------------------------------------
// DAO Interface
// -------------------------------------------------------------

@Dao
interface GameDao {
    // Game Profile
    @Query("SELECT * FROM game_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<GameProfileEntity?>

    @Query("SELECT * FROM game_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): GameProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: GameProfileEntity)

    // Crops
    @Query("SELECT * FROM crop_states")
    fun getCropsFlow(): Flow<List<CropStateEntity>>

    @Query("SELECT * FROM crop_states")
    suspend fun getCropsDirect(): List<CropStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCrop(crop: CropStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCrops(crops: List<CropStateEntity>)

    // Animals
    @Query("SELECT * FROM animal_states")
    fun getAnimalsFlow(): Flow<List<AnimalStateEntity>>

    @Query("SELECT * FROM animal_states")
    suspend fun getAnimalsDirect(): List<AnimalStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAnimal(animal: AnimalStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAnimals(animals: List<AnimalStateEntity>)

    // Factories
    @Query("SELECT * FROM factory_states")
    fun getFactoriesFlow(): Flow<List<FactoryStateEntity>>

    @Query("SELECT * FROM factory_states")
    suspend fun getFactoriesDirect(): List<FactoryStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFactory(factory: FactoryStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFactories(factories: List<FactoryStateEntity>)

    // Upgrades
    @Query("SELECT * FROM upgrade_states")
    fun getUpgradesFlow(): Flow<List<UpgradeStateEntity>>

    @Query("SELECT * FROM upgrade_states")
    suspend fun getUpgradesDirect(): List<UpgradeStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUpgrade(upgrade: UpgradeStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUpgrades(upgrades: List<UpgradeStateEntity>)

    // Missions
    @Query("SELECT * FROM mission_states")
    fun getMissionsFlow(): Flow<List<MissionStateEntity>>

    @Query("SELECT * FROM mission_states")
    suspend fun getMissionsDirect(): List<MissionStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMission(mission: MissionStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMissions(missions: List<MissionStateEntity>)

    // Achievements
    @Query("SELECT * FROM achievement_states")
    fun getAchievementsFlow(): Flow<List<AchievementStateEntity>>

    @Query("SELECT * FROM achievement_states")
    suspend fun getAchievementsDirect(): List<AchievementStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAchievement(achievement: AchievementStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAchievements(achievements: List<AchievementStateEntity>)

    // Reset everything for Prestige or Delete save
    @Query("DELETE FROM crop_states")
    suspend fun clearCrops()

    @Query("DELETE FROM animal_states")
    suspend fun clearAnimals()

    @Query("DELETE FROM factory_states")
    suspend fun clearFactories()

    @Query("DELETE FROM upgrade_states")
    suspend fun clearUpgrades()

    @Query("DELETE FROM mission_states")
    suspend fun clearMissions()
}

// -------------------------------------------------------------
// Database
// -------------------------------------------------------------

@Database(
    entities = [
        GameProfileEntity::class,
        CropStateEntity::class,
        AnimalStateEntity::class,
        FactoryStateEntity::class,
        UpgradeStateEntity::class,
        MissionStateEntity::class,
        AchievementStateEntity::class,
        DailyRewardStateEntity::class // Wait, let's declare it just in case, but let's make sure it's compiled.
    ],
    version = 1,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}

// Dummy empty Entity for compilation if needed
@Entity(tableName = "daily_rewards")
data class DailyRewardStateEntity(
    @PrimaryKey val dayNumber: Int,
    val isClaimed: Boolean = false
)
