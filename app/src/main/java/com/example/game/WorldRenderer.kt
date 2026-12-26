package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.GameCatalog
import com.example.model.Gender
import com.example.model.GraphicsQuality
import com.example.model.MonsterType
import com.example.model.NpcDef
import com.example.model.PlayerAppearance
import com.example.model.PropType
import com.example.model.RegionId
import com.example.model.RegionProp
import com.example.model.WeatherType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class ProjectedPoint(
    val sx: Float,
    val sy: Float,
    val scale: Float,
    val depth: Float,
)

private data class RenderItem(
    val depth: Float,
    val draw: DrawScope.() -> Unit,
)

@Composable
fun WorldCanvas(
    frame: WorldFrame,
    appearance: PlayerAppearance,
    quality: GraphicsQuality,
    questNpcTargetIds: Set<String>,
    modifier: Modifier = Modifier,
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.BLACK)
        }
    }
    val dmgPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.BLACK)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val region = frame.region

        // Vibrant Genshin-inspired sunlit atmospheric skybox with gentle day/night shift
        val nightFactor = (0.5f - 0.5f * cos(frame.worldTime * 2f * PI.toFloat())).coerceIn(0f, 0.55f)
        val isDemon = region == RegionId.DEMON_REALM
        val isRuins = region == RegionId.FORGOTTEN_RUINS
        val daySkyTop = when {
            isDemon -> Color(0xFF281018)
            isRuins -> Color(0xFF2B334F)
            region == RegionId.HEAVENLY_REALM -> Color(0xFF345E99)
            else -> Color(0xFF2B7AB0)
        }
        val daySkyHorizon = when {
            isDemon -> Color(0xFF7D2A2E)
            isRuins -> Color(0xFF7C6B78)
            region == RegionId.HEAVENLY_REALM -> Color(0xFFEAD4A2)
            else -> Color(0xFF9EE0D8)
        }
        val skyTop = lerpColor(daySkyTop, Color(0xFF0A1424), nightFactor * 0.72f)
        val skyHorizon = lerpColor(daySkyHorizon, Color(0xFF1F3247), nightFactor * 0.62f)
        val horizonY = h * 0.34f

        // Smooth Third-Person Genshin-style Camera (low sweeping horizon, close behind hero!)
        val shakeX = if (frame.cameraShake > 0f) sin(frame.tick * 1.9f) * frame.cameraShake * 9f else 0f
        val shakeY = if (frame.cameraShake > 0f) cos(frame.tick * 2.4f) * frame.cameraShake * 7f else 0f
        val camYaw = frame.cameraYaw
        val camCos = cos(camYaw)
        val camSin = sin(camYaw)
        val zoom = frame.cameraZoom.coerceIn(0.75f, 1.35f)
        val camDist = 9.2f * zoom + (if (frame.isSprinting) 1.4f else 0f)
        val groundAtPlayer = TerrainSystem.heightAt(region, frame.playerX, frame.playerZ)
        val camHeight = groundAtPlayer + frame.playerY + 4.4f * zoom
        val camX = frame.playerX + sin(camYaw) * camDist
        val camZ = frame.playerZ + cos(camYaw) * camDist
        val fov = w.coerceAtMost(h) * 1.15f
        val pitchCos = 0.91f
        val pitchSin = 0.41f

        fun project(wx: Float, wy: Float, wz: Float): ProjectedPoint? {
            val dx = wx - camX
            val dy = wy - camHeight
            val dz = wz - camZ
            val rx = dx * camCos - dz * camSin
            val rz0 = dx * camSin + dz * camCos
            val forward = -rz0 * pitchCos - dy * pitchSin
            if (forward < 0.7f || forward > 78f) return null
            val up = dy * pitchCos - rz0 * pitchSin
            val scale = fov / forward
            val sx = w * 0.5f + rx * scale + shakeX
            val sy = horizonY + (-up * scale) + h * 0.14f + shakeY
            return ProjectedPoint(sx, sy, scale, forward)
        }

        // 1. Vibrant Sky, Sun/Moon Halo, Floating Sky Islands & Drifting Cumulus Clouds
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(skyTop, skyHorizon, lerpColor(skyHorizon, Color(region.fogHex), 0.45f)),
                startY = 0f,
                endY = horizonY + h * 0.18f,
            ),
            size = Size(w, horizonY + h * 0.18f),
        )

        // Glowing Sun/Moon
        val celestialX = w * (0.22f + 0.56f * frame.worldTime)
        val celestialY = h * (0.11f + 0.08f * sin(frame.worldTime * PI.toFloat()))
        val sunColor = if (isDemon) Color(0xFFFF6B57) else Color(0xFFFFF2C4)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = 0.55f), sunColor.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(celestialX, celestialY),
                radius = w * 0.30f,
            ),
            radius = w * 0.30f,
            center = Offset(celestialX, celestialY),
        )
        drawCircle(sunColor.copy(alpha = 0.92f), w * 0.048f, Offset(celestialX, celestialY))

        // Volumetric drifting cumulus clouds
        for (c in 0..5) {
            val drift = ((frame.tick * 0.14f + c * 190f) % (w + 260f)) - 130f
            val cy = h * (0.10f + (c % 3) * 0.055f)
            val cw = 90f + (c % 2) * 55f
            val cloudCol = if (isDemon) Color(0x55752A32) else Color(0xB8F5F8FC)
            drawOval(cloudCol, Offset(drift, cy), Size(cw, cw * 0.28f))
            drawOval(cloudCol.copy(alpha = cloudCol.alpha * 0.85f), Offset(drift + cw * 0.24f, cy - cw * 0.1f), Size(cw * 0.62f, cw * 0.3f))
        }

        // Floating celestial jade peaks & distant waterfalls (iconic Liyue / Xianxia vista!)
        val floatShift = -camYaw * w * 0.3f
        for (i in 0..2) {
            val fx = ((w * (0.18f + i * 0.34f) + floatShift) % (w * 1.25f))
            val fy = horizonY - h * (0.09f + (i % 2) * 0.055f) + sin(frame.tick * 0.02f + i) * 5f
            val fw = 52f + i * 14f
            val rock = Path().apply {
                moveTo(fx - fw, fy)
                lineTo(fx - fw * 0.4f, fy - fw * 0.52f)
                lineTo(fx + fw * 0.55f, fy - fw * 0.3f)
                lineTo(fx + fw, fy)
                lineTo(fx + fw * 0.25f, fy + fw * 0.58f)
                lineTo(fx - fw * 0.35f, fy + fw * 0.42f)
                close()
            }
            drawPath(rock, lerpColor(Color(0xFF3E6E78), skyHorizon, 0.38f))
            // Faint waterfall streaming into cloud mist
            if (!isDemon && i == 1) {
                drawLine(Color(0x88D7F7F5), Offset(fx + 6f, fy + 4f), Offset(fx + 6f, horizonY + 12f), strokeWidth = 4.5f)
            }
        }

        // Soaring white spirit cranes across the sky
        if (!isDemon) {
            for (b in 0..2) {
                val bx = ((frame.tick * (0.8f + b * 0.25f) + b * 240f) % (w + 120f)) - 60f
                val by = h * (0.16f + b * 0.035f) + sin(frame.tick * 0.08f + b) * 7f
                val flap = sin(frame.tick * 0.18f + b * 2f) * 6f
                drawLine(Color.White.copy(alpha = 0.8f), Offset(bx - 11f, by + flap), Offset(bx, by), strokeWidth = 2f)
                drawLine(Color.White.copy(alpha = 0.8f), Offset(bx, by), Offset(bx + 11f, by + flap), strokeWidth = 2f)
            }
        }

        // Layered atmospheric mountain silhouettes (parallax!)
        drawMountainSilhouette(w, horizonY + 12f, h * 0.15f, lerpColor(Color(0xFF2F5E6B), skyHorizon, 0.4f), 1.15f, camYaw)
        drawMountainSilhouette(w, horizonY + 26f, h * 0.095f, lerpColor(Color(region.groundHex), skyHorizon, 0.3f), 1.85f, camYaw * 1.4f)

        // 2. Lush Continuous Rolling 3D Heightfield Terrain (culled around camera!)
        val groundBase = when {
            isDemon -> Color(0xFF332026)
            isRuins -> Color(0xFF4F4B57)
            region == RegionId.HEAVENLY_REALM -> Color(0xFF7B7F8C)
            region == RegionId.IMMORTAL_SECT -> Color(0xFF627585)
            else -> Color(0xFF49875D) // vibrant sunlit emerald meadow!
        }
        val grassShadow = lerpColor(groundBase, Color(0xFF1A3A2E), 0.32f + nightFactor * 0.4f)
        val grassSun = lerpColor(groundBase, Color(0xFF8CD67A), if (isDemon || isRuins) 0.06f else 0.28f * (1f - nightFactor))
        val roadCol = if (isDemon) Color(0xFF4A373C) else Color(0xFFCBBBA0).copy(alpha = 0.9f)
        val waterCol = Color(0xFF2FA8BF).copy(alpha = 0.88f)

        // Fill distant base horizon plane
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(lerpColor(skyHorizon, grassShadow, 0.5f), grassShadow, lerpColor(grassShadow, Color(0xFF0E1D1A), 0.3f)),
                startY = horizonY,
                endY = h,
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY),
        )

        // Draw terrain quads centered near player for genuine 3D hills, winding roads & shimmering river!
        val step = if (quality == GraphicsQuality.LOW) 4f else 3f
        val range = if (quality == GraphicsQuality.HIGH) 39f else 30f
        val baseX = ((frame.playerX / step).toInt() * step)
        val baseZ = ((frame.playerZ / step).toInt() * step)
        val hasRiver = TerrainSystem.hasRiver(region)

        var gz = baseZ - range
        while (gz <= baseZ + range * 0.55f) {
            var gx = baseX - range
            while (gx <= baseX + range) {
                val h00 = TerrainSystem.heightAt(region, gx, gz)
                val h10 = TerrainSystem.heightAt(region, gx + step, gz)
                val h11 = TerrainSystem.heightAt(region, gx + step, gz + step)
                val h01 = TerrainSystem.heightAt(region, gx, gz + step)
                val p00 = project(gx, h00, gz)
                val p10 = project(gx + step, h10, gz)
                val p11 = project(gx + step, h11, gz + step)
                val p01 = project(gx, h01, gz + step)
                if (p00 != null && p10 != null && p11 != null && p01 != null && p00.depth < 64f) {
                    val cx = gx + step * 0.5f
                    val cz = gz + step * 0.5f
                    val isWater = hasRiver && TerrainSystem.isWaterAt(region, cx, cz)
                    val isRoad = !isWater && TerrainSystem.isRoadOrPlaza(cx, cz)
                    val slope = ((h10 - h00) + (h01 - h00)).coerceIn(-1f, 1f)
                    val fogMix = (p00.depth / 64f).coerceIn(0f, 0.72f)
                    val rawColor = when {
                        isWater -> {
                            val shimmer = 0.08f * sin(frame.tick * 0.1f + gx * 0.6f + gz * 0.4f)
                            lerpColor(waterCol, Color(0xFFA8F5FF), (shimmer + 0.12f).coerceIn(0f, 0.35f))
                        }
                        isRoad -> lerpColor(roadCol, Color(0xFFE5D8C0), slope * 0.2f + 0.1f)
                        else -> lerpColor(grassShadow, grassSun, (0.45f + slope * 0.55f + sin(gx * 0.2f + gz * 0.2f) * 0.18f).coerceIn(0f, 1f))
                    }
                    val tileCol = lerpColor(rawColor, skyHorizon, fogMix)
                    val poly = Path().apply {
                        moveTo(p00.sx, p00.sy)
                        lineTo(p10.sx, p10.sy)
                        lineTo(p11.sx, p11.sy)
                        lineTo(p01.sx, p01.sy)
                        close()
                    }
                    drawPath(poly, tileCol)
                    if (isWater && abs(sin(frame.tick * 0.08f + gx)) > 0.75f) {
                        drawLine(Color.White.copy(alpha = 0.45f), Offset(p00.sx, p00.sy), Offset(p11.sx, p11.sy), strokeWidth = 1.6f)
                    }
                }
                gx += step
            }
            gz += step
        }

        // Swaying anime grass blades right around player (lush Genshin field feel!)
        if (!isDemon && quality != GraphicsQuality.LOW) {
            val gColor = if (region == RegionId.HEAVENLY_REALM) Color(0xFFFFE599) else Color(0xFF7BE082)
            for (i in 0 until 26) {
                val ox = baseX + ((i * 7 + 3) % 19 - 9) * 1.15f
                val oz = baseZ + ((i * 11 + 5) % 17 - 8) * 1.1f
                if (TerrainSystem.isWaterAt(region, ox, oz) || TerrainSystem.isRoadOrPlaza(ox, oz)) continue
                val gy = TerrainSystem.heightAt(region, ox, oz)
                val pt = project(ox, gy, oz) ?: continue
                if (pt.depth > 22f) continue
                val sway = sin(frame.tick * 0.09f + i * 0.7f) * pt.scale * 0.14f
                val gh = pt.scale * 0.28f
                drawLine(gColor.copy(alpha = 0.85f), Offset(pt.sx, pt.sy), Offset(pt.sx + sway, pt.sy - gh), strokeWidth = 2.6f, cap = StrokeCap.Round)
                drawLine(Color(0xFFD6F7A8).copy(alpha = 0.75f), Offset(pt.sx + 4f, pt.sy), Offset(pt.sx + 4f + sway * 1.1f, pt.sy - gh * 0.82f), strokeWidth = 2.0f, cap = StrokeCap.Round)
            }
        }

        // Central plaza golden Dao circle
        val plazaPt = project(0f, TerrainSystem.heightAt(region, 0f, 0f), 0f)
        if (plazaPt != null && plazaPt.depth < 40f) {
            drawGroundCircle(0f, 0f, 6.2f, Color(0xFFEEC670).copy(alpha = 0.38f), region, ::project, strokeWidth = 2.8f)
        }

        // 3. Telegraph Zones, Shockwaves & Lock Reticle
        for (tz in frame.telegraphs) {
            val progress = (1f - tz.timer / tz.maxTimer).coerceIn(0f, 1f)
            drawGroundFilledCircle(tz.x, tz.z, tz.radius, Color(tz.colorHex).copy(alpha = 0.15f + progress * 0.22f), region, ::project)
            drawGroundCircle(tz.x, tz.z, tz.radius, Color(tz.colorHex).copy(alpha = 0.9f), region, ::project, strokeWidth = 2.6f)
        }
        for (sw in frame.shockwaves) {
            val t = 1f - (sw.life / sw.maxLife)
            drawGroundCircle(sw.x, sw.z, sw.maxRadius * t, Color(sw.colorHex).copy(alpha = (1f - t) * 0.85f), region, ::project, strokeWidth = 7f * (1f - t * 0.6f))
        }
        if (frame.lockedMonsterId != null) {
            val target = frame.monsters.find { it.id == frame.lockedMonsterId && it.alive }
            if (target != null) {
                drawGroundCircle(target.x, target.z, target.type.radius + 0.6f, Color(0xFFFF6B6B).copy(alpha = 0.9f), region, ::project, strokeWidth = 3.2f)
            }
        }

        // 4. Depth-Sorted World Entities (Props, Waypoint Sky Beams, Gathers, Articulated NPCs, Monsters, Hero)
        val renderItems = ArrayList<RenderItem>(64)

        for (prop in GameCatalog.propsForRegion(region)) {
            val py = TerrainSystem.heightAt(region, prop.x, prop.z)
            val pt = project(prop.x, py, prop.z) ?: continue
            if (pt.sx < -280f || pt.sx > w + 280f || pt.depth > 64f) continue
            renderItems.add(RenderItem(pt.depth) {
                drawProp(prop, pt, frame.tick, labelPaint)
            })
        }

        for (node in frame.gathers) {
            if (node.respawnTimer > 0f) continue
            val ny = TerrainSystem.heightAt(region, node.x, node.z)
            val pt = project(node.x, ny, node.z) ?: continue
            renderItems.add(RenderItem(pt.depth) {
                val bob = sin(frame.tick * 0.08f + node.x) * pt.scale * 0.09f
                val s = pt.scale * 0.30f
                drawCircle(Color(node.colorHex).copy(alpha = 0.25f), s * 1.9f, Offset(pt.sx, pt.sy - s * 0.9f + bob))
                val path = Path().apply {
                    moveTo(pt.sx, pt.sy - s * 2.3f + bob)
                    lineTo(pt.sx + s * 0.9f, pt.sy - s * 0.8f + bob)
                    lineTo(pt.sx, pt.sy - s * 0.1f + bob)
                    lineTo(pt.sx - s * 0.9f, pt.sy - s * 0.8f + bob)
                    close()
                }
                drawPath(path, Color(node.colorHex))
                drawPath(path, Color.White.copy(alpha = 0.8f), style = Stroke(1.8f))
            })
        }

        for (npc in GameCatalog.npcs) {
            if (npc.region != region) continue
            val ny = TerrainSystem.heightAt(region, npc.x, npc.z)
            val pt = project(npc.x, ny, npc.z) ?: continue
            val hasQuest = npc.id in questNpcTargetIds
            renderItems.add(RenderItem(pt.depth) {
                drawArticulatedNpc(npc, pt, frame.tick, hasQuest, labelPaint)
            })
        }

        for (ghost in frame.ghosts) {
            val gy = TerrainSystem.heightAt(region, ghost.x, ghost.z) + ghost.y
            val pt = project(ghost.x, gy, ghost.z) ?: continue
            val alpha = (ghost.life / ghost.maxLife) * 0.4f
            renderItems.add(RenderItem(pt.depth + 0.05f) {
                val r = pt.scale * 0.35f
                drawOval(Color(ghost.colorHex).copy(alpha = alpha), Offset(pt.sx - r, pt.sy - r * 4.4f), Size(r * 2f, r * 4.2f))
            })
        }

        for (m in frame.monsters) {
            if (!m.alive) continue
            val my = TerrainSystem.heightAt(region, m.x, m.z)
            val pt = project(m.x, my, m.z) ?: continue
            val isLocked = m.id == frame.lockedMonsterId
            renderItems.add(RenderItem(pt.depth) {
                drawMonster(m, pt, frame.tick, isLocked, labelPaint)
            })
        }

        // Player Hero Cultivator (Heroic Articulated Anime Character!)
        val playerGround = TerrainSystem.heightAt(region, frame.playerX, frame.playerZ)
        val playerShadowPt = project(frame.playerX, playerGround, frame.playerZ)
        val playerPt = project(frame.playerX, playerGround + frame.playerY, frame.playerZ)
        if (playerPt != null && playerShadowPt != null) {
            renderItems.add(RenderItem(playerShadowPt.depth) {
                val s = playerPt.scale
                val liftScale = (1f - frame.playerY * 0.14f).coerceIn(0.45f, 1f)
                // Ground shadow
                drawOval(
                    color = Color(0x66000000),
                    topLeft = Offset(playerShadowPt.sx - s * 0.46f * liftScale, playerShadowPt.sy - s * 0.15f * liftScale),
                    size = Size(s * 0.92f * liftScale, s * 0.30f * liftScale),
                )
                // Subtle elemental foot ring
                val auraCol = Color(frame.auraColorHex)
                drawOval(
                    color = auraCol.copy(alpha = 0.25f + frame.realmIndex * 0.03f),
                    topLeft = Offset(playerShadowPt.sx - s * 0.65f, playerShadowPt.sy - s * 0.21f),
                    size = Size(s * 1.3f, s * 0.42f),
                    style = Stroke(width = 2.2f),
                )

                val pose = AnimeCharacterRenderer.solvePose(
                    tick = frame.tick,
                    walkPhase = frame.walkPhase,
                    isMoving = frame.isMoving,
                    isSprinting = frame.isSprinting,
                    isDodging = frame.isDodging,
                    isGliding = frame.isGliding,
                    isAirborne = frame.playerY > 0.15f,
                    isMeditating = frame.isMeditating,
                    isBlocking = frame.isBlocking,
                    attackAnimTimer = frame.attackAnimTimer,
                    attackCombo = frame.attackCombo,
                )
                with(AnimeCharacterRenderer) {
                    drawCultivator(
                        cx = playerPt.sx,
                        footY = playerPt.sy,
                        unit = s * 0.96f,
                        appearance = appearance,
                        pose = pose,
                        facingDir = frame.playerScreenDir,
                        auraColor = auraCol,
                        weaponColor = Color(frame.equippedWeaponHex),
                        tick = frame.tick,
                        hitFlash = frame.hitFlash > 0f,
                    )
                }

                // Shield bubble
                if (frame.shieldActive || frame.isBlocking) {
                    val shCol = if (frame.isBlocking) Color(0xFFE5B965) else Color(0xFF2FD1A0)
                    drawCircle(shCol.copy(alpha = 0.16f), s * 1.05f, Offset(playerPt.sx, playerPt.sy - s * 1.05f))
                    drawCircle(shCol.copy(alpha = 0.72f), s * 1.05f, Offset(playerPt.sx, playerPt.sy - s * 1.05f), style = Stroke(3f))
                }
            })
        }

        renderItems.sortByDescending { it.depth }
        for (item in renderItems) item.draw(this)

        // 5. Sweeping Crescent Elemental Sword Slashes
        for (sl in frame.slashes) {
            val gy = TerrainSystem.heightAt(region, sl.x, sl.z)
            val pt = project(sl.x, gy + 1.0f, sl.z) ?: continue
            val t = 1f - (sl.life / sl.maxLife)
            val rad = pt.scale * sl.radius * (0.85f + t * 0.4f)
            val sweep = if (sl.isHeavy) 165f else 128f
            val startDeg = Math.toDegrees(sl.angle.toDouble()).toFloat() - sweep * 0.5f
            drawArc(
                color = Color(sl.colorHex).copy(alpha = (1f - t) * 0.95f),
                startAngle = startDeg,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(pt.sx - rad, pt.sy - rad * 0.48f),
                size = Size(rad * 2f, rad * 0.96f),
                style = Stroke(width = (if (sl.isHeavy) 22f else 14f) * (1f - t * 0.5f), cap = StrokeCap.Round),
            )
            drawArc(
                color = Color.White.copy(alpha = (1f - t) * 0.85f),
                startAngle = startDeg + 12f,
                sweepAngle = sweep - 24f,
                useCenter = false,
                topLeft = Offset(pt.sx - rad * 0.88f, pt.sy - rad * 0.42f),
                size = Size(rad * 1.76f, rad * 0.84f),
                style = Stroke(width = 5f * (1f - t * 0.5f), cap = StrokeCap.Round),
            )
        }

        // 6. Combat & Cultivation Particles
        for (p in frame.particles) {
            val gy = TerrainSystem.heightAt(region, p.x, p.z)
            val pt = project(p.x, gy + p.y, p.z) ?: continue
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(p.colorHex).copy(alpha = alpha),
                radius = (p.size * pt.scale * 0.04f).coerceIn(2f, 14f),
                center = Offset(pt.sx, pt.sy),
            )
        }

        // 7. Sprint Wind Speed Lines (pure Genshin dash rush!)
        if (frame.isSprinting || frame.isDodging) {
            for (i in 0..7) {
                val lx = (i * 137 + frame.tick * 19) % w
                val ly = h * (0.28f + (i % 4) * 0.16f)
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(lx, ly),
                    end = Offset(lx - 48f * frame.playerScreenDir, ly + 8f),
                    strokeWidth = 2.4f,
                    cap = StrokeCap.Round,
                )
            }
        }

        // 8. Ambient Drifting Petals / Fireflies / Sparks
        val weatherColor = when (region.weather) {
            WeatherType.PETALS -> Color(0xFFFFC1D6)
            WeatherType.FIREFLIES -> Color(0xFFA2F5DC)
            WeatherType.CLOUD_MIST -> Color(0xFFFFFFFF)
            WeatherType.DUST -> Color(0xFFD9C7B0)
            WeatherType.GOLD_SPARKS -> Color(0xFFFFDF94)
            WeatherType.ASH -> Color(0xFFFF7A59)
        }
        val ambLimit = (frame.ambient.size * quality.particleScale).toInt().coerceAtLeast(8)
        for (i in 0 until ambLimit.coerceAtMost(frame.ambient.size)) {
            val ap = frame.ambient[i]
            val sx = ((ap.x + 16f) / 32f) * w
            val sy = (0.08f + ((ap.y + 8f) / 16f) * 0.80f) * h
            val pulse = 0.45f + 0.55f * sin(frame.tick * 0.05f + ap.phase)
            drawCircle(weatherColor.copy(alpha = 0.5f * pulse), ap.size, Offset(sx, sy))
        }

        // 9. Floating Damage Numbers
        for (fd in frame.floatingTexts) {
            val gy = TerrainSystem.heightAt(region, fd.x, fd.z)
            val pt = project(fd.x, gy + fd.y, fd.z) ?: continue
            val alpha = (fd.life / fd.maxLife).coerceIn(0f, 1f)
            dmgPaint.textSize = (if (fd.isCrit) 44f else 32f)
            dmgPaint.color = android.graphics.Color.argb(
                (alpha * 255).toInt(),
                android.graphics.Color.red(fd.colorHex.toInt()),
                android.graphics.Color.green(fd.colorHex.toInt()),
                android.graphics.Color.blue(fd.colorHex.toInt()),
            )
            drawContext.canvas.nativeCanvas.drawText(fd.text, pt.sx, pt.sy, dmgPaint)
        }

        // 10. Breakthrough Flash
        if (frame.breakthroughFlash > 0f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE599).copy(alpha = frame.breakthroughFlash * 0.65f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.85f,
                ),
                size = Size(w, h),
            )
        }
    }
}

