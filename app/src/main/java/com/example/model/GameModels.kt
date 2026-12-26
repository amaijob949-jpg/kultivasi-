package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityMythic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.RarityUncommon

enum class AppScreen {
    MAIN_MENU,
    CHARACTER_CREATOR,
    GAMEPLAY,
}

enum class OverlayTab(val labelId: String) {
    CHARACTER("Karakter"),
    CULTIVATION("Kultivasi"),
    SKILLS("Jurus"),
    INVENTORY("Tas"),
    EQUIPMENT("Peralatan"),
    QUEST("Misi"),
    MAP("Peta"),
    SECT("Sekte"),
    ALCHEMY("Alkimia"),
    SETTINGS("Pengaturan"),
}

enum class GraphicsQuality(val labelId: String, val particleScale: Float, val terrainStep: Float) {
    LOW("Rendah", 0.45f, 1.5f),
    MEDIUM("Sedang", 0.8f, 1.15f),
    HIGH("Tinggi", 1.2f, 0.9f),
}

enum class Gender(val labelId: String) {
    MALE("Pria"),
    FEMALE("Wanita"),
}

enum class ElementType(val labelId: String, val colorHex: Long, val accentHex: Long, val traitId: String) {
    FIRE("Api", 0xFFFF6B35, 0xFFFFD166, "Terbakar • Kerusakan Area"),
    WATER("Air", 0xFF3FA9F5, 0xFF9BE7FF, "Arus • Pemulihan Qi"),
    LIGHTNING("Petir", 0xFFA28BFF, 0xFFE5D4FF, "Kejut • Serangan Kritis"),
    WIND("Angin", 0xFF5EEAD4, 0xFFCCFBF1, "Cepat • Mobilitas Tinggi"),
    ICE("Es", 0xFF7DD3FC, 0xFFE0F2FE, "Beku • Perlambat Musuh"),
    EARTH("Tanah", 0xFFD99B52, 0xFFF3D5A5, "Kokoh • Perisai & Stun"),
    LIGHT("Cahaya", 0xFFFDE047, 0xFFFFFBEB, "Suci • Pemulihan & Hancur Iblis"),
    DARK("Kegelapan", 0xFFC084FC, 0xFFF3E8FF, "Bayangan • Serap Jiwa"),
}

enum class RegionId(
    val titleId: String,
    val subtitleId: String,
    val recommendedRealm: Int,
    val skyTopHex: Long,
    val skyHorizonHex: Long,
    val groundHex: Long,
    val groundAltHex: Long,
    val fogHex: Long,
    val weather: WeatherType,
    val mapX: Float,
    val mapY: Float,
) {
    QINGYUN_VILLAGE(
        "Desa Qingyun",
        "Desa tenang tempat warisan kuno tersembunyi.",
        0,
        0xFF1A3142, 0xFF476974, 0xFF284237, 0xFF1F352D, 0xFF385763,
        WeatherType.PETALS, 0.22f, 0.72f
    ),
    SPIRIT_MOUNTAIN(
        "Gunung Roh",
        "Puncak giok tempat kabut Qi berkumpul.",
        1,
        0xFF142D3E, 0xFF3C6E71, 0xFF264741, 0xFF1D3834, 0xFF2E595C,
        WeatherType.FIREFLIES, 0.36f, 0.50f
    ),
    ANCIENT_FOREST(
        "Hutan Kuno",
        "Rimban bambu tua penuh ular roh dan prasasti.",
        2,
        0xFF0D211F, 0xFF244F44, 0xFF1B3A2C, 0xFF142D22, 0xFF1B3E36,
        WeatherType.FIREFLIES, 0.52f, 0.66f
    ),
    IMMORTAL_SECT(
        "Sekte Abadi",
        "Istana awan agung para kultivator sejati.",
        2,
        0xFF1B2E4D, 0xFF6B8BB0, 0xFF3A4656, 0xFF2F3A48, 0xFF537294,
        WeatherType.CLOUD_MIST, 0.48f, 0.30f
    ),
    FORGOTTEN_RUINS(
        "Reruntuhan Terlupakan",
        "Sisa altar kuno penjaga rahasia tiga alam.",
        4,
        0xFF211C2E, 0xFF5C4E63, 0xFF3B3540, 0xFF2E2933, 0xFF4A3D52,
        WeatherType.DUST, 0.68f, 0.48f
    ),
    HEAVENLY_REALM(
        "Alam Surgawi",
        "Jembatan awan emas dan ujian petir langit.",
        6,
        0xFF212B4F, 0xFF8C7B56, 0xFF4F515F, 0xFF3D404D, 0xFF7D7466,
        WeatherType.GOLD_SPARKS, 0.72f, 0.22f
    ),
    DEMON_REALM(
        "Alam Iblis",
        "Jurang obsidian tempat Naga Kuno bersemayam.",
        8,
        0xFF1D0D14, 0xFF5A1E26, 0xFF291B20, 0xFF1E1317, 0xFF4A1820,
        WeatherType.ASH, 0.84f, 0.64f
    ),
}

