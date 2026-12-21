package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.ClubEntity
import com.example.data.local.PlayerEntity
import com.example.data.model.BadgeStyle
import com.example.data.model.HairStyle
import com.example.data.model.KitPattern
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClubBadge(
    club: ClubEntity,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    useAwayKit: Boolean = false,
) {
    val primary = Color(if (useAwayKit) club.awayKitPrimaryHex else club.homeKitPrimaryHex)
    val secondary = Color(if (useAwayKit) club.awayKitSecondaryHex else club.homeKitSecondaryHex)
    val style = BadgeStyle.entries.firstOrNull { it.name == club.badgeStyle } ?: BadgeStyle.SHIELD
    val pattern = KitPattern.entries.firstOrNull {
        it.name == if (useAwayKit) club.awayKitPattern else club.homeKitPattern
    } ?: KitPattern.SOLID
    val label = club.shortName.take(3).uppercase()

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.45f

        val outlinePath = when (style) {
            BadgeStyle.SHIELD -> Path().apply {
                moveTo(cx, h * 0.08f)
                lineTo(w * 0.88f, h * 0.16f)
                lineTo(w * 0.86f, h * 0.56f)
                quadraticTo(w * 0.82f, h * 0.82f, cx, h * 0.94f)
                quadraticTo(w * 0.18f, h * 0.82f, w * 0.14f, h * 0.56f)
                lineTo(w * 0.12f, h * 0.16f)
                close()
            }
            BadgeStyle.DIAMOND -> Path().apply {
                moveTo(cx, h * 0.06f)
                lineTo(w * 0.92f, cy)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.08f, cy)
                close()
            }
            BadgeStyle.HEXAGON -> Path().apply {
                for (i in 0 until 6) {
                    val ang = (-90 + i * 60) * PI / 180.0
                    val x = cx + (r * cos(ang)).toFloat()
                    val y = cy + (r * sin(ang)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            BadgeStyle.CREST_CROWN -> Path().apply {
                moveTo(w * 0.16f, h * 0.24f)
                lineTo(w * 0.28f, h * 0.12f)
                lineTo(cx, h * 0.21f)
                lineTo(w * 0.72f, h * 0.12f)
                lineTo(w * 0.84f, h * 0.24f)
                lineTo(w * 0.82f, h * 0.62f)
                quadraticTo(w * 0.76f, h * 0.84f, cx, h * 0.94f)
                quadraticTo(w * 0.24f, h * 0.84f, w * 0.18f, h * 0.62f)
                close()
            }
            BadgeStyle.CIRCLE_STAR -> Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
            }
            BadgeStyle.PENNANT -> Path().apply {
                moveTo(w * 0.16f, h * 0.10f)
                lineTo(w * 0.84f, h * 0.10f)
                lineTo(w * 0.84f, h * 0.62f)
                lineTo(cx, h * 0.94f)
                lineTo(w * 0.16f, h * 0.62f)
                close()
            }
        }

        // Fill base & kit pattern inside badge silhouette
        clipPath(outlinePath) {
            drawRect(color = primary)
            when (pattern) {
                KitPattern.STRIPES -> {
                    val stripeW = w / 5f
                    for (i in 0 until 5 step 2) {
                        drawRect(secondary.copy(alpha = 0.92f), Offset(i * stripeW, 0f), Size(stripeW, h))
                    }
                }
                KitPattern.HOOPS -> {
                    val stripeH = h / 5f
                    for (i in 1 until 5 step 2) {
                        drawRect(secondary.copy(alpha = 0.92f), Offset(0f, i * stripeH), Size(w, stripeH))
                    }
                }
                KitPattern.HALVES -> {
                    drawRect(secondary.copy(alpha = 0.92f), Offset(cx, 0f), Size(w / 2f, h))
                }
                KitPattern.SASH -> {
                    val sash = Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w * 0.78f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.24f)
                        lineTo(w * 0.24f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(sash, secondary.copy(alpha = 0.9f))
                }
                KitPattern.CHEVRON -> {
                    val chev = Path().apply {
                        moveTo(0f, h * 0.34f)
                        lineTo(cx, h * 0.56f)
                        lineTo(w, h * 0.34f)
                        lineTo(w, h * 0.54f)
                        lineTo(cx, h * 0.76f)
                        lineTo(0f, h * 0.54f)
                        close()
                    }
                    drawPath(chev, secondary.copy(alpha = 0.9f))
                }
                KitPattern.SOLID -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.22f))
                        )
                    )
                    drawRect(secondary.copy(alpha = 0.25f), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
                }
            }
            // Dark legibility band behind short code
            drawRect(
                color = Color(0xBB0A120F),
                topLeft = Offset(0f, h * 0.38f),
                size = Size(w, h * 0.28f),
            )
        }

        // Outer metallic border
        drawPath(
            path = outlinePath,
            color = Color(0xFFF5C542),
            style = Stroke(width = maxOf(1.6f, w * 0.06f)),
        )
        // Subtle inner shine
        drawPath(
            path = outlinePath,
            color = Color.White.copy(alpha = 0.28f),
            style = Stroke(width = maxOf(0.8f, w * 0.025f)),
        )

        // Club monogram
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = w * 0.28f
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            letterSpacing = 0.04f
        }
        drawContext.canvas.nativeCanvas.drawText(label, cx, h * 0.60f, paint)
    }
}

