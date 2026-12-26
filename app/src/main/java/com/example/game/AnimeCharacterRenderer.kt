package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.Gender
import com.example.model.PlayerAppearance
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Fluid, heroic-proportion cel-shaded anime cultivator renderer (Genshin/Wuthering style).
 * Replaces stiff cones with articulated limbs, swinging arms/legs, knee bend, flowing hanfu tails,
 * multi-strand animated hair, silk ribbons, hovering spirit sword, rim-lighting, and gliding wings.
 */
object AnimeCharacterRenderer {

    data class Pose(
        val bodyLeanX: Float = 0f,
        val bobY: Float = 0f,
        val leftLegAngle: Float = 0f,
        val rightLegAngle: Float = 0f,
        val leftKneeBend: Float = 0f,
        val rightKneeBend: Float = 0f,
        val leftArmAngle: Float = 0f,
        val rightArmAngle: Float = 0f,
        val torsoTwist: Float = 0f,
        val hairSway: Float = 0f,
        val coatFlare: Float = 0f,
        val swordSwingAngle: Float? = null,
        val glideSpread: Float = 0f,
    )

    fun solvePose(
        tick: Long,
        walkPhase: Float,
        isMoving: Boolean,
        isSprinting: Boolean,
        isDodging: Boolean,
        isGliding: Boolean,
        isAirborne: Boolean,
        isMeditating: Boolean,
        isBlocking: Boolean,
        attackAnimTimer: Float,
        attackCombo: Int,
    ): Pose {
        val t = tick * 0.06f
        return when {
            isMeditating -> Pose(
                bobY = sin(t * 1.1f) * 0.10f + 0.35f,
                leftLegAngle = 1.15f,
                rightLegAngle = -1.15f,
                leftKneeBend = 1.3f,
                rightKneeBend = 1.3f,
                leftArmAngle = -0.6f,
                rightArmAngle = 0.6f,
                hairSway = sin(t * 0.9f) * 0.25f,
                coatFlare = 0.32f,
            )
            isGliding -> Pose(
                bodyLeanX = 0.18f,
                bobY = sin(t * 1.8f) * 0.05f,
                leftLegAngle = -0.22f,
                rightLegAngle = 0.16f,
                leftKneeBend = 0.35f,
                rightKneeBend = 0.2f,
                leftArmAngle = -1.25f,
                rightArmAngle = 1.25f,
                hairSway = -0.65f + sin(t * 3f) * 0.18f,
                coatFlare = 0.55f,
                glideSpread = 1f,
            )
            attackAnimTimer > 0f -> {
                val p = (1f - (attackAnimTimer / 0.30f)).coerceIn(0f, 1f)
                val swing = when (attackCombo % 3) {
                    0 -> -1.45f + p * 2.8f
                    1 -> 1.55f - p * 3.1f
                    else -> p * 5.2f - 1.2f
                }
                Pose(
                    bodyLeanX = 0.22f,
                    torsoTwist = sin(p * PI.toFloat()) * 0.45f,
                    leftLegAngle = 0.52f,
                    rightLegAngle = -0.58f,
                    leftKneeBend = 0.35f,
                    rightKneeBend = 0.25f,
                    leftArmAngle = -0.8f + p * 0.5f,
                    rightArmAngle = swing,
                    hairSway = -0.55f - sin(p * PI.toFloat()) * 0.35f,
                    coatFlare = 0.45f,
                    swordSwingAngle = swing,
                )
            }
            isDodging -> Pose(
                bodyLeanX = 0.45f,
                bobY = -0.08f,
                leftLegAngle = 0.85f,
                rightLegAngle = -0.65f,
                leftKneeBend = 0.5f,
                rightKneeBend = 0.25f,
                leftArmAngle = -1.0f,
                rightArmAngle = -0.6f,
                hairSway = -0.95f,
                coatFlare = 0.72f,
            )
            isAirborne -> Pose(
                bodyLeanX = 0.12f,
                leftLegAngle = 0.45f,
                rightLegAngle = -0.35f,
                leftKneeBend = 0.7f,
                rightKneeBend = 0.3f,
                leftArmAngle = -0.7f,
                rightArmAngle = 0.65f,
                hairSway = -0.45f,
                coatFlare = 0.42f,
            )
            isMoving -> {
                val freq = walkPhase * (if (isSprinting) 1.38f else 1.0f)
                val stride = if (isSprinting) 0.92f else 0.62f
                val bounce = abs(sin(freq)) * (if (isSprinting) 0.14f else 0.08f)
                val swingL = sin(freq) * stride
                val swingR = -sin(freq) * stride
                Pose(
                    bodyLeanX = if (isSprinting) 0.28f else 0.12f,
                    bobY = bounce,
                    leftLegAngle = swingL,
                    rightLegAngle = swingR,
                    leftKneeBend = (cos(freq).coerceAtLeast(0f)) * (if (isSprinting) 0.85f else 0.55f),
                    rightKneeBend = ((-cos(freq)).coerceAtLeast(0f)) * (if (isSprinting) 0.85f else 0.55f),
                    leftArmAngle = swingR * 0.95f,
                    rightArmAngle = swingL * 0.95f,
                    torsoTwist = sin(freq) * 0.12f,
                    hairSway = (if (isSprinting) -0.78f else -0.38f) + sin(freq * 1.5f) * 0.15f,
                    coatFlare = if (isSprinting) 0.55f else 0.28f,
                )
            }
            isBlocking -> Pose(
                bodyLeanX = -0.05f,
                leftLegAngle = -0.28f,
                rightLegAngle = 0.32f,
                leftKneeBend = 0.2f,
                rightKneeBend = 0.2f,
                leftArmAngle = -0.3f,
                rightArmAngle = 0.85f,
                swordSwingAngle = -0.45f,
                hairSway = sin(t) * 0.14f,
            )
            else -> Pose(
                bobY = sin(t) * 0.025f,
                leftLegAngle = -0.09f,
                rightLegAngle = 0.09f,
                leftArmAngle = -0.18f + sin(t) * 0.05f,
                rightArmAngle = 0.18f - sin(t) * 0.05f,
                hairSway = sin(t * 0.85f) * 0.22f + 0.08f,
                coatFlare = 0.14f + sin(t * 0.7f) * 0.05f,
            )
        }
    }

