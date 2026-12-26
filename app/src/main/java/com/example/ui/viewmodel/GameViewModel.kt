package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCatalog
import com.example.data.local.SaveRepository
import com.example.data.local.SaveSlotEntity
import com.example.data.local.XianxiaDatabase
import com.example.game.AfterimageGhost
import com.example.game.AudioEngine
import com.example.game.FloatingDamage
import com.example.game.GameSimulation
import com.example.game.InteractKind
import com.example.game.LiveGatherNode
import com.example.game.LiveMonster
import com.example.game.ParticleVfx
import com.example.game.ShockwaveVfx
import com.example.game.SlashArcVfx
import com.example.game.StatCalculator
import com.example.game.TelegraphZone
import com.example.game.WorldFrame
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class DialogueState(
    val npc: NpcDef,
    val message: String,
    val choices: List<DialogueChoice>,
)

data class TribulationState(
    val active: Boolean = false,
    val targetRealmName: String = "",
    val stageText: String = "",
    val boltsStruck: Int = 0,
    val maxBolts: Int = 3,
    val successChance: Float = 0.7f,
    val finished: Boolean = false,
    val succeeded: Boolean = false,
    val summary: String = "",
)

data class GameUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val snapshot: SaveSnapshot = SaveSnapshot(),
    val stats: CharacterStats = CharacterStats(),
    val worldFrame: WorldFrame = WorldFrame(),
    val activeOverlay: OverlayTab? = null,
    val activeDialogue: DialogueState? = null,
    val tribulation: TribulationState = TribulationState(),
    val toastMessage: String? = null,
    val hasAnySave: Boolean = false,
    val questTrackerExpanded: Boolean = true,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepo = SaveRepository(XianxiaDatabase.getInstance(application).saveDao())
    val audio = AudioEngine()

    val saveSlots: StateFlow<List<SaveSlotEntity>> = saveRepo.allSlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // Live simulation loop state
    private var loopJob: Job? = null
    private var isPaused = false
    private var joyX = 0f
    private var joyY = 0f
    private var playerY = 0f
    private var playerVy = 0f
    private var playerX = 0f
    private var playerZ = 4f
    private var playerFacing = -1.57f
    private var walkPhase = 0f
    private var dodgeTimer = 0f
    private var dodgeDirX = 0f
    private var dodgeDirZ = 0f
    private var isBlocking = false
    private var isMeditating = false
    private var isSprinting = false
    private var isGliding = false
    private var stamina = 100f
    private val maxStamina = 100f
    private var playerScreenDir = 1f
    private var cameraZoom = 1.0f
    private var shieldTimer = 0f
    private var attackAnimTimer = 0f
    private var attackCombo = 0
    private var comboResetTimer = 0f
    private var playerHitFlash = 0f
    private var cameraYaw = 0f
    private var cameraShake = 0f
    private var breakthroughFlash = 0f
    private var lockedMonsterId: String? = null
    private var tickCount = 0L
    private var qiRegenAccum = 0f
    private var autosaveAccum = 0f
    private var toastTimer = 0f

    private var monsters = mutableListOf<LiveMonster>()
    private var gathers = mutableListOf<LiveGatherNode>()
    private val telegraphs = mutableListOf<TelegraphZone>()
    private val slashes = mutableListOf<SlashArcVfx>()
    private val shockwaves = mutableListOf<ShockwaveVfx>()
    private val particles = mutableListOf<ParticleVfx>()
    private val ambient = GameSimulation.initialAmbient()
    private val floatingTexts = mutableListOf<FloatingDamage>()
    private val ghosts = mutableListOf<AfterimageGhost>()
    private val skillCooldowns = mutableMapOf<SkillSlot, Float>()

    init {
        viewModelScope.launch {
            val latest = saveRepo.loadLatest()
            _uiState.update { it.copy(hasAnySave = latest != null) }
            if (latest != null) {
                audio.sfxEnabled = latest.settings.sfxEnabled
                audio.bgmEnabled = latest.settings.bgmEnabled
            }
        }
        audio.startAmbience()
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
        audio.stopAmbience()
    }

    fun onAppPause() {
        isPaused = true
        if (_uiState.value.screen == AppScreen.GAMEPLAY) {
            saveCurrent(silent = true)
        }
    }

    fun onAppResume() {
        isPaused = false
    }

    // --- Navigation ---

    fun openCharacterCreator() {
        audio.playClick()
        _uiState.update { it.copy(screen = AppScreen.CHARACTER_CREATOR) }
    }

    fun backToMainMenu() {
        audio.playClick()
        loopJob?.cancel()
        saveCurrent(silent = true)
        _uiState.update { it.copy(screen = AppScreen.MAIN_MENU, activeOverlay = null, activeDialogue = null) }
    }

    fun openOverlay(tab: OverlayTab?) {
        audio.playClick()
        if (tab != null) {
            isMeditating = false
            joyX = 0f
            joyY = 0f
        }
        _uiState.update { it.copy(activeOverlay = tab, activeDialogue = null) }
    }

    fun toggleQuestTracker() {
        _uiState.update { it.copy(questTrackerExpanded = !it.questTrackerExpanded) }
    }

    fun startNewGame(appearance: PlayerAppearance, slotId: Int = 1) {
        audio.playBreakthrough()
        val rootInfo = when (appearance.startingElement) {
            ElementType.LIGHTNING -> "Akar Roh Petir (Langka)" to 1.25f
            ElementType.LIGHT -> "Akar Roh Cahaya (Murni)" to 1.22f
            ElementType.DARK -> "Akar Roh Bayangan (Kuno)" to 1.20f
            else -> "Akar Roh ${appearance.startingElement.labelId}" to 1.1f
        }
        val initialInv = GameCatalog.initialInventory()
        val fresh = SaveSnapshot(
            slotId = slotId,
            appearance = appearance,
            region = RegionId.QINGYUN_VILLAGE,
            posX = 0f,
            posZ = 4f,
            level = 1,
            spiritStones = 120,
            cultivation = CultivationState(
                realmIndex = 0,
                minorStage = 1,
                qiProgress = 20f,
                qiRequired = 100f,
                spiritualRootName = rootInfo.first,
                spiritualRootBonus = rootInfo.second,
            ),
            inventory = initialInv,
            equipped = EquippedGear(
                weaponInstanceId = "inst_wpn_start",
                armorInstanceId = "inst_arm_start",
                accessoryInstanceId = "inst_acc_start",
            ),
            activeElement = appearance.startingElement,
            questProgress = GameCatalog.initialQuests(),
            settings = _uiState.value.snapshot.settings,
        )
        val stats = StatCalculator.computeStats(fresh)
        val ready = fresh.copy(currentHp = stats.maxHp, currentQi = stats.maxQi)
        enterWorld(ready)
        saveCurrent(silent = true)
        showToast("Selamat datang di Desa Qingyun, ${appearance.name}!")
    }

    fun continueLatestGame() {
        audio.playClick()
        viewModelScope.launch {
            val loaded = saveRepo.loadLatest()
            if (loaded != null) {
                enterWorld(loaded)
                showToast("Melanjutkan perjalanan ${loaded.appearance.name}")
            } else {
                openCharacterCreator()
            }
        }
    }

    fun loadSlot(slotId: Int) {
        audio.playClick()
        viewModelScope.launch {
            val loaded = saveRepo.load(slotId)
            if (loaded != null) {
                enterWorld(loaded)
                showToast("Slot $slotId berhasil dimuat!")
            }
        }
    }

    fun deleteSlot(slotId: Int) {
        audio.playClick()
        viewModelScope.launch {
            saveRepo.deleteSlot(slotId)
            val latest = saveRepo.loadLatest()
            _uiState.update { it.copy(hasAnySave = latest != null) }
            showToast("Slot $slotId dihapus.")
        }
    }

    fun saveCurrent(slotId: Int? = null, silent: Boolean = false) {
        val current = _uiState.value.snapshot
        val updated = current.copy(
            slotId = slotId ?: current.slotId,
            posX = playerX,
            posZ = playerZ,
        )
        _uiState.update { it.copy(snapshot = updated, hasAnySave = true) }
        viewModelScope.launch {
            saveRepo.save(updated)
            if (!silent) showToast("Tersimpan di Slot ${updated.slotId}!")
        }
    }

    private fun enterWorld(snapshot: SaveSnapshot) {
        val stats = StatCalculator.computeStats(snapshot)
        playerX = snapshot.posX
        playerZ = snapshot.posZ
        playerY = 0f
        playerVy = 0f
        isMeditating = false
        lockedMonsterId = null
        loadRegion(snapshot.region)
        _uiState.update {
            it.copy(
                screen = AppScreen.GAMEPLAY,
                snapshot = snapshot.copy(
                    currentHp = snapshot.currentHp.coerceIn(1, stats.maxHp),
                    currentQi = snapshot.currentQi.coerceIn(0, stats.maxQi),
                ),
                stats = stats,
                activeOverlay = null,
                activeDialogue = null,
                hasAnySave = true,
            )
        }
        audio.sfxEnabled = snapshot.settings.sfxEnabled
        audio.bgmEnabled = snapshot.settings.bgmEnabled
        startLoop()
    }

    private fun loadRegion(region: RegionId) {
        val (ms, gs) = GameSimulation.loadRegionEntities(region)
        monsters = ms.toMutableList()
        gathers = gs.toMutableList()
        telegraphs.clear()
        slashes.clear()
        shockwaves.clear()
        particles.clear()
        floatingTexts.clear()
        ghosts.clear()
        lockedMonsterId = null
    }

    fun travelToRegion(target: RegionId) {
        val snap = _uiState.value.snapshot
        audio.playSkillCast(120f)
        playerX = 0f
        playerZ = 5f
        loadRegion(target)
        val updated = snap.copy(region = target, posX = playerX, posZ = playerZ)
        _uiState.update { it.copy(snapshot = updated, activeOverlay = null) }
        advanceQuest("REGION", target.name, 1)
        breakthroughFlash = 0.55f
        showToast("Memasuki ${target.titleId}")
        saveCurrent(silent = true)
    }

    // --- Real-Time Controls ---

    fun setJoystick(x: Float, y: Float) {
        joyX = x.coerceIn(-1f, 1f)
        joyY = y.coerceIn(-1f, 1f)
        if ((joyX * joyX + joyY * joyY) > 0.08f) {
            isMeditating = false
        }
    }

    fun rotateCamera(deltaYaw: Float) {
        cameraYaw += deltaYaw
    }

    fun cycleCameraZoom() {
        audio.playClick()
        cameraZoom = when {
            cameraZoom < 0.9f -> 1.05f
            cameraZoom < 1.15f -> 1.25f
            else -> 0.82f
        }
    }

    fun toggleSprint() {
        isSprinting = !isSprinting
        audio.playClick()
    }

    fun setBlocking(blocking: Boolean) {
        isBlocking = blocking
        if (blocking) isMeditating = false
    }

    fun toggleMeditation() {
        isMeditating = !isMeditating
        if (isMeditating) {
            audio.playSkillCast(-120f)
            showToast("Bermeditasi... menyerap Qi alam.")
            advanceQuest("MEDITATE", "any", 1)
        } else {
            audio.playClick()
        }
    }

    fun jump() {
        if (isMeditating) return
        if (playerY <= 0.05f) {
            playerVy = 8.2f
            isGliding = false
            audio.playDodge()
            GameSimulation.spawnBurst(particles, playerX, 0.2f, playerZ, auraColorHex(), 8, 1.8f, 1.0f)
        } else if (stamina > 8f) {
            // Genshin-style mid-air Wind/Qi Glider toggle!
            isGliding = !isGliding
            audio.playSkillCast(if (isGliding) 140f else -80f)
            if (isGliding && playerVy < 0f) playerVy = 0.2f
        }
    }

    fun dodge() {
        if (dodgeTimer > 0f) return
        if (stamina < 14f) {
            showToast("Stamina tidak cukup!")
            return
        }
        isMeditating = false
        isGliding = false
        isSprinting = true
        stamina = (stamina - 14f).coerceAtLeast(0f)
        dodgeTimer = 0.26f
        if (joyX * joyX + joyY * joyY > 0.04f) {
            val len = kotlin.math.sqrt(joyX * joyX + joyY * joyY)
            dodgeDirX = (joyX / len) * cos(cameraYaw) + (joyY / len) * sin(cameraYaw)
            dodgeDirZ = -(joyX / len) * sin(cameraYaw) + (joyY / len) * cos(cameraYaw)
            playerScreenDir = if (joyX >= 0f) 1f else -1f
        } else {
            dodgeDirX = cos(playerFacing)
            dodgeDirZ = sin(playerFacing)
        }
        audio.playDodge()
        ghosts.add(AfterimageGhost(playerX, playerY, playerZ, playerFacing, auraColorHex(), 0.35f, 0.35f))
    }

    fun lockNearestTarget() {
        audio.playClick()
        val nearest = GameSimulation.findNearestMonster(playerX, playerZ, monsters, 18f)
        lockedMonsterId = if (nearest != null && nearest.id != lockedMonsterId) nearest.id else null
        if (nearest != null && lockedMonsterId != null) {
            showToast("Target terkunci: ${nearest.type.titleId}")
        }
    }

    fun performBasicAttack(isHeavy: Boolean = false) {
        if (attackAnimTimer > 0.14f) return
        isMeditating = false
        val stats = _uiState.value.stats
        val snap = _uiState.value.snapshot

        // Auto face locked or nearest monster
        val target = getTargetOrNearest(7.5f)
        if (target != null) {
            playerFacing = GameSimulation.angleTo(playerX, playerZ, target.x, target.z)
            playerScreenDir = if (cos(playerFacing - cameraYaw) >= 0f) 1f else -1f
        }

        // Plunge attack if airborne!
        if (playerY > 0.6f) {
            playerY = 0f
            playerVy = 0f
            isGliding = false
            val elemHex = snap.activeElement.colorHex
            shockwaves.add(ShockwaveVfx(playerX, playerZ, 4.8f, elemHex, 0.55f, 0.55f))
            GameSimulation.spawnBurst(particles, playerX, 0.5f, playerZ, elemHex, 18, 4.5f, 2.8f)
            cameraShake = max(cameraShake, 0.75f)
            audio.playHeavyHit()
            for (m in monsters) {
                if (!m.alive) continue
                if (GameSimulation.dist(playerX, playerZ, m.x, m.z) <= 4.8f + m.type.radius) {
                    dealDamageToMonster(m, stats.attack * 2.4f, elemHex, StatusEffectType.STUN)
                }
            }
            return
        }

        // Lunge slightly forward across huge open world
        val limit = com.example.game.TerrainSystem.WORLD_HALF - 4f
        playerX = (playerX + cos(playerFacing) * (if (isHeavy) 0.75f else 0.45f)).coerceIn(-limit, limit)
        playerZ = (playerZ + sin(playerFacing) * (if (isHeavy) 0.75f else 0.45f)).coerceIn(-limit, limit)

        attackAnimTimer = if (isHeavy) 0.34f else 0.28f
        comboResetTimer = 1.25f
        attackCombo = if (isHeavy) 0 else (attackCombo + 1) % 3

        val mult = if (isHeavy) 1.75f else (0.95f + attackCombo * 0.22f)
        val range = if (isHeavy) 4.0f else 3.3f
        val elemHex = snap.activeElement.colorHex

        slashes.add(
            SlashArcVfx(
                x = playerX + cos(playerFacing) * 0.5f,
                z = playerZ + sin(playerFacing) * 0.5f,
                angle = playerFacing,
                radius = if (isHeavy) 2.5f else 1.85f,
                colorHex = if (isHeavy) 0xFFFFD166 else elemHex,
                life = 0.24f,
                maxLife = 0.24f,
                isHeavy = isHeavy,
            )
        )
        if (isHeavy) {
            audio.playHeavyHit()
            cameraShake = max(cameraShake, 0.45f)
        } else {
            audio.playSlash(attackCombo)
        }

        var hitAny = false
        for (m in monsters) {
            if (!m.alive) continue
            if (GameSimulation.dist(playerX, playerZ, m.x, m.z) <= range + m.type.radius) {
                dealDamageToMonster(m, stats.attack * mult, elemHex, if (isHeavy) StatusEffectType.STUN else null)
                hitAny = true
            }
        }
        if (hitAny) {
            // Gain slight Qi on sword hit
            updateSnapshot { it.copy(currentQi = min(stats.maxQi, it.currentQi + if (isHeavy) 9 else 6)) }
        }
    }

    fun castSkill(slot: SkillSlot) {
        val cd = skillCooldowns[slot] ?: 0f
        if (cd > 0f) return
        val snap = _uiState.value.snapshot
        val skill = GameCatalog.getSkillsForElement(snap.activeElement).first { it.slot == slot }
        if (snap.currentQi < skill.qiCost) {
            showToast("Qi tidak cukup untuk ${skill.name}!")
            return
        }
        isMeditating = false
        val stats = _uiState.value.stats
        skillCooldowns[slot] = skill.cooldown
        updateSnapshot { it.copy(currentQi = (it.currentQi - skill.qiCost).coerceAtLeast(0)) }

        val target = getTargetOrNearest(skill.range + 2f)
        val cx = target?.x ?: (playerX + cos(playerFacing) * 2.2f)
        val cz = target?.z ?: (playerZ + sin(playerFacing) * 2.2f)
        if (target != null) playerFacing = GameSimulation.angleTo(playerX, playerZ, target.x, target.z)

        audio.playSkillCast(if (slot == SkillSlot.ULTIMATE) -100f else 40f * slot.ordinal)
        cameraShake = max(cameraShake, if (slot == SkillSlot.ULTIMATE) 0.9f else 0.4f)
        shockwaves.add(ShockwaveVfx(cx, cz, skill.aoeRadius, skill.element.colorHex, 0.55f, 0.55f))
        GameSimulation.spawnBurst(particles, cx, 0.8f, cz, skill.element.colorHex, if (slot == SkillSlot.ULTIMATE) 22 else 12, 4.2f, 2.8f)

        if (skill.statusEffect == StatusEffectType.SHIELD) {
            shieldTimer = max(shieldTimer, 8f)
        }
        if (skill.healAmount > 0) {
            val heal = (skill.healAmount * (1f + snap.cultivation.realmIndex * 0.25f)).roundToInt()
            updateSnapshot { it.copy(currentHp = min(stats.maxHp, it.currentHp + heal)) }
            floatingTexts.add(FloatingDamage(playerX, 1.9f, playerZ, "+$heal HP", 0xFF4ED18C, 0.95f, 0.95f))
        }

        for (m in monsters) {
            if (!m.alive) continue
            val d = GameSimulation.dist(cx, cz, m.x, m.z)
            if (d <= skill.aoeRadius + m.type.radius) {
                dealDamageToMonster(m, stats.attack * skill.damageMultiplier, skill.element.colorHex, skill.statusEffect)
            }
        }
    }

    fun interact() {
        val target = _uiState.value.worldFrame.nearbyInteract ?: return
        when (target.kind) {
            InteractKind.NPC -> {
                val npc = GameCatalog.npcs.find { it.id == target.id } ?: return
                audio.playClick()
                advanceQuest("TALK", npc.id, 1)
                _uiState.update {
                    it.copy(
                        activeDialogue = DialogueState(npc, npc.greeting, npc.dialogueChoices),
                        activeOverlay = null,
                    )
                }
            }
            InteractKind.GATHER -> {
                val node = gathers.find { it.id == target.id } ?: return
                if (node.respawnTimer > 0f) return
                node.respawnTimer = 25f
                addItemToInventory(node.itemId, 1)
                audio.playGather()
                GameSimulation.spawnBurst(particles, node.x, 0.6f, node.z, node.colorHex, 10, 2.2f, 2.0f)
                floatingTexts.add(FloatingDamage(node.x, 1.5f, node.z, "+1 ${node.name}", node.colorHex, 1.15f, 1.15f))
                advanceQuest("GATHER", node.itemId, 1)
            }
            InteractKind.PORTAL -> {
                val dest = target.targetRegion ?: return
                travelToRegion(dest)
            }
            InteractKind.SPIRIT_WELL -> {
                val stats = _uiState.value.stats
                audio.playGather()
                updateSnapshot {
                    it.copy(
                        currentHp = stats.maxHp,
                        currentQi = stats.maxQi,
                    )
                }
                addCultivationQi(24f)
                GameSimulation.spawnBurst(particles, playerX, 0.8f, playerZ, 0xFF7AF0C9, 14, 2.2f, 2.5f)
                floatingTexts.add(FloatingDamage(playerX, 2.0f, playerZ, "HP & Qi Penuh!", 0xFF7AF0C9, 1.1f, 1.1f))
            }
        }
    }

    fun selectDialogueChoice(choice: DialogueChoice) {
        audio.playClick()
        val dlg = _uiState.value.activeDialogue ?: return
        val npcId = dlg.npc.id
        val snap = _uiState.value.snapshot
        val flagKey = "${npcId}_${choice.id}"
        val firstTime = flagKey !in snap.dialogueFlags

        if (firstTime) {
            val newAffinity = (snap.npcAffinity[npcId] ?: 0) + choice.affinityDelta
            val newRep = snap.sectProgress.reputation + choice.reputationDelta
            updateSnapshot {
                it.copy(
                    spiritStones = it.spiritStones + choice.rewardStones,
                    npcAffinity = it.npcAffinity + (npcId to newAffinity),
                    sectProgress = it.sectProgress.copy(reputation = newRep),
                    dialogueFlags = it.dialogueFlags + flagKey,
                )
            }
            if (choice.rewardItemId != null) {
                addItemToInventory(choice.rewardItemId, 1)
            }
            if (choice.rewardStones > 0) {
                showToast("+${choice.rewardStones} Batu Roh • Reputasi +${choice.reputationDelta}")
            }
        }

        if (choice.openTab != null) {
            _uiState.update { it.copy(activeDialogue = null, activeOverlay = choice.openTab) }
        } else {
            _uiState.update { it.copy(activeDialogue = dlg.copy(message = choice.response, choices = emptyList())) }
        }
    }

    fun closeDialogue() {
        audio.playClick()
        _uiState.update { it.copy(activeDialogue = null) }
    }

    // --- Cultivation & Breakthrough ---

    fun selectElement(element: ElementType) {
        audio.playClick()
        updateSnapshot { it.copy(activeElement = element) }
        showToast("Elemen aktif: ${element.labelId}")
    }

    fun selectManual(manualId: String) {
        audio.playClick()
        updateSnapshot { it.copy(cultivation = it.cultivation.copy(manualId = manualId)) }
        val m = GameCatalog.manuals.find { it.id == manualId }
        if (m != null) showToast("Kitab aktif: ${m.name}")
    }

    fun upgradeDantian() {
        val snap = _uiState.value.snapshot
        val cost = snap.cultivation.dantianLevel * 75
        if (snap.spiritStones < cost) {
            showToast("Butuh $cost Batu Roh untuk memurnikan Dantian.")
            return
        }
        audio.playBreakthrough()
        val updated = snap.copy(
            spiritStones = snap.spiritStones - cost,
            cultivation = snap.cultivation.copy(
                dantianLevel = snap.cultivation.dantianLevel + 1,
                dantianPurity = (snap.cultivation.dantianPurity + 0.08f).coerceAtMost(1.0f),
            ),
        )
        val newStats = StatCalculator.computeStats(updated)
        _uiState.update { it.copy(snapshot = updated, stats = newStats) }
        showToast("Dantian naik ke Lv.${updated.cultivation.dantianLevel}!")
        saveCurrent(silent = true)
    }

    fun toggleUseBreakthroughPill(use: Boolean) {
        updateSnapshot { it.copy(selectedBreakthroughPill = use) }
    }

    fun startBreakthrough() {
        val snap = _uiState.value.snapshot
        val cult = snap.cultivation
        if (cult.realmIndex >= GameCatalog.realmNames.lastIndex && cult.minorStage >= 9) {
            showToast("Anda telah mencapai puncak Kenaikan Abadi!")
            return
        }
        if (cult.qiProgress < cult.qiRequired) {
            showToast("Kumpulkan Qi hingga penuh terlebih dahulu!")
            return
        }
        val hasPill = snap.inventory.any { it.itemId == "pill_breakthrough" && it.quantity > 0 }
        val usePill = snap.selectedBreakthroughPill && hasPill
        if (usePill) removeItemFromInventory("pill_breakthrough", 1)

        val nextRealm = if (cult.minorStage >= 9) cult.realmIndex + 1 else cult.realmIndex
        val nextStage = if (cult.minorStage >= 9) 1 else cult.minorStage + 1
        val targetName = "${GameCatalog.realmNames[nextRealm]} ($nextStage/9)"
        val isMajorRealm = cult.minorStage >= 9
        val baseChance = (0.72f + cult.dantianPurity * 0.18f - cult.realmIndex * 0.03f + if (usePill) 0.35f else 0f).coerceIn(0.45f, 0.99f)

        _uiState.update {
            it.copy(
                activeOverlay = null,
                tribulation = TribulationState(
                    active = true,
                    targetRealmName = targetName,
                    stageText = if (isMajorRealm) "Tribulasi Petir Langit Menggelora!" else "Menembus Tahap Kultivasi...",
                    boltsStruck = 0,
                    maxBolts = if (isMajorRealm) 5 else 3,
                    successChance = baseChance,
                ),
            )
        }

        viewModelScope.launch {
            val bolts = if (isMajorRealm) 5 else 3
            for (b in 1..bolts) {
                delay(520)
                audio.playHeavyHit()
                _uiState.update {
                    it.copy(
                        tribulation = it.tribulation.copy(
                            boltsStruck = b,
                            stageText = "Sambaran Petir Langit ke-$b!",
                        )
                    )
                }
            }
            delay(450)
            val roll = Random.nextFloat()
            val success = roll <= baseChance
            if (success) {
                audio.playBreakthrough()
                breakthroughFlash = 1.0f
                val updated = _uiState.value.snapshot.let { s ->
                    val newCult = s.cultivation.copy(
                        realmIndex = nextRealm,
                        minorStage = nextStage,
                        qiProgress = 0f,
                        qiRequired = (s.cultivation.qiRequired * (if (isMajorRealm) 1.45f else 1.18f)).roundToInt().toFloat(),
                        bottleneckReached = false,
                    )
                    s.copy(
                        cultivation = newCult,
                        level = s.level + if (isMajorRealm) 3 else 1,
                    )
                }
                val newStats = StatCalculator.computeStats(updated)
                val healed = updated.copy(currentHp = newStats.maxHp, currentQi = newStats.maxQi)
                _uiState.update {
                    it.copy(
                        snapshot = healed,
                        stats = newStats,
                        tribulation = it.tribulation.copy(
                            finished = true,
                            succeeded = true,
                            summary = "Terobosan berhasil! Aura dan seluruh atribut meningkat drastis.",
                        ),
                    )
                }
                advanceQuest("BREAKTHROUGH", "any", 1)
                saveCurrent(silent = true)
            } else {
                audio.playHurt()
                updateSnapshot { s ->
                    s.copy(
                        cultivation = s.cultivation.copy(qiProgress = s.cultivation.qiRequired * 0.72f),
                        currentHp = max(1, (s.currentHp * 0.65f).toInt()),
                    )
                }
                _uiState.update {
                    it.copy(
                        tribulation = it.tribulation.copy(
                            finished = true,
                            succeeded = false,
                            summary = "Tribulasi terlalu kuat! Pulihkan diri atau gunakan Pil Terobosan Langit.",
                        ),
                    )
                }
            }
        }
    }

    fun closeTribulation() {
        audio.playClick()
        _uiState.update { it.copy(tribulation = TribulationState()) }
    }

    private fun addCultivationQi(amount: Float) {
        val snap = _uiState.value.snapshot
        val cult = snap.cultivation
        val manualMult = GameCatalog.manuals.find { it.id == cult.manualId }?.bonusMult ?: 1f
        val pillMult = if (cult.activePillBuffSeconds > 0f) 1.5f else 1f
        val gain = amount * cult.spiritualRootBonus * manualMult * pillMult
        val newProgress = (cult.qiProgress + gain).coerceAtMost(cult.qiRequired)
        val bottleneck = newProgress >= cult.qiRequired
        updateSnapshot {
            it.copy(cultivation = it.cultivation.copy(qiProgress = newProgress, bottleneckReached = bottleneck))
        }
    }

    // --- Inventory, Equipment, Crafting ---

    fun useItem(instanceId: String) {
        val snap = _uiState.value.snapshot
        val inv = snap.inventory.find { it.instanceId == instanceId } ?: return
        val def = GameCatalog.getItem(inv.itemId)
        val stats = _uiState.value.stats

        when (def.category) {
            ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.ACCESSORY -> {
                val eq = when (def.category) {
                    ItemCategory.WEAPON -> snap.equipped.copy(weaponInstanceId = inv.instanceId)
                    ItemCategory.ARMOR -> snap.equipped.copy(armorInstanceId = inv.instanceId)
                    else -> snap.equipped.copy(accessoryInstanceId = inv.instanceId)
                }
                val updated = snap.copy(equipped = eq)
                _uiState.update { it.copy(snapshot = updated, stats = StatCalculator.computeStats(updated)) }
                audio.playClick()
                showToast("Mengenakan ${def.name}")
            }
            ItemCategory.CONSUMABLE, ItemCategory.CULTIVATION -> {
                if (def.breakthroughBonus > 0f) {
                    showToast("Gunakan Pil Terobosan Langit di panel Kultivasi saat Breakthrough.")
                    return
                }
                removeItemFromInventory(inv.itemId, 1)
                if (def.healHp > 0) {
                    updateSnapshot { it.copy(currentHp = min(stats.maxHp, it.currentHp + def.healHp)) }
                }
                if (def.healQi > 0) {
                    updateSnapshot { it.copy(currentQi = min(stats.maxQi, it.currentQi + def.healQi)) }
                }
                if (def.shieldDuration > 0f) {
                    shieldTimer = max(shieldTimer, def.shieldDuration)
                }
                if (def.cultivationGain > 0f) {
                    addCultivationQi(def.cultivationGain)
                }
                audio.playGather()
                showToast("Menggunakan ${def.name}!")
            }
            else -> showToast("${def.name}: ${def.description}")
        }
    }

    fun unequipSlot(category: ItemCategory) {
        val snap = _uiState.value.snapshot
        val eq = when (category) {
            ItemCategory.WEAPON -> snap.equipped.copy(weaponInstanceId = null)
            ItemCategory.ARMOR -> snap.equipped.copy(armorInstanceId = null)
            else -> snap.equipped.copy(accessoryInstanceId = null)
        }
        val updated = snap.copy(equipped = eq)
        _uiState.update { it.copy(snapshot = updated, stats = StatCalculator.computeStats(updated)) }
        audio.playClick()
    }

    fun upgradeEquippedWeapon() {
        val snap = _uiState.value.snapshot
        val wId = snap.equipped.weaponInstanceId ?: return
        val inv = snap.inventory.find { it.instanceId == wId } ?: return
        if (inv.upgradeLevel >= 10) {
            showToast("Senjata sudah mencapai tingkat maksimum (+10)!")
            return
        }
        val stoneCost = (inv.upgradeLevel + 1) * 45
        val mineralCount = countItem("mat_rare_mineral")
        if (snap.spiritStones < stoneCost || mineralCount < 1) {
            showToast("Butuh $stoneCost Batu Roh & 1 Besi Roh Bintang.")
            return
        }
        removeItemFromInventory("mat_rare_mineral", 1)
        val newList = snap.inventory.map {
            if (it.instanceId == wId) it.copy(upgradeLevel = it.upgradeLevel + 1) else it
        }
        val updated = snap.copy(spiritStones = snap.spiritStones - stoneCost, inventory = newList)
        _uiState.update { it.copy(snapshot = updated, stats = StatCalculator.computeStats(updated)) }
        audio.playBreakthrough()
        showToast("Senjata berhasil ditempa ke +${inv.upgradeLevel + 1}!")
        saveCurrent(silent = true)
    }

    fun craftRecipe(recipe: AlchemyRecipe) {
        val snap = _uiState.value.snapshot
        if (snap.spiritStones < recipe.spiritStoneCost) {
            showToast("Batu Roh tidak cukup (butuh ${recipe.spiritStoneCost}).")
            return
        }
        for ((matId, need) in recipe.ingredients) {
            if (countItem(matId) < need) {
                showToast("Bahan ${GameCatalog.getItem(matId).name} kurang!")
                return
            }
        }
        for ((matId, need) in recipe.ingredients) {
            removeItemFromInventory(matId, need)
        }
        updateSnapshot { it.copy(spiritStones = it.spiritStones - recipe.spiritStoneCost) }
        addItemToInventory(recipe.outputItemId, recipe.outputCount)
        audio.playBreakthrough()
        val outDef = GameCatalog.getItem(recipe.outputItemId)
        showToast("Berhasil membuat ${recipe.outputCount}x ${outDef.name}!")
        saveCurrent(silent = true)
    }

    // --- Sect ---

    fun joinSect(sectId: SectId) {
        val snap = _uiState.value.snapshot
        val newManuals = snap.sectProgress.unlockedManuals.toMutableSet()
        when (sectId) {
            SectId.AZURE_CLOUD -> newManuals.add("manual_azure_lotus")
            SectId.HEAVENLY_SWORD -> newManuals.add("manual_sword_heart")
            SectId.ANCIENT_DRAGON -> newManuals.add("manual_dragon_marrow")
            else -> newManuals.add("manual_azure_lotus")
        }
        val updated = snap.copy(
            sectProgress = snap.sectProgress.copy(
                sectId = sectId,
                contribution = snap.sectProgress.contribution + 50,
                reputation = snap.sectProgress.reputation + 40,
                unlockedManuals = newManuals.toList(),
            )
        )
        _uiState.update { it.copy(snapshot = updated, stats = StatCalculator.computeStats(updated)) }
        audio.playBreakthrough()
        advanceQuest("SECT", "join", 1)
        showToast("Bergabung dengan ${sectId.titleId}! Teknik rahasia terbuka.")
        saveCurrent(silent = true)
    }

    fun completeSectMission() {
        val snap = _uiState.value.snapshot
        if (snap.sectProgress.sectId == null) {
            showToast("Bergabunglah dengan sekte terlebih dahulu.")
            return
        }
        val updated = snap.copy(
            spiritStones = snap.spiritStones + 55,
            sectProgress = snap.sectProgress.copy(
                contribution = snap.sectProgress.contribution + 60,
                reputation = snap.sectProgress.reputation + 25,
                dailyMissionDone = true,
            ),
        )
        _uiState.update { it.copy(snapshot = updated) }
        addCultivationQi(55f)
        audio.playGather()
        showToast("Misi Sekte selesai! +60 Kontribusi & +55 Batu Roh.")
    }

    fun promoteSectRank() {
        val sp = _uiState.value.snapshot.sectProgress
        if (sp.sectId == null) return
        val nextRank = sp.rankIndex + 1
        if (nextRank >= GameCatalog.sectRankNames.size) {
            showToast("Anda sudah menjadi Tetua Agung!")
            return
        }
        val req = GameCatalog.sectRankRequirements[nextRank]
        if (sp.contribution < req) {
            showToast("Butuh $req Kontribusi untuk ujian pangkat.")
            return
        }
        updateSnapshot { it.copy(sectProgress = it.sectProgress.copy(rankIndex = nextRank)) }
        audio.playBreakthrough()
        showToast("Selamat! Pangkat naik menjadi ${GameCatalog.sectRankNames[nextRank]}.")
    }

    fun buySectShopItem(shopItem: SectShopItem) {
        val sp = _uiState.value.snapshot.sectProgress
        if (sp.contribution < shopItem.costContribution) {
            showToast("Kontribusi sekte tidak cukup.")
            return
        }
        updateSnapshot { it.copy(sectProgress = it.sectProgress.copy(contribution = it.sectProgress.contribution - shopItem.costContribution)) }
        addItemToInventory(shopItem.itemId, 1)
        audio.playGather()
        showToast("Membeli ${GameCatalog.getItem(shopItem.itemId).name}!")
    }

    // --- Quests ---

    fun claimQuestReward(questId: String) {
        val snap = _uiState.value.snapshot
        val qDef = GameCatalog.quests.find { it.id == questId } ?: return
        val prog = snap.questProgress.find { it.questId == questId } ?: return
        if (!prog.completed || prog.claimed) return

        val updatedList = snap.questProgress.map {
            if (it.questId == questId) it.copy(claimed = true) else it
        }.toMutableList()
        if (qDef.nextQuestId != null && updatedList.none { it.questId == qDef.nextQuestId }) {
            updatedList.add(QuestProgress(qDef.nextQuestId))
        }
        updateSnapshot {
            it.copy(
                spiritStones = it.spiritStones + qDef.rewardSpiritStones,
                sectProgress = it.sectProgress.copy(reputation = it.sectProgress.reputation + qDef.rewardReputation),
                questProgress = updatedList,
            )
        }
        addCultivationQi(qDef.rewardQi)
        if (qDef.rewardItemId != null) addItemToInventory(qDef.rewardItemId, 1)
        audio.playBreakthrough()
        showToast("Hadiah misi diklaim: +${qDef.rewardSpiritStones} Batu Roh!")
        saveCurrent(silent = true)
    }

    // --- Settings ---

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val updated = transform(_uiState.value.snapshot.settings)
        audio.sfxEnabled = updated.sfxEnabled
        audio.bgmEnabled = updated.bgmEnabled
        updateSnapshot { it.copy(settings = updated) }
        saveCurrent(silent = true)
    }

    // --- Simulation Loop ---

    private fun startLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.008f, 0.05f)
                lastTime = now
                if (!isPaused && _uiState.value.screen == AppScreen.GAMEPLAY &&
                    _uiState.value.activeOverlay == null && _uiState.value.activeDialogue == null &&
                    !_uiState.value.tribulation.active
                ) {
                    stepSimulation(dt)
                } else {
                    if (toastTimer > 0f) {
                        toastTimer -= dt
                        if (toastTimer <= 0f) _uiState.update { it.copy(toastMessage = null) }
                    }
                }
                delay(28L) // ~35 FPS rock-solid smooth loop on mid-range Android & emulator
            }
        }
    }

    private fun stepSimulation(dt: Float) {
        tickCount++
        val snap = _uiState.value.snapshot
        val stats = _uiState.value.stats

        // Day/night progression
        val newWorldTime = (snap.worldTime + dt * 0.0045f) % 1f

        // Cooldowns & timers
        val cdKeys = skillCooldowns.keys.toList()
        for (k in cdKeys) {
            val v = (skillCooldowns[k] ?: 0f) - dt
            if (v <= 0f) skillCooldowns.remove(k) else skillCooldowns[k] = v
        }
        if (attackAnimTimer > 0f) attackAnimTimer = max(0f, attackAnimTimer - dt)
        if (comboResetTimer > 0f) {
            comboResetTimer -= dt
            if (comboResetTimer <= 0f) attackCombo = 0
        }
        if (playerHitFlash > 0f) playerHitFlash = max(0f, playerHitFlash - dt)
        if (shieldTimer > 0f) shieldTimer = max(0f, shieldTimer - dt)
        if (cameraShake > 0f) cameraShake = max(0f, cameraShake - dt * 2.4f)
        if (breakthroughFlash > 0f) breakthroughFlash = max(0f, breakthroughFlash - dt * 1.4f)
        if (toastTimer > 0f) {
            toastTimer -= dt
            if (toastTimer <= 0f) _uiState.update { it.copy(toastMessage = null) }
        }

        // Player Movement across vast 112x112 open world
        val worldLimit = com.example.game.TerrainSystem.WORLD_HALF - 4f
        var isMoving = false
        if (dodgeTimer > 0f) {
            dodgeTimer -= dt
            playerX = (playerX + dodgeDirX * 15.5f * dt).coerceIn(-worldLimit, worldLimit)
            playerZ = (playerZ + dodgeDirZ * 15.5f * dt).coerceIn(-worldLimit, worldLimit)
            if (tickCount % 2L == 0L) {
                ghosts.add(AfterimageGhost(playerX, playerY, playerZ, playerFacing, auraColorHex(), 0.25f, 0.25f))
            }
            isMoving = true
        } else if (!isMeditating && (joyX * joyX + joyY * joyY) > 0.02f) {
            val activeSprint = isSprinting && stamina > 2f && !isBlocking
            val sprintMult = if (activeSprint) 1.68f else 1f
            val glideMult = if (isGliding) 1.35f else 1f
            val speed = stats.moveSpeed * sprintMult * glideMult * (if (isBlocking) 0.55f else 1f)
            val wx = joyX * cos(cameraYaw) + joyY * sin(cameraYaw)
            val wz = -joyX * sin(cameraYaw) + joyY * cos(cameraYaw)
            playerX = (playerX + wx * speed * dt).coerceIn(-worldLimit, worldLimit)
            playerZ = (playerZ + wz * speed * dt).coerceIn(-worldLimit, worldLimit)
            playerFacing = kotlin.math.atan2(wz, wx)
            if (kotlin.math.abs(joyX) > 0.14f) playerScreenDir = if (joyX > 0f) 1f else -1f
            walkPhase += dt * (if (activeSprint) 15f else 11f)
            isMoving = true
            if (activeSprint && !isGliding) {
                stamina = (stamina - 14f * dt).coerceAtLeast(0f)
                if (stamina <= 0.5f) isSprinting = false
                if (tickCount % 5L == 0L) {
                    GameSimulation.spawnBurst(particles, playerX, 0.12f, playerZ, 0xFFD9C7B0, 1, 0.8f, 0.5f)
                }
            } else if (!isGliding) {
                stamina = (stamina + 22f * dt).coerceAtMost(maxStamina)
            }
        } else {
            isSprinting = false
            if (!isGliding) stamina = (stamina + 28f * dt).coerceAtMost(maxStamina)
        }

        // Jump & Celestial Qi Gliding physics
        if (playerY > 0f || playerVy != 0f) {
            if (isGliding && stamina > 1f) {
                playerVy = -1.15f // graceful Genshin wind glide descent!
                stamina = (stamina - 9f * dt).coerceAtLeast(0f)
                if (tickCount % 4L == 0L) {
                    GameSimulation.spawnBurst(particles, playerX, playerY + 0.8f, playerZ, auraColorHex(), 1, 0.6f, 0.3f)
                }
            } else {
                isGliding = false
                playerVy -= 18.5f * dt
            }
            playerY += playerVy * dt
            if (playerY <= 0f) {
                playerY = 0f
                playerVy = 0f
                isGliding = false
            }
        } else {
            isGliding = false
        }

        // Meditation Qi & passive regen
        qiRegenAccum += dt
        if (isMeditating && tickCount % 6L == 0L) {
            GameSimulation.spawnBurst(particles, playerX, 0.3f, playerZ, auraColorHex(), 2, 0.8f, 1.8f)
        }
        if (qiRegenAccum >= 0.6f) {
            qiRegenAccum = 0f
            val qiGain = if (isMeditating) 16 else 4
            val hpGain = if (isMeditating) 10 else 0
            updateSnapshot {
                it.copy(
                    currentQi = min(stats.maxQi, it.currentQi + qiGain),
                    currentHp = min(stats.maxHp, it.currentHp + hpGain),
                    worldTime = newWorldTime,
                )
            }
            if (isMeditating) addCultivationQi(7.5f)
        } else {
            updateSnapshot { it.copy(worldTime = newWorldTime) }
        }

        // Gather node respawns
        for (g in gathers) {
            if (g.respawnTimer > 0f) g.respawnTimer = max(0f, g.respawnTimer - dt)
        }

        // Monsters AI & Status DoT
        var bossRef: LiveMonster? = null
        for (m in monsters) {
            if (!m.alive) {
                m.respawnTimer -= dt
                if (m.respawnTimer <= 0f) {
                    m.alive = true
                    m.hp = m.maxHp
                    m.x = m.homeX
                    m.z = m.homeZ
                    m.phase = 1
                }
                continue
            }
            if (m.type.isBoss) bossRef = m
            if (m.hitFlash > 0f) m.hitFlash = max(0f, m.hitFlash - dt)
            if (m.burnTimer > 0f) {
                m.burnTimer -= dt
                if (tickCount % 16L == 0L) m.hp -= max(4, m.maxHp / 45)
            }
            if (m.poisonTimer > 0f) {
                m.poisonTimer -= dt
                if (tickCount % 18L == 0L) m.hp -= max(3, m.maxHp / 50)
            }
            if (m.hp <= 0) {
                onMonsterKilled(m)
                continue
            }

            if (m.stunTimer > 0f) {
                m.stunTimer -= dt
                continue
            }

            val speedMult = if (m.freezeTimer > 0f) {
                m.freezeTimer -= dt
                0.45f
            } else 1f

            // Boss phase 2 transition
            if (m.type.isBoss && m.phase == 1 && m.hp < m.maxHp * 0.5f) {
                m.phase = 2
                shockwaves.add(ShockwaveVfx(m.x, m.z, 6.0f, 0xFFFF4D4D, 0.7f, 0.7f))
                cameraShake = 0.9f
                showToast("Naga Kuno memasuki Fase Amukan!")
            }

            val d = GameSimulation.dist(m.x, m.z, playerX, playerZ)
            if (d < 11.5f) {
                m.facingAngle = GameSimulation.angleTo(m.x, m.z, playerX, playerZ)
                if (d > m.type.attackRange) {
                    m.x += cos(m.facingAngle) * m.type.speed * speedMult * dt
                    m.z += sin(m.facingAngle) * m.type.speed * speedMult * dt
                } else {
                    m.attackCooldown -= dt * (if (m.phase == 2) 1.4f else 1f)
                    if (m.attackCooldown <= 0f) {
                        m.attackCooldown = if (m.type.isBoss) 2.2f else 2.5f
                        val tzRad = if (m.type.isBoss) 3.4f else 2.1f
                        telegraphs.add(
                            TelegraphZone(
                                id = UUID.randomUUID().toString(),
                                x = playerX,
                                z = playerZ,
                                radius = tzRad,
                                timer = if (m.type.isBoss) 0.85f else 0.95f,
                                maxTimer = if (m.type.isBoss) 0.85f else 0.95f,
                                damage = (m.damage * if (m.phase == 2) 1.3f else 1f).toInt(),
                                colorHex = if (m.type.isBoss) 0xFFFF5C77 else 0xFFFF7A59,
                            )
                        )
                    }
                }
            }
        }

        // Resolve Telegraph Attacks
        val tIter = telegraphs.iterator()
        while (tIter.hasNext()) {
            val tz = tIter.next()
            tz.timer -= dt
            if (tz.timer <= 0f) {
                tIter.remove()
                shockwaves.add(ShockwaveVfx(tz.x, tz.z, tz.radius, tz.colorHex, 0.35f, 0.35f))
                val d = GameSimulation.dist(tz.x, tz.z, playerX, playerZ)
                if (d <= tz.radius && dodgeTimer <= 0f && playerY < 1.1f) {
                    applyDamageToPlayer(tz.damage)
                }
            }
        }

        // VFX lifetimes
        slashes.removeAll { it.life -= dt; it.life <= 0f }
        shockwaves.removeAll { it.life -= dt; it.life <= 0f }
        ghosts.removeAll { it.life -= dt; it.life <= 0f }
        particles.removeAll {
            it.x += it.vx * dt
            it.y += it.vy * dt
            it.z += it.vz * dt
            it.vy -= 4.2f * dt
            it.life -= dt
            it.life <= 0f
        }
        floatingTexts.removeAll {
            it.y += dt * 1.4f
            it.life -= dt
            it.life <= 0f
        }
        GameSimulation.stepAmbient(ambient, dt, tickCount)

        // Nearby contextual interact
        val interactTarget = GameSimulation.findNearestInteract(snap.region, playerX, playerZ, gathers)

        // Autosave every 18 seconds
        autosaveAccum += dt
        if (autosaveAccum >= 18f) {
            autosaveAccum = 0f
            saveCurrent(silent = true)
        }

        val weaponHex = snap.equipped.weaponInstanceId?.let { id ->
            snap.inventory.find { it.instanceId == id }?.let { GameCatalog.getItem(it.itemId).elementHex }
        } ?: 0xFFB8C0C8

        val frame = WorldFrame(
            tick = tickCount,
            region = snap.region,
            playerX = playerX,
            playerY = playerY,
            playerZ = playerZ,
            playerFacing = playerFacing,
            walkPhase = walkPhase,
            isMoving = isMoving,
            isSprinting = isSprinting && isMoving,
            isGliding = isGliding,
            isDodging = dodgeTimer > 0f,
            isBlocking = isBlocking,
            isMeditating = isMeditating,
            shieldActive = shieldTimer > 0f,
            stamina = stamina,
            maxStamina = maxStamina,
            playerScreenDir = playerScreenDir,
            cameraZoom = cameraZoom,
            attackAnimTimer = attackAnimTimer,
            attackCombo = attackCombo,
            hitFlash = playerHitFlash,
            cameraYaw = cameraYaw,
            cameraShake = cameraShake,
            worldTime = newWorldTime,
            lockedMonsterId = lockedMonsterId?.takeIf { id -> monsters.any { it.id == id && it.alive } },
            monsters = monsters.toList(),
            gathers = gathers.toList(),
            telegraphs = telegraphs.toList(),
            slashes = slashes.toList(),
            shockwaves = shockwaves.toList(),
            particles = particles.toList(),
            ambient = ambient,
            floatingTexts = floatingTexts.toList(),
            ghosts = ghosts.toList(),
            skillCooldowns = skillCooldowns.toMap(),
            activeElement = snap.activeElement,
            nearbyInteract = interactTarget,
            playerStatus = if (shieldTimer > 0f) setOf(StatusEffectType.SHIELD) else emptySet(),
            bossHpFraction = bossRef?.let { it.hp.toFloat() / it.maxHp },
            bossName = bossRef?.type?.titleId,
            bossPhase = bossRef?.phase ?: 1,
            auraColorHex = auraColorHex(),
            equippedWeaponHex = weaponHex,
            realmIndex = snap.cultivation.realmIndex,
            breakthroughFlash = breakthroughFlash,
        )
        _uiState.update { it.copy(worldFrame = frame) }
    }

    private fun dealDamageToMonster(m: LiveMonster, rawDmg: Float, colorHex: Long, effect: StatusEffectType?) {
        val stats = _uiState.value.stats
        val isCrit = Random.nextFloat() < stats.critRate
        val dmg = ((rawDmg * (if (isCrit) stats.critDamage else 1f)) * (0.9f + Random.nextFloat() * 0.2f)).roundToInt().coerceAtLeast(1)
        m.hp -= dmg
        m.hitFlash = 0.12f
        val pushAng = GameSimulation.angleTo(playerX, playerZ, m.x, m.z)
        val limit = com.example.game.TerrainSystem.WORLD_HALF - 4f
        m.x = (m.x + cos(pushAng) * 0.35f).coerceIn(-limit, limit)
        m.z = (m.z + sin(pushAng) * 0.35f).coerceIn(-limit, limit)

        when (effect) {
            StatusEffectType.BURN -> m.burnTimer = 4f
            StatusEffectType.FREEZE -> m.freezeTimer = 4f
            StatusEffectType.STUN -> m.stunTimer = if (m.type.isBoss) 0.7f else 1.5f
            StatusEffectType.POISON -> m.poisonTimer = 5f
            else -> Unit
        }
        GameSimulation.spawnBurst(particles, m.x, 0.9f, m.z, colorHex, if (isCrit) 10 else 6, 2.8f, 1.8f)
        floatingTexts.add(
            FloatingDamage(
                x = m.x + (Random.nextFloat() - 0.5f) * 0.6f,
                y = 1.6f,
                z = m.z,
                text = if (isCrit) "$dmg!" else "$dmg",
                colorHex = if (isCrit) 0xFFFFDF94 else colorHex,
                life = 0.85f,
                maxLife = 0.85f,
                isCrit = isCrit,
            )
        )
        if (m.hp <= 0) onMonsterKilled(m)
    }

    private fun onMonsterKilled(m: LiveMonster) {
        if (!m.alive) return
        m.alive = false
        m.respawnTimer = if (m.type.isBoss) 45f else 16f
        if (lockedMonsterId == m.id) lockedMonsterId = null
        val stoneGain = 15 + m.level * 5 + (if (m.type.isBoss) 180 else 0)
        val qiGain = 22f + m.level * 6f + (if (m.type.isBoss) 220f else 0f)
        updateSnapshot {
            it.copy(
                spiritStones = it.spiritStones + stoneGain,
                monstersDefeated = it.monstersDefeated + 1,
                sectProgress = it.sectProgress.copy(contribution = it.sectProgress.contribution + if (it.sectProgress.sectId != null) 12 else 0),
            )
        }
        addCultivationQi(qiGain)
        GameSimulation.spawnBurst(particles, m.x, 1.0f, m.z, 0xFFFFDF94, 16, 3.6f, 2.6f)
        floatingTexts.add(FloatingDamage(m.x, 1.8f, m.z, "+$stoneGain Batu Roh", 0xFFFFDF94, 1.25f, 1.25f))

        for ((itemId, chance) in m.drops) {
            if (Random.nextFloat() <= chance) {
                addItemToInventory(itemId, 1)
                showToast("Mendapat ${GameCatalog.getItem(itemId).name}!")
            }
        }
        advanceQuest("KILL", m.type.name, 1)
        advanceQuest("KILL", "ANY", 1)
        if (m.type.isBoss) {
            audio.playBreakthrough()
            showToast("Luar biasa! Naga Kuno telah ditaklukkan!")
            saveCurrent(silent = true)
        }
    }

    private fun applyDamageToPlayer(raw: Int) {
        val stats = _uiState.value.stats
        val blockMult = if (isBlocking) 0.30f else 1f
        val shieldMult = if (shieldTimer > 0f) 0.50f else 1f
        val dmg = max(3, ((raw - stats.defense * 0.42f) * blockMult * shieldMult).roundToInt())
        playerHitFlash = 0.16f
        cameraShake = max(cameraShake, 0.55f)
        audio.playHurt()
        floatingTexts.add(FloatingDamage(playerX, 1.8f, playerZ, if (isBlocking) "Tangkis -$dmg" else "-$dmg", 0xFFFF6B6B, 0.9f, 0.9f))

        val curHp = _uiState.value.snapshot.currentHp - dmg
        if (curHp <= 0) {
            // Revive safely in Qingyun Village with Qi protection
            showToast("Tubuh roh terluka parah! Kembali ke Desa Qingyun untuk pulih.")
            playerX = 0f
            playerZ = 4f
            loadRegion(RegionId.QINGYUN_VILLAGE)
            updateSnapshot { it.copy(region = RegionId.QINGYUN_VILLAGE, currentHp = stats.maxHp, currentQi = stats.maxQi) }
        } else {
            updateSnapshot { it.copy(currentHp = curHp) }
        }
    }

    // --- Helper Mutations ---

    private fun getTargetOrNearest(range: Float): LiveMonster? {
        val locked = lockedMonsterId?.let { id -> monsters.find { it.id == id && it.alive } }
        if (locked != null && GameSimulation.dist(playerX, playerZ, locked.x, locked.z) <= range) return locked
        return GameSimulation.findNearestMonster(playerX, playerZ, monsters, range)
    }

    private fun auraColorHex(): Long {
        val r = _uiState.value.snapshot.cultivation.realmIndex
        return GameCatalog.realmAuraColors.getOrElse(r) { 0xFF5EEAD4 }
    }

    private fun addItemToInventory(itemId: String, qty: Int) {
        val def = GameCatalog.getItem(itemId)
        val stackable = def.category in setOf(ItemCategory.CONSUMABLE, ItemCategory.CULTIVATION, ItemCategory.MATERIAL, ItemCategory.QUEST)
        updateSnapshot { snap ->
            val list = snap.inventory.toMutableList()
            val idx = if (stackable) list.indexOfFirst { it.itemId == itemId } else -1
            if (idx >= 0) {
                list[idx] = list[idx].copy(quantity = list[idx].quantity + qty)
            } else {
                list.add(InventoryItem(UUID.randomUUID().toString(), itemId, qty, 0))
            }
            snap.copy(inventory = list)
        }
    }

    private fun removeItemFromInventory(itemId: String, qty: Int) {
        updateSnapshot { snap ->
            val list = snap.inventory.toMutableList()
            val idx = list.indexOfFirst { it.itemId == itemId }
            if (idx >= 0) {
                val left = list[idx].quantity - qty
                if (left <= 0) list.removeAt(idx) else list[idx] = list[idx].copy(quantity = left)
            }
            snap.copy(inventory = list)
        }
    }

    private fun countItem(itemId: String): Int =
        _uiState.value.snapshot.inventory.filter { it.itemId == itemId }.sumOf { it.quantity }

    private fun advanceQuest(type: String, key: String, delta: Int) {
        updateSnapshot { snap ->
            val updated = snap.questProgress.map { qp ->
                if (qp.completed || qp.claimed) return@map qp
                val def = GameCatalog.quests.find { it.id == qp.questId } ?: return@map qp
                if (def.targetType == type && (def.targetKey == key || def.targetKey == "ANY" || def.targetKey == "any")) {
                    val next = (qp.current + delta).coerceAtMost(def.targetCount)
                    val done = next >= def.targetCount
                    if (done && !qp.completed) {
                        showToast("Misi selesai: ${def.title}! Klaim di menu Misi.")
                    }
                    qp.copy(current = next, completed = done)
                } else qp
            }
            snap.copy(questProgress = updated)
        }
    }

    private fun updateSnapshot(block: (SaveSnapshot) -> SaveSnapshot) {
        _uiState.update { state ->
            state.copy(snapshot = block(state.snapshot))
        }
    }

    fun showToast(msg: String) {
        toastTimer = 2.8f
        _uiState.update { it.copy(toastMessage = msg) }
    }
}
