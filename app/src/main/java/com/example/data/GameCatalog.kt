package com.example.data

import com.example.model.*

object GameCatalog {

    val realmNames: List<String> = listOf(
        "Tempa Tubuh",
        "Pengumpulan Qi",
        "Pendirian Fondasi",
        "Inti Emas",
        "Jiwa Baru",
        "Transformasi Jiwa",
        "Pemurnian Kehampaan",
        "Mahayana",
        "Transendensi Tribulasi",
        "Kenaikan Abadi",
    )

    val realmAuraColors: List<Long> = listOf(
        0xFFA8B8C8, // Tempa Tubuh
        0xFF5EEAD4, // Pengumpulan Qi
        0xFF4FB3FF, // Pendirian Fondasi
        0xFFFFC95C, // Inti Emas
        0xFFB47BFF, // Jiwa Baru
        0xFFFF85A1, // Transformasi Jiwa
        0xFF7AF0C9, // Pemurnian Kehampaan
        0xFFFFE599, // Mahayana
        0xFFC4B5FD, // Transendensi Tribulasi
        0xFFFFF1B8, // Kenaikan Abadi
    )

    val sectRankNames: List<String> = listOf(
        "Murid Luar",
        "Murid Dalam",
        "Murid Inti",
        "Tetua Muda",
        "Tetua Agung",
    )

    val sectRankRequirements: List<Int> = listOf(0, 120, 320, 650, 1100)

    data class ManualDef(val id: String, val name: String, val bonusMult: Float, val desc: String)

    val manuals: List<ManualDef> = listOf(
        ManualDef("manual_jade_breath", "Napas Giok Qingyun", 1.0f, "Teknik dasar penarik Qi alam."),
        ManualDef("manual_azure_lotus", "Teratai Awan Biru", 1.35f, "Mempercepat aliran meridian +35%."),
        ManualDef("manual_sword_heart", "Hati Pedang Surgawi", 1.55f, "Qi tajam meningkatkan kultivasi +55%."),
        ManualDef("manual_dragon_marrow", "Sumsum Naga Kuno", 1.85f, "Teknik kuno warisan tiga alam (+85%)."),
    )

    val hairColorOptions: List<Long> = listOf(
        0xFF1A1E29, // Hitam Obsidian
        0xFF4B2E26, // Cokelat Tua
        0xFFDCE4F2, // Perak Abadi
        0xFF284857, // Biru Malam
        0xFF7A2832, // Merah Gelap
    )

    val outfitColorOptions: List<Long> = listOf(
        0xFF1F6E6C, // Giok Zamrud
        0xFF254B7A, // Biru Awan
        0xFF8C2D2D, // Merah Verimilion
        0xFF4A3168, // Ungu Bayangan
        0xFFC8A152, // Emas Kekaisaran
    )

    val items: List<ItemDef> = listOf(
        // Weapons
        ItemDef("wpn_iron_sword", "Pedang Besi Muda", ItemCategory.WEAPON, Rarity.COMMON, "Pedang latihan murid desa Qingyun.", attackBonus = 12, price = 40, elementHex = 0xFFB8C0C8),
        ItemDef("wpn_jade_blade", "Pedang Giok Angin", ItemCategory.WEAPON, Rarity.UNCOMMON, "Bilah giok ringan dialiri Qi angin.", attackBonus = 24, critRateBonus = 0.04f, price = 110, elementHex = 0xFF2FD1A0),
        ItemDef("wpn_thunder_sabre", "Pedang Petir Surgawi", ItemCategory.WEAPON, Rarity.RARE, "Mengeluarkan percikan petir saat ditebaskan.", attackBonus = 44, critRateBonus = 0.08f, price = 240, elementHex = 0xFFA28BFF),
        ItemDef("wpn_flame_halberd", "Tombak Api Ilahi", ItemCategory.WEAPON, Rarity.EPIC, "Senjata sekte api bertuah bara suci.", attackBonus = 72, hpBonus = 60, price = 480, elementHex = 0xFFFF6B35),
        ItemDef("wpn_dragon_fang", "Pedang Taring Naga", ItemCategory.WEAPON, Rarity.LEGENDARY, "Ditempa dari taring Naga Kuno yang runtuh.", attackBonus = 115, critRateBonus = 0.14f, qiBonus = 60, price = 980, elementHex = 0xFFFFB84D),
        ItemDef("wpn_immortal_dao", "Pedang Dao Abadi", ItemCategory.WEAPON, Rarity.MYTHIC, "Pusaka tertinggi pemutus tiga alam.", attackBonus = 185, critRateBonus = 0.2f, hpBonus = 160, qiBonus = 120, price = 2200, elementHex = 0xFFFF5C77),

        // Armor
        ItemDef("arm_cloth_robe", "Jubah Kain Qingyun", ItemCategory.ARMOR, Rarity.COMMON, "Jubah sederhana pelindung angin malam.", defenseBonus = 8, hpBonus = 40, price = 35, elementHex = 0xFF5A8A88),
        ItemDef("arm_spirit_silk", "Jubah Sutra Roh", ItemCategory.ARMOR, Rarity.UNCOMMON, "Ditenun dari serat embun Gunung Roh.", defenseBonus = 18, hpBonus = 110, qiBonus = 30, price = 120, elementHex = 0xFF4ED18C),
        ItemDef("arm_cloud_mail", "Zirah Awan Giok", ItemCategory.ARMOR, Rarity.RARE, "Pelindung ringan tahan serangan iblis.", defenseBonus = 32, hpBonus = 220, qiBonus = 50, price = 260, elementHex = 0xFF4FA8FF),
        ItemDef("arm_dragon_scale", "Zirah Sisik Naga", ItemCategory.ARMOR, Rarity.LEGENDARY, "Zirah kuno berlapis sisik naga emas.", defenseBonus = 68, hpBonus = 520, qiBonus = 110, price = 1050, elementHex = 0xFFFFB84D),

        // Accessories
        ItemDef("acc_jade_pendant", "Liontin Giok Hangat", ItemCategory.ACCESSORY, Rarity.UNCOMMON, "Menenangkan jiwa dan menambah Qi.", qiBonus = 45, critRateBonus = 0.03f, price = 90, elementHex = 0xFF2FD1A0),
        ItemDef("acc_thunder_ring", "Cincin Guntur Kuno", ItemCategory.ACCESSORY, Rarity.RARE, "Meningkatkan ketepatan serangan kritis.", attackBonus = 16, critRateBonus = 0.09f, price = 220, elementHex = 0xFFA28BFF),
        ItemDef("acc_lotus_seal", "Segel Teratai Surgawi", ItemCategory.ACCESSORY, Rarity.EPIC, "Menjaga kestabilan Dantian saat bertarung.", hpBonus = 150, qiBonus = 100, defenseBonus = 20, price = 520, elementHex = 0xFFFDE047),

        // Consumables / Pills
        ItemDef("pill_hp_small", "Pil Pemulih Darah", ItemCategory.CONSUMABLE, Rarity.COMMON, "Memulihkan 120 HP seketika.", healHp = 120, price = 20, elementHex = 0xFFD64541),
        ItemDef("pill_hp_large", "Pil Regenerasi Roh", ItemCategory.CONSUMABLE, Rarity.RARE, "Memulihkan 420 HP dengan energi suci.", healHp = 420, price = 75, elementHex = 0xFFFF6B6B),
        ItemDef("pill_qi_small", "Pil Pengumpul Qi", ItemCategory.CONSUMABLE, Rarity.COMMON, "Memulihkan 90 Qi seketika.", healQi = 90, price = 20, elementHex = 0xFF4FB3FF),
        ItemDef("pill_shield", "Pil Perisai Giok", ItemCategory.CONSUMABLE, Rarity.UNCOMMON, "Menciptakan perisai Qi selama 12 detik.", shieldDuration = 12f, price = 55, elementHex = 0xFF2FD1A0),

        // Cultivation Items
        ItemDef("pill_cult_jade", "Pil Kultivasi Giok", ItemCategory.CULTIVATION, Rarity.UNCOMMON, "Menambah 90 progres Qi kultivasi.", cultivationGain = 90f, price = 65, elementHex = 0xFF5EEAD4),
        ItemDef("pill_cult_gold", "Pil Inti Emas", ItemCategory.CULTIVATION, Rarity.EPIC, "Menambah 280 progres Qi & meningkatkan Dantian.", cultivationGain = 280f, price = 240, elementHex = 0xFFFFC95C),
        ItemDef("pill_breakthrough", "Pil Terobosan Langit", ItemCategory.CULTIVATION, Rarity.RARE, "Menambah +35% peluang sukses Breakthrough.", breakthroughBonus = 0.35f, price = 160, elementHex = 0xFFE5B965),

        // Crafting Materials
        ItemDef("mat_spirit_herb", "Herba Roh Embun", ItemCategory.MATERIAL, Rarity.COMMON, "Bahan dasar utama alkimia pemulihan.", price = 12, elementHex = 0xFF4ED18C),
        ItemDef("mat_lotus_leaf", "Daun Teratai Kabut", ItemCategory.MATERIAL, Rarity.UNCOMMON, "Tumbuh di lereng Gunung Roh.", price = 28, elementHex = 0xFF2FD1A0),
        ItemDef("mat_monster_core", "Inti Monster Muda", ItemCategory.MATERIAL, Rarity.UNCOMMON, "Kristal energi dari monster hutan.", price = 35, elementHex = 0xFF4FA8FF),
        ItemDef("mat_rare_mineral", "Besi Roh Bintang", ItemCategory.MATERIAL, Rarity.RARE, "Mineral keras untuk menempa senjata.", price = 55, elementHex = 0xFFA28BFF),
        ItemDef("mat_ancient_relic", "Pecahan Relik Kuno", ItemCategory.MATERIAL, Rarity.EPIC, "Sisa altar kuno penuh energi Dao.", price = 110, elementHex = 0xFFB47BFF),
        ItemDef("mat_dragon_essence", "Esensi Darah Naga", ItemCategory.MATERIAL, Rarity.LEGENDARY, "Tetesan kekuatan Naga Kuno dari Alam Iblis.", price = 350, elementHex = 0xFFFFB84D),

        // Quest Items
        ItemDef("qst_ancient_jade", "Giok Warisan Kuno", ItemCategory.QUEST, Rarity.MYTHIC, "Warisan misterius yang ditemukan di Desa Qingyun.", price = 0, elementHex = 0xFF7AF0C9),
    )