    /**
     * Draws a full articulated cel-shaded anime cultivator anchored at foot baseline (cx, footY).
     * `unit` corresponds to roughly 1 meter in screen space (around 60..140px).
     */
    fun DrawScope.drawCultivator(
        cx: Float,
        footY: Float,
        unit: Float,
        appearance: PlayerAppearance,
        pose: Pose,
        facingDir: Float, // -1f = facing left, +1f = facing right (visual mirroring)
        auraColor: Color,
        weaponColor: Color,
        tick: Long,
        hitFlash: Boolean = false,
        showHoveringSword: Boolean = true,
    ) {
        val dir = if (facingDir >= 0f) 1f else -1f
        val skin = if (hitFlash) Color.White else Color(0xFFF7DEC8)
        val skinShadow = Color(0xFFE1B99E)
        val robeMain = if (hitFlash) Color.White else Color(appearance.outfitColorHex)
        val robeDark = robeMain.darken(0.28f)
        val robeLight = robeMain.lighten(0.22f)
        val whiteSilk = Color(0xFFF4EFE6)
        val gold = Color(0xFFEEC670)
        val hair = Color(appearance.hairColorHex)
        val hairHighlight = hair.lighten(0.28f)
        val inkLine = Color(0xFF101822)
        val isFemale = appearance.gender == Gender.FEMALE

        val hipY = footY - unit * (0.92f + pose.bobY)
        val hipX = cx + dir * unit * pose.bodyLeanX * 0.12f
        val shoulderX = hipX + dir * unit * pose.bodyLeanX * 0.42f
        val shoulderY = hipY - unit * 0.56f
        val headX = shoulderX + dir * unit * pose.bodyLeanX * 0.12f
        val headY = shoulderY - unit * 0.34f
        val strokeW = (unit * 0.025f).coerceIn(1.2f, 3.0f)

        // 0. Celestial Spirit Glider Wings (Genshin-style wind glider when airborne holding jump!)
        if (pose.glideSpread > 0.01f) {
            val flap = sin(tick * 0.16f) * unit * 0.08f
            for (side in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(shoulderX, shoulderY + unit * 0.08f)
                    quadraticTo(
                        shoulderX + side * unit * 0.95f,
                        shoulderY - unit * 0.55f + flap,
                        shoulderX + side * unit * 1.48f,
                        shoulderY - unit * 0.12f + flap,
                    )
                    quadraticTo(
                        shoulderX + side * unit * 0.85f,
                        shoulderY + unit * 0.25f,
                        shoulderX,
                        shoulderY + unit * 0.28f,
                    )
                    close()
                }
                drawPath(wing, Brush.linearGradient(listOf(auraColor.copy(alpha = 0.85f), Color.White.copy(alpha = 0.55f))))
                drawPath(wing, gold, style = Stroke(width = 2.2f))
            }
        }