private fun DrawScope.drawMountainSilhouette(
    w: Float,
    baseY: Float,
    peakHeight: Float,
    color: Color,
    freq: Float,
    yaw: Float,
) {
    val path = Path().apply {
        moveTo(0f, baseY + 14f)
        val steps = 24
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val x = frac * w
            val wave = sin(frac * PI.toFloat() * 3.0f * freq + yaw * 2.1f) * 0.5f +
                sin(frac * PI.toFloat() * 6.5f + freq + yaw) * 0.28f + 0.55f
            lineTo(x, baseY - (wave.coerceIn(0.12f, 1.15f) * peakHeight))
        }
        lineTo(w, baseY + 14f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawGroundCircle(
    cx: Float,
    cz: Float,
    radius: Float,
    color: Color,
    region: RegionId,
    project: (Float, Float, Float) -> ProjectedPoint?,
    strokeWidth: Float = 2f,
) {
    val segments = 24
    val path = Path()
    var started = false
    for (i in 0..segments) {
        val a = (i.toFloat() / segments) * 2f * PI.toFloat()
        val wx = cx + cos(a) * radius
        val wz = cz + sin(a) * radius
        val p = project(wx, TerrainSystem.heightAt(region, wx, wz) + 0.05f, wz) ?: continue
        if (!started) {
            path.moveTo(p.sx, p.sy)
            started = true
        } else {
            path.lineTo(p.sx, p.sy)
        }
    }
    if (started) drawPath(path, color, style = Stroke(width = strokeWidth))
}

private fun DrawScope.drawGroundFilledCircle(
    cx: Float,
    cz: Float,
    radius: Float,
    color: Color,
    region: RegionId,
    project: (Float, Float, Float) -> ProjectedPoint?,
) {
    val segments = 20
    val path = Path()
    var started = false
    for (i in 0..segments) {
        val a = (i.toFloat() / segments) * 2f * PI.toFloat()
        val wx = cx + cos(a) * radius
        val wz = cz + sin(a) * radius
        val p = project(wx, TerrainSystem.heightAt(region, wx, wz) + 0.05f, wz) ?: continue
        if (!started) {
            path.moveTo(p.sx, p.sy)
            started = true
        } else {
            path.lineTo(p.sx, p.sy)
        }
    }
    if (started) {
        path.close()
        drawPath(path, color)
    }
}

private fun DrawScope.drawArticulatedNpc(
    npc: NpcDef,
    pt: ProjectedPoint,
    tick: Long,
    hasQuest: Boolean,
    labelPaint: Paint,
) {
    val s = pt.scale
    drawOval(Color(0x55000000), Offset(pt.sx - s * 0.42f, pt.sy - s * 0.14f), Size(s * 0.84f, s * 0.28f))
    val fakeAppearance = PlayerAppearance(
        name = npc.name,
        gender = if (npc.name.contains("Hua") || npc.name.contains("Yun")) Gender.FEMALE else Gender.MALE,
        faceStyle = 0,
        hairStyle = 2,
        hairColorHex = 0xFFD9DEE6,
        outfitStyle = 1,
        outfitColorHex = npc.robeHex,
    )
    val pose = AnimeCharacterRenderer.solvePose(
        tick = tick + npc.x.toLong() * 5,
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
    with(AnimeCharacterRenderer) {
        drawCultivator(
            cx = pt.sx,
            footY = pt.sy,
            unit = s * 0.90f,
            appearance = fakeAppearance,
            pose = pose,
            facingDir = if (npc.x > 0f) -1f else 1f,
            auraColor = Color(0xFFE5B965),
            weaponColor = Color(0xFF7AF0C9),
            tick = tick,
            showHoveringSword = false,
        )
    }
    if (hasQuest) {
        val mBob = sin(tick * 0.12f) * s * 0.14f
        labelPaint.textSize = (s * 0.58f).coerceIn(28f, 48f)
        labelPaint.color = android.graphics.Color.rgb(255, 223, 148)
        drawContext.canvas.nativeCanvas.drawText("!", pt.sx, pt.sy - s * 2.25f + mBob, labelPaint)
    }
    labelPaint.textSize = (s * 0.28f).coerceIn(18f, 30f)
    labelPaint.color = android.graphics.Color.rgb(242, 236, 224)
    drawContext.canvas.nativeCanvas.drawText(npc.name, pt.sx, pt.sy - s * 1.98f, labelPaint)
}

private fun DrawScope.drawProp(
    prop: RegionProp,
    pt: ProjectedPoint,
    tick: Long,
    labelPaint: Paint,
) {
    val s = pt.scale * prop.scale
    drawOval(Color(0x44000000), Offset(pt.sx - s * 0.72f, pt.sy - s * 0.22f), Size(s * 1.44f, s * 0.44f))

    when (prop.type) {
        PropType.PAGODA, PropType.CLOUD_PAVILION -> {
            val baseColor = if (prop.type == PropType.CLOUD_PAVILION) Color(0xFFF0E9DB) else Color(0xFF9C4130)
            val roofColor = Color(0xFF1F7573)
            val gold = Color(0xFFEEC670)
            drawRect(Color(0xFF525A66), Offset(pt.sx - s * 1.15f, pt.sy - s * 0.45f), Size(s * 2.3f, s * 0.48f))
            drawRect(baseColor, Offset(pt.sx - s * 0.88f, pt.sy - s * 1.9f), Size(s * 1.76f, s * 1.45f))
            drawRect(Color(0xFFFFCA68).copy(alpha = 0.85f), Offset(pt.sx - s * 0.25f, pt.sy - s * 1.25f), Size(s * 0.5f, s * 0.8f))
            drawRoof(pt.sx, pt.sy - s * 1.9f, s * 1.5f, s * 0.56f, roofColor, gold)
            drawRect(baseColor, Offset(pt.sx - s * 0.58f, pt.sy - s * 2.9f), Size(s * 1.16f, s * 0.85f))
            drawRoof(pt.sx, pt.sy - s * 2.9f, s * 1.1f, s * 0.5f, roofColor, gold)
            drawLine(gold, Offset(pt.sx, pt.sy - s * 3.35f), Offset(pt.sx, pt.sy - s * 4.05f), strokeWidth = (s * 0.08f).coerceAtLeast(2f))
        }
        PropType.BRIDGE -> {
            val wood = Color(0xFF7D5338)
            val rail = Color(0xFFB33F32)
            drawRoundRect(wood, Offset(pt.sx - s * 2.6f, pt.sy - s * 0.5f), Size(s * 5.2f, s * 0.72f), CornerRadius(14f))
            drawArc(rail, 180f, 180f, false, Offset(pt.sx - s * 2.4f, pt.sy - s * 1.2f), Size(s * 4.8f, s * 1.4f), style = Stroke(width = (s * 0.14f).coerceAtLeast(3f)))
        }
        PropType.WAYPOINT -> {
            // Genshin Teleport Waypoint with tall sky beam!
            val pulse = 0.75f + 0.25f * sin(tick * 0.09f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x557AF0C9))),
                topLeft = Offset(pt.sx - s * 0.22f, pt.sy - s * 9.5f),
                size = Size(s * 0.44f, s * 9.5f),
            )
            val crystal = Path().apply {
                moveTo(pt.sx, pt.sy - s * 2.1f)
                lineTo(pt.sx + s * 0.34f, pt.sy - s * 1.15f)
                lineTo(pt.sx, pt.sy - s * 0.15f)
                lineTo(pt.sx - s * 0.34f, pt.sy - s * 1.15f)
                close()
            }
            drawPath(crystal, Color(0xFF4FB3FF).copy(alpha = pulse))
            drawPath(crystal, Color.White, style = Stroke(2f))
        }
        PropType.SHRINE -> {
            drawRect(Color(0xFF8C3B2B), Offset(pt.sx - s * 1.0f, pt.sy - s * 2.1f), Size(s * 0.28f, s * 2.1f))
            drawRect(Color(0xFF8C3B2B), Offset(pt.sx + s * 0.72f, pt.sy - s * 2.1f), Size(s * 0.28f, s * 2.1f))
            drawRoof(pt.sx, pt.sy - s * 2.05f, s * 1.65f, s * 0.55f, Color(0xFF1F7573), Color(0xFFEEC670))
            drawCircle(Color(0xFF7AF0C9).copy(alpha = 0.85f), s * 0.28f, Offset(pt.sx, pt.sy - s * 1.2f))
        }
        PropType.TREE_PEACH -> {
            drawRect(Color(0xFF5A3E2D), Offset(pt.sx - s * 0.14f, pt.sy - s * 1.75f), Size(s * 0.28f, s * 1.75f))
            drawCircle(Color(0xFFDF8CA8), s * 0.82f, Offset(pt.sx, pt.sy - s * 2.05f))
            drawCircle(Color(0xFFFFC1D6), s * 0.62f, Offset(pt.sx - s * 0.45f, pt.sy - s * 1.85f))
            drawCircle(Color(0xFFFFDCE8), s * 0.52f, Offset(pt.sx + s * 0.48f, pt.sy - s * 1.92f))
        }
        PropType.TREE_BAMBOO -> {
            for (b in -1..1) {
                val sway = sin(tick * 0.04f + prop.x + b) * s * 0.06f
                val bx = pt.sx + b * s * 0.26f
                val hM = 2.9f - abs(b) * 0.35f
                drawLine(Color(0xFF2D7854), Offset(bx, pt.sy), Offset(bx + sway, pt.sy - s * hM), strokeWidth = (s * 0.1f).coerceAtLeast(2f))
                drawCircle(Color(0xFF54B878).copy(alpha = 0.9f), s * 0.42f, Offset(bx + sway, pt.sy - s * hM))
            }
        }
        PropType.ROCK_JADE -> {
            val path = Path().apply {
                moveTo(pt.sx - s * 0.85f, pt.sy)
                lineTo(pt.sx - s * 0.52f, pt.sy - s * 1.25f)
                lineTo(pt.sx + s * 0.12f, pt.sy - s * 1.55f)
                lineTo(pt.sx + s * 0.8f, pt.sy - s * 0.8f)
                lineTo(pt.sx + s * 0.72f, pt.sy)
                close()
            }
            drawPath(path, Color(0xFF366963))
            drawPath(path, Color(0xFF7AF0C9).copy(alpha = 0.45f), style = Stroke(2f))
        }
        PropType.LANTERN -> {
            val glow = 0.7f + 0.3f * sin(tick * 0.07f + prop.x)
            drawRect(Color(0xFF5C6470), Offset(pt.sx - s * 0.1f, pt.sy - s * 1.2f), Size(s * 0.2f, s * 1.2f))
            drawCircle(Color(0xFFFFCA68).copy(alpha = 0.36f * glow), s * 0.8f, Offset(pt.sx, pt.sy - s * 1.3f))
            drawRoundRect(Color(0xFFFFB84D), Offset(pt.sx - s * 0.2f, pt.sy - s * 1.48f), Size(s * 0.4f, s * 0.38f), CornerRadius(6f))
        }
        PropType.PILLAR -> {
            drawRect(Color(0xFFD0D4DB), Offset(pt.sx - s * 0.3f, pt.sy - s * 2.6f), Size(s * 0.6f, s * 2.6f))
            drawRect(Color(0xFFEEC670), Offset(pt.sx - s * 0.38f, pt.sy - s * 2.78f), Size(s * 0.76f, s * 0.22f))
        }
        PropType.SPIRIT_WELL -> {
            drawOval(Color(0xFF7A8694), Offset(pt.sx - s * 0.9f, pt.sy - s * 0.48f), Size(s * 1.8f, s * 0.8f))
            drawOval(Color(0xFF2FD1A0).copy(alpha = 0.9f), Offset(pt.sx - s * 0.7f, pt.sy - s * 0.38f), Size(s * 1.4f, s * 0.58f))
        }
        PropType.RUIN_ARCH -> {
            drawRect(Color(0xFF6B6275), Offset(pt.sx - s * 1.3f, pt.sy - s * 2.4f), Size(s * 0.42f, s * 2.4f))
            drawRect(Color(0xFF6B6275), Offset(pt.sx + s * 0.88f, pt.sy - s * 2.4f), Size(s * 0.42f, s * 2.4f))
            drawRect(Color(0xFF52495C), Offset(pt.sx - s * 1.55f, pt.sy - s * 2.9f), Size(s * 3.1f, s * 0.52f))
        }
        PropType.LAVA_CRYSTAL -> {
            val path = Path().apply {
                moveTo(pt.sx, pt.sy - s * 2.3f)
                lineTo(pt.sx + s * 0.58f, pt.sy - s * 0.6f)
                lineTo(pt.sx + s * 0.32f, pt.sy)
                lineTo(pt.sx - s * 0.32f, pt.sy)
                lineTo(pt.sx - s * 0.58f, pt.sy - s * 0.6f)
                close()
            }
            drawPath(path, Color(0xFFD64541))
            drawPath(path, Color(0xFFFFD166).copy(alpha = 0.75f), style = Stroke(2f))
        }
        PropType.TRAINING_DUMMY -> {
            drawLine(Color(0xFF6B4E37), Offset(pt.sx, pt.sy), Offset(pt.sx, pt.sy - s * 1.45f), strokeWidth = (s * 0.14f).coerceAtLeast(3f))
            drawLine(Color(0xFF6B4E37), Offset(pt.sx - s * 0.58f, pt.sy - s * 0.98f), Offset(pt.sx + s * 0.58f, pt.sy - s * 0.98f), strokeWidth = (s * 0.12f).coerceAtLeast(2.5f))
            drawCircle(Color(0xFFCBB18A), s * 0.25f, Offset(pt.sx, pt.sy - s * 1.55f))
        }
        PropType.PORTAL -> {
            // Sky-piercing realm gate beacon!
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x667AF0C9))),
                topLeft = Offset(pt.sx - s * 0.55f, pt.sy - s * 10.5f),
                size = Size(s * 1.1f, s * 10.5f),
            )
            drawOval(Color(0xFF7AF0C9).copy(alpha = 0.35f), Offset(pt.sx - s * 1.1f, pt.sy - s * 2.5f), Size(s * 2.2f, s * 2.6f))
            drawOval(Color(0xFF7AF0C9), Offset(pt.sx - s * 0.78f, pt.sy - s * 2.25f), Size(s * 1.56f, s * 2.05f), style = Stroke(4.5f))
            drawOval(Color(0xFFEEC670), Offset(pt.sx - s * 0.94f, pt.sy - s * 2.4f), Size(s * 1.88f, s * 2.35f), style = Stroke(2.6f))
        }
    }

    if (prop.label != null && pt.depth < 34f) {
        labelPaint.textSize = (s * 0.32f).coerceIn(18f, 32f)
        labelPaint.color = android.graphics.Color.rgb(255, 240, 200)
        drawContext.canvas.nativeCanvas.drawText(prop.label, pt.sx, pt.sy - s * 2.65f, labelPaint)
    }
}