    private val itemMap: Map<String, ItemDef> = items.associateBy { it.id }

    fun getItem(id: String): ItemDef = itemMap[id] ?: items.first()

    fun getSkillsForElement(element: ElementType): List<SkillDef> {
        val e = element
        return listOf(
            SkillDef(
                id = "${e.name.lowercase()}_1",
                name = when (e) {
                    ElementType.FIRE -> "Cakaran Bara"
                    ElementType.WATER -> "Gelombang Sabit"
                    ElementType.LIGHTNING -> "Kilat menusuk"
                    ElementType.WIND -> "Tebasan Topan"
                    ElementType.ICE -> "Pecahan Es"
                    ElementType.EARTH -> "Pukulan Batu"
                    ElementType.LIGHT -> "Sinar Suci"
                    ElementType.DARK -> "Taring Bayangan"
                },
                element = e,
                slot = SkillSlot.SKILL_1,
                qiCost = 18,
                cooldown = 3.2f,
                damageMultiplier = 1.85f,
                range = 3.4f,
                aoeRadius = 2.0f,
                statusEffect = when (e) {
                    ElementType.FIRE -> StatusEffectType.BURN
                    ElementType.ICE -> StatusEffectType.FREEZE
                    ElementType.LIGHTNING -> StatusEffectType.STUN
                    ElementType.WATER -> StatusEffectType.SHIELD
                    ElementType.DARK -> StatusEffectType.POISON
                    else -> null
                },
                description = "Serangan cepat elemen ${e.labelId} yang menembus pertahanan lawan.",
            ),
            SkillDef(
                id = "${e.name.lowercase()}_2",
                name = when (e) {
                    ElementType.FIRE -> "Langkah Naga Api"
                    ElementType.WATER -> "Tirai Embun"
                    ElementType.LIGHTNING -> "Langkah Guntur"
                    ElementType.WIND -> "Pusaran Angin"
                    ElementType.ICE -> "Cincin Salju"
                    ElementType.EARTH -> "Tembok Giok"
                    ElementType.LIGHT -> "Perisai Fajar"
                    ElementType.DARK -> "Kabut Malam"
                },
                element = e,
                slot = SkillSlot.SKILL_2,
                qiCost = 28,
                cooldown = 6.0f,
                damageMultiplier = 2.25f,
                range = 4.0f,
                aoeRadius = 3.0f,
                statusEffect = when (e) {
                    ElementType.EARTH, ElementType.LIGHT, ElementType.WATER -> StatusEffectType.SHIELD
                    ElementType.ICE -> StatusEffectType.FREEZE
                    ElementType.FIRE -> StatusEffectType.BURN
                    else -> StatusEffectType.STUN
                },
                healAmount = if (e == ElementType.LIGHT || e == ElementType.WATER) 45 else 0,
                description = "Jurus area elemen ${e.labelId} dengan efek pelindung/pengendali.",
            ),
            SkillDef(
                id = "${e.name.lowercase()}_3",
                name = when (e) {
                    ElementType.FIRE -> "Hujan Meteorit"
                    ElementType.WATER -> "Naga Arus Dalam"
                    ElementType.LIGHTNING -> "Tombak Petir Langit"
                    ElementType.WIND -> "Badai Sembilan Pedang"
                    ElementType.ICE -> "Bunga Es Abadi"
                    ElementType.EARTH -> "Guncangan Gunung"
                    ElementType.LIGHT -> "Segel Langit Emas"
                    ElementType.DARK -> "Gerhana Jiwa"
                },
                element = e,
                slot = SkillSlot.SKILL_3,
                qiCost = 42,
                cooldown = 9.5f,
                damageMultiplier = 3.1f,
                range = 5.0f,
                aoeRadius = 3.6f,
                statusEffect = when (e) {
                    ElementType.FIRE -> StatusEffectType.BURN
                    ElementType.ICE -> StatusEffectType.FREEZE
                    ElementType.DARK -> StatusEffectType.POISON
                    else -> StatusEffectType.STUN
                },
                description = "Teknik rahasia berkekuatan tinggi elemen ${e.labelId}.",
            ),
            SkillDef(
                id = "${e.name.lowercase()}_ult",
                name = when (e) {
                    ElementType.FIRE -> "Kiamat Api Phoenix"
                    ElementType.WATER -> "Samudra Abadi"
                    ElementType.LIGHTNING -> "Tribulasi Sembilan Petir"
                    ElementType.WIND -> "Sayap Dewa Angin"
                    ElementType.ICE -> "Zaman Es Surgawi"
                    ElementType.EARTH -> "Segel Dewa Gunung"
                    ElementType.LIGHT -> "Pencerahan Tiga Alam"
                    ElementType.DARK -> "Jurang Iblis Tanpa Batas"
                },
                element = e,
                slot = SkillSlot.ULTIMATE,
                qiCost = 65,
                cooldown = 16.0f,
                damageMultiplier = 5.2f,
                range = 6.5f,
                aoeRadius = 5.0f,
                statusEffect = StatusEffectType.STUN,
                healAmount = if (e == ElementType.LIGHT) 120 else 35,
                description = "Jurus pamungkas puncak kultivasi elemen ${e.labelId}!",
            ),
        )
    }

