package com.example.game

import com.example.data.GameCatalog
import com.example.model.PropType
import com.example.model.RegionId
import com.example.model.StatusEffectType
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure Kotlin helper holding region loading and distance utilities for the real-time engine.
 */
object GameSimulation {

    fun loadRegionEntities(region: RegionId): Pair<List<LiveMonster>, List<LiveGatherNode>> {
        val monsters = GameCatalog.spawnsForRegion(region).map { sp ->
            val scale = 1f + (sp.level - 1) * 0.14f
            val maxHp = (sp.type.maxHpBase * scale).toInt()
            val dmg = (sp.type.damageBase * (1f + (sp.level - 1) * 0.11f)).toInt()
            LiveMonster(
                id = sp.id,
                type = sp.type,
                x = sp.x,
                z = sp.z,
                homeX = sp.x,
                homeZ = sp.z,
                level = sp.level,
                hp = maxHp,
                maxHp = maxHp,
                damage = dmg,
                drops = sp.drops,
            )
        }
        val gathers = GameCatalog.gathersForRegion(region).map { g ->
            LiveGatherNode(
                id = g.id,
                itemId = g.itemId,
                name = g.name,
                x = g.x,
                z = g.z,
                colorHex = g.colorHex,
            )
        }
        return monsters to gathers
    }

    fun initialAmbient(): List<AmbientParticle> = List(34) { i ->
        AmbientParticle(
            x = Random.nextFloat() * 32f - 16f,
            y = Random.nextFloat() * 16f - 8f,
            z = Random.nextFloat() * 20f - 10f,
            phase = i * 0.7f,
            speed = 0.6f + Random.nextFloat() * 1.1f,
            size = 2.4f + Random.nextFloat() * 3.8f,
        )
    }

    fun findNearestInteract(
        region: RegionId,
        px: Float,
        pz: Float,
        gathers: List<LiveGatherNode>,
    ): InteractTarget? {
        var best: InteractTarget? = null
        var bestDist = 3.1f

        for (npc in GameCatalog.npcs) {
            if (npc.region != region) continue
            val d = dist(px, pz, npc.x, npc.z)
            if (d < bestDist) {
                bestDist = d
                best = InteractTarget(InteractKind.NPC, npc.id, "Bicara: ${npc.name}")
            }
        }
        for (g in gathers) {
            if (g.respawnTimer > 0f) continue
            val d = dist(px, pz, g.x, g.z)
            if (d < bestDist) {
                bestDist = d
                best = InteractTarget(InteractKind.GATHER, g.id, "Ambil ${g.name}")
            }
        }
        for (prop in GameCatalog.propsForRegion(region)) {
            val d = dist(px, pz, prop.x, prop.z)
            if (prop.type == PropType.PORTAL && prop.targetRegion != null && d < 3.0f && d < bestDist) {
                bestDist = d
                best = InteractTarget(
                    InteractKind.PORTAL,
                    prop.id,
                    prop.label ?: "Ke ${prop.targetRegion.titleId}",
                    prop.targetRegion,
                )
            } else if (prop.type == PropType.SPIRIT_WELL && d < 2.8f && d < bestDist) {
                bestDist = d
                best = InteractTarget(InteractKind.SPIRIT_WELL, prop.id, "Serap Qi Sumur")
            }
        }
        return best
    }

    fun findNearestMonster(
        px: Float,
        pz: Float,
        monsters: List<LiveMonster>,
        maxRange: Float = 14f,
    ): LiveMonster? {
        var best: LiveMonster? = null
        var bestD = maxRange
        for (m in monsters) {
            if (!m.alive) continue
            val d = dist(px, pz, m.x, m.z)
            if (d < bestD) {
                bestD = d
                best = m
            }
        }
        return best
    }

    fun dist(ax: Float, az: Float, bx: Float, bz: Float): Float {
        val dx = bx - ax
        val dz = bz - az
        return sqrt(dx * dx + dz * dz)
    }

    fun angleTo(ax: Float, az: Float, bx: Float, bz: Float): Float = atan2(bz - az, bx - ax)

    fun statusHex(type: StatusEffectType): Long = type.colorHex

    fun stepAmbient(ambient: List<AmbientParticle>, dt: Float, timeTick: Long) {
        val drift = sin(timeTick * 0.015f) * 0.35f
        for (a in ambient) {
            a.y += dt * a.speed * 0.7f
            a.x += dt * (drift + sin(a.phase + timeTick * 0.01f) * 0.5f)
            if (a.y > 8f) a.y = -8f
            if (a.x > 16f) a.x = -16f
            if (a.x < -16f) a.x = 16f
        }
    }

    fun spawnBurst(
        list: MutableList<ParticleVfx>,
        x: Float,
        y: Float,
        z: Float,
        colorHex: Long,
        count: Int,
        speed: Float = 2.6f,
        upward: Float = 1.6f,
    ) {
        if (list.size > 110) return
        for (i in 0 until count) {
            val a = Random.nextFloat() * 2f * PI.toFloat()
            val sp = (0.35f + Random.nextFloat() * 0.65f) * speed
            list.add(
                ParticleVfx(
                    x = x,
                    y = y,
                    z = z,
                    vx = cos(a) * sp,
                    vy = upward * (0.4f + Random.nextFloat() * 0.8f),
                    vz = sin(a) * sp,
                    size = 1.8f + Random.nextFloat() * 2.2f,
                    colorHex = colorHex,
                    life = 0.45f + Random.nextFloat() * 0.35f,
                    maxLife = 0.8f,
                )
            )
        }
    }
}
