package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.ElementType
import com.example.model.Gender
import com.example.model.PlayerAppearance
import com.example.ui.components.CultivatorPreviewCanvas
import com.example.ui.components.OrnateCard
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.theme.*
import kotlin.math.PI

@Composable
fun CharacterCreatorScreen(
    onBack: () -> Unit,
    onCreate: (PlayerAppearance) -> Unit,
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("Lin Feng") }
    var gender by remember { mutableStateOf(Gender.MALE) }
    var faceStyle by remember { mutableIntStateOf(0) }
    var hairStyle by remember { mutableIntStateOf(0) }
    var hairColorHex by remember { mutableLongStateOf(GameCatalog.hairColorOptions.first()) }
    var outfitStyle by remember { mutableIntStateOf(0) }
    var outfitColorHex by remember { mutableLongStateOf(GameCatalog.outfitColorOptions.first()) }
    var element by remember { mutableStateOf(ElementType.WIND) }

    val appearance = remember(name, gender, faceStyle, hairStyle, hairColorHex, outfitStyle, outfitColorHex, element) {
        PlayerAppearance(
            name = name.ifBlank { "Lin Feng" },
            gender = gender,
            faceStyle = faceStyle,
            hairStyle = hairStyle,
            hairColorHex = hairColorHex,
            outfitStyle = outfitStyle,
            outfitColorHex = outfitColorHex,
            startingElement = element,
        )
    }

    val inf = rememberInfiniteTransition(label = "preview")
    val animPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0E1A26), ObsidianNight))
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("creator_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = ParchmentLight)
            }
            Text("Ciptakan Kultivator", style = MaterialTheme.typography.headlineMedium, color = GoldBright)
        }

        // Scrollable body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live Animated Preview
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(210.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CultivatorPreviewCanvas(
                        appearance = appearance,
                        animPhase = animPhase,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                        color = ObsidianNight.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, Color(element.colorHex).copy(alpha = 0.6f)),
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Text(
                            text = "Akar Roh: ${element.labelId}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(element.colorHex),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Name & Gender
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Identitas", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 18) name = it },
                    label = { Text("Nama Kultivator") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JadeGlow,
                        unfocusedBorderColor = InkBorder,
                        focusedTextColor = ParchmentLight,
                        unfocusedTextColor = ParchmentLight,
                        focusedLabelColor = JadeGlow,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("creator_name_input"),
                )
                Spacer(Modifier.height(10.dp))
                Text("Gender", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Gender.entries.forEach { g ->
                        ChoiceChipItem(
                            label = g.labelId,
                            selected = gender == g,
                            onClick = { gender = g },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Appearance Customization
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Penampilan", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(8.dp))
                Text("Bentuk Wajah", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tenang", "Tegas", "Anggun").forEachIndexed { idx, lbl ->
                        ChoiceChipItem(lbl, faceStyle == idx, { faceStyle = idx }, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Gaya Rambut", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sanggul", "Panjang", "Mahkota", "Pita").forEachIndexed { idx, lbl ->
                        ChoiceChipItem(lbl, hairStyle == idx, { hairStyle = idx }, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Warna Rambut", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                ColorSwatchRow(GameCatalog.hairColorOptions, hairColorHex) { hairColorHex = it }

                Spacer(Modifier.height(10.dp))
                Text("Model Jubah", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Murid", "Sutra Lebar", "Petarung").forEachIndexed { idx, lbl ->
                        ChoiceChipItem(lbl, outfitStyle == idx, { outfitStyle = idx }, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Warna Jubah", style = MaterialTheme.typography.labelLarge, color = ParchmentMuted)
                Spacer(Modifier.height(6.dp))
                ColorSwatchRow(GameCatalog.outfitColorOptions, outfitColorHex) { outfitColorHex = it }
            }

            // Starting Spiritual Root / Element
            OrnateCard(modifier = Modifier.fillMaxWidth()) {
                Text("Akar Roh Awal (Elemen)", style = MaterialTheme.typography.titleLarge, color = ImperialGold)
                Spacer(Modifier.height(6.dp))
                Text(element.traitId, style = MaterialTheme.typography.bodyMedium, color = Color(element.colorHex))
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ElementType.entries) { el ->
                        val sel = element == el
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) Color(el.colorHex).copy(alpha = 0.22f) else InkDeep,
                            border = BorderStroke(1.2.dp, if (sel) Color(el.colorHex) else InkBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { element = el },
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
            }
            Spacer(Modifier.height(8.dp))
        }

        // Bottom CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(InkDeep.copy(alpha = 0.96f))
                .padding(16.dp),
        ) {
            XianxiaPrimaryButton(
                text = "MULAI PERJALANAN ABADI",
                onClick = { onCreate(appearance) },
                modifier = Modifier.fillMaxWidth().testTag("creator_start_button"),
            )
        }
    }
}

@Composable
private fun ChoiceChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) JadeGlow.copy(alpha = 0.2f) else InkDeep,
        border = BorderStroke(1.dp, if (selected) JadeGlow else InkBorder),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) JadeMist else ParchmentMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    colors: List<Long>,
    selected: Long,
    onSelect: (Long) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        colors.forEach { hex ->
            val isSel = hex == selected
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isSel) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .then(
                            if (isSel) Modifier.background(Color.Transparent) else Modifier
                        )
                )
                if (isSel) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, ImperialGold),
                    ) {}
                }
            }
        }
    }
}