enum class WeatherType {
    PETALS,
    FIREFLIES,
    CLOUD_MIST,
    DUST,
    GOLD_SPARKS,
    ASH,
}

enum class ItemCategory(val labelId: String) {
    WEAPON("Senjata"),
    ARMOR("Zirah"),
    ACCESSORY("Aksesori"),
    CONSUMABLE("Konsumsi"),
    CULTIVATION("Kultivasi"),
    MATERIAL("Material"),
    QUEST("Misi"),
}

enum class Rarity(val labelId: String, val multiplier: Float, val color: Color) {
    COMMON("Umum", 1.0f, RarityCommon),
    UNCOMMON("Tidak Umum", 1.25f, RarityUncommon),
    RARE("Langka", 1.6f, RarityRare),
    EPIC("Epik", 2.05f, RarityEpic),
    LEGENDARY("Legendaris", 2.65f, RarityLegendary),
    MYTHIC("Mitik", 3.4f, RarityMythic),
}

enum class SectId(
    val titleId: String,
    val element: ElementType,
    val leaderId: String,
    val elderId: String,
    val mottoId: String,
    val bonusLabelId: String,
) {
    AZURE_CLOUD(
        "Sekte Awan Biru", ElementType.WIND,
        "Tetua Agung Yun Fei", "Guru Bai Lin",
        "Mengikuti arus langit, menembus batas fana.",
        "+15% Kecepatan Gerak & Qi"
    ),
    HEAVENLY_SWORD(
        "Sekte Pedang Surgawi", ElementType.LIGHTNING,
        "Master Pedang Jian Wu", "Tetua Qin Yue",
        "Satu tebasan membelah awan dan takdir.",
        "+18% Serangan & Kritis"
    ),
    DIVINE_FLAME(
        "Sekte Api Ilahi", ElementType.FIRE,
        "Raja Api Yan Huang", "Tetua Huo Mei",
        "Api murni membakar segala ketidakmurnian.",
        "+20% Kerusakan Jurus Api"
    ),
    SHADOW_MOON(
        "Sekte Bulan Bayangan", ElementType.DARK,
        "Dewi Malam Ye Xiu", "Tetua Mo Chen",
        "Di balik gelap, kebenaran tersembunyi.",
        "+12% Kritis & +10% Hindar"
    ),
    ANCIENT_DRAGON(
        "Sekte Naga Kuno", ElementType.EARTH,
        "Patriark Long Tian", "Tetua Ao Xue",
        "Darah naga tak tergoyahkan badai langit.",
        "+22% HP & Pertahanan"
    ),
}

enum class MonsterType(
    val titleId: String,
    val maxHpBase: Int,
    val damageBase: Int,
    val speed: Float,
    val radius: Float,
    val attackRange: Float,
    val isBoss: Boolean = false,
    val primaryHex: Long,
    val accentHex: Long,
    val element: ElementType,
) {
    SPIRIT_WOLF("Serigala Roh", 140, 14, 3.6f, 0.75f, 1.9f, false, 0xFF7B9EB8, 0xFF4FB3FF, ElementType.WIND),
    FOREST_SERPENT("Ular Hutan", 210, 20, 3.0f, 0.85f, 2.3f, false, 0xFF3A7D56, 0xFF9DF28A, ElementType.WATER),
    STONE_GUARDIAN("Penjaga Batu", 380, 32, 2.1f, 1.1f, 2.4f, false, 0xFF8A7D70, 0xFFE5B965, ElementType.EARTH),
    FLAME_BEAST("Buas Api", 520, 44, 3.2f, 1.05f, 2.5f, false, 0xFFD64933, 0xFFFFD166, ElementType.FIRE),
    SHADOW_DEMON("Iblis Bayangan", 700, 58, 3.5f, 1.0f, 2.6f, false, 0xFF3D254F, 0xFFC084FC, ElementType.DARK),
    ANCIENT_DRAGON("Naga Kuno", 2600, 88, 2.7f, 1.9f, 4.2f, true, 0xFF8A1C24, 0xFFFFB84D, ElementType.FIRE),
}

