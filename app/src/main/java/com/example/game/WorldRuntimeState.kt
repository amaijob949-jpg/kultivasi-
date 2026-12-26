package com.example.game

import com.example.model.ElementType
import com.example.model.MonsterType
import com.example.model.RegionId
import com.example.model.SkillSlot
import com.example.model.StatusEffectType

data class LiveMonster(
    val id: String,
    val type: MonsterType,
    var x: Float,
    var z: Float,
    val homeX: Float,
    val homeZ: Float,
    val level: Int,
    var hp: Int,
    val maxHp: Int,
    val damage: Int,
    var facingAngle: Float = 0f,
    var attackCooldown: Float = 1.2f,
    var telegraphTimer: Float = 0f,
    var hitFlash: Float = 0f,
    var stunTimer: Float = 0f,
    var burnTimer: Float = 0f,
    var freezeTimer: Float = 0f,
    var poisonTimer: Float = 0f,
    var respawnTimer: Float = 0f,
    var alive: Boolean = true,
    var phase: Int = 1, // Boss phase 1 or 2
    val drops: List<Pair<String, Float>> = emptyList(),
)

data class LiveGatherNode(
    val id: String,
    val itemId: String,
    val name: String,
    val x: Float,
    val z: Float,
    val colorHex: Long,
    var respawnTimer: Float = 0f,
)

data class TelegraphZone(
    val id: String,
    val x: Float,
    val z: Float,
    val radius: Float,
    var timer: Float,
    val maxTimer: Float,
    val damage: Int,
    val colorHex: Long,
)

data class SlashArcVfx(
    val x: Float,
    val z: Float,
    val angle: Float,
    val radius: Float,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
    val isHeavy: Boolean = false,
)

data class ShockwaveVfx(
    val x: Float,
    val z: Float,
    val maxRadius: Float,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
)

data class ParticleVfx(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var size: Float,
    var colorHex: Long,
    var life: Float,
    val maxLife: Float,
)

data class AmbientParticle(
    var x: Float,
    var y: Float,
    var z: Float,
    var phase: Float,
    var speed: Float,
    var size: Float,
)

data class FloatingDamage(
    var x: Float,
    var y: Float,
    var z: Float,
    val text: String,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
    val isCrit: Boolean = false,
)

data class AfterimageGhost(
    val x: Float,
    val y: Float,
    val z: Float,
    val facing: Float,
    val colorHex: Long,
    var life: Float,
    val maxLife: Float,
)

data class InteractTarget(
    val kind: InteractKind,
    val id: String,
    val label: String,
    val targetRegion: RegionId? = null,
)

enum class InteractKind {
    NPC,
    GATHER,
    PORTAL,
    SPIRIT_WELL,
}

data class WorldFrame(
    val tick: Long = 0L,
    val region: RegionId = RegionId.QINGYUN_VILLAGE,
    val playerX: Float = 0f,
    val playerY: Float = 0f,
    val playerZ: Float = 4f,
    val playerFacing: Float = -1.57f,
    val walkPhase: Float = 0f,
    val isMoving: Boolean = false,
    val isSprinting: Boolean = false,
    val isGliding: Boolean = false,
    val isDodging: Boolean = false,
    val isBlocking: Boolean = false,
    val isMeditating: Boolean = false,
    val shieldActive: Boolean = false,
    val stamina: Float = 100f,
    val maxStamina: Float = 100f,
    val playerScreenDir: Float = 1f,
    val cameraZoom: Float = 1.0f,
    val attackAnimTimer: Float = 0f,
    val attackCombo: Int = 0,
    val hitFlash: Float = 0f,
    val cameraYaw: Float = 0f,
    val cameraShake: Float = 0f,
    val worldTime: Float = 0.3f,
    val lockedMonsterId: String? = null,
    val monsters: List<LiveMonster> = emptyList(),
    val gathers: List<LiveGatherNode> = emptyList(),
    val telegraphs: List<TelegraphZone> = emptyList(),
    val slashes: List<SlashArcVfx> = emptyList(),
    val shockwaves: List<ShockwaveVfx> = emptyList(),
    val particles: List<ParticleVfx> = emptyList(),
    val ambient: List<AmbientParticle> = emptyList(),
    val floatingTexts: List<FloatingDamage> = emptyList(),
    val ghosts: List<AfterimageGhost> = emptyList(),
    val skillCooldowns: Map<SkillSlot, Float> = emptyMap(),
    val activeElement: ElementType = ElementType.WIND,
    val nearbyInteract: InteractTarget? = null,
    val playerStatus: Set<StatusEffectType> = emptySet(),
    val bossHpFraction: Float? = null,
    val bossName: String? = null,
    val bossPhase: Int = 1,
    val auraColorHex: Long = 0xFF5EEAD4,
    val equippedWeaponHex: Long = 0xFFB8C0C8,
    val realmIndex: Int = 0,
    val breakthroughFlash: Float = 0f,
)
