package com.example.data.model

import java.util.Locale

// -------------------------------------------------------------
// Number Formatter Utility
// -------------------------------------------------------------
object GameFormatter {
    fun formatCoins(value: Double): String {
        return when {
            value >= 1_000_000_000_000_000.0 -> String.format(Locale.US, "%.2f Qa", value / 1_000_000_000_000_000.0)
            value >= 1_000_000_000_000.0 -> String.format(Locale.US, "%.2f T", value / 1_000_000_000_000.0)
            value >= 1_000_000_000.0 -> String.format(Locale.US, "%.2f B", value / 1_000_000_000.0)
            value >= 1_000_000.0 -> String.format(Locale.US, "%.2f M", value / 1_000_000.0)
            value >= 1_000.0 -> String.format(Locale.US, "%.2f K", value / 1_000.0)
            else -> String.format(Locale.US, "%.0f", value)
        }
    }
}

// -------------------------------------------------------------
// Crop Definition
// -------------------------------------------------------------
data class CropDef(
    val id: String,
    val name: String,
    val baseCost: Double,
    val baseIncome: Double,
    val growthDurationSeconds: Float,
    val unlockLevel: Int,
    val colorPrimary: Long, // Hex color
    val colorSecondary: Long,
    val description: String
)

object CropDefs {
    val ALL = listOf(
        CropDef("wheat", "Wheat", 10.0, 1.5, 2.0f, 1, 0xFFFBC02D, 0xFFFFF9C4, "Gold of the fields. Simple but robust."),
        CropDef("corn", "Corn", 150.0, 12.0, 4.0f, 2, 0xFFFFEB3B, 0xFFFFF9C4, "Tall stalks carrying sweet golden kernels."),
        CropDef("rice", "Rice", 1000.0, 90.0, 6.0f, 4, 0xFFE0F7FA, 0xFFFFFFFF, "Flooded terrace paddies that yield pure grain."),
        CropDef("potatoes", "Potato", 5000.0, 450.0, 10.0f, 6, 0xFF8D6E63, 0xFFD7CCC8, "Deep in the dark earth, nutritious tubers expand."),
        CropDef("carrots", "Carrots", 25000.0, 2200.0, 15.0f, 8, 0xFFFF9800, 0xFFFFE0B2, "Crispy, sweet orange root veggie loved by bunnies."),
        CropDef("tomatoes", "Tomato", 120000.0, 10000.0, 20.0f, 10, 0xFFF44336, 0xFFFFCDD2, "Juicy, plump red vine fruit. Perfectly sweet."),
        CropDef("pumpkins", "Pumpkin", 600000.0, 48000.0, 30.0f, 13, 0xFFE65100, 0xFFFFCC80, "Giant round orange gourds, perfect for harvest season."),
        CropDef("strawberries", "Strawberry", 3000000.0, 230000.0, 45.0f, 16, 0xFFE91E63, 0xFFF8BBD0, "Succulent scarlet berries dotted with sweet seeds."),
        CropDef("blueberries", "Blueberries", 15000000.0, 1100000.0, 60.0f, 20, 0xFF3F51B5, 0xFFC5CAE9, "Tiny dark blue gems, bursting with sweet indigo juice."),
        CropDef("apples", "Apples", 80000000.0, 5200000.0, 90.0f, 24, 0xFFD50000, 0xFFFF8A80, "Crisp orchard fruit swinging high in the gentle breeze."),
        CropDef("oranges", "Oranges", 500000000.0, 25000000.0, 120.0f, 28, 0xFFFF6D00, 0xFFFFD180, "Bright citrus globes packing sweet, refreshing tang."),
        CropDef("coffee", "Coffee", 3000000000.0, 120000000.0, 180.0f, 32, 0xFF4E342E, 0xFFD7CCC8, "Rich aromatic cherries with magical energy seeds."),
        CropDef("cotton", "Cotton", 20000000000.0, 600000000.0, 240.0f, 36, 0xFFECEFF1, 0xFFFFFFFF, "Soft clouds of fiber, spinning into premium fabrics."),
        CropDef("sunflowers", "Sunflower", 150000000000.0, 3200000000.0, 300.0f, 40, 0xFFFFD54F, 0xFFFFF9C4, "Bright radiating faces following the sun's warm path."),
        CropDef("sugar_cane", "Sugar Cane", 1000000000000.0, 18000000000.0, 420.0f, 45, 0xFF4CAF50, 0xFFC8E6C9, "Towering green reeds sweetening the world, stick by stick."),
        CropDef("lavender", "Lavender", 8000000000000.0, 100000000000.0, 600.0f, 50, 0xFF9C27B0, 0xFFE1BEE7, "Aromatic purple waves carrying ultimate stress relief.")
    )
}

// -------------------------------------------------------------
// Animal Definition
// -------------------------------------------------------------
data class AnimalDef(
    val id: String,
    val name: String,
    val baseCost: Double,
    val baseIncome: Double,
    val speedSeconds: Float,
    val unlockLevel: Int,
    val emoji: String,
    val color: Long,
    val soundLabel: String
)