enum class QuestType(val labelId: String) {
    MAIN("Utama"),
    SIDE("Sampingan"),
    DAILY("Harian"),
    HIDDEN("Tersembunyi"),
}

enum class SkillSlot(val shortLabel: String) {
    SKILL_1("J1"),
    SKILL_2("J2"),
    SKILL_3("J3"),
    ULTIMATE("ULT"),
}

enum class PropType {
    PAGODA,
    TREE_PEACH,
    TREE_BAMBOO,
    ROCK_JADE,
    LANTERN,
    PILLAR,
    SPIRIT_WELL,
    PORTAL,
    RUIN_ARCH,
    LAVA_CRYSTAL,
    CLOUD_PAVILION,
    TRAINING_DUMMY,
    WAYPOINT,
    BRIDGE,
    SHRINE,
}

enum class StatusEffectType(val labelId: String, val colorHex: Long) {
    BURN("Terbakar", 0xFFFF6B35),
    FREEZE("Beku", 0xFF7DD3FC),
    STUN("Pingsan", 0xFFFDE047),
    POISON("Racun", 0xFF4ADE80),
    SHIELD("Perisai Qi", 0xFF2FD1A0),
}

data class PlayerAppearance(
    val name: String = "Lin Feng",
    val gender: Gender = Gender.MALE,
    val faceStyle: Int = 0,
    val hairStyle: Int = 0,
    val hairColorHex: Long = 0xFF1A1E29,
    val outfitStyle: Int = 0,
    val outfitColorHex: Long = 0xFF1F6E6C,
    val startingElement: ElementType = ElementType.WIND,
)

data class CharacterStats(
    val maxHp: Int = 220,
    val maxQi: Int = 140,
    val attack: Int = 26,
    val defense: Int = 12,
    val critRate: Float = 0.14f,
    val critDamage: Float = 1.65f,
    val moveSpeed: Float = 5.6f,
    val spiritResistance: Float = 0.12f,
)

data class CultivationState(
    val realmIndex: Int = 0,      // 0..9 (10 realms)
    val minorStage: Int = 1,      // 1..9 (9 minor stages)
    val qiProgress: Float = 0f,   // Current XP-like Qi toward next stage
    val qiRequired: Float = 100f,
    val dantianLevel: Int = 1,
    val dantianPurity: Float = 0.35f,
    val manualId: String = "manual_jade_breath",
    val spiritualRootName: String = "Akar Roh Fana",
    val spiritualRootBonus: Float = 1.0f,
    val activePillBuffName: String? = null,
    val activePillBuffSeconds: Float = 0f,
    val bottleneckReached: Boolean = false,
)

data class ItemDef(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val rarity: Rarity,
    val description: String,
    val attackBonus: Int = 0,
    val defenseBonus: Int = 0,
    val hpBonus: Int = 0,
    val qiBonus: Int = 0,
    val critRateBonus: Float = 0f,
    val healHp: Int = 0,
    val healQi: Int = 0,
    val cultivationGain: Float = 0f,
    val breakthroughBonus: Float = 0f,
    val shieldDuration: Float = 0f,
    val price: Int = 25,
    val elementHex: Long = 0xFF2FD1A0,
)

data class InventoryItem(
    val instanceId: String,
    val itemId: String,
    val quantity: Int = 1,
    val upgradeLevel: Int = 0,
)

data class EquippedGear(
    val weaponInstanceId: String? = null,
    val armorInstanceId: String? = null,
    val accessoryInstanceId: String? = null,
)

