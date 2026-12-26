package com.example.ui.screens.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.model.SectId
import com.example.ui.components.OrnateCard
import com.example.ui.components.RarityPill
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun SectPanel(state: GameUiState, viewModel: GameViewModel) {
    val sp = state.snapshot.sectProgress
    val activeSect = sp.sectId
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sect_banner_1798317403395)
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            AsyncImage(
                model = R.drawable.img_sect_banner_1798317403395,
                contentDescription = "Istana Sekte Abadi",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x77090E14))
                    .padding(14.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column {
                    Text(
                        activeSect?.titleId ?: "Lima Sekte Agung",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldBright,
                    )
                    Text(
                        if (activeSect != null) {
                            "${GameCatalog.sectRankNames[sp.rankIndex]} • Kontribusi: ${sp.contribution} • Reputasi: ${sp.reputation}"
                        } else {
                            "Pilih sekte untuk teknik rahasia, misi & toko sekte."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = JadeMist,
                    )
                }
            }
        }

        if (activeSect != null) {
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Kegiatan Sekte", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(6.dp))
                Text("Bonus Aktif: ${activeSect.bonusLabelId}", style = MaterialTheme.typography.bodyMedium, color = JadeGlow)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    XianxiaPrimaryButton(
                        text = "Misi Sekte",
                        onClick = { viewModel.completeSectMission() },
                        modifier = Modifier.weight(1f),
                    )
                    XianxiaSecondaryButton(
                        text = "Ujian Pangkat",
                        onClick = { viewModel.promoteSectRank() },
                        accentColor = ImperialGold,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Pemimpin & Peringkat ${activeSect.titleId}", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(6.dp))
                GameCatalog.sectMembersMap[activeSect]?.forEach { m ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("${m.name} (${m.rankTitle})", style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                            Text(m.realmLabel, style = MaterialTheme.typography.labelSmall, color = JadeMist)
                        }
                        Text("${m.contribution} Poin", style = MaterialTheme.typography.labelLarge, color = ImperialGold)
                    }
                }
            }

            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Toko Sekte", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(8.dp))
                GameCatalog.sectShopItems.forEach { si ->
                    val def = GameCatalog.getItem(si.itemId)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(def.name, style = MaterialTheme.typography.titleMedium, color = def.rarity.color)
                            Text("${si.costContribution} Kontribusi", style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                        }
                        XianxiaSecondaryButton(
                            text = "Tukar",
                            onClick = { viewModel.buySectShopItem(si) },
                            accentColor = JadeGlow,
                        )
                    }
                }
            }
        }

        Text("Daftar Sekte", style = MaterialTheme.typography.titleLarge, color = GoldBright)
        SectId.entries.forEach { sId ->
            val joined = activeSect == sId
            OrnateCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (joined) JadeGlow else Color(sId.element.colorHex).copy(alpha = 0.45f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sId.titleId, style = MaterialTheme.typography.titleLarge, color = Color(sId.element.colorHex))
                        Text("Pemimpin: ${sId.leaderId}", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        Text(sId.mottoId, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        Text(sId.bonusLabelId, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = JadeMist)
                    }
                    if (joined) {
                        Text("TERGABUNG", style = MaterialTheme.typography.labelSmall, color = JadeGlow)
                    } else {
                        XianxiaPrimaryButton(text = "Gabung", onClick = { viewModel.joinSect(sId) })
                    }
                }
            }
        }
    }
}

@Composable
fun AlchemyPanel(state: GameUiState, viewModel: GameViewModel) {
    var showBlacksmith by remember { mutableStateOf(false) }
    val snap = state.snapshot
    val recipes = if (showBlacksmith) GameCatalog.blacksmithRecipes else GameCatalog.alchemyRecipes

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (!showBlacksmith) JadeDeep.copy(alpha = 0.85f) else InkDeep,
                border = BorderStroke(1.dp, if (!showBlacksmith) JadeGlow else InkBorder),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { showBlacksmith = false },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                    Text("Alkimia (Pil)", style = MaterialTheme.typography.labelLarge, color = ParchmentLight)
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (showBlacksmith) GoldDim.copy(alpha = 0.85f) else InkDeep,
                border = BorderStroke(1.dp, if (showBlacksmith) GoldBright else InkBorder),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).clickable { showBlacksmith = true },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                    Text("Pandai Besi", style = MaterialTheme.typography.labelLarge, color = ParchmentLight)
                }
            }
        }

        recipes.forEach { rec ->
            val outDef = GameCatalog.getItem(rec.outputItemId)
            val canAffordStones = snap.spiritStones >= rec.spiritStoneCost
            val hasAllMats = rec.ingredients.all { (matId, need) ->
                snap.inventory.filter { it.itemId == matId }.sumOf { it.quantity } >= need
            }
            OrnateCard(modifier = Modifier.fillMaxWidth(), borderColor = outDef.rarity.color.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${rec.outputCount}x ${outDef.name}", style = MaterialTheme.typography.titleMedium, color = outDef.rarity.color)
                        Text(outDef.description, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                    }
                    RarityPill(outDef.rarity)
                }
                Spacer(Modifier.height(6.dp))
                rec.ingredients.forEach { (matId, need) ->
                    val have = snap.inventory.filter { it.itemId == matId }.sumOf { it.quantity }
                    Text(
                        text = "• ${GameCatalog.getItem(matId).name}: $have / $need",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (have >= need) JadeGlow else CinnabarRed,
                    )
                }
                Text(
                    text = "• Batu Roh: ${snap.spiritStones} / ${rec.spiritStoneCost}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (canAffordStones) ImperialGold else CinnabarRed,
                )
                Spacer(Modifier.height(8.dp))
                XianxiaPrimaryButton(
                    text = if (showBlacksmith) "TEMPA" else "RACIK",
                    enabled = canAffordStones && hasAllMats,
                    onClick = { viewModel.craftRecipe(rec) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
