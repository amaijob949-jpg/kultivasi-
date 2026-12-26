package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Gender
import com.example.model.PlayerAppearance
import com.example.model.Rarity
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrnateCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ImperialGold.copy(alpha = 0.42f),
    backgroundColor: Color = InkSurface.copy(alpha = 0.92f),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, ImperialGold.copy(alpha = 0.65f), Color.Transparent)
                )
            )
    )
}

@Composable
fun XianxiaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = JadeGlow,
            contentColor = ObsidianNight,
            disabledContainerColor = InkElevated,
            disabledContentColor = ParchmentSubtle,
        ),
        border = BorderStroke(1.dp, if (enabled) GoldBright.copy(alpha = 0.7f) else InkBorder),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            ),
        )
    }
}

@Composable
fun XianxiaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = ImperialGold,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = InkDeep.copy(alpha = 0.78f),
            contentColor = ParchmentLight,
            disabledContentColor = ParchmentSubtle,
        ),
        border = BorderStroke(1.dp, if (enabled) accentColor.copy(alpha = 0.65f) else InkBorder),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StatBar(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color,
    height: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
            Text(text = valueText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = ParchmentLight)
        }
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(6.dp))
                .background(ObsidianNight.copy(alpha = 0.85f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.82f), color)
                        )
                    )
            )
        }
    }
}

@Composable
fun RarityPill(rarity: Rarity, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = rarity.color.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, rarity.color.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = rarity.labelId,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = rarity.color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CultivatorPreviewCanvas(
    appearance: PlayerAppearance,
    animPhase: Float = 0f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val footY = size.height * 0.87f
        val unit = (size.height * 0.36f).coerceIn(34f, 110f)
        val elemColor = Color(appearance.startingElement.colorHex)
        val tick = (animPhase * 16f).toLong()

        // Luminous Genshin-style character halo backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(elemColor.copy(alpha = 0.32f), Color.Transparent),
                center = Offset(cx, size.height * 0.48f),
                radius = size.minDimension * 0.48f,
            ),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, size.height * 0.48f),
        )
        drawOval(
            color = elemColor.copy(alpha = 0.55f),
            topLeft = Offset(cx - unit * 0.82f, footY - unit * 0.14f),
            size = Size(unit * 1.64f, unit * 0.28f),
            style = Stroke(width = 2.6f),
        )
        // Orbiting spirit runes
        for (i in 0 until 4) {
            val a = animPhase * 0.8f + i * 1.57f
            val ox = cx + cos(a) * unit * 1.05f
            val oy = footY - unit * 0.95f + sin(a) * unit * 0.22f
            drawCircle(elemColor, unit * 0.055f, Offset(ox, oy))
        }

        val pose = com.example.game.AnimeCharacterRenderer.solvePose(
            tick = tick,
            walkPhase = 0f,
            isMoving = false,
            isSprinting = false,
            isDodging = false,
            isGliding = false,
            isAirborne = false,
            isMeditating = false,
            isBlocking = false,
            attackAnimTimer = 0f,
            attackCombo = 0,
        )
        with(com.example.game.AnimeCharacterRenderer) {
            drawCultivator(
                cx = cx,
                footY = footY,
                unit = unit,
                appearance = appearance,
                pose = pose,
                facingDir = 1f,
                auraColor = elemColor,
                weaponColor = elemColor,
                tick = tick,
                hitFlash = false,
                showHoveringSword = true,
            )
        }
    }
}
