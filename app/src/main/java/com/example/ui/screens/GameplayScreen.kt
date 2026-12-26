package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameCatalog
import com.example.game.MiniMapCanvas
import com.example.game.WorldCanvas
import com.example.model.OverlayTab
import com.example.model.SkillSlot
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun GameplayScreen(
    state: GameUiState,
    viewModel: GameViewModel,
) {
    val frame = state.worldFrame
    val snap = state.snapshot
    val stats = state.stats
    val settings = snap.settings
    val realmName = GameCatalog.realmNames.getOrElse(snap.cultivation.realmIndex) { "Tempa Tubuh" }
    val skills = remember(snap.activeElement) { GameCatalog.getSkillsForElement(snap.activeElement) }
    val questNpcIds = remember(snap.questProgress) {
        snap.questProgress
            .filter { !it.completed && !it.claimed }
            .mapNotNull { qp -> GameCatalog.quests.find { it.id == qp.questId } }
            .filter { it.targetType == "TALK" }
            .map { it.targetKey }
            .toSet()
    }
    val activeMainQuest = remember(snap.questProgress) {
        snap.questProgress
            .filter { !it.claimed }
            .mapNotNull { qp ->
                val def = GameCatalog.quests.find { it.id == qp.questId }
                if (def != null) def to qp else null
            }
            .firstOrNull()
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        // 1. Live 3D Perspective World
        WorldCanvas(
            frame = frame,
            appearance = snap.appearance,
            quality = settings.graphicsQuality,
            questNpcTargetIds = questNpcIds,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        viewModel.rotateCamera(-dragAmount.x * 0.005f)
                    }
                },
        )

        // 2. Top HUD Layer (HP/Qi/Realm Left, Mini-Map + Menu Right)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top Left Status Cluster
            Column(
                modifier = Modifier.align(Alignment.TopStart).widthIn(max = 210.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = InkDeep.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.45f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = snap.appearance.name,
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 13.sp),
                                color = ParchmentLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Lv.${snap.level}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ImperialGold,
                            )
                        }
                        Text(
                            text = "$realmName (${snap.cultivation.minorStage}/9)",
                            style = MaterialTheme.typography.labelSmall,
                            color = JadeMist,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(5.dp))
                        HudMiniBar(
                            fraction = snap.currentHp.toFloat() / stats.maxHp,
                            color = CinnabarRed,
                            label = "HP ${snap.currentHp}/${stats.maxHp}",
                        )
                        Spacer(Modifier.height(4.dp))
                        HudMiniBar(
                            fraction = snap.currentQi.toFloat() / stats.maxQi,
                            color = QiAzure,
                            label = "QI ${snap.currentQi}/${stats.maxQi}",
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("◈ ${snap.spiritStones}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            Text(snap.region.titleId, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted, maxLines = 1)
                        }
                    }
                }

                // Collapsible Quest Tracker
                if (activeMainQuest != null) {
                    val (qDef, qProg) = activeMainQuest
                    Surface(
                        color = InkDeep.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, JadeGlow.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable { viewModel.openOverlay(OverlayTab.QUEST) },
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = if (qProg.completed) "✓ Klaim: ${qDef.title}" else "◆ ${qDef.title}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (qProg.completed) GoldBright else JadeGlow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${qDef.targetLabel} (${qProg.current}/${qDef.targetCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Top Right Mini-map + Menu + Quick Bar
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MiniMapCanvas(
                        frame = frame,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .clickable { viewModel.openOverlay(OverlayTab.MAP) }
                            .testTag("hud_minimap_button"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HudIconPill(
                            icon = Icons.Rounded.Menu,
                            desc = "Menu",
                            tint = GoldBright,
                            onClick = { viewModel.openOverlay(OverlayTab.CHARACTER) },
                            tag = "hud_menu_button",
                        )
                        HudIconPill(
                            icon = Icons.Rounded.SelfImprovement,
                            desc = "Meditasi",
                            tint = if (frame.isMeditating) JadeGlow else ParchmentLight,
                            highlighted = frame.isMeditating,
                            onClick = { viewModel.toggleMeditation() },
                            tag = "hud_meditate_button",
                        )
                    }
                }
                // Quick shortcuts row
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudMiniTextPill("Zoom", onClick = { viewModel.cycleCameraZoom() })
                    HudMiniTextPill("Tas", onClick = { viewModel.openOverlay(OverlayTab.INVENTORY) })
                    HudMiniTextPill(
                        if (snap.cultivation.bottleneckReached) "Terobos!" else "Kultivasi",
                        highlight = snap.cultivation.bottleneckReached,
                        onClick = { viewModel.openOverlay(OverlayTab.CULTIVATION) },
                    )
                }
            }

            // Boss HP Bar (Top Center when Boss present)
            if (frame.bossHpFraction != null && frame.bossName != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 122.dp)
                        .fillMaxWidth(0.76f),
                    color = InkDeep.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CrimsonDemon),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "${frame.bossName} • Fase ${frame.bossPhase}",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 13.sp),
                            color = Color(0xFFFFB84D),
                        )
                        Spacer(Modifier.height(3.dp))
                        HudMiniBar(
                            fraction = frame.bossHpFraction,
                            color = Color(0xFFFF4D4D),
                            label = "${(frame.bossHpFraction * 100).toInt()}%",
                        )
                    }
                }
            }

            // Contextual Toast Message
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 168.dp),
            ) {
                Surface(
                    color = InkDeep.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.7f)),
                ) {
                    Text(
                        text = state.toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Genshin-style floating golden Stamina arc near center when draining
            if (frame.stamina < frame.maxStamina - 1f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 68.dp, y = (-8).dp)
                        .size(44.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val frac = (frame.stamina / frame.maxStamina).coerceIn(0f, 1f)
                        drawArc(
                            color = ObsidianNight.copy(alpha = 0.65f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 7f),
                        )
                        drawArc(
                            color = if (frac < 0.25f) CinnabarRed else GoldBright,
                            startAngle = -90f,
                            sweepAngle = 360f * frac,
                            useCenter = false,
                            style = Stroke(width = 5f),
                        )
                    }
                }
            }

            // 3. Bottom Controls Layer (Virtual Joystick Left, Combat Cluster Right)
            val ctrlAlpha = settings.controlOpacity.coerceIn(0.45f, 1.0f)

            // Virtual Joystick (Bottom Left)
            VirtualJoystick(
                sizeDp = (128 * settings.joystickScale).dp,
                onMove = { x, y -> viewModel.setJoystick(x, y) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 14.dp, start = 4.dp)
                    .alpha(ctrlAlpha)
                    .testTag("virtual_joystick"),
            )

            // Contextual Interact Button above Joystick or Center-Right
            if (frame.nearbyInteract != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = JadeDeep.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, GoldBright),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 146.dp)
                        .heightIn(min = 48.dp)
                        .clickable { viewModel.interact() }
                        .testTag("hud_interact_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text(
                            text = frame.nearbyInteract.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentLight,
                        )
                    }
                }
            }

            // Combat & Skill Cluster (Bottom Right)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 10.dp)
                    .alpha(ctrlAlpha),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Row 1: Skills 1, 2, 3, Ultimate
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    skills.forEach { sk ->
                        val cd = frame.skillCooldowns[sk.slot] ?: 0f
                        SkillRoundButton(
                            label = sk.slot.shortLabel,
                            elementColor = Color(sk.element.colorHex),
                            cooldown = cd,
                            size = if (sk.slot == SkillSlot.ULTIMATE) 54.dp else 48.dp,
                            onClick = { viewModel.castSkill(sk.slot) },
                            tag = "skill_${sk.slot.name.lowercase()}",
                        )
                    }
                }
                // Row 2: Lock Target, Jump, Block, Dodge
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    ActionRoundButton(
                        icon = Icons.Rounded.GpsFixed,
                        label = "Kunci",
                        color = if (frame.lockedMonsterId != null) CinnabarRed else ParchmentMuted,
                        onClick = { viewModel.lockNearestTarget() },
                        tag = "btn_lock",
                    )
                    ActionRoundButton(
                        icon = if (frame.playerY > 0.2f) Icons.Rounded.Flight else Icons.Rounded.ArrowUpward,
                        label = if (frame.playerY > 0.2f) "Sayap" else "Lompat",
                        color = if (frame.isGliding) GoldBright else QiAzure,
                        onClick = { viewModel.jump() },
                        tag = "btn_jump",
                    )
                    ActionRoundButton(
                        icon = Icons.Rounded.Shield,
                        label = "Tangkis",
                        color = if (frame.isBlocking) GoldBright else ImperialGold,
                        onClick = { viewModel.setBlocking(!frame.isBlocking) },
                        tag = "btn_block",
                    )
                    ActionRoundButton(
                        icon = Icons.Rounded.Bolt,
                        label = if (frame.isSprinting) "Lari!" else "Hindar",
                        color = if (frame.isSprinting) GoldBright else JadeGlow,
                        onClick = { viewModel.dodge() },
                        tag = "btn_dodge",
                    )
                }
                // Row 3: Heavy Attack + Main Basic Attack
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { viewModel.performBasicAttack(isHeavy = true) }
                            .testTag("btn_heavy_attack"),
                        shape = CircleShape,
                        color = InkElevated.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, ImperialGold),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.Whatshot, contentDescription = "Serangan Berat", tint = ImperialGold, modifier = Modifier.size(22.dp))
                            Text("Berat", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GoldBright)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(72.dp)
                            .clickable { viewModel.performBasicAttack(isHeavy = false) }
                            .testTag("btn_basic_attack"),
                        shape = CircleShape,
                        color = JadeDeep.copy(alpha = 0.90f),
                        border = BorderStroke(2.2.dp, JadeGlow),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.Hardware, contentDescription = "Serang", tint = GoldBright, modifier = Modifier.size(28.dp))
                            Text("SERANG", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ParchmentLight)
                        }
                    }
                }
            }
        }

        // 4. Tribulation Breakthrough Fullscreen Overlay
        if (state.tribulation.active) {
            TribulationOverlay(
                state = state.tribulation,
                onDismiss = { viewModel.closeTribulation() },
            )
        }
    }
}