    val alchemyRecipes: List<AlchemyRecipe> = listOf(
        AlchemyRecipe("rec_hp_small", "pill_hp_small", 2, mapOf("mat_spirit_herb" to 2), 10, false),
        AlchemyRecipe("rec_qi_small", "pill_qi_small", 2, mapOf("mat_spirit_herb" to 1, "mat_lotus_leaf" to 1), 12, false),
        AlchemyRecipe("rec_shield", "pill_shield", 1, mapOf("mat_lotus_leaf" to 2, "mat_monster_core" to 1), 25, false),
        AlchemyRecipe("rec_cult_jade", "pill_cult_jade", 1, mapOf("mat_spirit_herb" to 2, "mat_monster_core" to 1), 35, false),
        AlchemyRecipe("rec_breakthrough", "pill_breakthrough", 1, mapOf("mat_lotus_leaf" to 2, "mat_monster_core" to 2), 65, false),
        AlchemyRecipe("rec_hp_large", "pill_hp_large", 1, mapOf("mat_lotus_leaf" to 3, "mat_ancient_relic" to 1), 80, false),
        AlchemyRecipe("rec_cult_gold", "pill_cult_gold", 1, mapOf("mat_monster_core" to 3, "mat_ancient_relic" to 2), 140, false),
    )

    val blacksmithRecipes: List<AlchemyRecipe> = listOf(
        AlchemyRecipe("frg_jade_blade", "wpn_jade_blade", 1, mapOf("mat_rare_mineral" to 2, "mat_monster_core" to 1), 50, true),
        AlchemyRecipe("frg_spirit_silk", "arm_spirit_silk", 1, mapOf("mat_lotus_leaf" to 3, "mat_rare_mineral" to 1), 55, true),
        AlchemyRecipe("frg_thunder_sabre", "wpn_thunder_sabre", 1, mapOf("mat_rare_mineral" to 4, "mat_monster_core" to 2), 110, true),
        AlchemyRecipe("frg_cloud_mail", "arm_cloud_mail", 1, mapOf("mat_rare_mineral" to 3, "mat_ancient_relic" to 1), 120, true),
        AlchemyRecipe("frg_lotus_seal", "acc_lotus_seal", 1, mapOf("mat_ancient_relic" to 2, "mat_lotus_leaf" to 3), 160, true),
        AlchemyRecipe("frg_dragon_fang", "wpn_dragon_fang", 1, mapOf("mat_ancient_relic" to 3, "mat_dragon_essence" to 1), 320, true),
    )

