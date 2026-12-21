package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameSettings
import com.example.data.model.MatchResultData
import com.example.game.FootballMatchEngine
import com.example.game.HumanPlayerRenderer.drawHumanPlayer
import com.example.game.MatchHudSnapshot
import com.example.game.MatchLaunchConfig
import com.example.game.MatchPhase
import com.example.game.MatchSoundEngine
import com.example.game.PITCH_H
import com.example.game.PITCH_W
import com.example.game.PitchRenderer.drawFootball
import com.example.game.PitchRenderer.drawParticles
import com.example.game.PitchRenderer.drawStadiumPitch
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.StadiumBorder
import com.example.ui.theme.StadiumSurface
import com.example.ui.theme.TrophyGold
import kotlin.math.hypot
import kotlin.math.min

@Composable
fun LiveMatchScreen(
    config: MatchLaunchConfig,
    settings: GameSettings,
    onMatchFinished: (MatchResultData) -> Unit,
    onQuit: () -> Unit,
) {
    val context = LocalContext.current
    val soundEngine = remember { MatchSoundEngine(context) }
    var useAwayHomeKit by remember { mutableStateOf(config.useAwayKitForHome) }
    var matchSeed by remember { mutableStateOf(0) }

    val engine = remember(config, matchSeed) {
        FootballMatchEngine(
            config = config,
            difficulty = settings.difficulty,
            duration = settings.matchDuration,
            autoSwitch = settings.autoSwitch,
            soundEnabled = settings.soundEnabled,
            hapticsEnabled = settings.hapticsEnabled,
            soundEngine = soundEngine,
        )
    }

    var hud by remember { mutableStateOf(engine.buildSnapshot()) }
    var resultDispatched by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { soundEngine.release() }
    }

    BackHandler {
        if (hud.phase == MatchPhase.PAUSED) onQuit() else engine.togglePause()
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    hud = engine.step(dt)
                }
                lastNanos = nanos
            }
            if (hud.phase == MatchPhase.FULL_TIME && !resultDispatched) {
                resultDispatched = true
                onMatchFinished(engine.buildMatchResult())
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // --- 60FPS PITCH & ARTICULATED HUMAN PLAYERS CANVAS ---
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val topReservePx = 115f
            val bottomReservePx = 225f
            val availW = constraints.maxWidth.toFloat()
            val availH = (constraints.maxHeight.toFloat() - topReservePx - bottomReservePx).coerceAtLeast(240f)
            val scale = min(availW / (PITCH_W + 7f), availH / (PITCH_H + 8f))
            val pitchOriginX = (availW - PITCH_W * scale) / 2f
            val pitchOriginY = topReservePx + (availH - PITCH_H * scale) / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Force recomposition per frame tick
                val _tick = hud.frameTick
                if (_tick < 0L) return@Canvas

                drawStadiumPitch(
                    originX = pitchOriginX,
                    originY = pitchOriginY,
                    scale = scale,
                    netRippleTop = engine.netRippleTop,
                    netRippleBottom = engine.netRippleBottom,
                    celebrationFlash = engine.celebrationFlash,
                    timeSec = engine.timeSec,
                )

                // Depth-sort all 14 human players by Y for realistic overlapping perspective
                val sortedPlayers = engine.players.sortedBy { it.y }
                for (p in sortedPlayers) {
                    val club = if (p.isHome) config.homeClub else config.awayClub
                    val awayKit = if (p.isHome) useAwayHomeKit else false
                    drawHumanPlayer(
                        player = p,
                        club = club,
                        useAwayKit = awayKit,
                        screenX = pitchOriginX + p.x * scale,
                        screenY = pitchOriginY + p.y * scale,
                        scale = scale,
                        showNameLabel = settings.showPlayerNames,
                        timeSec = engine.timeSec,
                    )
                }

                // Ball & particles on top
                drawParticles(engine.particles, pitchOriginX, pitchOriginY, scale)
                drawFootball(engine.ball, pitchOriginX, pitchOriginY, scale)
            }
        }

        // --- TOP BROADCAST SCOREBUG ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xE60B1410),
                border = androidx.compose.foundation.BorderStroke(1.dp, StadiumBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(if (useAwayHomeKit) config.homeClub.awayKitPrimaryHex else config.homeClub.homeKitPrimaryHex)),
                    )
                    Text(
                        config.homeClub.shortName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PitchEmerald,
                    ) {
                        Text(
                            "${hud.homeScore} - ${hud.awayScore}",
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        config.awayClub.shortName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(config.awayClub.homeKitPrimaryHex)),
                    )
                    Text(
                        "${hud.clockMinute}'",
                        style = MaterialTheme.typography.titleMedium,
                        color = TrophyGold,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }

            // Controlled player pill + Pause button
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xDD0B1410),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.5f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)) {
                        Text(
                            "#${hud.controlledPlayerNumber} ${hud.controlledPlayerName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                        LinearProgressIndicator(
                            progress = { hud.controlledStamina },
                            modifier = Modifier
                                .width(64.dp)
                                .height(3.dp)
                                .clip(CircleShape),
                            color = if (hud.controlledStamina > 0.35f) TrophyGold else CardCrimson,
                            trackColor = Color.White.copy(alpha = 0.2f),
                        )
                    }
                }
                IconButton(
                    onClick = { engine.togglePause() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xDD0B1410))
                        .testTag("pause_match_button"),
                ) {
                    Icon(
                        imageVector = if (hud.phase == MatchPhase.PAUSED) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = "Pause match",
                        tint = Color.White,
                    )
                }
            }
        }

        // --- SHOOT POWER BAR ---
        AnimatedVisibility(
            visible = hud.shootCharge > 0.05f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 176.dp),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xEE0B1410),
                border = androidx.compose.foundation.BorderStroke(1.dp, TrophyGold),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("SHOT POWER", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { hud.shootCharge },
                        modifier = Modifier
                            .width(150.dp)
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (hud.shootCharge > 0.85f) CardCrimson else if (hud.shootCharge > 0.55f) TrophyGold else PitchEmerald,
                        trackColor = Color.White.copy(alpha = 0.18f),
                    )
                }
            }
        }

        // --- EVENT BANNER (KICKOFF / GOAL / FOUL / THROW-IN) ---
        AnimatedVisibility(
            visible = hud.bannerText.isNotEmpty() && hud.phase != MatchPhase.PAUSED && hud.phase != MatchPhase.HALF_TIME,
            modifier = Modifier.align(Alignment.Center),
            enter = scaleIn() + fadeIn(),
            exit = fadeOut(),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xEC0A120F),
                border = androidx.compose.foundation.BorderStroke(
                    2.dp,
                    if (hud.bannerText.contains("GOAL")) TrophyGold else PitchEmerald,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        hud.bannerText,
                        style = MaterialTheme.typography.displaySmall,
                        color = if (hud.bannerText.contains("GOAL")) TrophyGold else PitchEmerald,
                    )
                    if (hud.bannerSubtext.isNotEmpty()) {
                        Text(
                            hud.bannerSubtext,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        // --- BOTTOM TOUCH CONTROLS: EXISTING JOYSTICK + A, B, C ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            VirtualJoystick(
                onMove = { x, y ->
                    engine.joyX = x
                    engine.joyY = y
                },
            )

            // Right-hand A, B, C contextual arcade controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ActionButton(
                    keyLabel = "C",
                    subLabel = if (hud.userHasBall) "THROUGH" else "SPRINT",
                    color = BroadcastCyan,
                    onDown = { engine.onActionCPressed() },
                    onUp = { engine.onActionCReleased() },
                    testTag = "control_button_c",
                    sizeDp = 56,
                )
                ActionButton(
                    keyLabel = "A",
                    subLabel = if (hud.userHasBall) "PASS" else "SWITCH",
                    color = PitchEmerald,
                    onDown = { engine.onActionAPressed() },
                    onUp = {},
                    testTag = "control_button_a",
                    sizeDp = 64,
                )
                ActionButton(
                    keyLabel = "B",
                    subLabel = if (hud.userHasBall) "SHOOT" else "TACKLE",
                    color = TrophyGold,
                    onDown = { engine.onActionBPressed() },
                    onUp = { engine.onActionBReleased() },
                    testTag = "control_button_b",
                    sizeDp = 72,
                )
            }
        }

        // --- HALF-TIME OVERLAY ---
        if (hud.phase == MatchPhase.HALF_TIME) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBB070E0B)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = StadiumSurface,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, TrophyGold),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("HALF-TIME", style = MaterialTheme.typography.displaySmall, color = TrophyGold)
                        Text(
                            "${config.homeClub.name} ${hud.homeScore} - ${hud.awayScore} ${config.awayClub.name}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "Possession: ${hud.homePossessionPct}%  •  Shots: ${hud.homeShots} - ${hud.awayShots}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { engine.resumeFromHalfTime() },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("start_second_half_button"),
                        ) {
                            Text("START SECOND HALF", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // --- PAUSE MENU OVERLAY ---
        if (hud.phase == MatchPhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xC8070E0B)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = StadiumSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StadiumBorder),
                    modifier = Modifier
                        .padding(28.dp)
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("MATCH PAUSED", style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Text(
                            "${config.homeClub.name} vs ${config.awayClub.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { engine.togglePause() },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("RESUME MATCH", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { useAwayHomeKit = !useAwayHomeKit },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (useAwayHomeKit) "SWITCH TO HOME KIT" else "SWITCH TO AWAY KIT")
                        }
                        OutlinedButton(
                            onClick = { matchSeed++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("RESTART MATCH")
                        }
                        OutlinedButton(
                            onClick = onQuit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("EXIT TO MENU", color = CardCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
) {
    var knobX by remember { mutableStateOf(0f) }
    var knobY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .size(124.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0x5500D67D), Color(0x880A120F))
                )
            )
            .border(2.dp, Color(0x8800D67D), CircleShape)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val maxR = size.width * 0.36f
                detectDragGestures(
                    onDragStart = { offset ->
                        val dx = offset.x - size.width / 2f
                        val dy = offset.y - size.height / 2f
                        val dist = hypot(dx, dy).coerceAtLeast(1f)
                        val clamp = min(dist, maxR)
                        knobX = dx / dist * clamp
                        knobY = dy / dist * clamp
                        onMove(knobX / maxR, knobY / maxR)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val dx = change.position.x - size.width / 2f
                        val dy = change.position.y - size.height / 2f
                        val dist = hypot(dx, dy).coerceAtLeast(1f)
                        val clamp = min(dist, maxR)
                        knobX = dx / dist * clamp
                        knobY = dy / dist * clamp
                        onMove(knobX / maxR, knobY / maxR)
                    },
                    onDragEnd = {
                        knobX = 0f; knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f; knobY = 0f
                        onMove(0f, 0f)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            // Crosshair guide ticks
            drawCircle(Color.White.copy(alpha = 0.14f), radius = size.width * 0.28f, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
            // Thumb knob
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00D67D), Color(0xFF008F52)),
                    center = Offset(cx + knobX - 4f, cy + knobY - 4f),
                ),
                radius = 24.dp.toPx(),
                center = Offset(cx + knobX, cy + knobY),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = 24.dp.toPx(),
                center = Offset(cx + knobX, cy + knobY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(2f),
            )
        }
    }
}

@Composable
private fun ActionButton(
    keyLabel: String,
    subLabel: String,
    color: Color,
    onDown: () -> Unit,
    onUp: () -> Unit,
    testTag: String,
    sizeDp: Int,
) {
    var pressed by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(if (pressed) color else color.copy(alpha = 0.85f))
                .border(2.5.dp, Color.White.copy(alpha = if (pressed) 1f else 0.72f), CircleShape)
                .testTag(testTag)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            onDown()
                            tryAwaitRelease()
                            pressed = false
                            onUp()
                        }
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                keyLabel,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = (sizeDp * 0.44f).sp),
                color = ObsidianBg,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            subLabel,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.92f),
        )
    }
}
