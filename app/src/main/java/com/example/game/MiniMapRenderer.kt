package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.data.GameCatalog
import com.example.model.PropType
import kotlin.math.cos
import kotlin.math.sin

/**
 * Player-centered rolling mini-map suited for a sprawling 112x112 open world!
 */
@Composable
fun MiniMapCanvas(
    frame: WorldFrame,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = w.coerceAtMost(h) * 0.46f
        val viewRange = 36f // shows 72x72 area around player
        val scale = radius / viewRange

        val clipCircle = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(cx - radius, cy - radius, cx + radius, cy + radius))
        }

        drawCircle(Color(0xD90A121C), radius, Offset(cx, cy))
        clipPath(clipCircle) {
            drawCircle(Color(frame.region.groundHex).copy(alpha = 0.65f), radius, Offset(cx, cy))

            fun toMap(wx: Float, wz: Float): Offset =
                Offset(cx + (wx - frame.playerX) * scale, cy + (wz - frame.playerZ) * scale)

            // Draw river ribbon in lush regions
            if (TerrainSystem.hasRiver(frame.region)) {
                val rPath = Path()
                var started = false
                var rx = -52f
                while (rx <= 52f) {
                    val rz = TerrainSystem.riverCenterZ(rx)
                    val pt = toMap(rx, rz)
                    if (!started) {
                        rPath.moveTo(pt.x, pt.y)
                        started = true
                    } else rPath.lineTo(pt.x, pt.y)
                    rx += 4f
                }
                drawPath(rPath, Color(0xFF3DAFC4).copy(alpha = 0.72f), style = Stroke(width = 7f))
            }

            // Portals & Waypoints
            for (prop in GameCatalog.propsForRegion(frame.region)) {
                val p = toMap(prop.x, prop.z)
                when (prop.type) {
                    PropType.PORTAL -> drawCircle(Color(0xFF7AF0C9), 5f, p)
                    PropType.WAYPOINT -> drawCircle(Color(0xFF4FB3FF), 4f, p)
                    PropType.SHRINE -> drawCircle(Color(0xFFFFDF94), 3.6f, p)
                    else -> Unit
                }
            }
            // Herbs / Minerals
            for (node in frame.gathers) {
                if (node.respawnTimer <= 0f) {
                    drawCircle(Color(node.colorHex), 2.8f, toMap(node.x, node.z))
                }
            }
            // NPCs
            for (npc in GameCatalog.npcs) {
                if (npc.region == frame.region) {
                    drawCircle(Color(0xFFFFDF94), 4.2f, toMap(npc.x, npc.z))
                }
            }
            // Monsters & Boss
            for (m in frame.monsters) {
                if (m.alive) {
                    drawCircle(
                        color = if (m.type.isBoss) Color(0xFFFF5C77) else Color(0xFFD64541),
                        radius = if (m.type.isBoss) 6f else 3.6f,
                        center = toMap(m.x, m.z),
                    )
                }
            }
            // Player arrow fixed at center
            val ang = frame.playerFacing
            val tip = Offset(cx + cos(ang) * 7.5f, cy + sin(ang) * 7.5f)
            val left = Offset(cx + cos(ang + 2.4f) * 5.2f, cy + sin(ang + 2.4f) * 5.2f)
            val right = Offset(cx + cos(ang - 2.4f) * 5.2f, cy + sin(ang - 2.4f) * 5.2f)
            val arrow = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(left.x, left.y)
                lineTo(right.x, right.y)
                close()
            }
            drawPath(arrow, Color.White)
        }
        drawCircle(Color(0xFFE5B965).copy(alpha = 0.72f), radius, Offset(cx, cy), style = Stroke(2.2f))
    }
}