    val quests: List<QuestDef> = listOf(
        QuestDef(
            id = "mq_1",
            title = "Bangkitnya Warisan Kuno",
            chapter = "Bab I: Akar Roh Fana",
            type = QuestType.MAIN,
            description = "Temui Tetua Lin di pusat Desa Qingyun untuk mengungkap rahasia Giok Warisan.",
            targetLabel = "Bicara dengan Tetua Lin",
            targetType = "TALK",
            targetKey = "npc_elder_lin",
            targetCount = 1,
            rewardSpiritStones = 60,
            rewardQi = 80f,
            rewardItemId = "pill_cult_jade",
            nextQuestId = "mq_2",
        ),
        QuestDef(
            id = "mq_2",
            title = "Menghirup Qi Langit",
            chapter = "Bab I: Akar Roh Fana",
            type = QuestType.MAIN,
            description = "Lakukan meditasi atau gunakan Pil Kultivasi untuk merasakan aliran Qi pertama.",
            targetLabel = "Meditasi 1 kali",
            targetType = "MEDITATE",
            targetKey = "any",
            targetCount = 1,
            rewardSpiritStones = 80,
            rewardQi = 100f,
            rewardItemId = "pill_hp_small",
            nextQuestId = "mq_3",
        ),
        QuestDef(
            id = "mq_3",
            title = "Ancaman Serigala Roh",
            chapter = "Bab II: Langkah Pertama",
            type = QuestType.MAIN,
            description = "Kalahkan Serigala Roh yang mengganggu perbatasan Gunung Roh.",
            targetLabel = "Kalahkan Serigala Roh",
            targetType = "KILL",
            targetKey = "SPIRIT_WOLF",
            targetCount = 3,
            rewardSpiritStones = 130,
            rewardQi = 160f,
            rewardItemId = "pill_breakthrough",
            nextQuestId = "mq_4",
        ),
        QuestDef(
            id = "mq_4",
            title = "Ujian Masuk Sekte",
            chapter = "Bab II: Gerbang Awan",
            type = QuestType.MAIN,
            description = "Bergabunglah dengan salah satu dari lima sekte agung melalui menu Sekte.",
            targetLabel = "Gabung Sekte",
            targetType = "SECT",
            targetKey = "join",
            targetCount = 1,
            rewardSpiritStones = 200,
            rewardQi = 240f,
            rewardReputation = 80,
            rewardItemId = "wpn_jade_blade",
            nextQuestId = "mq_5",
        ),
        QuestDef(
            id = "mq_5",
            title = "Menembus Batas Alam",
            chapter = "Bab III: Fondasi Abadi",
            type = QuestType.MAIN,
            description = "Lakukan Breakthrough ke tahap berikutnya dan kalahkan sambaran petir langit.",
            targetLabel = "Lakukan Breakthrough",
            targetType = "BREAKTHROUGH",
            targetKey = "any",
            targetCount = 1,
            rewardSpiritStones = 260,
            rewardQi = 320f,
            rewardItemId = "pill_cult_gold",
            nextQuestId = "mq_6",
        ),
        QuestDef(
            id = "mq_6",
            title = "Amukan Naga Kuno",
            chapter = "Bab Akhir: Tiga Alam",
            type = QuestType.MAIN,
            description = "Masuki Alam Iblis dan taklukkan Naga Kuno untuk menyelamatkan tiga alam!",
            targetLabel = "Kalahkan Naga Kuno",
            targetType = "KILL",
            targetKey = "ANCIENT_DRAGON",
            targetCount = 1,
            rewardSpiritStones = 1000,
            rewardQi = 900f,
            rewardItemId = "wpn_immortal_dao",
            rewardReputation = 300,
        ),
        QuestDef(
            id = "sq_gather_herb",
            title = "Pesanan Alkemis Hua",
            chapter = "Sampingan",
            type = QuestType.SIDE,
            description = "Kumpulkan Herba Roh Embun yang tumbuh di sekitar desa dan gunung.",
            targetLabel = "Kumpulkan Herba",
            targetType = "GATHER",
            targetKey = "mat_spirit_herb",
            targetCount = 3,
            rewardSpiritStones = 75,
            rewardQi = 60f,
            rewardItemId = "pill_qi_small",
        ),
        QuestDef(
            id = "dq_hunt_daily",
            title = "Patroli Harian Kultivator",
            chapter = "Harian",
            type = QuestType.DAILY,
            description = "Kalahkan monster apa saja untuk menjaga kedamaian tiga alam.",
            targetLabel = "Kalahkan Monster",
            targetType = "KILL",
            targetKey = "ANY",
            targetCount = 4,
            rewardSpiritStones = 90,
            rewardQi = 110f,
            rewardReputation = 40,
        ),
        QuestDef(
            id = "hq_ruins_secret",
            title = "Rahasia Reruntuhan Kuno",
            chapter = "Tersembunyi",
            type = QuestType.HIDDEN,
            description = "Jelajahi Reruntuhan Terlupakan untuk membuka kebenaran asal dunia.",
            targetLabel = "Kunjungi Reruntuhan",
            targetType = "REGION",
            targetKey = "FORGOTTEN_RUINS",
            targetCount = 1,
            rewardSpiritStones = 220,
            rewardQi = 260f,
            rewardItemId = "acc_lotus_seal",
        ),
    )

    val npcs: List<NpcDef> = listOf(
        NpcDef(
            id = "npc_elder_lin",
            name = "Tetua Lin",
            title = "Penjaga Desa Qingyun",
            region = RegionId.QINGYUN_VILLAGE,
            x = 0f, z = -3.5f, robeHex = 0xFF3E6E78,
            greeting = "Anak muda, Giok Warisan yang kau temukan memancarkan Qi kuno. Takdir tiga alam kini berada di bahumu.",
            dialogueChoices = listOf(
                DialogueChoice(
                    "ch_lin_humble", "Saya akan melindunginya dengan rendah hati.",
                    "Kebijaksanaan adalah fondasi kultivasi sejati. Terimalah 40 Batu Roh sebagai bekal awal.",
                    reputationDelta = 25, affinityDelta = 20, rewardStones = 40
                ),
                DialogueChoice(
                    "ch_lin_power", "Ajari saya cara menjadi yang terkuat!",
                    "Tekadmu membara! Pergilah bermeditasi, lalu uji pedangmu di Gunung Roh.",
                    reputationDelta = 10, affinityDelta = 10, rewardItemId = "pill_qi_small"
                ),
                DialogueChoice(
                    "ch_lin_cultivate", "Buka Panel Kultivasi",
                    "Pusatkan Qi di Dantianmu dan rasakan hembusan langit.",
                    openTab = OverlayTab.CULTIVATION
                ),
            ),
        ),
        NpcDef(
            id = "npc_alchemist_hua",
            name = "Alkemis Hua",
            title = "Ahli Pil Giok",
            region = RegionId.QINGYUN_VILLAGE,
            x = -6.5f, z = -1.5f, robeHex = 0xFF2E7D5B,
            greeting = "Aroma herba segar memenuhi lembah! Bawa bahan roh kepadaku untuk meracik pil breakthrough.",
            dialogueChoices = listOf(
                DialogueChoice("ch_hua_brew", "Buka Tungku Alkimia", "Mari meracik pil berkualitas tinggi.", openTab = OverlayTab.ALCHEMY),
                DialogueChoice("ch_hua_tip", "Tanyakan resep pil langka.", "Daun Teratai Kabut dan Inti Monster adalah kunci Pil Terobosan Langit.", affinityDelta = 15, rewardItemId = "mat_spirit_herb"),
            ),
        ),
        NpcDef(
            id = "npc_blacksmith_zhou",
            name = "Master Zhou",
            title = "Pandai Besi Roh",
            region = RegionId.QINGYUN_VILLAGE,
            x = 6.5f, z = -1.5f, robeHex = 0xFF8C3B2B,
            greeting = "Besi Roh Bintang jika ditempa dengan Qi murni bisa menebas sisik naga!",
            dialogueChoices = listOf(
                DialogueChoice("ch_zhou_forge", "Tempa & Tingkatkan Senjata", "Pilih senjata yang ingin kau perkuat.", openTab = OverlayTab.ALCHEMY),
                DialogueChoice("ch_zhou_gift", "Pelajari teknik penempaan.", "Simpan mineral langka ini untuk membuat Pedang Giok!", affinityDelta = 15, rewardItemId = "mat_rare_mineral"),
            ),
        ),
        NpcDef(
            id = "npc_sect_envoy",
            name = "Utusan Yun",
            title = "Pemandu Lima Sekte",
            region = RegionId.IMMORTAL_SECT,
            x = 0f, z = -4.5f, robeHex = 0xFF2B5480,
            greeting = "Selamat datang di Sekte Abadi! Tunjukkan bakatmu dan pilih jalur sekte yang sesuai dengan elemenmu.",
            dialogueChoices = listOf(
                DialogueChoice("ch_yun_sect", "Lihat Daftar & Misi Sekte", "Lima sekte besar siap menerimamu.", openTab = OverlayTab.SECT),
                DialogueChoice("ch_yun_spar", "Tantang diri di turnamen!", "Kalahkan monster dan naikkan kontribusimu untuk menjadi Tetua Agung.", reputationDelta = 30, affinityDelta = 20),
            ),
        ),
    )