object AnimalDefs {
    val ALL = listOf(
        AnimalDef("chicken", "Chicken", 500.0, 5.0, 3.0f, 3, "🐔", 0xFFFFE082, "Cluck!"),
        AnimalDef("cow", "Cow", 10000.0, 45.0, 5.0f, 7, "🐮", 0xFFCFD8DC, "Moo!"),
        AnimalDef("goat", "Goat", 150000.0, 320.0, 8.0f, 11, "🐐", 0xFFEEEEEE, "Baa!"),
        AnimalDef("duck", "Duck", 2000000.0, 2200.0, 12.0f, 15, "🦆", 0xFF81C784, "Quack!"),
        AnimalDef("sheep", "Sheep", 25000000.0, 16000.0, 18.0f, 19, "🐑", 0xFFFFFFFF, "Maa!"),
        AnimalDef("horse", "Horse", 300000000.0, 110000.0, 25.0f, 23, "🐴", 0xFFFFB74D, "Neigh!"),
        AnimalDef("pig", "Pig", 4000000000.0, 850000.0, 35.0f, 27, "🐷", 0xFFF8BBD0, "Oink!"),
        AnimalDef("bee_farm", "Bee Farm", 50000000000.0, 6200000.0, 45.0f, 33, "🐝", 0xFFFFF176, "Buzz!"),
        AnimalDef("fish_pond", "Fish Pond", 600000000000.0, 45000000.0, 60.0f, 41, "🐟", 0xFF4FC3F7, "Splash!")
    )
}

// -------------------------------------------------------------
// Factory Definition
// -------------------------------------------------------------
data class FactoryDef(
    val id: String,
    val name: String,
    val baseCost: Double,
    val multiplier: Double,
    val targetType: String, // e.g., "crop" or "animal"
    val targetDetails: String, // comma-separated crops or animals it boosts
    val unlockLevel: Int,
    val emoji: String,
    val color: Long
)

object FactoryDefs {
    val ALL = listOf(
        FactoryDef("bakery", "Bakery", 5000.0, 2.0, "crop", "wheat,corn", 5, "🍞", 0xFFFFCC80),
        FactoryDef("milk_factory", "Milk Factory", 75000.0, 2.5, "animal", "cow,goat", 9, "🥛", 0xFFECEFF1),
        FactoryDef("jam_factory", "Jam Factory", 1000000.0, 3.0, "crop", "strawberries,blueberries,apples,oranges", 17, "🍓", 0xFFFF8A80),
        FactoryDef("cheese_factory", "Cheese Factory", 25000000.0, 3.5, "animal", "goat,sheep,cow", 21, "🧀", 0xFFFFE082),
        FactoryDef("flour_mill", "Flour Mill", 500000000.0, 4.0, "crop", "wheat,rice,cotton", 25, "🏭", 0xFFB0BEC5),
        FactoryDef("juice_factory", "Juice Factory", 10000000000.0, 4.5, "crop", "apples,oranges,strawberries", 29, "🍹", 0xFFFFAB91),
        FactoryDef("cotton_factory", "Cotton Factory", 200000000000.0, 5.0, "crop", "cotton,lavender", 37, "👕", 0xFFE0F2F1),
        FactoryDef("coffee_roaster", "Coffee Roaster", 5000000000000.0, 6.0, "crop", "coffee,sunflowers", 46, "☕", 0xFFD7CCC8)
    )
}

// -------------------------------------------------------------
// Upgrade Definition
// -------------------------------------------------------------
data class UpgradeDef(
    val id: String,
    val name: String,
    val baseCost: Double,
    val costMultiplier: Double,
    val description: String,
    val type: String, // SPEED, VALUE, SIZE, FARMER_SPEED, STORAGE, AUTO_COLLECT, CRIT_CHANCE, DOUBLE_TAP, GOLDEN, RAINBOW
    val iconEmoji: String
)

object UpgradeDefs {
    val ALL = listOf(
        UpgradeDef("crop_speed", "Crop Speed", 50.0, 1.4, "Reduces all crops growing duration by 3% per level.", "SPEED", "⚡"),
        UpgradeDef("crop_value", "Crop Value", 150.0, 1.5, "Increases crop selling price by 10% per level.", "VALUE", "💰"),
        UpgradeDef("harvest_size", "Harvest Size", 500.0, 1.6, "Increases harvest size yield multiplier by +5% per level.", "SIZE", "🧺"),
        UpgradeDef("farmer_speed", "Farmer Speed", 1200.0, 1.5, "Increases tap click income base by +15% per level.", "FARMER_SPEED", "👨‍🌾"),
        UpgradeDef("storage_capacity", "Storage Capacity", 3000.0, 1.7, "Increases maximum offline progress duration limit by 30 mins per level.", "STORAGE", "🪵"),
        UpgradeDef("auto_collect", "Auto Collect", 8000.0, 1.8, "Enables faster automatic collection of completed crops by 0.1s.", "AUTO_COLLECT", "🤖"),
        UpgradeDef("critical_harvest", "Crit Harvest", 20000.0, 1.9, "Gives +1.5% chance per level to earn 5x coins upon harvesting.", "CRIT_CHANCE", "✨"),
        UpgradeDef("double_coins", "Double Tap", 50000.0, 2.0, "Gives +2% chance per level to get 2x coins from clicking.", "DOUBLE_TAP", "👆"),
        UpgradeDef("golden_harvest", "Golden Field", 200000.0, 2.5, "Unlocks a permanent 1.5x golden multiplier on all revenues per level.", "GOLDEN", "👑"),
        UpgradeDef("rainbow_harvest", "Rainbow Land", 1000000.0, 3.5, "Unlocks a permanent 2x rainbow multiplier on all revenues per level.", "RAINBOW", "🌈")
    )
}