@Composable
private fun HudMiniBar(fraction: Float, color: Color, label: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(ObsidianNight.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .align(Alignment.CenterStart)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
        )
    }
}

@Composable
private fun HudIconPill(
    icon: ImageVector,
    desc: String,
    tint: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = if (highlighted) JadeDeep.copy(alpha = 0.9f) else InkDeep.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, if (highlighted) JadeGlow else ImperialGold.copy(alpha = 0.5f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun HudMiniTextPill(
    text: String,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) ImperialGold.copy(alpha = 0.9f) else InkDeep.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, if (highlight) GoldBright else InkBorder),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (highlight) ObsidianNight else ParchmentLight,
            )
        }
    }
}

@Composable
private fun SkillRoundButton(
    label: String,
    elementColor: Color,
    cooldown: Float,
    size: Dp,
    onClick: () -> Unit,
    tag: String,
) {
    val onCd = cooldown > 0f
    Surface(
        modifier = Modifier
            .size(size)
            .clickable(enabled = !onCd, onClick = onClick)
            .testTag(tag),
        shape = CircleShape,
        color = if (onCd) ObsidianNight.copy(alpha = 0.85f) else InkDeep.copy(alpha = 0.86f),
        border = BorderStroke(1.6.dp, if (onCd) InkBorder else elementColor),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (onCd) "${cooldown.toInt() + 1}" else label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (onCd) ParchmentSubtle else elementColor,
            )
        }
    }
}