        // 1. Flowing Back Hair & Silk Waist Ribbons (behind body)
        val swayPx = -dir * unit * (0.28f + pose.hairSway * 0.58f)
        val ribbonWave = sin(tick * 0.11f) * unit * 0.12f
        // Two long trailing silk ribbons from belt
        for (idx in 0..1) {
            val rx = hipX + (idx * 2 - 1) * unit * 0.09f
            val rPath = Path().apply {
                moveTo(rx, hipY + unit * 0.05f)
                cubicTo(
                    rx + swayPx * 0.65f, hipY + unit * 0.35f + ribbonWave * (idx + 1) * 0.5f,
                    rx + swayPx * 1.35f, hipY + unit * 0.65f - ribbonWave,
                    rx + swayPx * 1.65f + (idx - 0.5f) * unit * 0.14f, hipY + unit * 0.96f,
                )
            }
            drawPath(rPath, auraColor.copy(alpha = 0.78f), style = Stroke(width = (unit * 0.055f).coerceIn(2.5f, 7f), cap = StrokeCap.Round))
            drawPath(rPath, gold.copy(alpha = 0.65f), style = Stroke(width = (unit * 0.018f).coerceIn(1f, 2.2f), cap = StrokeCap.Round))
        }

        // Long Flowing Anime Hair Back
        if (appearance.hairStyle % 4 == 0 || appearance.hairStyle % 4 == 1) {
            val hairBack = Path().apply {
                moveTo(headX - unit * 0.18f, headY - unit * 0.05f)
                quadraticTo(
                    headX + swayPx * 0.95f,
                    shoulderY + unit * 0.25f + ribbonWave * 0.6f,
                    headX + swayPx * 1.45f,
                    shoulderY + unit * 0.72f,
                )
                quadraticTo(
                    headX + swayPx * 0.65f - dir * unit * 0.12f,
                    shoulderY + unit * 0.35f,
                    headX + unit * 0.15f,
                    headY + unit * 0.02f,
                )
                close()
            }
            drawPath(hairBack, hair)
            drawPath(hairBack, inkLine.copy(alpha = 0.45f), style = Stroke(strokeW * 0.8f))
        }

        // 2. Hovering Spirit Sword (behind shoulder when idle, Genshin/Xianxia vibe)
        if (showHoveringSword && pose.swordSwingAngle == null) {
            val floatY = sin(tick * 0.08f) * unit * 0.07f
            val sx = shoulderX - dir * unit * 0.46f
            val sy = shoulderY + unit * 0.05f + floatY
            drawSwordBlade(sx, sy, dir * 0.42f - 1.35f, unit * 1.05f, weaponColor, gold)
        }

        // 3. Back Arm
        drawLimb(
            ox = shoulderX - dir * unit * 0.14f,
            oy = shoulderY + unit * 0.04f,
            upperLen = unit * 0.32f,
            lowerLen = unit * 0.30f,
            angle = pose.leftArmAngle * dir,
            bend = -0.35f * dir,
            sleeveColor = robeDark,
            handColor = skin,
            width = unit * 0.115f,
            ink = inkLine,
            strokeW = strokeW,
        )

