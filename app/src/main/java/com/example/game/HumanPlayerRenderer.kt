package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.local.ClubEntity
import com.example.data.model.HairStyle
import com.example.data.model.KitPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object HumanPlayerRenderer {

    /**
     * Draws a realistic articulated human football player in broadcast 3/4 top-down view
     * with anatomical limbs, kit patterns, socks, boots, faces, 8 hairstyles, shadows,
     * and dynamic animations (run, sprint, kick, slide tackle, GK dive/catch, jump, celebrate).
     */
    fun DrawScope.drawHumanPlayer(
        player: SimPlayer,
        club: ClubEntity,
        useAwayKit: Boolean,
        screenX: Float,
        screenY: Float,
        scale: Float, // pixels per meter
        showNameLabel: Boolean,
        timeSec: Float,
    ) {
        val s = scale * player.heightScale
        val skin = Color(player.skinToneHex)
        val hair = Color(player.hairColorHex)
        val boot = Color(player.bootColorHex)

        val isGk = player.position == "GK"
        val jerseyPrimary = if (isGk) {
            if (player.isHome) Color(0xFFF59E0B) else Color(0xFF8B5CF6)
        } else {
            Color(if (useAwayKit) club.awayKitPrimaryHex else club.homeKitPrimaryHex)
        }
        val jerseySecondary = if (isGk) {
            Color(0xFF111827)
        } else {
            Color(if (useAwayKit) club.awayKitSecondaryHex else club.homeKitSecondaryHex)
        }
        val shortsColor = if (isGk) {
            Color(0xFF111827)
        } else {
            Color(if (useAwayKit) club.awayKitShortsHex else club.homeKitShortsHex)
        }
        val socksColor = if (isGk) {
            if (player.isHome) Color(0xFFF59E0B) else Color(0xFF8B5CF6)
        } else {
            Color(if (useAwayKit) club.awayKitSocksHex else club.homeKitSocksHex)
        }
        val kitPattern = if (isGk) KitPattern.SOLID else {
            KitPattern.entries.firstOrNull {
                it.name == if (useAwayKit) club.awayKitPattern else club.homeKitPattern
            } ?: KitPattern.SOLID
        }

        // Active controlled player tactical ring & stamina arc
        if (player.isUserControlled) {
            val pulse = 0.92f + 0.08f * sin(timeSec * 7f)
            val ringR = s * 1.95f * pulse
            drawCircle(
                color = Color(0xFF00D67D).copy(alpha = 0.22f),
                radius = ringR,
                center = Offset(screenX, screenY + s * 0.15f),
            )
            drawCircle(
                color = Color(0xFF00D67D),
                radius = ringR,
                center = Offset(screenX, screenY + s * 0.15f),
                style = Stroke(width = maxOf(1.6f, s * 0.16f)),
            )
            // Stamina arc around active player
            drawArc(
                color = if (player.stamina > 0.35f) Color(0xFFF5C542) else Color(0xFFEF4444),
                startAngle = 115f,
                sweepAngle = -230f * player.stamina.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(screenX - ringR * 1.18f, screenY + s * 0.15f - ringR * 1.18f),
                size = Size(ringR * 2.36f, ringR * 2.36f),
                style = Stroke(width = maxOf(1.4f, s * 0.13f), cap = StrokeCap.Round),
            )
            // Directional arrow chevron indicating facing
            val arrowDist = ringR + s * 0.55f
            val ax = screenX + cos(player.facingAngle) * arrowDist
            val ay = screenY + s * 0.15f + sin(player.facingAngle) * arrowDist
            val perpX = -sin(player.facingAngle)
            val perpY = cos(player.facingAngle)
            val chev = Path().apply {
                moveTo(ax, ay)
                lineTo(ax - cos(player.facingAngle) * s * 0.48f + perpX * s * 0.34f, ay - sin(player.facingAngle) * s * 0.48f + perpY * s * 0.34f)
                lineTo(ax - cos(player.facingAngle) * s * 0.48f - perpX * s * 0.34f, ay - sin(player.facingAngle) * s * 0.48f - perpY * s * 0.34f)
                close()
            }
            drawPath(chev, Color(0xFF00D67D))
        }

        // Dynamic elevation offset (jumping / GK dive)
        val elevPx = player.z * s * 0.95f
        val shadowScale = (1f - player.z * 0.12f).coerceIn(0.55f, 1f)

        // Realistic grounded contact shadow (sun/floodlight cast down-right)
        val isStretched = player.animState == PlayerAnimState.TACKLE || player.animState == PlayerAnimState.GK_DIVE
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.42f * shadowScale), Color.Transparent),
                center = Offset(screenX + s * 0.25f + elevPx * 0.35f, screenY + s * 0.48f),
                radius = if (isStretched) s * 2.15f else s * 1.45f,
            ),
            topLeft = Offset(
                screenX - (if (isStretched) s * 2.0f else s * 1.15f) + elevPx * 0.3f,
                screenY - s * 0.25f,
            ),
            size = Size(if (isStretched) s * 4.2f else s * 2.5f, if (isStretched) s * 1.35f else s * 1.4f),
        )

        // Draw animated articulated human body rotated to face direction (or upright 3/4 tilted cleanly)
        val speed = hypot(player.vx, player.vy)
        val moving = speed > 0.4f
        val stride = sin(player.stridePhase)
        val strideAbs = abs(stride)
        val facingDeg = (player.facingAngle * 180f / PI.toFloat()) + 90f

        when (player.animState) {
            PlayerAnimState.GK_DIVE -> {
                val diveAngle = if (player.diveDir >= 0f) 76f else -76f
                withTransform({
                    translate(screenX, screenY - elevPx)
                    rotate(diveAngle, Offset.Zero)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = true,
                        leftLegSwing = -0.35f,
                        rightLegSwing = 0.25f,
                        leftArmRaise = 1.15f,
                        rightArmRaise = 1.15f,
                        torsoLean = 0.1f,
                        bodyNumber = player.number,
                        isCelebrating = false,
                        isTackle = false,
                    )
                }
            }
            PlayerAnimState.TACKLE -> {
                withTransform({
                    translate(screenX, screenY)
                    rotate(facingDeg, Offset.Zero)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = isGk,
                        leftLegSwing = -1.2f, // extended leading tackling leg
                        rightLegSwing = 0.7f, // tucked trailing leg
                        leftArmRaise = -0.6f,
                        rightArmRaise = 0.8f,
                        torsoLean = 0.25f,
                        bodyNumber = player.number,
                        isCelebrating = false,
                        isTackle = true,
                    )
                }
            }
            PlayerAnimState.CELEBRATE -> {
                val bounce = abs(sin(timeSec * 9f)) * s * 0.55f
                withTransform({
                    translate(screenX, screenY - bounce)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = isGk,
                        leftLegSwing = sin(timeSec * 12f) * 0.35f,
                        rightLegSwing = -sin(timeSec * 12f) * 0.35f,
                        leftArmRaise = 1.25f + sin(timeSec * 10f) * 0.15f,
                        rightArmRaise = 1.25f - sin(timeSec * 10f) * 0.15f,
                        torsoLean = -0.05f,
                        bodyNumber = player.number,
                        isCelebrating = true,
                        isTackle = false,
                    )
                }
            }
            PlayerAnimState.KICK_SHOOT, PlayerAnimState.KICK_PASS -> {
                val isPower = player.animState == PlayerAnimState.KICK_SHOOT
                val kickProgress = (1f - (player.animTimer / (if (isPower) 0.28f else 0.18f))).coerceIn(0f, 1f)
                val kickSwing = sin(kickProgress * PI.toFloat()) * (if (isPower) 1.45f else 0.9f)
                withTransform({
                    translate(screenX, screenY - elevPx)
                    rotate(facingDeg * 0.15f, Offset.Zero)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = isGk,
                        leftLegSwing = 0.25f,
                        rightLegSwing = -kickSwing,
                        leftArmRaise = 0.65f,
                        rightArmRaise = -0.45f,
                        torsoLean = if (isPower) 0.18f else 0.08f,
                        bodyNumber = player.number,
                        isCelebrating = false,
                        isTackle = false,
                    )
                }
            }
            PlayerAnimState.GK_CATCH -> {
                withTransform({
                    translate(screenX, screenY - elevPx)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = true,
                        leftLegSwing = -0.15f,
                        rightLegSwing = 0.15f,
                        leftArmRaise = 0.95f,
                        rightArmRaise = 0.95f,
                        torsoLean = 0f,
                        bodyNumber = player.number,
                        isCelebrating = false,
                        isTackle = false,
                    )
                }
            }
            else -> {
                val sprintBoost = if (player.animState == PlayerAnimState.SPRINT) 1.25f else 0.85f
                val legSwing = if (moving) stride * sprintBoost else 0f
                val armSwing = if (moving) -stride * 0.85f * sprintBoost else 0.08f
                val bob = if (moving) strideAbs * s * 0.16f else sin(timeSec * 3f + player.number) * s * 0.04f
                // Subtle torso tilt toward horizontal movement velocity
                val leanX = (player.vx / 14f).coerceIn(-1f, 1f) * 9f

                withTransform({
                    translate(screenX, screenY - elevPx - bob)
                    rotate(leanX, Offset.Zero)
                }) {
                    drawArticulatedBody(
                        s = s,
                        skin = skin,
                        hair = hair,
                        hairStyle = player.hairStyle,
                        boot = boot,
                        jerseyPrimary = jerseyPrimary,
                        jerseySecondary = jerseySecondary,
                        shortsColor = shortsColor,
                        socksColor = socksColor,
                        pattern = kitPattern,
                        isGk = isGk,
                        leftLegSwing = legSwing,
                        rightLegSwing = -legSwing,
                        leftArmRaise = armSwing,
                        rightArmRaise = -armSwing,
                        torsoLean = if (player.animState == PlayerAnimState.SPRINT) 0.12f else 0f,
                        bodyNumber = player.number,
                        isCelebrating = false,
                        isTackle = false,
                    )
                }
            }
        }

        // Yellow card micro-indicator if booked
        if (player.yellowCards > 0) {
            drawRoundRect(
                color = Color(0xFFFACC15),
                topLeft = Offset(screenX + s * 0.95f, screenY - s * 2.55f),
                size = Size(s * 0.42f, s * 0.58f),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }

        // Compact broadcast nameplate below feet for controlled player or nearby ball carrier
        if (showNameLabel && (player.isUserControlled || player.animState == PlayerAnimState.CELEBRATE)) {
            val tag = "${player.surname} ${player.number}"
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = maxOf(16f, s * 0.72f)
                color = android.graphics.Color.WHITE
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            }
            val tw = paint.measureText(tag)
            val py = screenY + s * 1.95f
            drawRoundRect(
                color = Color(0xCC0A120F),
                topLeft = Offset(screenX - tw / 2f - 8f, py - paint.textSize * 0.9f),
                size = Size(tw + 16f, paint.textSize * 1.25f),
                cornerRadius = CornerRadius(8f, 8f),
            )
            drawContext.canvas.nativeCanvas.drawText(tag, screenX, py + 2f, paint)
        }
    }

    private fun DrawScope.drawArticulatedBody(
        s: Float,
        skin: Color,
        hair: Color,
        hairStyle: HairStyle,
        boot: Color,
        jerseyPrimary: Color,
        jerseySecondary: Color,
        shortsColor: Color,
        socksColor: Color,
        pattern: KitPattern,
        isGk: Boolean,
        leftLegSwing: Float,
        rightLegSwing: Float,
        leftArmRaise: Float,
        rightArmRaise: Float,
        torsoLean: Float,
        bodyNumber: Int,
        isCelebrating: Boolean,
        isTackle: Boolean,
    ) {
        val hipY = -s * 0.65f
        val shoulderY = -s * 1.78f - torsoLean * s * 0.4f
        val headY = -s * 2.38f - torsoLean * s * 0.5f

        // --- LEGS (thigh + calf + team socks + detailed boots with cleats) ---
        fun drawLeg(side: Float, swing: Float) {
            val hipX = side * s * 0.34f
            val footOffsetY = if (isTackle) swing * s * 1.2f else swing * s * 0.72f
            val footX = hipX + (if (isTackle) side * s * 0.25f else side * s * 0.08f)
            val kneeY = hipY + (s * 0.52f + footOffsetY * 0.45f)
            val kneeX = (hipX + footX) * 0.5f
            val ankleY = hipY + s * 1.18f + footOffsetY

            // Shorts leg / thigh
            drawLine(shortsColor, Offset(hipX, hipY), Offset(kneeX, kneeY - s * 0.05f), strokeWidth = s * 0.46f, cap = StrokeCap.Round)
            // Exposed knee skin
            drawLine(skin, Offset(kneeX, kneeY - s * 0.08f), Offset(kneeX, kneeY + s * 0.14f), strokeWidth = s * 0.32f, cap = StrokeCap.Round)
            // Team sock
            drawLine(socksColor, Offset(kneeX, kneeY + s * 0.10f), Offset(footX, ankleY), strokeWidth = s * 0.31f, cap = StrokeCap.Round)
            // Sock top accent stripe
            drawLine(jerseySecondary, Offset(kneeX - s * 0.13f, kneeY + s * 0.18f), Offset(kneeX + s * 0.13f, kneeY + s * 0.18f), strokeWidth = maxOf(1.2f, s * 0.09f))
            // Realistic football boot
            drawOval(
                color = boot,
                topLeft = Offset(footX - s * 0.21f, ankleY - s * 0.10f),
                size = Size(s * 0.42f, s * 0.28f),
            )
            // Boot sole highlight
            drawLine(Color.White.copy(alpha = 0.75f), Offset(footX - s * 0.12f, ankleY + s * 0.12f), Offset(footX + s * 0.12f, ankleY + s * 0.12f), strokeWidth = maxOf(0.9f, s * 0.06f))
        }

        // Draw rear leg first for natural overlap
        if (leftLegSwing < rightLegSwing) {
            drawLeg(-1f, leftLegSwing)
            drawLeg(1f, rightLegSwing)
        } else {
            drawLeg(1f, rightLegSwing)
            drawLeg(-1f, leftLegSwing)
        }

        // --- ATHLETIC SHORTS ---
        drawRoundRect(
            color = shortsColor,
            topLeft = Offset(-s * 0.62f, hipY - s * 0.16f),
            size = Size(s * 1.24f, s * 0.62f),
            cornerRadius = CornerRadius(s * 0.18f, s * 0.18f),
        )
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.16f),
            topLeft = Offset(-s * 0.62f, hipY - s * 0.16f),
            size = Size(s * 1.24f, s * 0.62f),
            cornerRadius = CornerRadius(s * 0.18f, s * 0.18f),
            style = Stroke(width = maxOf(1f, s * 0.06f)),
        )

        // --- ARMS & HANDS / GK GLOVES ---
        fun drawArm(side: Float, raise: Float) {
            val shX = side * s * 0.66f
            val shY = shoulderY + s * 0.20f
            val handX = side * (s * 0.92f + (if (isCelebrating) s * 0.22f else 0f))
            val handY = shY + s * 0.85f - raise * s * 1.05f
            val elbowX = (shX + handX) * 0.5f + side * s * 0.12f
            val elbowY = (shY + handY) * 0.5f + s * 0.08f

            // Jersey short sleeve
            drawLine(jerseyPrimary, Offset(shX, shY), Offset((shX + elbowX) * 0.55f, (shY + elbowY) * 0.55f), strokeWidth = s * 0.36f, cap = StrokeCap.Round)
            // Forearm (skin tone)
            drawLine(skin, Offset((shX + elbowX) * 0.55f, (shY + elbowY) * 0.55f), Offset(elbowX, elbowY), strokeWidth = s * 0.24f, cap = StrokeCap.Round)
            drawLine(skin, Offset(elbowX, elbowY), Offset(handX, handY), strokeWidth = s * 0.21f, cap = StrokeCap.Round)
            // Hand / Padded GK Glove
            drawCircle(
                color = if (isGk) Color(0xFFF8FAFC) else skin,
                radius = if (isGk) s * 0.24f else s * 0.15f,
                center = Offset(handX, handY),
            )
            if (isGk) {
                drawCircle(Color(0xFF00D67D), radius = s * 0.24f, center = Offset(handX, handY), style = Stroke(maxOf(1.2f, s * 0.08f)))
            }
        }

        drawArm(-1f, leftArmRaise)
        drawArm(1f, rightArmRaise)

        // --- ATHLETIC TORSO / FOOTBALL JERSEY WITH CLUB PATTERN ---
        val torsoPath = Path().apply {
            moveTo(-s * 0.72f, shoulderY + s * 0.08f)
            quadraticTo(0f, shoulderY - s * 0.12f, s * 0.72f, shoulderY + s * 0.08f)
            lineTo(s * 0.60f, hipY + s * 0.05f)
            lineTo(-s * 0.60f, hipY + s * 0.05f)
            close()
        }
        clipPath(torsoPath) {
            drawRect(jerseyPrimary, Offset(-s, shoulderY - s * 0.2f), Size(s * 2f, s * 1.6f))
            when (pattern) {
                KitPattern.STRIPES -> {
                    for (x in listOf(-0.46f, -0.08f, 0.30f)) {
                        drawRect(jerseySecondary, Offset(x * s, shoulderY - s * 0.2f), Size(s * 0.18f, s * 1.5f))
                    }
                }
                KitPattern.HOOPS -> {
                    drawRect(jerseySecondary, Offset(-s, shoulderY + s * 0.28f), Size(s * 2f, s * 0.22f))
                    drawRect(jerseySecondary, Offset(-s, shoulderY + s * 0.72f), Size(s * 2f, s * 0.22f))
                }
                KitPattern.HALVES -> {
                    drawRect(jerseySecondary, Offset(0f, shoulderY - s * 0.2f), Size(s, s * 1.6f))
                }
                KitPattern.SASH -> {
                    drawLine(jerseySecondary, Offset(-s * 0.75f, hipY), Offset(s * 0.75f, shoulderY), strokeWidth = s * 0.28f)
                }
                KitPattern.CHEVRON -> {
                    val cv = Path().apply {
                        moveTo(-s * 0.75f, shoulderY + s * 0.34f)
                        lineTo(0f, shoulderY + s * 0.68f)
                        lineTo(s * 0.75f, shoulderY + s * 0.34f)
                        lineTo(s * 0.75f, shoulderY + s * 0.56f)
                        lineTo(0f, shoulderY + s * 0.90f)
                        lineTo(-s * 0.75f, shoulderY + s * 0.56f)
                        close()
                    }
                    drawPath(cv, jerseySecondary)
                }
                KitPattern.SOLID -> Unit
            }
            // Subtle torso cylindrical shading for 3D human form
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.22f)),
                    startX = -s * 0.72f,
                    endX = s * 0.72f,
                ),
                topLeft = Offset(-s * 0.75f, shoulderY - s * 0.2f),
                size = Size(s * 1.5f, s * 1.6f),
            )
        }
        drawPath(torsoPath, Color.Black.copy(alpha = 0.25f), style = Stroke(maxOf(1f, s * 0.055f)))

        // Collar trim
        drawArc(
            color = jerseySecondary,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(-s * 0.26f, shoulderY - s * 0.06f),
            size = Size(s * 0.52f, s * 0.24f),
            style = Stroke(maxOf(1.2f, s * 0.09f)),
        )

        // Jersey back number
        val numLum = (jerseyPrimary.red * 0.299f + jerseyPrimary.green * 0.587f + jerseyPrimary.blue * 0.114f)
        val numColor = if (numLum > 0.65f) android.graphics.Color.rgb(18, 24, 22) else android.graphics.Color.WHITE
        val numPaint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = numColor
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = maxOf(10f, s * 0.62f)
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
        }
        drawContext.canvas.nativeCanvas.drawText(bodyNumber.toString(), 0f, shoulderY + s * 0.80f, numPaint)

        // --- NECK & HEAD ---
        drawRect(skin, Offset(-s * 0.18f, shoulderY - s * 0.20f), Size(s * 0.36f, s * 0.30f))
        // Ears
        drawCircle(skin, s * 0.11f, Offset(-s * 0.44f, headY + s * 0.04f))
        drawCircle(skin, s * 0.11f, Offset(s * 0.44f, headY + s * 0.04f))
        // Head oval
        drawOval(
            color = skin,
            topLeft = Offset(-s * 0.42f, headY - s * 0.48f),
            size = Size(s * 0.84f, s * 0.96f),
        )
        // Subtle face features (eyes + brow line)
        drawCircle(Color(0xFF1A1412), s * 0.055f, Offset(-s * 0.15f, headY + s * 0.04f))
        drawCircle(Color(0xFF1A1412), s * 0.055f, Offset(s * 0.15f, headY + s * 0.04f))
        drawLine(Color(0xFF5A3324).copy(alpha = 0.55f), Offset(-s * 0.11f, headY + s * 0.27f), Offset(s * 0.11f, headY + s * 0.27f), strokeWidth = maxOf(1f, s * 0.05f))

        // --- 8 DISTINCT HAIRSTYLES ---
        when (hairStyle) {
            HairStyle.SHORT_FADE -> {
                drawArc(hair, 180f, 180f, true, Offset(-s * 0.44f, headY - s * 0.54f), Size(s * 0.88f, s * 0.68f))
            }
            HairStyle.CURLY_AFRO -> {
                drawCircle(hair, s * 0.36f, Offset(0f, headY - s * 0.42f))
                drawCircle(hair, s * 0.24f, Offset(-s * 0.28f, headY - s * 0.26f))
                drawCircle(hair, s * 0.24f, Offset(s * 0.28f, headY - s * 0.26f))
            }
            HairStyle.BUZZ_CUT -> {
                drawArc(hair.copy(alpha = 0.72f), 180f, 180f, true, Offset(-s * 0.42f, headY - s * 0.50f), Size(s * 0.84f, s * 0.54f))
            }
            HairStyle.SWEPT_QUIFF -> {
                val q = Path().apply {
                    moveTo(-s * 0.44f, headY - s * 0.16f)
                    quadraticTo(-s * 0.34f, headY - s * 0.76f, s * 0.28f, headY - s * 0.66f)
                    quadraticTo(s * 0.54f, headY - s * 0.46f, s * 0.44f, headY - s * 0.14f)
                    close()
                }
                drawPath(q, hair)
            }
            HairStyle.BRAIDS -> {
                drawArc(hair, 180f, 180f, true, Offset(-s * 0.44f, headY - s * 0.52f), Size(s * 0.88f, s * 0.66f))
                drawLine(hair, Offset(-s * 0.42f, headY - s * 0.20f), Offset(-s * 0.46f, headY + s * 0.34f), strokeWidth = s * 0.12f, cap = StrokeCap.Round)
                drawLine(hair, Offset(s * 0.42f, headY - s * 0.20f), Offset(s * 0.46f, headY + s * 0.34f), strokeWidth = s * 0.12f, cap = StrokeCap.Round)
            }
            HairStyle.SIDE_PART -> {
                drawArc(hair, 175f, 190f, true, Offset(-s * 0.46f, headY - s * 0.55f), Size(s * 0.92f, s * 0.70f))
                drawLine(skin.copy(alpha = 0.5f), Offset(-s * 0.16f, headY - s * 0.48f), Offset(-s * 0.22f, headY - s * 0.28f), strokeWidth = maxOf(1f, s * 0.05f))
            }
            HairStyle.LONG_TIED -> {
                drawArc(hair, 175f, 190f, true, Offset(-s * 0.46f, headY - s * 0.54f), Size(s * 0.92f, s * 0.70f))
                drawCircle(hair, s * 0.20f, Offset(0f, headY - s * 0.58f))
            }
            HairStyle.BALD -> {
                drawOval(Color.White.copy(alpha = 0.24f), Offset(-s * 0.18f, headY - s * 0.40f), Size(s * 0.26f, s * 0.18f))
            }
        }
    }
}