// -------------------------------------------------------------
// Mission Definition
// -------------------------------------------------------------
data class MissionDef(
    val id: String,
    val description: String,
    val targetType: String, // "harvest", "collect", "upgrade", "unlock_cow", "build_factory", "level"
    val targetValue: Long,
    val rewardGems: Int,
    val rewardCoins: Double
)

object MissionDefs {
    val DAILY = listOf(
        MissionDef("daily_1", "Harvest 10 Crops", "harvest", 10, 5, 200.0),
        MissionDef("daily_2", "Tap the Farm 50 times", "tap", 50, 10, 500.0),
        MissionDef("daily_3", "Upgrade any field 10 times", "upgrade", 10, 12, 1000.0),
        MissionDef("daily_4", "Earn 5000 Coins", "collect", 5000, 15, 2000.0)
    )
    val WEEKLY = listOf(
        MissionDef("weekly_1", "Harvest 200 Crops", "harvest", 200, 50, 25000.0),
        MissionDef("weekly_2", "Reach Farm Level 15", "level", 15, 60, 50000.0),
        MissionDef("weekly_3", "Build 2 Factories", "build_factory", 2, 75, 100000.0),
        MissionDef("weekly_4", "Upgrade any crop to level 50", "crop_max_lvl", 50, 100, 500000.0)
    )
}

// -------------------------------------------------------------
// Achievement Definition
// -------------------------------------------------------------
data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetType: String, // "harvest", "coins", "prestige", "animals", "factories"
    val targetValue: Double,
    val gemReward: Int
)

object AchievementDefs {
    val ALL = listOf(
        AchievementDef("ach_first_harvest", "First Harvest", "Harvest your very first crop.", "harvest", 1.0, 10),
        AchievementDef("ach_100_crops", "Green Thumb", "Harvest 100 crops.", "harvest", 100.0, 25),
        AchievementDef("ach_1000_crops", "Grand Farmer", "Harvest 1000 crops.", "harvest", 1000.0, 60),
        AchievementDef("ach_million_coins", "Coin Collector", "Earn your first 1,000,000 coins.", "coins", 1_000_000.0, 50),
        AchievementDef("ach_unlock_animals", "Fauna Friend", "Unlock at least 4 different animals.", "animals", 4.0, 40),
        AchievementDef("ach_unlock_factories", "Industrialist", "Unlock at least 3 factories.", "factories", 3.0, 75),
        AchievementDef("ach_prestige_once", "Rebirth of Earth", "Prestige for the first time.", "prestige", 1.0, 100),
        AchievementDef("ach_prestige_ten", "Eternal Tycoon", "Prestige 10 times.", "prestige", 10.0, 500)
    )
}

// -------------------------------------------------------------
// Daily Login Reward Definition
// -------------------------------------------------------------
data class DailyRewardDef(
    val dayNumber: Int,
    val rewardType: String, // "COINS", "GEMS", "PRESTIGE_POINTS", "GOLDEN_TICKETS"
    val amount: Double,
    val iconEmoji: String
)

object DailyRewardDefs {
    val ALL = listOf(
        DailyRewardDef(1, "COINS", 500.0, "🪙"),
        DailyRewardDef(2, "GEMS", 15.0, "💎"),
        DailyRewardDef(3, "COINS", 5000.0, "💰"),
        DailyRewardDef(4, "GEMS", 40.0, "💎"),
        DailyRewardDef(5, "COINS", 50000.0, "💵"),
        DailyRewardDef(6, "PRESTIGE_POINTS", 2.0, "🌟"),
        DailyRewardDef(7, "GOLDEN_TICKETS", 1.0, "🎟️")
    )
}

// -------------------------------------------------------------
// Prestige Shop Items
// -------------------------------------------------------------
data class PrestigeShopItem(
    val id: String,
    val name: String,
    val cost: Int,
    val description: String,
    val multiplier: Double,
    val emoji: String
)

object PrestigeShopDefs {
    val ALL = listOf(
        PrestigeShopItem("p_double_all", "Double All Profits", 1, "Permanently doubles all earnings.", 2.0, "✨"),
        PrestigeShopItem("p_triple_tap", "Supercharged Tap", 2, "Triple the income gained from tapping.", 3.0, "⚡"),
        PrestigeShopItem("p_speed_boost", "Rapid Growth", 3, "All crops grow 20% faster permanently.", 1.2, "🌪️"),
        PrestigeShopItem("p_animal_charm", "Animal Charm", 5, "Animals produce 3x more profit.", 3.0, "🌟")
    )
}