        // 4. Back Coat Tail / Hanfu Skirt
        val flare = unit * (0.28f + pose.coatFlare * 0.48f)
        val backCoat = Path().apply {
            moveTo(hipX - unit * 0.18f, hipY - unit * 0.02f)
            lineTo(hipX + unit * 0.18f, hipY - unit * 0.02f)
            quadraticTo(
                hipX + swayPx * 0.85f + flare,
                hipY + unit * 0.42f,
                hipX + swayPx * 1.25f + flare * 0.65f,
                hipY + unit * 0.78f,
            )
            lineTo(hipX + swayPx * 0.8f - flare * 0.5f, hipY + unit * 0.74f)
            close()
        }
        drawPath(backCoat, robeDark)
        drawPath(backCoat, gold.copy(alpha = 0.65f), style = Stroke(strokeW))

        // 5. Legs & Boots (articulated thigh -> knee -> shin -> boot)
        val legSpread = if (isFemale) 0.09f else 0.11f
        // Back Leg
        drawLeg(
            ox = hipX - dir * unit * legSpread,
            oy = hipY,
            thighLen = unit * 0.44f,
            shinLen = unit * 0.46f,
            angle = pose.leftLegAngle * dir,
            kneeBend = pose.leftKneeBend * dir,
            pantColor = Color(0xFF1F2733),
            bootColor = Color(0xFF28201E),
            goldTrim = gold,
            width = unit * 0.135f,
            ink = inkLine,
            strokeW = strokeW,
        )
        // Front Leg
        drawLeg(
            ox = hipX + dir * unit * legSpread,
            oy = hipY,
            thighLen = unit * 0.44f,
            shinLen = unit * 0.46f,
            angle = pose.rightLegAngle * dir,
            kneeBend = pose.rightKneeBend * dir,
            pantColor = Color(0xFF2B3544),
            bootColor = Color(0xFF332724),
            goldTrim = gold,
            width = unit * 0.145f,
            ink = inkLine,
            strokeW = strokeW,
        )

        // 6. Front Split Hanfu Panels (move with flare!)
        val frontPanelL = Path().apply {
            moveTo(hipX - unit * 0.16f, hipY)
            lineTo(hipX - unit * 0.02f, hipY)
            lineTo(hipX - unit * 0.08f + swayPx * 0.55f, hipY + unit * 0.58f)
            lineTo(hipX - unit * 0.28f - flare * 0.35f + swayPx * 0.7f, hipY + unit * 0.62f)
            close()
        }
        drawPath(frontPanelL, robeMain)
        drawPath(frontPanelL, gold, style = Stroke(strokeW * 0.9f))

        // 7. Torso (layered hanfu tunic with crisp cel-shaded shadow & gold diagonal collar)
        val chestW = unit * (if (isFemale) 0.17f else 0.21f)
        val waistW = unit * (if (isFemale) 0.125f else 0.165f)
        val torso = Path().apply {
            moveTo(shoulderX - chestW, shoulderY)
            lineTo(shoulderX + chestW, shoulderY)
            lineTo(hipX + waistW, hipY + unit * 0.04f)
            lineTo(hipX - waistW, hipY + unit * 0.04f)
            close()
        }
        drawPath(torso, Brush.linearGradient(listOf(robeLight, robeMain, robeDark), Offset(shoulderX - chestW, shoulderY), Offset(shoulderX + chestW, hipY)))
        // White inner cross-collar (Xianxia hanfu hallmark)
        drawLine(whiteSilk, Offset(shoulderX - chestW * 0.45f, shoulderY), Offset(hipX + dir * waistW * 0.28f, hipY - unit * 0.16f), strokeWidth = (unit * 0.06f).coerceIn(2f, 6f))
        drawLine(whiteSilk, Offset(shoulderX + chestW * 0.45f, shoulderY), Offset(hipX - dir * waistW * 0.28f, hipY - unit * 0.16f), strokeWidth = (unit * 0.05f).coerceIn(2f, 5f))
        // Rim outline
        drawPath(torso, inkLine.copy(alpha = 0.65f), style = Stroke(strokeW))
        // Imperial jade & gold belt sash
        drawRoundRect(
            color = gold,
            topLeft = Offset(hipX - waistW * 1.12f, hipY - unit * 0.09f),
            size = Size(waistW * 2.24f, unit * 0.11f),
            cornerRadius = CornerRadius(4f),
        )
        drawCircle(auraColor, unit * 0.06f, Offset(hipX + dir * waistW * 0.25f, hipY - unit * 0.035f))

