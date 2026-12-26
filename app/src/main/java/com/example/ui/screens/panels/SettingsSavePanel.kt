package com.example.ui.screens.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.SaveSlotEntity
import com.example.model.GraphicsQuality
import com.example.ui.components.OrnateCard
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun SettingsSavePanel(
    state: GameUiState,
    saveSlots: List<SaveSlotEntity>,
    viewModel: GameViewModel,
    inGameplay: Boolean,
) {
    val s = state.snapshot.settings

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("Kualitas Grafis", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GraphicsQuality.entries.forEach { q ->
                    val sel = s.graphicsQuality == q
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sel) JadeGlow.copy(alpha = 0.22f) else InkDeep,
                        border = BorderStroke(1.dp, if (sel) JadeGlow else InkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { viewModel.updateSettings { it.copy(graphicsQuality = q) } },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(q.labelId, style = MaterialTheme.typography.labelLarge, color = if (sel) JadeMist else ParchmentMuted)
                        }
                    }
                }
            }
        }

        OrnateCard(modifier = Modifier.fillMaxWidth()) {
            Text("Audio & Kontrol Sentuh", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Efek Suara (SFX)", style = MaterialTheme.typography.bodyLarge, color = ParchmentLight)
                Switch(
                    checked = s.sfxEnabled,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(sfxEnabled = v) } },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Musik Latar (BGM)", style = MaterialTheme.typography.bodyLarge, color = ParchmentLight)
                Switch(
                    checked = s.bgmEnabled,
                    onCheckedChange = { v -> viewModel.updateSettings { it.copy(bgmEnabled = v) } },
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("Ukuran Joystick: ${(s.joystickScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
            Slider(
                value = s.joystickScale,
                onValueChange = { v -> viewModel.updateSettings { it.copy(joystickScale = v) } },
                valueRange = 0.8f..1.25f,
            )
            Text("Transparansi Kontrol: ${(s.controlOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
            Slider(
                value = s.controlOpacity,
                onValueChange = { v -> viewModel.updateSettings { it.copy(controlOpacity = v) } },
                valueRange = 0.5f..1.0f,
            )
        }

        if (inGameplay) {
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Penyimpanan Lokal (Manual & Autosave)", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..3).forEach { slot ->
                        XianxiaPrimaryButton(
                            text = "Simpan #$slot",
                            onClick = { viewModel.saveCurrent(slotId = slot) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (saveSlots.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    saveSlots.forEach { slot ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Slot ${slot.slotId}: ${slot.characterName}", style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                                Text("${slot.realmLabel} • ${slot.regionTitle}", style = MaterialTheme.typography.labelSmall, color = JadeMist)
                            }
                            XianxiaSecondaryButton(text = "Muat", onClick = { viewModel.loadSlot(slot.slotId) })
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                XianxiaSecondaryButton(
                    text = "Kembali ke Menu Utama",
                    onClick = { viewModel.backToMainMenu() },
                    accentColor = CinnabarRed,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
