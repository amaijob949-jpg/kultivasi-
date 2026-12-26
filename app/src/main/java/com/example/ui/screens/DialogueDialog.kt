package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GoldDivider
import com.example.ui.components.XianxiaPrimaryButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.DialogueState
import com.example.model.DialogueChoice

@Composable
fun DialogueDialog(
    dialogue: DialogueState,
    affinity: Int,
    onSelectChoice: (DialogueChoice) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9906090F))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            shape = RoundedCornerShape(16.dp),
            color = InkDeep.copy(alpha = 0.96f),
            border = BorderStroke(1.2.dp, ImperialGold.copy(alpha = 0.7f)),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(dialogue.npc.name, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                        Text(dialogue.npc.title, style = MaterialTheme.typography.labelSmall, color = JadeMist)
                    }
                    Surface(
                        color = InkSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, JadeGlow.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = "Hubungan: $affinity",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = JadeGlow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                GoldDivider()
                Text(
                    text = dialogue.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ParchmentLight,
                )

                if (dialogue.choices.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dialogue.choices.forEach { choice ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = InkSurface,
                                border = BorderStroke(1.dp, JadeGlow.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectChoice(choice) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = choice.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ParchmentLight,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (choice.reputationDelta > 0) {
                                        Text("+${choice.reputationDelta} Rep", style = MaterialTheme.typography.labelSmall, color = ImperialGold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    XianxiaPrimaryButton(
                        text = "Tutup Percakapan",
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