data class SkillDef(
    val id: String,
    val name: String,
    val element: ElementType,
    val slot: SkillSlot,
    val qiCost: Int,
    val cooldown: Float,
    val damageMultiplier: Float,
    val range: Float,
    val aoeRadius: Float,
    val statusEffect: StatusEffectType? = null,
    val healAmount: Int = 0,
    val description: String,
)

data class QuestDef(
    val id: String,
    val title: String,
    val chapter: String,
    val type: QuestType,
    val description: String,
    val targetLabel: String,
    val targetType: String, // "KILL", "GATHER", "TALK", "MEDITATE", "BREAKTHROUGH", "REGION", "SECT"
    val targetKey: String,
    val targetCount: Int,
    val rewardSpiritStones: Int,
    val rewardQi: Float,
    val rewardItemId: String? = null,
    val rewardReputation: Int = 0,
    val nextQuestId: String? = null,
)

data class QuestProgress(
    val questId: String,
    val current: Int = 0,
    val completed: Boolean = false,
    val claimed: Boolean = false,
)

data class SectMemberEntry(
    val name: String,
    val rankTitle: String,
    val realmLabel: String,
    val contribution: Int,
)

data class SectShopItem(
    val itemId: String,
    val costContribution: Int,
)

data class AlchemyRecipe(
    val id: String,
    val outputItemId: String,
    val outputCount: Int = 1,
    val ingredients: Map<String, Int>,
    val spiritStoneCost: Int,
    val isBlacksmith: Boolean = false,
)

data class NpcDef(
    val id: String,
    val name: String,
    val title: String,
    val region: RegionId,
    val x: Float,
    val z: Float,
    val robeHex: Long,
    val greeting: String,
    val dialogueChoices: List<DialogueChoice>,
)

data class DialogueChoice(
    val id: String,
    val label: String,
    val response: String,
    val reputationDelta: Int = 0,
    val affinityDelta: Int = 0,
    val rewardStones: Int = 0,
    val rewardItemId: String? = null,
    val openTab: OverlayTab? = null,
    val questTriggerId: String? = null,
)

data class RegionProp(
    val id: String,
    val type: PropType,
    val x: Float,
    val z: Float,
    val scale: Float = 1f,
    val targetRegion: RegionId? = null,
    val label: String? = null,
)

data class GatherNodeDef(
    val id: String,
    val itemId: String,
    val name: String,
    val x: Float,
    val z: Float,
    val colorHex: Long,
)

data class MonsterSpawn(
    val id: String,
    val type: MonsterType,
    val x: Float,
    val z: Float,
    val level: Int,
    val drops: List<Pair<String, Float>>,
)

data class GameSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val joystickScale: Float = 1.0f,
    val controlOpacity: Float = 0.88f,
    val autoLockNearest: Boolean = true,
)

data class SectProgress(
    val sectId: SectId? = null,
    val contribution: Int = 0,
    val reputation: Int = 0,
    val rankIndex: Int = 0, // 0..4
    val unlockedManuals: List<String> = listOf("manual_jade_breath"),
    val dailyMissionDone: Boolean = false,
)

data class SaveSnapshot(
    val slotId: Int = 1,
    val lastSavedMillis: Long = System.currentTimeMillis(),
    val appearance: PlayerAppearance = PlayerAppearance(),
    val region: RegionId = RegionId.QINGYUN_VILLAGE,
    val posX: Float = 0f,
    val posZ: Float = 4f,
    val level: Int = 1,
    val currentHp: Int = 220,
    val currentQi: Int = 140,
    val spiritStones: Int = 120,
    val cultivation: CultivationState = CultivationState(),
    val inventory: List<InventoryItem> = emptyList(),
    val equipped: EquippedGear = EquippedGear(),
    val activeElement: ElementType = ElementType.WIND,
    val questProgress: List<QuestProgress> = emptyList(),
    val sectProgress: SectProgress = SectProgress(),
    val npcAffinity: Map<String, Int> = emptyMap(),
    val dialogueFlags: Set<String> = emptySet(),
    val worldTime: Float = 0.3f, // 0..1 day/night
    val monstersDefeated: Int = 0,
    val settings: GameSettings = GameSettings(),
    val selectedBreakthroughPill: Boolean = false,
)