        // 8. Front Arm + Active Swinging Sword
        val armEnd = drawLimb(
            ox = shoulderX + dir * unit * 0.14f,
            oy = shoulderY + unit * 0.04f,
            upperLen = unit * 0.32f,
            lowerLen = unit * 0.30f,
            angle = pose.rightArmAngle * dir,
            bend = -0.35f * dir,
            sleeveColor = robeLight,
            handColor = skin,
            width = unit * 0.12f,
            ink = inkLine,
            strokeW = strokeW,
        )
        if (pose.swordSwingAngle != null) {
            drawSwordBlade(armEnd.x, armEnd.y, pose.swordSwingAngle * dir - (if (dir < 0f) PI.toFloat() else 0f), unit * 1.25f, weaponColor, gold)
        }

        // 9. Neck & Anime Head
        drawRect(skinShadow, Offset(shoulderX - unit * 0.055f, shoulderY - unit * 0.16f), Size(unit * 0.11f, unit * 0.18f))
        val headR = unit * 0.23f
        // Soft rim light halo behind head
        drawCircle(auraColor.copy(alpha = 0.25f), headR * 1.25f, Offset(headX, headY))
        drawCircle(skin, headR, Offset(headX, headY))
        drawCircle(inkLine.copy(alpha = 0.45f), headR, Offset(headX, headY), style = Stroke(strokeW * 0.7f))

        // Expressive Anime Eyes (slightly offset toward facing direction!)
        val eyeShift = dir * headR * 0.22f
        val eyeY = headY + headR * 0.08f
        val eyeColor = Color(appearance.startingElement.colorHex).darken(0.15f)
        val eyeH = when (appearance.faceStyle % 3) {
            0 -> headR * 0.17f
            1 -> headR * 0.22f
            else -> headR * 0.13f
        }
        drawOval(Color.White, Offset(headX + eyeShift - headR * 0.45f, eyeY - eyeH * 0.5f), Size(headR * 0.34f, eyeH))
        drawOval(Color.White, Offset(headX + eyeShift + headR * 0.12f, eyeY - eyeH * 0.5f), Size(headR * 0.34f, eyeH))
        drawCircle(eyeColor, eyeH * 0.48f, Offset(headX + eyeShift - headR * 0.25f, eyeY))
        drawCircle(eyeColor, eyeH * 0.48f, Offset(headX + eyeShift + headR * 0.30f, eyeY))
        drawCircle(Color.White, eyeH * 0.18f, Offset(headX + eyeShift - headR * 0.21f, eyeY - eyeH * 0.16f))
        drawCircle(Color.White, eyeH * 0.18f, Offset(headX + eyeShift + headR * 0.34f, eyeY - eyeH * 0.16f))
        // Upper lash strokes
        drawLine(inkLine, Offset(headX + eyeShift - headR * 0.47f, eyeY - eyeH * 0.48f), Offset(headX + eyeShift - headR * 0.10f, eyeY - eyeH * 0.42f), strokeWidth = strokeW * 1.1f)
        drawLine(inkLine, Offset(headX + eyeShift + headR * 0.10f, eyeY - eyeH * 0.42f), Offset(headX + eyeShift + headR * 0.48f, eyeY - eyeH * 0.48f), strokeWidth = strokeW * 1.1f)

