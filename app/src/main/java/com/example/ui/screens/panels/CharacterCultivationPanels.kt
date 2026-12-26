package com.example.ui.screens.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameCatalog
import com.example.model.ElementType
import com.example.ui.components.CultivatorPreviewCanvas
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatBar
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun CharacterPanel(state: GameUiState) {
    val snap = state.snapshot
    val stats = state.stats
    val realmName = GameCatalog.realmNames.getOrElse(snap.cultivation.realmIndex) { "Tempa Tubuh" }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CultivatorPreviewCanvas(
                    appearance = snap.appearance,
                    animPhase = state.worldFrame.tick * 0.04f,
                    modifier = Modifier.size(110.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(snap.appearance.name, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                    Text("$realmName • Tahap ${snap.cultivation.minorStage}/9", style = MaterialTheme.typography.bodyMedium, color = JadeMist)
                    Text("Level ${snap.level} • ${snap.cultivation.spiritualRootName}", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                    Text("Batu Roh: ◈ ${snap.spiritStones}", style = MaterialTheme.typography.labelLarge, color = ImperialGold)
                    Text("Sekte: ${snap.sectProgress.sectId?.titleId ?: "Pengembara Bebas"}", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                }
            }
        }

        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("Atribut Kultivator", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("HP Maks", "${stats.maxHp}", CinnabarRed, Modifier.weight(1f))
                StatChip("Qi Maks", "${stats.maxQi}", QiAzure, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("Serangan", "${stats.attack}", ImperialGold, Modifier.weight(1f))
                StatChip("Pertahanan", "${stats.defense}", JadeGlow, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("Kritis", "${(stats.critRate * 100).toInt()}%", GoldBright, Modifier.weight(1f))
                StatChip("Dmg Kritis", "${(stats.critDamage * 100).toInt()}%", Color(0xFFFF9A62), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("Kecepatan", "${String.format("%.1f", stats.moveSpeed)}", Color(0xFF5EEAD4), Modifier.weight(1f))
                StatChip("Ketahanan Roh", "${(stats.spiritResistance * 100).toInt()}%", Color(0xFFA28BFF), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = InkDeep,
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.45f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        }
    }
}

@Composable
fun CultivationPanel(state: GameUiState, viewModel: GameViewModel) {
    val snap = state.snapshot
    val cult = snap.cultivation
    val realmName = GameCatalog.realmNames.getOrElse(cult.realmIndex) { "Tempa Tubuh" }
    val hasBtPill = snap.inventory.any { it.itemId == "pill_breakthrough" && it.quantity > 0 }
    val dantianCost = cult.dantianLevel * 75
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_breakthrough_bg_1798317403518)
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = R.drawable.img_breakthrough_bg_1798317403518,
                    contentDescription = "Aura Kultivasi",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Color(0x88090E14)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(realmName, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                    Text("Tahap Minor ${cult.minorStage} / 9", style = MaterialTheme.typography.labelLarge, color = JadeMist)
                    Text(cult.spiritualRootName, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                }
            }
            Spacer(Modifier.height(12.dp))
            StatBar(
                label = "Progres Qi Kultivasi",
                valueText = "${cult.qiProgress.toInt()} / ${cult.qiRequired.toInt()}",
                fraction = (cult.qiProgress / cult.qiRequired).coerceIn(0f, 1f),
                color = if (cult.bottleneckReached) GoldBright else JadeGlow,
                height = 12.dp,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = snap.selectedBreakthroughPill && hasBtPill,
                        enabled = hasBtPill,
                        onCheckedChange = { viewModel.toggleUseBreakthroughPill(it) },
                        colors = CheckboxDefaults.colors(checkedColor = ImperialGold),
                    )
                    Text(
                        text = if (hasBtPill) "Gunakan Pil Terobosan (+35%)" else "Tidak ada Pil Terobosan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasBtPill) GoldBright else ParchmentSubtle,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                XianxiaSecondaryButton(
                    text = "Meditasi",
                    onClick = {
                        viewModel.openOverlay(null)
                        if (!state.worldFrame.isMeditating) viewModel.toggleMeditation()
                    },
                    accentColor = JadeGlow,
                    modifier = Modifier.weight(1f),
                )
                XianxiaPrimaryButton(
                    text = "TEROBOS!",
                    enabled = cult.qiProgress >= cult.qiRequired,
                    onClick = { viewModel.startBreakthrough() },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pengembangan Dantian", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                    Text("Level ${cult.dantianLevel} • Kemurnian ${(cult.dantianPurity * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = JadeMist)
                }
                XianxiaSecondaryButton(
                    text = "Murnikan ($dantianCost ◈)",
                    onClick = { viewModel.upgradeDantian() },
                    accentColor = ImperialGold,
                )
            }
        }

        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("Kitab Kultivasi", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(8.dp))
            GameCatalog.manuals.forEach { m ->
                val unlocked = m.id in snap.sectProgress.unlockedManuals
                val active = cult.manualId == m.id
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) JadeDeep.copy(alpha = 0.45f) else InkDeep,
                    border = BorderStroke(1.dp, if (active) JadeGlow else InkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable(enabled = unlocked) { viewModel.selectManual(m.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleMedium, color = if (unlocked) ParchmentLight else ParchmentSubtle)
                            Text(m.desc, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        }
                        Text(
                            text = if (active) "AKTIF" else if (unlocked) "PILIH" else "TERKUNCI",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) JadeGlow else if (unlocked) ImperialGold else ParchmentSubtle,
                        )
                    }
                }
            }
        }

        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("10 Alam Kultivasi", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(8.dp))
            GameCatalog.realmNames.forEachIndexed { idx, name ->
                val statusColor = when {
                    idx < cult.realmIndex -> JadeGlow
                    idx == cult.realmIndex -> GoldBright
                    else -> ParchmentSubtle
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${idx + 1}. $name", style = MaterialTheme.typography.bodyMedium, color = statusColor)
                    Text(
                        when {
                            idx < cult.realmIndex -> "Tercapai"
                            idx == cult.realmIndex -> "Tahap ${cult.minorStage}/9"
                            else -> "Terkunci"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                    )
                }
            }
        }
    }
}

