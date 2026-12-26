package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SaveSlotEntity
import com.example.ui.components.GoldDivider
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainMenuScreen(
    hasAnySave: Boolean,
    saveSlots: List<SaveSlotEntity>,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    onLoadSlot: (Int) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onExit: () -> Unit,
) {
    var showSlotDialog by remember { mutableStateOf(false) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_menu_hero_1798317402325)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(ObsidianNight)) {
        // Full-bleed Xianxia hero artwork
        AsyncImage(
            model = R.drawable.img_menu_hero_1798317402325,
            contentDescription = "Latar Gunung Abadi Xianxia",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Atmospheric obsidian-jade gradient scrim for crystal-clear title contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xAA070C12),
                            Color(0x33070C12),
                            Color(0xAA070C12),
                            Color(0xEE070C12),
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Title Crest
            Column(
                modifier = Modifier.padding(top = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = InkDeep.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(15.dp))
                        Text(
                            text = "ACTION RPG KULTIVASI",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = GoldBright,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "XIANXIA",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        letterSpacing = 6.sp,
                    ),
                    color = ParchmentLight,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "PATH OF IMMORTALITY",
                    style = MaterialTheme.typography.titleLarge.copy(
                        letterSpacing = 3.2.sp,
                    ),
                    color = JadeGlow,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                GoldDivider(modifier = Modifier.width(220.dp))
            }

            // Bottom Action Menu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                XianxiaPrimaryButton(
                    text = "PERMAINAN BARU",
                    onClick = onNewGame,
                    modifier = Modifier.fillMaxWidth().testTag("menu_new_game_button"),
                )
                XianxiaSecondaryButton(
                    text = if (hasAnySave) "LANJUTKAN PERJALANAN" else "LANJUTKAN (BELUM ADA SAVE)",
                    onClick = {
                        if (saveSlots.size > 1) showSlotDialog = true else onContinue()
                    },
                    enabled = hasAnySave,
                    modifier = Modifier.fillMaxWidth().testTag("menu_continue_button"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    XianxiaSecondaryButton(
                        text = "Pengaturan",
                        onClick = onOpenSettings,
                        accentColor = JadeGlow,
                        modifier = Modifier.weight(1f).testTag("menu_settings_button"),
                    )
                    XianxiaSecondaryButton(
                        text = "Keluar",
                        onClick = onExit,
                        accentColor = CinnabarRed,
                        modifier = Modifier.weight(1f).testTag("menu_exit_button"),
                    )
                }
                if (saveSlots.isNotEmpty()) {
                    TextButton(
                        onClick = { showSlotDialog = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = "Kelola Slot Penyimpanan (${saveSlots.size})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ImperialGold,
                        )
                    }
                }
            }
        }
    }

    if (showSlotDialog) {
        val dateFmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = { showSlotDialog = false },
            containerColor = InkSurface,
            title = {
                Text("Pilih Slot Save", style = MaterialTheme.typography.headlineMedium, color = GoldBright)
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(saveSlots, key = { it.slotId }) { slot ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = InkDeep,
                            border = BorderStroke(1.dp, InkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSlotDialog = false
                                    onLoadSlot(slot.slotId)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Slot ${slot.slotId} • ${slot.characterName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ParchmentLight,
                                    )
                                    Text(
                                        text = "${slot.realmLabel} • Lv.${slot.level}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = JadeGlow,
                                    )
                                    Text(
                                        text = "${slot.regionTitle} • ${dateFmt.format(Date(slot.updatedAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentMuted,
                                    )
                                }
                                IconButton(onClick = { onDeleteSlot(slot.slotId) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Hapus slot", tint = CinnabarRed, modifier = Modifier.size(20.dp))
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Muat", tint = ImperialGold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSlotDialog = false }) {
                    Text("Tutup", color = ParchmentLight)
                }
            },
        )
    }
}