    val sectMembersMap: Map<SectId, List<SectMemberEntry>> = mapOf(
        SectId.AZURE_CLOUD to listOf(
            SectMemberEntry("Yun Fei", "Pemimpin Sekte", "Mahayana Lv.9", 9800),
            SectMemberEntry("Bai Lin", "Tetua Agung", "Pemurnian Kehampaan Lv.6", 6400),
            SectMemberEntry("Xiao Qing", "Murid Inti", "Inti Emas Lv.8", 2100),
        ),
        SectId.HEAVENLY_SWORD to listOf(
            SectMemberEntry("Jian Wu", "Pemimpin Sekte", "Transendensi Lv.3", 10400),
            SectMemberEntry("Qin Yue", "Tetua Pedang", "Jiwa Baru Lv.7", 6900),
            SectMemberEntry("Gu Han", "Murid Inti", "Inti Emas Lv.5", 2450),
        ),
        SectId.DIVINE_FLAME to listOf(
            SectMemberEntry("Yan Huang", "Raja Api", "Mahayana Lv.4", 9400),
            SectMemberEntry("Huo Mei", "Tetua Alkimia", "Jiwa Baru Lv.4", 5800),
            SectMemberEntry("Lie Feng", "Murid Inti", "Pendirian Fondasi Lv.9", 1800),
        ),
        SectId.SHADOW_MOON to listOf(
            SectMemberEntry("Ye Xiu", "Dewi Malam", "Transendensi Lv.1", 9900),
            SectMemberEntry("Mo Chen", "Tetua Bayangan", "Transformasi Jiwa Lv.3", 6100),
            SectMemberEntry("Lan Yin", "Murid Inti", "Inti Emas Lv.2", 1950),
        ),
        SectId.ANCIENT_DRAGON to listOf(
            SectMemberEntry("Long Tian", "Patriark Naga", "Transendensi Lv.5", 11200),
            SectMemberEntry("Ao Xue", "Tetua Pelindung", "Mahayana Lv.2", 7200),
            SectMemberEntry("Shi Lei", "Murid Inti", "Inti Emas Lv.9", 2600),
        ),
    )

    val sectShopItems: List<SectShopItem> = listOf(
        SectShopItem("pill_breakthrough", 60),
        SectShopItem("pill_cult_gold", 110),
        SectShopItem("wpn_thunder_sabre", 150),
        SectShopItem("arm_cloud_mail", 170),
        SectShopItem("acc_lotus_seal", 240),
        SectShopItem("mat_ancient_relic", 90),
    )