        // 10. Sculpted Anime Hair Bangs + Crown Ornament
        val crownPath = Path().apply {
            moveTo(headX - headR * 1.12f, headY - headR * 0.1f)
            quadraticTo(headX - headR * 1.05f, headY - headR * 1.15f, headX, headY - headR * 1.18f)
            quadraticTo(headX + headR * 1.05f, headY - headR * 1.15f, headX + headR * 1.12f, headY - headR * 0.1f)
            // Swept bangs
            lineTo(headX + headR * 0.72f, headY + headR * 0.18f)
            lineTo(headX + headR * 0.35f, headY - headR * 0.32f)
            lineTo(headX + headR * 0.08f, headY + headR * 0.24f)
            lineTo(headX - headR * 0.28f, headY - headR * 0.36f)
            lineTo(headX - headR * 0.72f, headY + headR * 0.22f)
            close()
        }
        drawPath(crownPath, hair)
        // Cel-shaded anime hair highlight arc
        drawArc(
            color = hairHighlight.copy(alpha = 0.55f),
            startAngle = 205f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(headX - headR * 0.75f, headY - headR * 0.88f),
            size = Size(headR * 1.5f, headR * 0.75f),
            style = Stroke(width = (unit * 0.045f).coerceIn(2f, 5f), cap = StrokeCap.Round),
        )
        drawPath(crownPath, inkLine.copy(alpha = 0.55f), style = Stroke(strokeW * 0.85f))