private fun DrawScope.drawRoof(cx: Float, bottomY: Float, halfW: Float, height: Float, roofColor: Color, gold: Color) {
    val path = Path().apply {
        moveTo(cx, bottomY - height)
        quadraticTo(cx + halfW * 0.55f, bottomY - height * 0.25f, cx + halfW, bottomY + height * 0.08f)
        lineTo(cx - halfW, bottomY + height * 0.08f)
        quadraticTo(cx - halfW * 0.55f, bottomY - height * 0.25f, cx, bottomY - height)
        close()
    }
    drawPath(path, roofColor)
    drawPath(path, gold, style = Stroke(2.2f))
}

private fun DrawScope.drawMonster(
    m: LiveMonster,
    pt: ProjectedPoint,
    tick: Long,
    isLocked: Boolean,
    labelPaint: Paint,
) {
    val s = pt.scale * m.type.radius
    val bob = sin(tick * 0.08f + m.x) * s * 0.07f
    val mainCol = if (m.hitFlash > 0f) Color.White else Color(m.type.primaryHex)
    val accCol = if (m.phase == 2) Color(0xFFFF4D4D) else Color(m.type.accentHex)

    drawOval(Color(0x66000000), Offset(pt.sx - s * 0.78f, pt.sy - s * 0.24f), Size(s * 1.56f, s * 0.48f))

    when (m.type) {
        MonsterType.ANCIENT_DRAGON -> {
            val flap = sin(tick * 0.12f) * s * 0.42f
            val lw = Path().apply {
                moveTo(pt.sx - s * 0.25f, pt.sy - s * 1.1f + bob)
                lineTo(pt.sx - s * 2.0f, pt.sy - s * 2.1f + flap)
                lineTo(pt.sx - s * 1.4f, pt.sy - s * 0.8f + bob)
                close()
            }
            val rw = Path().apply {
                moveTo(pt.sx + s * 0.25f, pt.sy - s * 1.1f + bob)
                lineTo(pt.sx + s * 2.0f, pt.sy - s * 2.1f + flap)
                lineTo(pt.sx + s * 1.4f, pt.sy - s * 0.8f + bob)
                close()
            }
            drawPath(lw, mainCol)
            drawPath(rw, mainCol)
            drawPath(lw, accCol, style = Stroke(2.5f))
            drawPath(rw, accCol, style = Stroke(2.5f))
            drawOval(mainCol, Offset(pt.sx - s * 0.68f, pt.sy - s * 1.4f + bob), Size(s * 1.36f, s * 1.3f))
            drawCircle(accCol, s * 0.42f, Offset(pt.sx, pt.sy - s * 1.55f + bob))
            drawCircle(Color(0xFFFFFFB8), s * 0.09f, Offset(pt.sx - s * 0.16f, pt.sy - s * 1.6f + bob))
            drawCircle(Color(0xFFFFFFB8), s * 0.09f, Offset(pt.sx + s * 0.16f, pt.sy - s * 1.6f + bob))
        }
        MonsterType.FOREST_SERPENT -> {
            val sway = sin(tick * 0.12f + m.z) * s * 0.2f
            drawOval(mainCol, Offset(pt.sx - s * 0.6f, pt.sy - s * 0.58f), Size(s * 1.2f, s * 0.54f))
            drawCircle(mainCol, s * 0.36f, Offset(pt.sx + sway, pt.sy - s * 1.0f))
            drawCircle(accCol, s * 0.09f, Offset(pt.sx + sway - s * 0.12f, pt.sy - s * 1.04f))
            drawCircle(accCol, s * 0.09f, Offset(pt.sx + sway + s * 0.12f, pt.sy - s * 1.04f))
        }
        MonsterType.STONE_GUARDIAN -> {
            drawRoundRect(mainCol, Offset(pt.sx - s * 0.64f, pt.sy - s * 1.75f + bob), Size(s * 1.28f, s * 1.7f), CornerRadius(14f))
            drawCircle(accCol, s * 0.22f, Offset(pt.sx, pt.sy - s * 1.1f + bob))
        }
        else -> {
            drawOval(mainCol, Offset(pt.sx - s * 0.58f, pt.sy - s * 1.1f + bob), Size(s * 1.16f, s * 0.98f))
            drawCircle(mainCol, s * 0.38f, Offset(pt.sx, pt.sy - s * 1.3f + bob))
            drawLine(accCol, Offset(pt.sx - s * 0.24f, pt.sy - s * 1.56f + bob), Offset(pt.sx - s * 0.42f, pt.sy - s * 1.88f + bob), strokeWidth = 4.2f)
            drawLine(accCol, Offset(pt.sx + s * 0.24f, pt.sy - s * 1.56f + bob), Offset(pt.sx + s * 0.42f, pt.sy - s * 1.88f + bob), strokeWidth = 4.2f)
            drawCircle(accCol, s * 0.09f, Offset(pt.sx - s * 0.14f, pt.sy - s * 1.34f + bob))
            drawCircle(accCol, s * 0.09f, Offset(pt.sx + s * 0.14f, pt.sy - s * 1.34f + bob))
        }
    }

    val barY = pt.sy - s * (if (m.type.isBoss) 2.35f else 2.1f)
    val barW = (s * 1.3f).coerceIn(48f, 112f)
    val hpFrac = (m.hp.toFloat() / m.maxHp).coerceIn(0f, 1f)
    drawRect(Color(0xBB090E14), Offset(pt.sx - barW * 0.5f, barY), Size(barW, 9f))
    drawRect(if (isLocked) Color(0xFFFF6B6B) else Color(0xFFD64541), Offset(pt.sx - barW * 0.5f, barY), Size(barW * hpFrac, 9f))
    drawRect(Color(0xFFE5B965).copy(alpha = 0.7f), Offset(pt.sx - barW * 0.5f, barY), Size(barW, 9f), style = Stroke(1.2f))

    if (!m.type.isBoss && pt.depth < 34f) {
        labelPaint.textSize = (s * 0.30f).coerceIn(18f, 26f)
        labelPaint.color = android.graphics.Color.rgb(242, 236, 224)
        drawContext.canvas.nativeCanvas.drawText("Lv.${m.level} ${m.type.titleId}", pt.sx, barY - 6f, labelPaint)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c,
    )
}
