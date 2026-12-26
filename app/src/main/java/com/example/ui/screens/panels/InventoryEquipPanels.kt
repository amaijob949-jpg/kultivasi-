package com.example.ui.screens.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.InventoryItem
import com.example.model.ItemCategory
import com.example.ui.components.OrnateCard
import com.example.ui.components.RarityPill
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.components.XianxiaSecondaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameUiState
import com.example.ui.viewmodel.GameViewModel

@Composable
fun InventoryPanel(state: GameUiState, viewModel: GameViewModel) {
    val snap = state.snapshot
    var filterCat by remember { mutableStateOf<ItemCategory?>(null) }
    var sortByRarity by remember { mutableStateOf(true) }
    var selectedItem by remember { mutableStateOf<InventoryItem?>(null) }

    val filtered = remember(snap.inventory, filterCat, sortByRarity) {
        val base = if (filterCat == null) snap.inventory else snap.inventory.filter {
            GameCatalog.getItem(it.itemId).category == filterCat
        }
        if (sortByRarity) {
            base.sortedByDescending { GameCatalog.getItem(it.itemId).rarity.ordinal }
        } else {
            base.sortedBy { GameCatalog.getItem(it.itemId).name }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChipPill("Semua", filterCat == null) { filterCat = null }
            }
            items(ItemCategory.entries) { cat ->
                FilterChipPill(cat.labelId, filterCat == cat) { filterCat = cat }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("${filtered.size} item tersimpan", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
            TextButton(onClick = { sortByRarity = !sortByRarity }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    if (sortByRarity) "Urut: Kelangkaan" else "Urut: Nama",
                    color = ImperialGold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        if (selectedItem != null) {
            val inv = selectedItem!!
            val def = GameCatalog.getItem(inv.itemId)
            val isEquipped = inv.instanceId in setOf(
                snap.equipped.weaponInstanceId,
                snap.equipped.armorInstanceId,
                snap.equipped.accessoryInstanceId,
            )
            // Stat comparison against currently equipped item of same category
            val eqDef = when (def.category) {
                ItemCategory.WEAPON -> snap.equipped.weaponInstanceId?.let { id -> snap.inventory.find { it.instanceId == id }?.let { GameCatalog.getItem(it.itemId) } }
                ItemCategory.ARMOR -> snap.equipped.armorInstanceId?.let { id -> snap.inventory.find { it.instanceId == id }?.let { GameCatalog.getItem(it.itemId) } }
                ItemCategory.ACCESSORY -> snap.equipped.accessoryInstanceId?.let { id -> snap.inventory.find { it.instanceId == id }?.let { GameCatalog.getItem(it.itemId) } }
                else -> null
            }

            OrnateCard(modifier = Modifier.fillMaxWidth(), borderColor = def.rarity.color) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.name + if (inv.upgradeLevel > 0) " +${inv.upgradeLevel}" else "",
                            style = MaterialTheme.typography.titleLarge,
                            color = def.rarity.color,
                        )
                        Text(def.description, style = MaterialTheme.typography.bodyMedium, color = ParchmentLight)
                    }
                    RarityPill(def.rarity)
                }
                Spacer(Modifier.height(6.dp))
                val atkDelta = if (eqDef != null && !isEquipped) def.attackBonus - eqDef.attackBonus else 0
                val defDelta = if (eqDef != null && !isEquipped) def.defenseBonus - eqDef.defenseBonus else 0
                if (def.attackBonus > 0) Text("Serangan +${def.attackBonus}" + if (atkDelta != 0) " (${if (atkDelta > 0) "+" else ""}$atkDelta vs dipakai)" else "", style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                if (def.defenseBonus > 0) Text("Pertahanan +${def.defenseBonus}" + if (defDelta != 0) " (${if (defDelta > 0) "+" else ""}$defDelta vs dipakai)" else "", style = MaterialTheme.typography.labelSmall, color = JadeGlow)
                if (def.hpBonus > 0) Text("HP +${def.hpBonus}", style = MaterialTheme.typography.labelSmall, color = CinnabarRed)
                if (def.qiBonus > 0) Text("Qi +${def.qiBonus}", style = MaterialTheme.typography.labelSmall, color = QiAzure)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (def.category in setOf(ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.ACCESSORY)) {
                        XianxiaPrimaryButton(
                            text = if (isEquipped) "Sedang Dipakai" else "Pasang",
                            enabled = !isEquipped,
                            onClick = { viewModel.useItem(inv.instanceId); selectedItem = null },
                            modifier = Modifier.weight(1f),
                        )
                    } else if (def.category == ItemCategory.CONSUMABLE || def.category == ItemCategory.CULTIVATION) {
                        XianxiaPrimaryButton(
                            text = "Gunakan",
                            onClick = { viewModel.useItem(inv.instanceId); selectedItem = null },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    XianxiaSecondaryButton(text = "Tutup", onClick = { selectedItem = null })
                }
            }
        }

        filtered.forEach { inv ->
            val def = GameCatalog.getItem(inv.itemId)
            val isEquipped = inv.instanceId in setOf(
                snap.equipped.weaponInstanceId,
                snap.equipped.armorInstanceId,
                snap.equipped.accessoryInstanceId,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = InkDeep,
                border = BorderStroke(1.dp, if (isEquipped) JadeGlow else def.rarity.color.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedItem = inv },
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.name + if (inv.upgradeLevel > 0) " +${inv.upgradeLevel}" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = def.rarity.color,
                        )
                        Text(
                            text = "${def.category.labelId} • x${inv.quantity}" + if (isEquipped) " • DIPAKAI" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isEquipped) JadeGlow else ParchmentMuted,
                        )
                    }
                    RarityPill(def.rarity)
                }
            }
        }
    }
}