@Composable
fun KitPreview(
    primaryHex: Long,
    secondaryHex: Long,
    shortsHex: Long,
    socksHex: Long,
    patternName: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val primary = Color(primaryHex)
    val secondary = Color(secondaryHex)
    val shorts = Color(shortsHex)
    val socks = Color(socksHex)
    val pattern = KitPattern.entries.firstOrNull { it.name == patternName } ?: KitPattern.SOLID

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        // Jersey silhouette path
        val jersey = Path().apply {
            moveTo(w * 0.34f, h * 0.08f)
            lineTo(w * 0.66f, h * 0.08f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.78f, h * 0.39f)
            lineTo(w * 0.70f, h * 0.33f)
            lineTo(w * 0.70f, h * 0.59f)
            lineTo(w * 0.30f, h * 0.59f)
            lineTo(w * 0.30f, h * 0.33f)
            lineTo(w * 0.22f, h * 0.39f)
            lineTo(w * 0.12f, h * 0.24f)
            close()
        }

        clipPath(jersey) {
            drawRect(primary)
            when (pattern) {
                KitPattern.STRIPES -> {
                    for (i in 0..4 step 2) {
                        drawRect(secondary, Offset(w * (0.20f + i * 0.12f), 0f), Size(w * 0.07f, h * 0.65f))
                    }
                }
                KitPattern.HOOPS -> {
                    drawRect(secondary, Offset(0f, h * 0.22f), Size(w, h * 0.08f))
                    drawRect(secondary, Offset(0f, h * 0.40f), Size(w, h * 0.08f))
                }
                KitPattern.HALVES -> {
                    drawRect(secondary, Offset(cx, 0f), Size(w * 0.5f, h * 0.65f))
                }
                KitPattern.SASH -> {
                    val sash = Path().apply {
                        moveTo(w * 0.22f, h * 0.60f)
                        lineTo(w * 0.70f, h * 0.06f)
                        lineTo(w * 0.82f, h * 0.12f)
                        lineTo(w * 0.34f, h * 0.62f)
                        close()
                    }
                    drawPath(sash, secondary)
                }
                KitPattern.CHEVRON -> {
                    val c = Path().apply {
                        moveTo(w * 0.22f, h * 0.28f)
                        lineTo(cx, h * 0.40f)
                        lineTo(w * 0.78f, h * 0.28f)
                        lineTo(w * 0.78f, h * 0.36f)
                        lineTo(cx, h * 0.48f)
                        lineTo(w * 0.22f, h * 0.36f)
                        close()
                    }
                    drawPath(c, secondary)
                }
                KitPattern.SOLID -> Unit
            }
        }
        drawPath(jersey, Color.White.copy(alpha = 0.28f), style = Stroke(1.3f))
        // Collar
        drawArc(
            color = secondary,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.04f),
            size = Size(w * 0.20f, h * 0.11f),
            style = Stroke(2.2f),
        )

        // Shorts
        val shortsPath = Path().apply {
            moveTo(w * 0.31f, h * 0.61f)
            lineTo(w * 0.69f, h * 0.61f)
            lineTo(w * 0.73f, h * 0.80f)
            lineTo(w * 0.54f, h * 0.80f)
            lineTo(cx, h * 0.70f)
            lineTo(w * 0.46f, h * 0.80f)
            lineTo(w * 0.27f, h * 0.80f)
            close()
        }
        drawPath(shortsPath, shorts)
        drawPath(shortsPath, Color.White.copy(alpha = 0.22f), style = Stroke(1.1f))

        // Socks
        drawRoundRect(socks, Offset(w * 0.33f, h * 0.83f), Size(w * 0.11f, h * 0.14f), CornerRadius(4f, 4f))
        drawRoundRect(socks, Offset(w * 0.56f, h * 0.83f), Size(w * 0.11f, h * 0.14f), CornerRadius(4f, 4f))
    }
}