        // Style-specific hairpin / high ponytail / celestial crown
        when (appearance.hairStyle % 4) {
            0 -> { // High martial ponytail
                drawCircle(gold, headR * 0.22f, Offset(headX - dir * headR * 0.35f, headY - headR * 0.95f))
                val tail = Path().apply {
                    moveTo(headX - dir * headR * 0.35f, headY - headR * 0.95f)
                    quadraticTo(headX + swayPx * 1.15f, headY - headR * 0.65f, headX + swayPx * 1.65f, headY + headR * 0.55f + ribbonWave)
                    quadraticTo(headX + swayPx * 0.8f, headY - headR * 0.1f, headX - dir * headR * 0.25f, headY - headR * 0.72f)
                    close()
                }
                drawPath(tail, hair)
            }
            2 -> { // Golden Xianxia diadem crown
                val diadem = Path().apply {
                    moveTo(headX - headR * 0.45f, headY - headR * 0.9f)
                    lineTo(headX, headY - headR * 1.52f)
                    lineTo(headX + headR * 0.45f, headY - headR * 0.9f)
                    close()
                }
                drawPath(diadem, gold)
                drawCircle(auraColor, headR * 0.14f, Offset(headX, headY - headR * 1.05f))
            }
            3 -> { // Twin fluttering spirit ribbons
                drawLine(auraColor, Offset(headX - headR * 0.8f, headY - headR * 0.45f), Offset(headX - headR * 1.4f + swayPx, headY + headR * 1.1f), strokeWidth = (unit * 0.055f).coerceIn(2f, 6f), cap = StrokeCap.Round)
                drawLine(gold, Offset(headX + headR * 0.8f, headY - headR * 0.45f), Offset(headX + headR * 1.2f + swayPx, headY + headR * 1.0f), strokeWidth = (unit * 0.045f).coerceIn(2f, 5f), cap = StrokeCap.Round)
            }
        }
    }

    private fun DrawScope.drawLeg(
        ox: Float,
        oy: Float,
        thighLen: Float,
        shinLen: Float,
        angle: Float,
        kneeBend: Float,
        pantColor: Color,
        bootColor: Color,
        goldTrim: Color,
        width: Float,
        ink: Color,
        strokeW: Float,
    ) {
        val kx = ox + sin(angle) * thighLen
        val ky = oy + cos(angle) * thighLen
        val fx = kx + sin(angle - kneeBend) * shinLen
        val fy = ky + cos(angle - kneeBend) * shinLen

        drawLine(pantColor, Offset(ox, oy), Offset(kx, ky), strokeWidth = width, cap = StrokeCap.Round)
        drawLine(bootColor, Offset(kx, ky), Offset(fx, fy), strokeWidth = width * 0.84f, cap = StrokeCap.Round)
        drawLine(goldTrim, Offset(kx + (fx - kx) * 0.35f, ky + (fy - ky) * 0.35f), Offset(kx + (fx - kx) * 0.42f, ky + (fy - ky) * 0.42f), strokeWidth = width * 0.9f)
        // Crisp foot boot tip
        drawCircle(bootColor, width * 0.48f, Offset(fx, fy))
        drawLine(ink.copy(alpha = 0.25f), Offset(ox, oy), Offset(kx, ky), strokeWidth = strokeW * 0.6f)
    }

    private fun DrawScope.drawLimb(
        ox: Float,
        oy: Float,
        upperLen: Float,
        lowerLen: Float,
        angle: Float,
        bend: Float,
        sleeveColor: Color,
        handColor: Color,
        width: Float,
        ink: Color,
        strokeW: Float,
    ): Offset {
        val ex = ox + sin(angle) * upperLen
        val ey = oy + cos(angle) * upperLen
        val hx = ex + sin(angle + bend) * lowerLen
        val hy = ey + cos(angle + bend) * lowerLen

        // Flowing wide Xianxia sleeve
        drawLine(sleeveColor, Offset(ox, oy), Offset(ex, ey), strokeWidth = width * 1.15f, cap = StrokeCap.Round)
        val sleeve = Path().apply {
            moveTo(ex - width * 0.4f, ey)
            lineTo(hx, hy)
            lineTo(ex - width * 0.7f, ey + lowerLen * 0.95f)
            close()
        }
        drawPath(sleeve, sleeveColor.copy(alpha = 0.92f))
        drawLine(sleeveColor, Offset(ex, ey), Offset(hx, hy), strokeWidth = width * 0.92f, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.3f), Offset(ex, ey), Offset(hx, hy), strokeWidth = strokeW * 0.5f)
        // Hand
        drawCircle(handColor, width * 0.42f, Offset(hx, hy))
        return Offset(hx, hy)
    }

    private fun DrawScope.drawSwordBlade(
        ox: Float,
        oy: Float,
        angleRad: Float,
        length: Float,
        bladeColor: Color,
        gold: Color,
    ) {
        val dx = cos(angleRad)
        val dy = sin(angleRad)
        val tip = Offset(ox + dx * length, oy + dy * length)
        val hiltEnd = Offset(ox - dx * length * 0.22f, oy - dy * length * 0.22f)
        val perpX = -dy
        val perpY = dx
        // Glowing Qi blade aura
        drawLine(bladeColor.copy(alpha = 0.35f), Offset(ox, oy), tip, strokeWidth = (length * 0.14f).coerceIn(6f, 18f), cap = StrokeCap.Round)
        // Core blade
        drawLine(bladeColor, Offset(ox, oy), tip, strokeWidth = (length * 0.068f).coerceIn(3f, 8.5f), cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(ox, oy), tip, strokeWidth = (length * 0.028f).coerceIn(1.5f, 3.5f), cap = StrokeCap.Round)
        // Hilt & crossguard
        drawLine(Color(0xFF2B2320), Offset(ox, oy), hiltEnd, strokeWidth = (length * 0.048f).coerceIn(2.5f, 6f), cap = StrokeCap.Round)
        drawLine(
            gold,
            Offset(ox - perpX * length * 0.12f, oy - perpY * length * 0.12f),
            Offset(ox + perpX * length * 0.12f, oy + perpY * length * 0.12f),
            strokeWidth = (length * 0.055f).coerceIn(3f, 6.5f),
            cap = StrokeCap.Round,
        )
    }

    private fun Color.darken(amount: Float): Color = Color(
        red = (red * (1f - amount)).coerceIn(0f, 1f),
        green = (green * (1f - amount)).coerceIn(0f, 1f),
        blue = (blue * (1f - amount)).coerceIn(0f, 1f),
        alpha = alpha,
    )

    private fun Color.lighten(amount: Float): Color = Color(
        red = (red + (1f - red) * amount).coerceIn(0f, 1f),
        green = (green + (1f - green) * amount).coerceIn(0f, 1f),
        blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
        alpha = alpha,
    )
}
