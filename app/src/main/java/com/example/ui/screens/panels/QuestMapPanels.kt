package com.example.ui.screens.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.model.RegionId
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatBar
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun QuestPanel(state: GameUiState, viewModel: GameViewModel) {
    val active = state.snapshot.questProgress.filter { !it.claimed }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (active.isEmpty()) {
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Semua misi saat ini telah diselesaikan!", style = MaterialTheme.typography.titleMedium, color = JadeGlow)
            }
        }
        active.forEach { qp ->
            val def = GameCatalog.quests.find { it.id == qp.questId } ?: return@forEach
            OrnateCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (qp.completed) GoldBright else ImperialGold.copy(alpha = 0.4f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("[${def.type.labelId}] ${def.title}", style = MaterialTheme.typography.titleMedium, color = GoldBright, modifier = Modifier.weight(1f))
                    Text(def.chapter, style = MaterialTheme.typography.labelSmall, color = JadeMist)
                }
                Spacer(Modifier.height(4.dp))
                Text(def.description, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                Spacer(Modifier.height(8.dp))
                StatBar(
                    label = def.targetLabel,
                    valueText = "${qp.current} / ${def.targetCount}",
                    fraction = qp.current.toFloat() / def.targetCount.coerceAtLeast(1),
                    color = if (qp.completed) GoldBright else JadeGlow,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Hadiah: ◈ ${def.rewardSpiritStones} • +${def.rewardQi.toInt()} Qi", style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                    if (qp.completed) {
                        XianxiaPrimaryButton("KLAIM", onClick = { viewModel.claimQuestReward(def.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun WorldMapPanel(state: GameUiState, viewModel: GameViewModel) {
    val curRegion = state.snapshot.region
    val curRealm = state.snapshot.cultivation.realmIndex
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_realm_portal_1798317403606)
    } else null

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            AsyncImage(
                model = R.drawable.img_realm_portal_1798317403606,
                contentDescription = "Gerbang Dunia Xianxia",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66090E14))
                    .padding(14.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column {
                    Text("Peta Tujuh Wilayah", style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                    Text("Lokasi saat ini: ${curRegion.titleId}", style = MaterialTheme.typography.bodyMedium, color = JadeMist)
                }
            }
        }

        RegionId.entries.forEach { region ->
            val isHere = region == curRegion
            val recRealmName = GameCatalog.realmNames.getOrElse(region.recommendedRealm) { "Tempa Tubuh" }
            val warning = curRealm < region.recommendedRealm
            OrnateCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isHere) JadeGlow else Color(region.skyHorizonHex).copy(alpha = 0.8f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(region.titleId, style = MaterialTheme.typography.titleLarge, color = if (isHere) JadeGlow else ParchmentLight)
                        Text(region.subtitleId, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        Text(
                            text = "Rekomendasi: $recRealmName",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (warning) CinnabarRed else ImperialGold,
                        )
                    }
                    if (isHere) {
                        Text("DI SINI", style = MaterialTheme.typography.labelLarge, color = JadeGlow)
                    } else {
                        XianxiaSecondaryButton(
                            text = "Kunjungi",
                            onClick = { viewModel.travelToRegion(region) },
                            accentColor = JadeGlow,
                        )
                    }
                }
            }
        }
    }
}