@Composable
private fun ActionRoundButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = CircleShape,
        color = InkDeep.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = ParchmentLight, maxLines = 1)
        }
    }
}

@Composable
private fun VirtualJoystick(
    sizeDp: Dp,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    var radiusPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .size(sizeDp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = (min(size.width, size.height) / 2f) * 0.72f
                        radiusPx = r
                        val delta = offset - center
                        val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (dist > r) {
                            val a = atan2(delta.y, delta.x)
                            Offset(cos(a) * r, sin(a) * r)
                        } else delta
                        knob = clamped
                        onMove(clamped.x / r, clamped.y / r)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = (min(size.width, size.height) / 2f) * 0.72f
                        radiusPx = r
                        val delta = change.position - center
                        val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val clamped = if (dist > r) {
                            val a = atan2(delta.y, delta.x)
                            Offset(cos(a) * r, sin(a) * r)
                        } else delta
                        knob = clamped
                        onMove(clamped.x / r, clamped.y / r)
                    },
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = min(size.width, size.height) * 0.45f
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(InkDeep.copy(alpha = 0.6f), r, c)
            drawCircle(ImperialGold.copy(alpha = 0.55f), r, c, style = Stroke(2.2f))
            drawCircle(JadeGlow.copy(alpha = 0.25f), r * 0.42f, c)
            val knobCenter = c + knob
            drawCircle(
                brush = Brush.radialGradient(listOf(JadeMist, JadeDeep), knobCenter, r * 0.38f),
                radius = r * 0.36f,
                center = knobCenter,
            )
            drawCircle(GoldBright.copy(alpha = 0.85f), r * 0.36f, knobCenter, style = Stroke(2f))
        }
    }
}

@Composable
private fun TribulationOverlay(
    state: com.example.ui.viewmodel.TribulationState,
    onDismiss: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_breakthrough_bg_1798317403518)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE06090F)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_breakthrough_bg_1798317403518,
            contentDescription = "Pusaran Tribulasi Kultivasi",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(320.dp).alpha(0.75f).clip(CircleShape),
        )
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (!state.finished) "TRIBULASI LANGIT" else if (state.succeeded) "TEROBOSAN BERHASIL!" else "TRIBULASI GAGAL",
                style = MaterialTheme.typography.displayMedium,
                color = if (!state.finished || state.succeeded) GoldBright else CinnabarRed,
                textAlign = TextAlign.Center,
            )
            Text(
                text = state.targetRealmName,
                style = MaterialTheme.typography.titleLarge,
                color = JadeMist,
            )
            if (!state.finished) {
                LinearProgressIndicator(
                    progress = { state.boltsStruck.toFloat() / state.maxBolts.coerceAtLeast(1) },
                    color = GoldBright,
                    trackColor = InkElevated,
                    modifier = Modifier.fillMaxWidth(0.72f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                )
                Text(state.stageText, style = MaterialTheme.typography.bodyLarge, color = ParchmentLight)
            } else {
                Text(
                    text = state.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ParchmentLight,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                XianxiaPrimaryButton("Lanjutkan Perjalanan", onClick = onDismiss)
            }
        }
    }
}