    fun propsForRegion(region: RegionId): List<RegionProp> = when (region) {
        RegionId.QINGYUN_VILLAGE -> listOf(
            // Central Village Square & Pagoda
            RegionProp("p_pagoda_main", PropType.PAGODA, 0f, -11.5f, 1.55f),
            RegionProp("p_well", PropType.SPIRIT_WELL, -4.5f, 2.2f, 1.05f, label = "Sumur Roh"),
            RegionProp("p_wp_center", PropType.WAYPOINT, 4.5f, 2.0f, 1.0f, label = "Waypoint"),
            RegionProp("p_lan_1", PropType.LANTERN, -3.5f, -3.0f, 1f),
            RegionProp("p_lan_2", PropType.LANTERN, 3.5f, -3.0f, 1f),
            RegionProp("p_lan_3", PropType.LANTERN, -3.5f, 7.0f, 1f),
            RegionProp("p_lan_4", PropType.LANTERN, 3.5f, 7.0f, 1f),
            RegionProp("p_dummy", PropType.TRAINING_DUMMY, 8.0f, 4.5f, 1.05f),
            // Arched Bridge across the winding jade river
            RegionProp("p_bridge", PropType.BRIDGE, 0f, -18f, 1.35f),
            // Lush Peach Blossom Valley
            RegionProp("p_peach_1", PropType.TREE_PEACH, -10f, -6f, 1.2f),
            RegionProp("p_peach_2", PropType.TREE_PEACH, 10f, -6f, 1.25f),
            RegionProp("p_peach_3", PropType.TREE_PEACH, -14f, 6f, 1.2f),
            RegionProp("p_peach_4", PropType.TREE_PEACH, 14f, 7f, 1.15f),
            RegionProp("p_peach_5", PropType.TREE_PEACH, -22f, -2f, 1.35f),
            RegionProp("p_peach_6", PropType.TREE_PEACH, 22f, -1f, 1.3f),
            RegionProp("p_peach_7", PropType.TREE_PEACH, -26f, 14f, 1.25f),
            RegionProp("p_peach_8", PropType.TREE_PEACH, 26f, 16f, 1.3f),
            RegionProp("p_peach_9", PropType.TREE_PEACH, -12f, 22f, 1.2f),
            RegionProp("p_peach_10", PropType.TREE_PEACH, 13f, 24f, 1.25f),
            // Northern Bamboo Hills & Distant Shrine
            RegionProp("p_bam_1", PropType.TREE_BAMBOO, -18f, -26f, 1.4f),
            RegionProp("p_bam_2", PropType.TREE_BAMBOO, -11f, -30f, 1.35f),
            RegionProp("p_bam_3", PropType.TREE_BAMBOO, 14f, -28f, 1.4f),
            RegionProp("p_bam_4", PropType.TREE_BAMBOO, 21f, -32f, 1.35f),
            RegionProp("p_shrine_n", PropType.SHRINE, -20f, -35f, 1.3f, label = "Kuil Pedang"),
            RegionProp("p_pagoda_e", PropType.PAGODA, 32f, -10f, 1.35f, label = "Menara Timur"),
            RegionProp("p_rock_1", PropType.ROCK_JADE, -28f, -12f, 1.5f),
            RegionProp("p_rock_2", PropType.ROCK_JADE, 28f, 12f, 1.6f),
            RegionProp("p_rock_3", PropType.ROCK_JADE, -16f, 34f, 1.7f),
            RegionProp("p_arch_s", PropType.RUIN_ARCH, 0f, 28f, 1.4f),
            // Region Portals with sky beams
            RegionProp("p_portal_mt", PropType.PORTAL, 0f, -40f, 1.25f, RegionId.SPIRIT_MOUNTAIN, "Ke Gunung Roh"),
            RegionProp("p_portal_sect", PropType.PORTAL, 40f, -2f, 1.25f, RegionId.IMMORTAL_SECT, "Ke Sekte Abadi"),
        )
        RegionId.SPIRIT_MOUNTAIN -> listOf(
            RegionProp("m_wp", PropType.WAYPOINT, 0f, 2f, 1.0f, label = "Waypoint"),
            RegionProp("m_bridge", PropType.BRIDGE, 0f, -18f, 1.35f),
            RegionProp("m_shrine", PropType.SHRINE, 0f, -28f, 1.4f, label = "Altar Puncak"),
            RegionProp("m_rock_1", PropType.ROCK_JADE, -12f, -6f, 1.6f),
            RegionProp("m_rock_2", PropType.ROCK_JADE, 14f, -8f, 1.7f),
            RegionProp("m_rock_3", PropType.ROCK_JADE, -20f, 10f, 1.5f),
            RegionProp("m_rock_4", PropType.ROCK_JADE, 24f, 14f, 1.8f),
            RegionProp("m_rock_5", PropType.ROCK_JADE, -28f, -26f, 1.9f),
            RegionProp("m_rock_6", PropType.ROCK_JADE, 26f, -30f, 1.8f),
            RegionProp("m_bam_1", PropType.TREE_BAMBOO, 8f, 4f, 1.25f),
            RegionProp("m_bam_2", PropType.TREE_BAMBOO, -9f, -14f, 1.3f),
            RegionProp("m_bam_3", PropType.TREE_BAMBOO, 18f, -22f, 1.35f),
            RegionProp("m_bam_4", PropType.TREE_BAMBOO, -24f, 20f, 1.4f),
            RegionProp("m_pil_1", PropType.PILLAR, -5f, -12f, 1.2f),
            RegionProp("m_pil_2", PropType.PILLAR, 5f, -12f, 1.2f),
            RegionProp("m_pagoda", PropType.PAGODA, -28f, -8f, 1.4f),
            RegionProp("m_portal_vil", PropType.PORTAL, 0f, 36f, 1.2f, RegionId.QINGYUN_VILLAGE, "Ke Desa Qingyun"),
            RegionProp("m_portal_for", PropType.PORTAL, 38f, -6f, 1.2f, RegionId.ANCIENT_FOREST, "Ke Hutan Kuno"),
        )
        RegionId.ANCIENT_FOREST -> listOf(
            RegionProp("f_wp", PropType.WAYPOINT, 0f, 2f, 1.0f, label = "Waypoint"),
            RegionProp("f_bridge", PropType.BRIDGE, 0f, -18f, 1.35f),
            RegionProp("f_bam_1", PropType.TREE_BAMBOO, -10f, -8f, 1.45f),
            RegionProp("f_bam_2", PropType.TREE_BAMBOO, 11f, -9f, 1.4f),
            RegionProp("f_bam_3", PropType.TREE_BAMBOO, -16f, 8f, 1.35f),
            RegionProp("f_bam_4", PropType.TREE_BAMBOO, 16f, 10f, 1.45f),
            RegionProp("f_bam_5", PropType.TREE_BAMBOO, -26f, -14f, 1.5f),
            RegionProp("f_bam_6", PropType.TREE_BAMBOO, 24f, -16f, 1.45f),
            RegionProp("f_bam_7", PropType.TREE_BAMBOO, -22f, 24f, 1.4f),
            RegionProp("f_bam_8", PropType.TREE_BAMBOO, 22f, 22f, 1.4f),
            RegionProp("f_arch", PropType.RUIN_ARCH, 0f, -10f, 1.35f),
            RegionProp("f_shrine", PropType.SHRINE, 20f, -30f, 1.3f, label = "Prasasti Kuno"),
            RegionProp("f_portal_mt", PropType.PORTAL, -38f, 6f, 1.2f, RegionId.SPIRIT_MOUNTAIN, "Ke Gunung Roh"),
            RegionProp("f_portal_ruin", PropType.PORTAL, 0f, -40f, 1.2f, RegionId.FORGOTTEN_RUINS, "Ke Reruntuhan"),
        )
        RegionId.IMMORTAL_SECT -> listOf(
            RegionProp("s_pav", PropType.CLOUD_PAVILION, 0f, -20f, 1.85f, label = "Istana Utama"),
            RegionProp("s_wp", PropType.WAYPOINT, 0f, 2f, 1.0f, label = "Waypoint"),
            RegionProp("s_pil_1", PropType.PILLAR, -8f, -10f, 1.3f),
            RegionProp("s_pil_2", PropType.PILLAR, 8f, -10f, 1.3f),
            RegionProp("s_pil_3", PropType.PILLAR, -8f, 6f, 1.3f),
            RegionProp("s_pil_4", PropType.PILLAR, 8f, 6f, 1.3f),
            RegionProp("s_pil_5", PropType.PILLAR, -8f, 20f, 1.3f),
            RegionProp("s_pil_6", PropType.PILLAR, 8f, 20f, 1.3f),
            RegionProp("s_peach_1", PropType.TREE_PEACH, -18f, -4f, 1.3f),
            RegionProp("s_peach_2", PropType.TREE_PEACH, 18f, -4f, 1.3f),
            RegionProp("s_peach_3", PropType.TREE_PEACH, -24f, 16f, 1.25f),
            RegionProp("s_peach_4", PropType.TREE_PEACH, 24f, 16f, 1.25f),
            RegionProp("s_pag_w", PropType.PAGODA, -28f, -18f, 1.45f),
            RegionProp("s_pag_e", PropType.PAGODA, 28f, -18f, 1.45f),
            RegionProp("s_dummy", PropType.TRAINING_DUMMY, 12f, 8f, 1.05f),
            RegionProp("s_portal_vil", PropType.PORTAL, 0f, 36f, 1.2f, RegionId.QINGYUN_VILLAGE, "Ke Desa Qingyun"),
            RegionProp("s_portal_hvn", PropType.PORTAL, 36f, -14f, 1.2f, RegionId.HEAVENLY_REALM, "Ke Alam Surgawi"),
        )
        RegionId.FORGOTTEN_RUINS -> listOf(
            RegionProp("r_wp", PropType.WAYPOINT, 0f, 2f, 1.0f, label = "Waypoint"),
            RegionProp("r_arch_1", PropType.RUIN_ARCH, 0f, -12f, 1.6f),
            RegionProp("r_arch_2", PropType.RUIN_ARCH, -22f, -20f, 1.4f),
            RegionProp("r_arch_3", PropType.RUIN_ARCH, 22f, -20f, 1.4f),
            RegionProp("r_pil_1", PropType.PILLAR, -10f, -6f, 1.3f),
            RegionProp("r_pil_2", PropType.PILLAR, 10f, -6f, 1.3f),
            RegionProp("r_pil_3", PropType.PILLAR, -16f, 14f, 1.25f),
            RegionProp("r_pil_4", PropType.PILLAR, 16f, 14f, 1.25f),
            RegionProp("r_rock_1", PropType.ROCK_JADE, -26f, 8f, 1.6f),
            RegionProp("r_rock_2", PropType.ROCK_JADE, 26f, 8f, 1.6f),
            RegionProp("r_shrine", PropType.SHRINE, 0f, -32f, 1.45f, label = "Altar Warisan"),
            RegionProp("r_portal_for", PropType.PORTAL, 0f, 36f, 1.2f, RegionId.ANCIENT_FOREST, "Ke Hutan Kuno"),
            RegionProp("r_portal_dem", PropType.PORTAL, 38f, -8f, 1.2f, RegionId.DEMON_REALM, "Ke Alam Iblis"),
        )
        RegionId.HEAVENLY_REALM -> listOf(
            RegionProp("h_pav", PropType.CLOUD_PAVILION, 0f, -22f, 1.85f, label = "Gerbang Langit"),
            RegionProp("h_wp", PropType.WAYPOINT, 0f, 2f, 1.0f, label = "Waypoint"),
            RegionProp("h_pil_1", PropType.PILLAR, -10f, -6f, 1.4f),
            RegionProp("h_pil_2", PropType.PILLAR, 10f, -6f, 1.4f),
            RegionProp("h_pil_3", PropType.PILLAR, -16f, 14f, 1.3f),
            RegionProp("h_pil_4", PropType.PILLAR, 16f, 14f, 1.3f),
            RegionProp("h_lan_1", PropType.LANTERN, -6f, 6f, 1.1f),
            RegionProp("h_lan_2", PropType.LANTERN, 6f, 6f, 1.1f),
            RegionProp("h_shrine", PropType.SHRINE, -26f, -18f, 1.4f),
            RegionProp("h_portal_sect", PropType.PORTAL, -36f, 4f, 1.2f, RegionId.IMMORTAL_SECT, "Ke Sekte Abadi"),
            RegionProp("h_portal_dem", PropType.PORTAL, 36f, -10f, 1.2f, RegionId.DEMON_REALM, "Ke Alam Iblis"),
        )
        RegionId.DEMON_REALM -> listOf(
            RegionProp("d_wp", PropType.WAYPOINT, 0f, 16f, 1.0f, label = "Waypoint"),
            RegionProp("d_cry_1", PropType.LAVA_CRYSTAL, -12f, -8f, 1.55f),
            RegionProp("d_cry_2", PropType.LAVA_CRYSTAL, 12f, -8f, 1.6f),
            RegionProp("d_cry_3", PropType.LAVA_CRYSTAL, -20f, 10f, 1.4f),
            RegionProp("d_cry_4", PropType.LAVA_CRYSTAL, 20f, 10f, 1.45f),
            RegionProp("d_cry_5", PropType.LAVA_CRYSTAL, -28f, -22f, 1.7f),
            RegionProp("d_cry_6", PropType.LAVA_CRYSTAL, 28f, -22f, 1.7f),
            RegionProp("d_arch", PropType.RUIN_ARCH, 0f, -24f, 1.85f, label = "Tahta Naga"),
            RegionProp("d_portal_ruin", PropType.PORTAL, 0f, 38f, 1.2f, RegionId.FORGOTTEN_RUINS, "Ke Reruntuhan"),
        )
    }

