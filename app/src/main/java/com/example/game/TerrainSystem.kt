package com.example.game

import com.example.model.RegionId
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Continuous 120x120 open-world heightfield & biome topology per region.
 * Gives Genshin-style rolling hills, serene valleys, river basins, and flat stone plazas.
 */
object TerrainSystem {

    const val WORLD_HALF = 56f // 112 x 112 playable units (~12x larger than previous 32x32)

    fun heightAt(region: RegionId, x: Float, z: Float): Float {
        // Keep central town/plaza gently flat around (0, 0) for crisp architecture
        val centerDist = sqrt(x * x + z * z)
        val plazaFlat = (1f - exp(-(centerDist * centerDist) / 95f)).coerceIn(0f, 1f)

        val base = when (region) {
            RegionId.QINGYUN_VILLAGE -> {
                val hills = sin(x * 0.085f) * cos(z * 0.08f) * 2.1f +
                    sin((x + z) * 0.05f) * 1.4f
                val rim = ((centerDist - 36f).coerceAtLeast(0f) * 0.14f).coerceAtMost(4.5f)
                hills * plazaFlat + rim
            }
            RegionId.SPIRIT_MOUNTAIN -> {
                val ridge = sin(x * 0.09f + 1.1f) * 2.9f + cos(z * 0.075f) * 2.4f
                val peak = ((centerDist - 28f).coerceAtLeast(0f) * 0.18f).coerceAtMost(6.5f)
                ridge * plazaFlat + peak
            }
            RegionId.ANCIENT_FOREST -> {
                (sin(x * 0.1f) * 1.5f + cos(z * 0.09f + x * 0.04f) * 1.6f) * plazaFlat
            }
            RegionId.IMMORTAL_SECT -> {
                // Terraced mountain courtyard
                val raw = (z * -0.06f).coerceIn(-1.5f, 4.2f)
                val terrace = (raw * 0.8f).toInt() * 0.7f
                (terrace * 0.55f + sin(x * 0.07f) * 0.7f) * plazaFlat
            }
            RegionId.FORGOTTEN_RUINS -> {
                (sin(x * 0.11f) * sin(z * 0.11f) * 2.2f) * plazaFlat
            }
            RegionId.HEAVENLY_REALM -> {
                (sin(x * 0.075f) * 1.8f + cos(z * 0.075f) * 1.8f) * plazaFlat
            }
            RegionId.DEMON_REALM -> {
                val crag = abs(sin(x * 0.09f + z * 0.06f)) * 2.8f
                val rim = ((centerDist - 30f).coerceAtLeast(0f) * 0.19f).coerceAtMost(5.8f)
                crag * plazaFlat + rim
            }
        }

        // Carve a graceful winding river channel in lush biomes
        val riverZ = riverCenterZ(x)
        if (hasRiver(region)) {
            val dRiver = abs(z - riverZ)
            if (dRiver < 5.5f) {
                val carve = (1f - dRiver / 5.5f)
                return base - carve * carve * 1.35f
            }
        }
        return base
    }

    fun hasRiver(region: RegionId): Boolean = region in setOf(
        RegionId.QINGYUN_VILLAGE,
        RegionId.SPIRIT_MOUNTAIN,
        RegionId.ANCIENT_FOREST,
    )

    fun riverCenterZ(x: Float): Float = -18f + sin(x * 0.065f) * 9.5f

    fun isWaterAt(region: RegionId, x: Float, z: Float): Boolean {
        if (!hasRiver(region)) return false
        return abs(z - riverCenterZ(x)) < 3.6f && abs(x) > 4.5f // bridge spans center
    }

    /** Returns true if position sits on the cobbled main road or central plaza */
    fun isRoadOrPlaza(x: Float, z: Float): Boolean {
        val center = sqrt(x * x + z * z)
        if (center < 9.5f) return true
        // Main N-S and E-W winding roads
        val nsRoad = abs(x - sin(z * 0.08f) * 2.4f) < 2.2f && abs(z) < 48f
        val ewRoad = abs(z - cos(x * 0.07f) * 2.2f) < 2.0f && abs(x) < 48f
        return nsRoad || ewRoad
    }
}
