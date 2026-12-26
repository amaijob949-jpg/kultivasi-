package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SaveSlotEntity
import com.example.model.OverlayTab
import com.example.ui.components.GoldDivider
import com.example.ui.screens.panels.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun RpgOverlaySheet(
    activeTab: OverlayTab,
    state: GameUiState,
    saveSlots: List<SaveSlotEntity>,
    viewModel: GameViewModel,
    inGameplay: Boolean,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD605080D))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            shape = RoundedCornerShape(16.dp),
            color = InkDeep.copy(alpha = 0.97f),
            border = BorderStroke(1.2.dp, ImperialGold.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activeTab.labelId.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldBright,
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("overlay_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup Menu", tint = ParchmentLight)
                    }
                }

                // Tab strip (only show full RPG tabs inside gameplay)
                if (inGameplay) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(OverlayTab.entries) { tab ->
                            val sel = tab == activeTab
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) JadeGlow.copy(alpha = 0.24f) else InkSurface,
                                border = BorderStroke(1.dp, if (sel) JadeGlow else InkBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { viewModel.openOverlay(tab) }
                                    .testTag("tab_${tab.name.lowercase()}"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = tab.labelId,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (sel) JadeMist else ParchmentMuted,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                GoldDivider()

                // Active Tab Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                ) {
                    when (activeTab) {
                        OverlayTab.CHARACTER -> CharacterPanel(state)
                        OverlayTab.CULTIVATION -> CultivationPanel(state, viewModel)
                        OverlayTab.SKILLS -> SkillsPanel(state, viewModel)
                        OverlayTab.INVENTORY -> InventoryPanel(state, viewModel)
                        OverlayTab.EQUIPMENT -> EquipmentPanel(state, viewModel)
                        OverlayTab.QUEST -> QuestPanel(state, viewModel)
                        OverlayTab.MAP -> WorldMapPanel(state, viewModel)
                        OverlayTab.SECT -> SectPanel(state, viewModel)
                        OverlayTab.ALCHEMY -> AlchemyPanel(state, viewModel)
                        OverlayTab.SETTINGS -> SettingsSavePanel(state, saveSlots, viewModel, inGameplay)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