    fun gathersForRegion(region: RegionId): List<GatherNodeDef> = when (region) {
        RegionId.QINGYUN_VILLAGE -> listOf(
            GatherNodeDef("g_v1", "mat_spirit_herb", "Herba Roh Embun", -10f, 5f, 0xFF4ED18C),
            GatherNodeDef("g_v2", "mat_spirit_herb", "Herba Roh Embun", 8f, -10f, 0xFF4ED18C),
            GatherNodeDef("g_v3", "mat_lotus_leaf", "Daun Teratai Kabut", -12f, -20f, 0xFF2FD1A0),
            GatherNodeDef("g_v4", "mat_spirit_herb", "Herba Roh Embun", 20f, 12f, 0xFF4ED18C),
            GatherNodeDef("g_v5", "mat_rare_mineral", "Besi Roh Bintang", -24f, -10f, 0xFFA28BFF),
            GatherNodeDef("g_v6", "mat_lotus_leaf", "Daun Teratai Kabut", 24f, -22f, 0xFF2FD1A0),
        )
        RegionId.SPIRIT_MOUNTAIN -> listOf(
            GatherNodeDef("g_m1", "mat_lotus_leaf", "Daun Teratai Kabut", -8f, -6f, 0xFF2FD1A0),
            GatherNodeDef("g_m2", "mat_rare_mineral", "Besi Roh Bintang", 16f, -4f, 0xFFA28BFF),
            GatherNodeDef("g_m3", "mat_spirit_herb", "Herba Roh Embun", -18f, 12f, 0xFF4ED18C),
            GatherNodeDef("g_m4", "mat_rare_mineral", "Besi Roh Bintang", -22f, -22f, 0xFFA28BFF),
            GatherNodeDef("g_m5", "mat_lotus_leaf", "Daun Teratai Kabut", 22f, -26f, 0xFF2FD1A0),
        )
        RegionId.ANCIENT_FOREST -> listOf(
            GatherNodeDef("g_f1", "mat_spirit_herb", "Herba Roh Embun", 10f, -4f, 0xFF4ED18C),
            GatherNodeDef("g_f2", "mat_lotus_leaf", "Daun Teratai Kabut", -12f, 10f, 0xFF2FD1A0),
            GatherNodeDef("g_f3", "mat_spirit_herb", "Herba Roh Embun", -22f, -16f, 0xFF4ED18C),
            GatherNodeDef("g_f4", "mat_ancient_relic", "Pecahan Relik Kuno", 20f, -28f, 0xFFB47BFF),
        )
        RegionId.IMMORTAL_SECT -> listOf(
            GatherNodeDef("g_s1", "mat_lotus_leaf", "Daun Teratai Kabut", -14f, 12f, 0xFF2FD1A0),
            GatherNodeDef("g_s2", "mat_spirit_herb", "Herba Roh Embun", 16f, -12f, 0xFF4ED18C),
        )
        RegionId.FORGOTTEN_RUINS -> listOf(
            GatherNodeDef("g_r1", "mat_ancient_relic", "Pecahan Relik Kuno", -12f, -4f, 0xFFB47BFF),
            GatherNodeDef("g_r2", "mat_rare_mineral", "Besi Roh Bintang", 14f, 6f, 0xFFA28BFF),
            GatherNodeDef("g_r3", "mat_ancient_relic", "Pecahan Relik Kuno", -18f, -24f, 0xFFB47BFF),
        )
        RegionId.HEAVENLY_REALM -> listOf(
            GatherNodeDef("g_h1", "mat_ancient_relic", "Pecahan Relik Kuno", -14f, -10f, 0xFFFDE047),
            GatherNodeDef("g_h2", "mat_ancient_relic", "Pecahan Relik Kuno", 18f, -14f, 0xFFFDE047),
        )
        RegionId.DEMON_REALM -> listOf(
            GatherNodeDef("g_d1", "mat_dragon_essence", "Esensi Darah Naga", -14f, 4f, 0xFFFFB84D),
            GatherNodeDef("g_d2", "mat_ancient_relic", "Pecahan Relik Kuno", 16f, 12f, 0xFFB47BFF),
        )
    }