@Composable
fun PlayerPortraitAvatar(
    player: PlayerEntity,
    club: ClubEntity?,
    useAwayKit: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val skin = Color(player.skinToneHex)
    val hair = Color(player.hairColorHex)
    val hairStyle = HairStyle.entries.firstOrNull { it.name == player.hairStyle } ?: HairStyle.SHORT_FADE
    val kitPrimary = club?.let { Color(if (useAwayKit) it.awayKitPrimaryHex else it.homeKitPrimaryHex) }
        ?: Color(0xFF00D67D)
    val kitSecondary = club?.let { Color(if (useAwayKit) it.awayKitSecondaryHex else it.homeKitSecondaryHex) }
        ?: Color(0xFFF5C542)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        // Background disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF233830), Color(0xFF0D1713)),
                center = Offset(cx, h * 0.35f),
                radius = w * 0.65f,
            )
        )

        val clip = Path().apply { addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w, h)) }
        clipPath(clip) {
            // Shoulders / realistic kit bust
            val shoulders = Path().apply {
                moveTo(w * 0.10f, h)
                quadraticTo(w * 0.12f, h * 0.68f, cx, h * 0.68f)
                quadraticTo(w * 0.88f, h * 0.68f, w * 0.90f, h)
                close()
            }
            drawPath(shoulders, if (player.position == "GK") Color(0xFFF59E0B) else kitPrimary)
            // V-collar stripe
            drawPath(
                Path().apply {
                    moveTo(cx - w * 0.10f, h * 0.68f)
                    lineTo(cx, h * 0.80f)
                    lineTo(cx + w * 0.10f, h * 0.68f)
                },
                color = kitSecondary,
                style = Stroke(width = w * 0.045f),
            )

            // Neck
            drawRoundRect(
                color = skin.copy(alpha = 0.9f),
                topLeft = Offset(cx - w * 0.10f, h * 0.54f),
                size = Size(w * 0.20f, h * 0.19f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            )
            // Subtle neck shadow
            drawRect(Color.Black.copy(alpha = 0.16f), Offset(cx - w * 0.10f, h * 0.54f), Size(w * 0.20f, h * 0.06f))

            // Ears
            drawCircle(skin, w * 0.055f, Offset(cx - w * 0.20f, h * 0.42f))
            drawCircle(skin, w * 0.055f, Offset(cx + w * 0.20f, h * 0.42f))

            // Head shape (human oval jawline)
            drawOval(
                color = skin,
                topLeft = Offset(cx - w * 0.19f, h * 0.20f),
                size = Size(w * 0.38f, h * 0.42f),
            )

            // Eyes & brows
            drawCircle(Color(0xFF1A1412), w * 0.025f, Offset(cx - w * 0.075f, h * 0.40f))
            drawCircle(Color(0xFF1A1412), w * 0.025f, Offset(cx + w * 0.075f, h * 0.40f))
            drawLine(hair, Offset(cx - w * 0.12f, h * 0.355f), Offset(cx - w * 0.03f, h * 0.36f), strokeWidth = w * 0.022f)
            drawLine(hair, Offset(cx + w * 0.03f, h * 0.36f), Offset(cx + w * 0.12f, h * 0.355f), strokeWidth = w * 0.022f)
            // Nose & mouth subtle lines
            drawLine(Color.Black.copy(alpha = 0.2f), Offset(cx, h * 0.41f), Offset(cx - w * 0.01f, h * 0.475f), strokeWidth = w * 0.015f)
            drawLine(Color(0xFF6B3E2E).copy(alpha = 0.65f), Offset(cx - w * 0.06f, h * 0.525f), Offset(cx + w * 0.06f, h * 0.525f), strokeWidth = w * 0.018f)

            // Distinct Hairstyle
            when (hairStyle) {
                HairStyle.SHORT_FADE -> {
                    drawArc(hair, 180f, 180f, true, Offset(cx - w * 0.20f, h * 0.16f), Size(w * 0.40f, h * 0.28f))
                }
                HairStyle.CURLY_AFRO -> {
                    drawCircle(hair, w * 0.15f, Offset(cx, h * 0.21f))
                    drawCircle(hair, w * 0.11f, Offset(cx - w * 0.13f, h * 0.26f))
                    drawCircle(hair, w * 0.11f, Offset(cx + w * 0.13f, h * 0.26f))
                }
                HairStyle.BUZZ_CUT -> {
                    drawArc(hair.copy(alpha = 0.65f), 185f, 170f, true, Offset(cx - w * 0.19f, h * 0.19f), Size(w * 0.38f, h * 0.22f))
                }
                HairStyle.SWEPT_QUIFF -> {
                    val quiff = Path().apply {
                        moveTo(cx - w * 0.20f, h * 0.33f)
                        quadraticTo(cx - w * 0.16f, h * 0.09f, cx + w * 0.14f, h * 0.14f)
                        quadraticTo(cx + w * 0.26f, h * 0.22f, cx + w * 0.20f, h * 0.34f)
                        close()
                    }
                    drawPath(quiff, hair)
                }
                HairStyle.BRAIDS -> {
                    drawArc(hair, 180f, 180f, true, Offset(cx - w * 0.20f, h * 0.17f), Size(w * 0.40f, h * 0.28f))
                    for (dx in listOf(-0.20f, -0.15f, 0.15f, 0.20f)) {
                        drawLine(hair, Offset(cx + w * dx, h * 0.30f), Offset(cx + w * dx, h * 0.56f), strokeWidth = w * 0.042f)
                    }
                }
                HairStyle.SIDE_PART -> {
                    drawArc(hair, 175f, 190f, true, Offset(cx - w * 0.21f, h * 0.15f), Size(w * 0.42f, h * 0.30f))
                    drawLine(skin.copy(alpha = 0.6f), Offset(cx - w * 0.08f, h * 0.18f), Offset(cx - w * 0.11f, h * 0.28f), strokeWidth = w * 0.018f)
                }
                HairStyle.LONG_TIED -> {
                    drawArc(hair, 170f, 200f, true, Offset(cx - w * 0.21f, h * 0.15f), Size(w * 0.42f, h * 0.32f))
                    drawCircle(hair, w * 0.09f, Offset(cx, h * 0.15f))
                }
                HairStyle.BALD -> {
                    drawOval(Color.White.copy(alpha = 0.18f), Offset(cx - w * 0.08f, h * 0.22f), Size(w * 0.12f, h * 0.08f))
                }
            }
        }
        drawCircle(Color(0xFF00D67D).copy(alpha = 0.45f), radius = w * 0.485f, style = Stroke(width = 1.6f))
    }
}
