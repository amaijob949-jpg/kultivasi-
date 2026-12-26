package com.example.game

import com.example.data.GameCatalog
import com.example.model.CharacterStats
import com.example.model.ItemDef
import com.example.model.SaveSnapshot
import com.example.model.SectId
import kotlin.math.roundToInt

object StatCalculator {

    fun computeStats(snapshot: SaveSnapshot): CharacterStats {
        val realm = snapshot.cultivation.realmIndex
        val stage = snapshot.cultivation.minorStage
        val dantian = snapshot.cultivation.dantianLevel
        val lvl = snapshot.level

        // Realm progression provides strong tangible growth
        val realmMult = 1f + realm * 0.42f + (stage - 1) * 0.045f

        var maxHp = ((180 + lvl * 28 + dantian * 22) * realmMult).roundToInt()
        var maxQi = ((120 + lvl * 16 + dantian * 18) * realmMult).roundToInt()
        var attack = ((20 + lvl * 5 + dantian * 3) * realmMult).roundToInt()
        var defense = ((10 + lvl * 3 + dantian * 2) * realmMult).roundToInt()
        var critRate = 0.12f + realm * 0.015f
        var critDamage = 1.6f + realm * 0.06f
        var moveSpeed = 5.6f + realm * 0.12f
        var spiritRes = 0.10f + realm * 0.03f

        fun applyGear(instanceId: String?) {
            if (instanceId == null) return
            val inv = snapshot.inventory.find { it.instanceId == instanceId } ?: return
            val def: ItemDef = GameCatalog.getItem(inv.itemId)
            val upgMult = 1f + inv.upgradeLevel * 0.18f
            maxHp += (def.hpBonus * upgMult).roundToInt()
            maxQi += (def.qiBonus * upgMult).roundToInt()
            attack += (def.attackBonus * upgMult).roundToInt()
            defense += (def.defenseBonus * upgMult).roundToInt()
            critRate += def.critRateBonus
        }

        applyGear(snapshot.equipped.weaponInstanceId)
        applyGear(snapshot.equipped.armorInstanceId)
        applyGear(snapshot.equipped.accessoryInstanceId)

        // Sect passive bonus
        when (snapshot.sectProgress.sectId) {
            SectId.AZURE_CLOUD -> {
                moveSpeed *= 1.15f
                maxQi = (maxQi * 1.15f).roundToInt()
            }
            SectId.HEAVENLY_SWORD -> {
                attack = (attack * 1.18f).roundToInt()
                critRate += 0.06f
            }
            SectId.DIVINE_FLAME -> {
                attack = (attack * 1.14f).roundToInt()
                critDamage += 0.15f
            }
            SectId.SHADOW_MOON -> {
                critRate += 0.12f
                moveSpeed *= 1.10f
            }
            SectId.ANCIENT_DRAGON -> {
                maxHp = (maxHp * 1.22f).roundToInt()
                defense = (defense * 1.22f).roundToInt()
            }
            null -> Unit
        }

        return CharacterStats(
            maxHp = maxHp.coerceAtLeast(100),
            maxQi = maxQi.coerceAtLeast(80),
            attack = attack.coerceAtLeast(12),
            defense = defense.coerceAtLeast(5),
            critRate = critRate.coerceAtMost(0.75f),
            critDamage = critDamage,
            moveSpeed = moveSpeed.coerceAtMost(8.8f),
            spiritResistance = spiritRes.coerceAtMost(0.65f),
        )
    }
}