    fun spawnsForRegion(region: RegionId): List<MonsterSpawn> = when (region) {
        RegionId.QINGYUN_VILLAGE -> listOf(
            MonsterSpawn("v_w1", MonsterType.SPIRIT_WOLF, -16f, -24f, 2, listOf("mat_monster_core" to 0.7f, "mat_spirit_herb" to 0.5f)),
            MonsterSpawn("v_w2", MonsterType.SPIRIT_WOLF, 16f, -24f, 2, listOf("mat_monster_core" to 0.7f, "pill_hp_small" to 0.3f)),
            MonsterSpawn("v_w3", MonsterType.SPIRIT_WOLF, -24f, 10f, 3, listOf("mat_monster_core" to 0.75f, "mat_rare_mineral" to 0.3f)),
            MonsterSpawn("v_w4", MonsterType.FOREST_SERPENT, 26f, 8f, 4, listOf("mat_lotus_leaf" to 0.6f, "mat_monster_core" to 0.7f)),
        )
        RegionId.SPIRIT_MOUNTAIN -> listOf(
            MonsterSpawn("m_w1", MonsterType.SPIRIT_WOLF, -10f, -10f, 4, listOf("mat_monster_core" to 0.8f, "mat_rare_mineral" to 0.35f)),
            MonsterSpawn("m_w2", MonsterType.SPIRIT_WOLF, 12f, -8f, 5, listOf("mat_monster_core" to 0.8f, "pill_qi_small" to 0.4f)),
            MonsterSpawn("m_w3", MonsterType.SPIRIT_WOLF, -18f, -24f, 6, listOf("mat_monster_core" to 0.9f, "mat_lotus_leaf" to 0.5f)),
            MonsterSpawn("m_sg1", MonsterType.STONE_GUARDIAN, 20f, -24f, 7, listOf("mat_rare_mineral" to 0.7f, "pill_cult_jade" to 0.35f)),
            MonsterSpawn("m_w4", MonsterType.SPIRIT_WOLF, 0f, -26f, 6, listOf("mat_monster_core" to 0.9f, "pill_breakthrough" to 0.25f)),
        )
        RegionId.ANCIENT_FOREST -> listOf(
            MonsterSpawn("f_s1", MonsterType.FOREST_SERPENT, -10f, -6f, 8, listOf("mat_monster_core" to 0.85f, "mat_lotus_leaf" to 0.55f)),
            MonsterSpawn("f_s2", MonsterType.FOREST_SERPENT, 12f, -8f, 9, listOf("mat_monster_core" to 0.85f, "pill_breakthrough" to 0.2f)),
            MonsterSpawn("f_w1", MonsterType.SPIRIT_WOLF, -20f, -22f, 8, listOf("mat_rare_mineral" to 0.5f)),
            MonsterSpawn("f_s3", MonsterType.FOREST_SERPENT, 20f, -24f, 10, listOf("mat_ancient_relic" to 0.45f)),
            MonsterSpawn("f_g1", MonsterType.STONE_GUARDIAN, 0f, -28f, 11, listOf("mat_rare_mineral" to 0.8f)),
        )
        RegionId.IMMORTAL_SECT -> listOf(
            MonsterSpawn("s_sg1", MonsterType.STONE_GUARDIAN, -16f, 16f, 10, listOf("mat_rare_mineral" to 0.7f, "pill_cult_jade" to 0.35f)),
            MonsterSpawn("s_sg2", MonsterType.STONE_GUARDIAN, 18f, 18f, 10, listOf("mat_rare_mineral" to 0.7f, "pill_qi_small" to 0.5f)),
        )
        RegionId.FORGOTTEN_RUINS -> listOf(
            MonsterSpawn("r_g1", MonsterType.STONE_GUARDIAN, -10f, -8f, 13, listOf("mat_ancient_relic" to 0.75f, "mat_rare_mineral" to 0.6f)),
            MonsterSpawn("r_g2", MonsterType.STONE_GUARDIAN, 10f, -8f, 14, listOf("mat_ancient_relic" to 0.75f, "pill_cult_gold" to 0.25f)),
            MonsterSpawn("r_sd1", MonsterType.SHADOW_DEMON, -18f, -22f, 15, listOf("mat_ancient_relic" to 0.9f, "acc_thunder_ring" to 0.2f)),
            MonsterSpawn("r_sd2", MonsterType.SHADOW_DEMON, 18f, -22f, 15, listOf("mat_ancient_relic" to 0.9f, "pill_breakthrough" to 0.35f)),
        )
        RegionId.HEAVENLY_REALM -> listOf(
            MonsterSpawn("h_fb1", MonsterType.FLAME_BEAST, -12f, -10f, 18, listOf("mat_ancient_relic" to 0.85f, "pill_cult_gold" to 0.45f)),
            MonsterSpawn("h_fb2", MonsterType.FLAME_BEAST, 12f, -10f, 19, listOf("mat_rare_mineral" to 0.8f, "wpn_flame_halberd" to 0.15f)),
            MonsterSpawn("h_sd1", MonsterType.SHADOW_DEMON, 0f, -28f, 20, listOf("mat_ancient_relic" to 0.9f, "pill_hp_large" to 0.5f)),
        )
        RegionId.DEMON_REALM -> listOf(
            MonsterSpawn("d_sd1", MonsterType.SHADOW_DEMON, -14f, 4f, 21, listOf("mat_ancient_relic" to 0.8f, "pill_hp_large" to 0.4f)),
            MonsterSpawn("d_sd2", MonsterType.SHADOW_DEMON, 14f, 4f, 21, listOf("mat_ancient_relic" to 0.8f, "pill_cult_gold" to 0.4f)),
            MonsterSpawn("d_fb1", MonsterType.FLAME_BEAST, -18f, -18f, 22, listOf("mat_ancient_relic" to 0.85f)),
            MonsterSpawn("d_boss_dragon", MonsterType.ANCIENT_DRAGON, 0f, -14f, 28, listOf("mat_dragon_essence" to 1.0f, "wpn_dragon_fang" to 0.6f)),
        )
    }

    fun initialInventory(): List<InventoryItem> = listOf(
        InventoryItem("inst_wpn_start", "wpn_iron_sword", 1, 0),
        InventoryItem("inst_arm_start", "arm_cloth_robe", 1, 0),
        InventoryItem("inst_acc_start", "acc_jade_pendant", 1, 0),
        InventoryItem("inst_qst_jade", "qst_ancient_jade", 1, 0),
        InventoryItem("inst_pill_hp", "pill_hp_small", 4, 0),
        InventoryItem("inst_pill_qi", "pill_qi_small", 4, 0),
        InventoryItem("inst_pill_cult", "pill_cult_jade", 2, 0),
        InventoryItem("inst_pill_bt", "pill_breakthrough", 1, 0),
        InventoryItem("inst_mat_herb", "mat_spirit_herb", 4, 0),
        InventoryItem("inst_mat_lotus", "mat_lotus_leaf", 2, 0),
        InventoryItem("inst_mat_core", "mat_monster_core", 2, 0),
        InventoryItem("inst_mat_min", "mat_rare_mineral", 2, 0),
    )

    fun initialQuests(): List<QuestProgress> = listOf(
        QuestProgress("mq_1"),
        QuestProgress("sq_gather_herb"),
        QuestProgress("dq_hunt_daily"),
        QuestProgress("hq_ruins_secret"),
    )
}