@Composable
fun EquipmentPanel(state: GameUiState, viewModel: GameViewModel) {
    val snap = state.snapshot
    val slots = listOf(
        Triple("Senjata", ItemCategory.WEAPON, snap.equipped.weaponInstanceId),
        Triple("Zirah", ItemCategory.ARMOR, snap.equipped.armorInstanceId),
        Triple("Aksesori", ItemCategory.ACCESSORY, snap.equipped.accessoryInstanceId),
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slots.forEach { (label, cat, instId) ->
            val inv = instId?.let { id -> snap.inventory.find { it.instanceId == id } }
            val def = inv?.let { GameCatalog.getItem(it.itemId) }

            OrnateCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = def?.rarity?.color?.copy(alpha = 0.65f) ?: InkBorder,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                        Text(
                            text = if (def != null) "${def.name}${if ((inv.upgradeLevel) > 0) " +${inv.upgradeLevel}" else ""}" else "Kosong",
                            style = MaterialTheme.typography.titleLarge,
                            color = def?.rarity?.color ?: ParchmentSubtle,
                        )
                        if (def != null) {
                            Text(def.description, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                        }
                    }
                    if (def != null) {
                        XianxiaSecondaryButton(
                            text = "Lepas",
                            onClick = { viewModel.unequipSlot(cat) },
                            accentColor = CinnabarRed,
                        )
                    }
                }
            }
        }

        val weaponInv = snap.equipped.weaponInstanceId?.let { id -> snap.inventory.find { it.instanceId == id } }
        if (weaponInv != null) {
            val stoneCost = (weaponInv.upgradeLevel + 1) * 45
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Tempa Senjata (+${weaponInv.upgradeLevel} → +${weaponInv.upgradeLevel + 1})", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(4.dp))
                Text("Biaya: $stoneCost Batu Roh & 1 Besi Roh Bintang (+18% atribut).", style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                Spacer(Modifier.height(10.dp))
                XianxiaPrimaryButton(
                    text = "TINGKATKAN SENJATA",
                    onClick = { viewModel.upgradeEquippedWeapon() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) JadeGlow.copy(alpha = 0.22f) else InkDeep,
        border = BorderStroke(1.dp, if (selected) JadeGlow else InkBorder),
        modifier = Modifier.heightIn(min = 48.dp).clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                color = if (selected) JadeMist else ParchmentMuted,
            )
        }
    }
}