@Composable
fun SkillsPanel(state: GameUiState, viewModel: GameViewModel) {
    val activeEl = state.snapshot.activeElement
    val skills = GameCatalog.getSkillsForElement(activeEl)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("Pilih Elemen Jurus (8 Elemen)", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ElementType.entries) { el ->
                    val sel = el == activeEl
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) Color(el.colorHex).copy(alpha = 0.24f) else InkDeep,
                        border = BorderStroke(1.2.dp, if (sel) Color(el.colorHex) else InkBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { viewModel.selectElement(el) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                el.labelId,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) Color(el.colorHex) else ParchmentLight,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(activeEl.traitId, style = MaterialTheme.typography.bodyMedium, color = Color(activeEl.colorHex))
        }

        skills.forEach { sk ->
            OrnateCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = Color(sk.element.colorHex).copy(alpha = 0.5f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("[${sk.slot.shortLabel}] ${sk.name}", style = MaterialTheme.typography.titleMedium, color = Color(sk.element.colorHex))
                        Text(sk.description, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Qi: ${sk.qiCost}", style = MaterialTheme.typography.labelSmall, color = QiAzure)
                    Text("CD: ${sk.cooldown}d", style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                    Text("Dmg: ${(sk.damageMultiplier * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = CinnabarRed)
                    if (sk.statusEffect != null) {
                        Text("Efek: ${sk.statusEffect.labelId}", style = MaterialTheme.typography.labelSmall, color = Color(sk.statusEffect.colorHex))
                    }
                }
            }
        }
    }
}
