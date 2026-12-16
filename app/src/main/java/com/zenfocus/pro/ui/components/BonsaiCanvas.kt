package com.zenfocus.pro.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.zenfocus.pro.ui.theme.BonsaiPotBronze
import com.zenfocus.pro.ui.theme.BonsaiTrunkWarm
import com.zenfocus.pro.ui.theme.LeafEmerald
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.WarmAmber

/**
 * Clean 2D Compose Canvas Bonsai tree drawing with zero GPU shader bloat.
 */
@Composable
fun BonsaiCanvas(
    modifier: Modifier = Modifier,
    accentGlow: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        if (accentGlow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SaffronGold.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.48f),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(cx, h * 0.48f)
            )
        }

        // Ceramic Bonsai Pot
        val potTopY = h * 0.76f
        val potHeight = h * 0.14f
        val potTopHalfW = w * 0.24f
        val potBottomHalfW = w * 0.16f

        val potPath = Path().apply {
            moveTo(cx - potTopHalfW, potTopY)
            lineTo(cx + potTopHalfW, potTopY)
            lineTo(cx + potBottomHalfW, potTopY + potHeight)
            lineTo(cx - potBottomHalfW, potTopY + potHeight)
            close()
        }
        drawPath(
            path = potPath,
            brush = Brush.verticalGradient(
                colors = listOf(BonsaiPotBronze, Color(0xFF6B461E)),
                startY = potTopY,
                endY = potTopY + potHeight
            )
        )
        // Pot rim
        drawRoundRect(
            color = SaffronGold.copy(alpha = 0.85f),
            topLeft = Offset(cx - potTopHalfW - w * 0.02f, potTopY - h * 0.025f),
            size = Size((potTopHalfW + w * 0.02f) * 2f, h * 0.032f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Curved Bonsai Trunk
        val trunkPath = Path().apply {
            moveTo(cx - w * 0.025f, potTopY - h * 0.01f)
            cubicTo(
                cx - w * 0.11f, h * 0.62f,
                cx + w * 0.10f, h * 0.48f,
                cx - w * 0.01f, h * 0.30f
            )
        }
        drawPath(
            path = trunkPath,
            color = BonsaiTrunkWarm,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )

        // Left & Right Branches
        val leftBranch = Path().apply {
            moveTo(cx - w * 0.02f, h * 0.56f)
            quadraticTo(cx - w * 0.16f, h * 0.52f, cx - w * 0.23f, h * 0.45f)
        }
        drawPath(
            path = leftBranch,
            color = BonsaiTrunkWarm,
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        )

        val rightBranch = Path().apply {
            moveTo(cx + w * 0.02f, h * 0.46f)
            quadraticTo(cx + w * 0.17f, h * 0.43f, cx + w * 0.24f, h * 0.37f)
        }
        drawPath(
            path = rightBranch,
            color = BonsaiTrunkWarm,
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        )

        // Layered Sanctuary Canopy Pads
        val canopyPads = listOf(
            Triple(Offset(cx - w * 0.24f, h * 0.41f), w * 0.14f, h * 0.075f),
            Triple(Offset(cx + w * 0.24f, h * 0.34f), w * 0.14f, h * 0.075f),
            Triple(Offset(cx - w * 0.09f, h * 0.26f), w * 0.16f, h * 0.085f),
            Triple(Offset(cx + w * 0.10f, h * 0.25f), w * 0.13f, h * 0.072f),
            Triple(Offset(cx, h * 0.18f), w * 0.18f, h * 0.095f)
        )

        canopyPads.forEach { (center, rx, ry) ->
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(WarmAmber.copy(alpha = 0.92f), LeafEmerald),
                    startY = center.y - ry,
                    endY = center.y + ry
                ),
                topLeft = Offset(center.x - rx, center.y - ry),
                size = Size(rx * 2f, ry * 2f)
            )
            drawOval(
                color = SaffronGold.copy(alpha = 0.25f),
                topLeft = Offset(center.x - rx * 0.72f, center.y - ry * 0.68f),
                size = Size(rx * 1.44f, ry * 0.75f)
            )
        }
    }
}
