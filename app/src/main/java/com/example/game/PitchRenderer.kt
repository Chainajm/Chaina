package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object PitchRenderer {

    fun DrawScope.drawStadiumPitch(
        originX: Float,
        originY: Float,
        scale: Float, // pixels per meter
        netRippleTop: Float,
        netRippleBottom: Float,
        celebrationFlash: Float,
        timeSec: Float,
    ) {
        val pw = PITCH_W * scale
        val ph = PITCH_H * scale
        val pad = scale * 4.5f

        // Stadium outer dark surround & turf apron
        drawRect(color = Color(0xFF0A1410))
        drawRect(
            color = Color(0xFF103F22),
            topLeft = Offset(originX - pad, originY - pad * 1.15f),
            size = Size(pw + pad * 2f, ph + pad * 2.3f),
        )

        // Subtle LED advertising strip behind both goal lines
        val adBgTop = Offset(originX - scale * 1.5f, originY - scale * 3.8f)
        drawRoundRect(
            color = Color(0xFF0B1914),
            topLeft = adBgTop,
            size = Size(pw + scale * 3f, scale * 1.6f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        val glowAlpha = 0.65f + 0.35f * sin(timeSec * 3.2f)
        drawRoundRect(
            color = Color(0xFF00D67D).copy(alpha = glowAlpha * 0.65f),
            topLeft = Offset(adBgTop.x + 2f, adBgTop.y + 2f),
            size = Size(pw + scale * 3f - 4f, scale * 1.6f - 4f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.6f),
        )
        val adPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(235, 245, 197, 66)
            textSize = maxOf(10f, scale * 0.9f)
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            letterSpacing = 0.15f
        }
        drawContext.canvas.nativeCanvas.drawText(
            "CHAINA FOOTBALL  •  SUPER LEAGUE",
            originX + pw / 2f,
            adBgTop.y + scale * 1.15f,
            adPaint,
        )

        // Animated crowd silhouette dots along top and bottom stands
        val crowdAlpha = 0.5f + celebrationFlash * 0.5f
        for (i in 0 until 26) {
            val cx = originX - pad * 0.6f + (pw + pad * 1.2f) * (i / 25f)
            val bounce = if (celebrationFlash > 0f) sin(timeSec * 16f + i) * 3f * celebrationFlash else 0f
            val dotColor = when (i % 4) {
                0 -> Color(0xFF00D67D).copy(alpha = crowdAlpha * 0.55f)
                1 -> Color(0xFFF5C542).copy(alpha = crowdAlpha * 0.45f)
                2 -> Color(0xFFF4F7F5).copy(alpha = crowdAlpha * 0.35f)
                else -> Color(0xFF38BDF8).copy(alpha = crowdAlpha * 0.40f)
            }
            drawCircle(dotColor, maxOf(2f, scale * 0.25f), Offset(cx, originY - pad * 0.98f + bounce))
            drawCircle(dotColor, maxOf(2f, scale * 0.25f), Offset(cx, originY + ph + pad * 0.85f - bounce))
        }

        // Mowed alternating emerald grass stripes
        val stripeCount = 12
        val stripeH = ph / stripeCount
        for (i in 0 until stripeCount) {
            drawRect(
                color = if (i % 2 == 0) Color(0xFF1D8C43) else Color(0xFF167436),
                topLeft = Offset(originX, originY + i * stripeH),
                size = Size(pw, stripeH + 0.5f),
            )
        }

        // Floodlight soft ambient pools from 4 stadium corners
        val lightPoolRadius = pw * 0.72f
        listOf(
            Offset(originX, originY),
            Offset(originX + pw, originY),
            Offset(originX, originY + ph),
            Offset(originX + pw, originY + ph),
        ).forEach { corner ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = corner,
                    radius = lightPoolRadius,
                ),
                radius = lightPoolRadius,
                center = corner,
            )
        }

        // Crisp white FIFA-standard pitch markings
        val lineW = maxOf(1.6f, scale * 0.16f)
        val lineColor = Color(0xFFF4F7F5).copy(alpha = 0.92f)

        // Outer touchlines
        drawRect(lineColor, Offset(originX, originY), Size(pw, ph), style = Stroke(lineW))
        // Halfway line
        drawLine(lineColor, Offset(originX, originY + ph / 2f), Offset(originX + pw, originY + ph / 2f), strokeWidth = lineW)
        // Center circle & spot
        drawCircle(lineColor, 9.15f * scale, Offset(originX + pw / 2f, originY + ph / 2f), style = Stroke(lineW))
        drawCircle(lineColor, maxOf(2.5f, scale * 0.35f), Offset(originX + pw / 2f, originY + ph / 2f))

        // Top & Bottom Penalty Boxes
        val boxW = 40.3f * scale
        val boxH = 16.5f * scale
        val sixW = 18.3f * scale
        val sixH = 5.5f * scale
        val boxLeft = originX + (pw - boxW) / 2f
        val sixLeft = originX + (pw - sixW) / 2f

        // Top box
        drawRect(lineColor, Offset(boxLeft, originY), Size(boxW, boxH), style = Stroke(lineW))
        drawRect(lineColor, Offset(sixLeft, originY), Size(sixW, sixH), style = Stroke(lineW))
        drawCircle(lineColor, maxOf(2f, scale * 0.28f), Offset(originX + pw / 2f, originY + 11f * scale))
        drawArc(
            color = lineColor,
            startAngle = 36f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = Offset(originX + pw / 2f - 9.15f * scale, originY + 11f * scale - 9.15f * scale),
            size = Size(18.3f * scale, 18.3f * scale),
            style = Stroke(lineW),
        )

        // Bottom box
        drawRect(lineColor, Offset(boxLeft, originY + ph - boxH), Size(boxW, boxH), style = Stroke(lineW))
        drawRect(lineColor, Offset(sixLeft, originY + ph - sixH), Size(sixW, sixH), style = Stroke(lineW))
        drawCircle(lineColor, maxOf(2f, scale * 0.28f), Offset(originX + pw / 2f, originY + ph - 11f * scale))
        drawArc(
            color = lineColor,
            startAngle = 216f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = Offset(originX + pw / 2f - 9.15f * scale, originY + ph - 11f * scale - 9.15f * scale),
            size = Size(18.3f * scale, 18.3f * scale),
            style = Stroke(lineW),
        )

        // Corner arcs & waving corner flags
        val cR = 1.6f * scale
        drawArc(lineColor, 0f, 90f, false, Offset(originX - cR, originY - cR), Size(cR * 2, cR * 2), style = Stroke(lineW))
        drawArc(lineColor, 90f, 90f, false, Offset(originX + pw - cR, originY - cR), Size(cR * 2, cR * 2), style = Stroke(lineW))
        drawArc(lineColor, 270f, 90f, false, Offset(originX - cR, originY + ph - cR), Size(cR * 2, cR * 2), style = Stroke(lineW))
        drawArc(lineColor, 180f, 90f, false, Offset(originX + pw - cR, originY + ph - cR), Size(cR * 2, cR * 2), style = Stroke(lineW))

        val flagWave = sin(timeSec * 5f) * scale * 0.25f
        listOf(
            Offset(originX, originY),
            Offset(originX + pw, originY),
            Offset(originX, originY + ph),
            Offset(originX + pw, originY + ph),
        ).forEach { c ->
            drawLine(Color(0xFFF5C542), c, Offset(c.x, c.y - scale * 1.1f), strokeWidth = 2f)
            val flag = Path().apply {
                moveTo(c.x, c.y - scale * 1.1f)
                lineTo(c.x + scale * 0.75f, c.y - scale * 0.9f + flagWave)
                lineTo(c.x, c.y - scale * 0.65f)
                close()
            }
            drawPath(flag, Color(0xFFEF4444))
        }

        // Goals with realistic 3D depth & rippling net mesh
        drawGoal(originX + GOAL_LEFT * scale, originY - GOAL_DEPTH * scale, GOAL_WIDTH * scale, GOAL_DEPTH * scale, isTop = true, ripple = netRippleTop, timeSec = timeSec)
        drawGoal(originX + GOAL_LEFT * scale, originY + ph, GOAL_WIDTH * scale, GOAL_DEPTH * scale, isTop = false, ripple = netRippleBottom, timeSec = timeSec)

        // Subtle celebratory emerald stadium pulse on goals
        if (celebrationFlash > 0f) {
            drawRect(
                color = Color(0xFF00D67D).copy(alpha = celebrationFlash * 0.14f),
                topLeft = Offset(originX, originY),
                size = Size(pw, ph),
            )
        }
    }

    private fun DrawScope.drawGoal(
        x: Float,
        y: Float,
        w: Float,
        d: Float,
        isTop: Boolean,
        ripple: Float,
        timeSec: Float,
    ) {
        val wave = if (ripple > 0.01f) sin(timeSec * 36f) * d * 0.35f * ripple else 0f
        // Interior dark net shadow
        drawRect(
            color = Color(0xFF082012).copy(alpha = 0.55f),
            topLeft = Offset(x, y + (if (isTop) wave else 0f)),
            size = Size(w, d),
        )
        // Net mesh lines
        val netColor = Color.White.copy(alpha = 0.42f + ripple * 0.35f)
        val cols = 10
        for (i in 0..cols) {
            val lx = x + w * (i / cols.toFloat())
            val bend = sin(i / cols.toFloat() * PI.toFloat()) * wave
            drawLine(netColor, Offset(lx, y + bend), Offset(lx, y + d + bend), strokeWidth = 1f)
        }
        val rows = 3
        for (j in 0..rows) {
            val ly = y + d * (j / rows.toFloat()) + wave * 0.4f
            drawLine(netColor, Offset(x, ly), Offset(x + w, ly), strokeWidth = 1f)
        }
        // Metallic white goal frame & corner posts
        val frameW = maxOf(2.8f, w * 0.036f)
        drawRect(Color(0xFFF8FAFC), Offset(x, y), Size(w, d), style = Stroke(width = frameW))
        // Goal line posts
        val postY = if (isTop) y + d else y
        drawCircle(Color.White, frameW * 0.85f, Offset(x, postY))
        drawCircle(Color.White, frameW * 0.85f, Offset(x + w, postY))
    }

    fun DrawScope.drawFootball(
        ball: SimBall,
        originX: Float,
        originY: Float,
        scale: Float,
    ) {
        // Motion trail on high-speed shots
        if (ball.trail.size > 1) {
            for (i in 1 until ball.trail.size) {
                val p0 = ball.trail[i - 1]
                val p1 = ball.trail[i]
                val alpha = (i.toFloat() / ball.trail.size) * 0.42f
                drawLine(
                    color = Color(0xFFF5C542).copy(alpha = alpha),
                    start = Offset(originX + p0.first * scale, originY + p0.second * scale),
                    end = Offset(originX + p1.first * scale, originY + p1.second * scale),
                    strokeWidth = maxOf(1.5f, scale * 0.72f * (i.toFloat() / ball.trail.size)),
                )
            }
        }

        val bx = originX + ball.x * scale
        val by = originY + ball.y * scale
        val liftPx = ball.z * scale * 0.92f
        val ballR = maxOf(4.2f, BALL_RADIUS * scale * (1f + ball.z * 0.075f))

        // Ground shadow offset by ball altitude z
        drawOval(
            color = Color.Black.copy(alpha = (0.46f - ball.z * 0.04f).coerceIn(0.15f, 0.46f)),
            topLeft = Offset(bx - ballR * 0.85f + liftPx * 0.35f, by - ballR * 0.35f + liftPx * 0.12f),
            size = Size(ballR * 1.9f, ballR * 1.05f),
        )

        val cy = by - liftPx
        // Ball sphere with 3D lighting
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFE5EAE7), Color(0xFF9FB0A8)),
                center = Offset(bx - ballR * 0.3f, cy - ballR * 0.3f),
                radius = ballR * 1.25f,
            ),
            radius = ballR,
            center = Offset(bx, cy),
        )

        // Rotating classic pentagon panel seams
        val ang = ball.rollAngle
        val px = bx + cos(ang) * ballR * 0.42f
        val py = cy + sin(ang) * ballR * 0.42f
        drawCircle(Color(0xFF111827), ballR * 0.34f, Offset(px, py))
        drawCircle(Color(0xFF111827), ballR * 0.20f, Offset(bx - cos(ang + 1.1f) * ballR * 0.56f, cy - sin(ang + 1.1f) * ballR * 0.56f))
        drawCircle(Color(0xFF111827), ballR * 0.20f, Offset(bx + cos(ang + 2.2f) * ballR * 0.56f, cy + sin(ang + 2.2f) * ballR * 0.56f))

        // Crisp dark outline
        drawCircle(Color(0xFF111827).copy(alpha = 0.72f), ballR, Offset(bx, cy), style = Stroke(width = 1.1f))
    }

    fun DrawScope.drawParticles(
        particles: List<MatchParticle>,
        originX: Float,
        originY: Float,
        scale: Float,
    ) {
        for (p in particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(p.colorHex).copy(alpha = alpha),
                radius = maxOf(1.5f, p.size * scale),
                center = Offset(originX + p.x * scale, originY + p.y * scale),
            )
        }
    }
}
