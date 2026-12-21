package com.example.game

import com.example.data.local.PlayerEntity
import com.example.data.model.Difficulty
import com.example.data.model.GoalEvent
import com.example.data.model.HairStyle
import com.example.data.model.MatchDuration
import com.example.data.model.MatchResultData
import com.example.data.model.PlayerMatchDelta
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Full 60fps 7v7 tactical football engine with articulated human player states,
 * joystick + A/B/C controls, intelligent teammate & opponent AI, goalkeeper diving,
 * fouls, celebrations, and exact match statistics + Player of the Match calculation.
 */
class FootballMatchEngine(
    private val config: MatchLaunchConfig,
    private val difficulty: Difficulty,
    private val duration: MatchDuration,
    private val autoSwitch: Boolean,
    private val soundEnabled: Boolean,
    private val hapticsEnabled: Boolean,
    private val soundEngine: MatchSoundEngine,
) {
    val players: MutableList<SimPlayer> = mutableListOf()
    val ball: SimBall = SimBall()
    val particles: MutableList<MatchParticle> = mutableListOf()
    val goalEvents: MutableList<GoalEvent> = mutableListOf()

    var phase: MatchPhase = MatchPhase.KICKOFF
        private set
    private var prePausePhase: MatchPhase = MatchPhase.PLAYING

    var homeScore = 0
        private set
    var awayScore = 0
        private set
    var half = 1
        private set
    private var elapsedSeconds = 0f
    private var phaseTimer = 1.6f
    private var bannerText = "KICK-OFF"
    private var bannerSubtext = config.leagueName

    // Match telemetry
    private var homePossessionTime = 1f
    private var awayPossessionTime = 1f
    private var homeShots = 0
    private var awayShots = 0
    private var homeShotsOnTarget = 0
    private var awayShotsOnTarget = 0
    private var homePasses = 0
    private var awayPasses = 0
    private var homeTackles = 0
    private var awayTackles = 0
    private var homeFouls = 0
    private var awayFouls = 0
    private var homeYellows = 0
    private var awayYellows = 0

    // Net ripple / celebration state
    var netRippleTop = 0f
        private set
    var netRippleBottom = 0f
        private set
    var celebrationFlash = 0f
        private set
    var timeSec = 0f
        private set
    private var frameTick = 0L

    // Real-time input from Joystick + A, B, C buttons
    var joyX = 0f
    var joyY = 0f
    var sprintHeld = false
    var shootCharging = false
    var shootChargePower = 0f
    private var pendingPass = false
    private var pendingThrough = false
    private var pendingTackle = false
    private var pendingSwitch = false
    private var lastGoal: GoalEvent? = null

    private val rng = Random(System.currentTimeMillis())

    init {
        buildTeams()
        resetKickoffPositions(homeKickoff = true)
        soundEngine.playWhistle(soundEnabled)
    }

    private fun buildTeams() {
        players.clear()
        val homePicks = pickSeven(config.homeSquad)
        val awayPicks = pickSeven(config.awaySquad)

        // Home 7-a-side tactical anchors (attacking UP toward y = 0)
        val homeAnchors = listOf(
            34f to 99f, // GK
            20f to 80f, // LCB
            48f to 80f, // RCB
            18f to 64f, // LM
            50f to 64f, // RM
            25f to 52f, // LF
            43f to 52f, // RF
        )
        // Away 7-a-side tactical anchors (attacking DOWN toward y = 105)
        val awayAnchors = listOf(
            34f to 6f,  // GK
            20f to 25f, // LCB
            48f to 25f, // RCB
            18f to 41f, // LM
            50f to 41f, // RM
            25f to 53f, // LF
            43f to 53f, // RF
        )

        homePicks.forEachIndexed { idx, p ->
            val (ax, ay) = homeAnchors[idx]
            players.add(toSimPlayer(p, isHome = true, isUser = idx == 5, ax, ay))
        }
        awayPicks.forEachIndexed { idx, p ->
            val (ax, ay) = awayAnchors[idx]
            players.add(toSimPlayer(p, isHome = false, isUser = false, ax, ay))
        }
    }

    private fun pickSeven(squad: List<PlayerEntity>): List<PlayerEntity> {
        val gk = squad.firstOrNull { it.position == "GK" } ?: squad.first()
        val defs = squad.filter { it.position == "DEF" }.sortedByDescending { it.overall }.take(2)
        val mids = squad.filter { it.position == "MID" }.sortedByDescending { it.overall }.take(2)
        val fwds = squad.filter { it.position == "FWD" }.sortedByDescending { it.overall }.take(2)
        val out = mutableListOf(gk)
        out.addAll(defs)
        out.addAll(mids)
        out.addAll(fwds)
        // Fill if short
        for (p in squad) {
            if (out.size >= 7) break
            if (out.none { it.id == p.id }) out.add(p)
        }
        return out.take(7)
    }

    private fun toSimPlayer(
        p: PlayerEntity,
        isHome: Boolean,
        isUser: Boolean,
        ax: Float,
        ay: Float,
    ): SimPlayer = SimPlayer(
        id = p.id,
        name = p.name,
        surname = p.name.substringAfterLast(" "),
        number = p.number,
        position = p.position,
        isHome = isHome,
        isUserControlled = isUser,
        skinToneHex = p.skinToneHex,
        hairStyle = HairStyle.entries.firstOrNull { it.name == p.hairStyle } ?: HairStyle.SHORT_FADE,
        hairColorHex = p.hairColorHex,
        bootColorHex = p.bootColorHex,
        heightScale = p.heightScale,
        pace = p.pace,
        shooting = p.shooting,
        passing = p.passing,
        defending = p.defending,
        dribbling = p.dribbling,
        gkReflex = p.gkReflex,
        x = ax,
        y = ay,
        homeAnchorX = ax,
        homeAnchorY = ay,
        facingAngle = if (isHome) -PI.toFloat() / 2f else PI.toFloat() / 2f,
    )

    private fun resetKickoffPositions(homeKickoff: Boolean) {
        ball.x = PITCH_W / 2f
        ball.y = PITCH_H / 2f
        ball.z = 0f
        ball.vx = 0f
        ball.vy = 0f
        ball.vz = 0f
        ball.ownerId = null
        ball.trail.clear()

        players.forEach { p ->
            p.x = p.homeAnchorX
            p.y = if (p.isHome) max(p.homeAnchorY, 56f) else min(p.homeAnchorY, 49f)
            if (p.position == "GK") p.y = p.homeAnchorY
            p.vx = 0f
            p.vy = 0f
            p.z = 0f
            p.vz = 0f
            p.animState = PlayerAnimState.IDLE
            p.animTimer = 0f
            p.stunTimer = 0f
            p.facingAngle = if (p.isHome) -PI.toFloat() / 2f else PI.toFloat() / 2f
        }

        // Place kicking striker near center spot
        val kickerTeam = players.filter { it.isHome == homeKickoff && it.position == "FWD" }
        val kicker = kickerTeam.firstOrNull()
        if (kicker != null) {
            kicker.x = PITCH_W / 2f + (if (homeKickoff) -1.2f else 1.2f)
            kicker.y = PITCH_H / 2f + (if (homeKickoff) 2.2f else -2.2f)
            if (homeKickoff) switchControlTo(kicker.id)
        }
    }

    // --- Input Hooks from Compose HUD ---
    fun onActionAPressed() {
        val user = getUserPlayer() ?: return
        if (phase != MatchPhase.PLAYING) return
        if (ball.ownerId == user.id) {
            pendingPass = true
        } else {
            pendingSwitch = true
        }
    }

    fun onActionBPressed() {
        val user = getUserPlayer() ?: return
        if (phase != MatchPhase.PLAYING) return
        if (ball.ownerId == user.id) {
            shootCharging = true
            shootChargePower = 0.18f
        } else {
            pendingTackle = true
        }
    }

    fun onActionBReleased() {
        if (!shootCharging) return
        shootCharging = false
        val user = getUserPlayer() ?: return
        if (phase == MatchPhase.PLAYING && ball.ownerId == user.id) {
            executeShoot(user, shootChargePower.coerceIn(0.25f, 1.0f))
        }
        shootChargePower = 0f
    }

    fun onActionCPressed() {
        val user = getUserPlayer() ?: return
        if (phase != MatchPhase.PLAYING) return
        sprintHeld = true
        if (ball.ownerId == user.id) {
            pendingThrough = true
        }
    }

    fun onActionCReleased() {
        sprintHeld = false
    }

    fun togglePause() {
        if (phase == MatchPhase.PAUSED) {
            phase = prePausePhase
        } else if (phase != MatchPhase.FULL_TIME) {
            prePausePhase = phase
            phase = MatchPhase.PAUSED
        }
    }

    fun resumeFromHalfTime() {
        if (phase == MatchPhase.HALF_TIME) {
            half = 2
            phase = MatchPhase.KICKOFF
            phaseTimer = 1.4f
            bannerText = "SECOND HALF"
            bannerSubtext = "KICK-OFF"
            resetKickoffPositions(homeKickoff = false)
            soundEngine.playWhistle(soundEnabled)
        }
    }

    fun step(rawDt: Float): MatchHudSnapshot {
        val dt = rawDt.coerceIn(0.001f, 0.04f)
        timeSec += dt
        frameTick++

        // Decay visual effects even during pauses/celebrations
        netRippleTop = (netRippleTop - dt * 1.4f).coerceAtLeast(0f)
        netRippleBottom = (netRippleBottom - dt * 1.4f).coerceAtLeast(0f)
        celebrationFlash = (celebrationFlash - dt * 0.55f).coerceAtLeast(0f)
        updateParticles(dt)

        if (phase == MatchPhase.PAUSED || phase == MatchPhase.FULL_TIME || phase == MatchPhase.HALF_TIME) {
            return buildSnapshot()
        }

        if (phase == MatchPhase.KICKOFF) {
            phaseTimer -= dt
            if (phaseTimer <= 0f) {
                phase = MatchPhase.PLAYING
                bannerText = ""
                bannerSubtext = ""
            }
            return buildSnapshot()
        }

        if (phase == MatchPhase.GOAL_CELEBRATION) {
            phaseTimer -= dt
            players.filter { it.isHome == (lastGoal?.isHomeTeam ?: true) }.forEach {
                it.animState = PlayerAnimState.CELEBRATE
            }
            if (phaseTimer <= 0f) {
                val kickTeamHome = !(lastGoal?.isHomeTeam ?: true)
                resetKickoffPositions(kickTeamHome)
                phase = MatchPhase.KICKOFF
                phaseTimer = 1.2f
                bannerText = "KICK-OFF"
                bannerSubtext = ""
            }
            return buildSnapshot()
        }

        if (phase == MatchPhase.OUT_OF_BOUNDS) {
            phaseTimer -= dt
            if (phaseTimer <= 0f) {
                phase = MatchPhase.PLAYING
                bannerText = ""
                bannerSubtext = ""
            }
            return buildSnapshot()
        }

        // --- ACTIVE PLAY ---
        elapsedSeconds += dt
        val totalHalfSec = duration.secondsPerHalf.toFloat()
        if (half == 1 && elapsedSeconds >= totalHalfSec) {
            phase = MatchPhase.HALF_TIME
            bannerText = "HALF-TIME"
            bannerSubtext = "${config.homeClub.shortName} $homeScore - $awayScore ${config.awayClub.shortName}"
            soundEngine.playWhistle(soundEnabled)
            return buildSnapshot()
        }
        if (half == 2 && elapsedSeconds >= totalHalfSec * 2f) {
            phase = MatchPhase.FULL_TIME
            bannerText = "FULL-TIME"
            bannerSubtext = "${config.homeClub.shortName} $homeScore - $awayScore ${config.awayClub.shortName}"
            soundEngine.playWhistle(soundEnabled)
            soundEngine.vibrate(hapticsEnabled, 90L)
            return buildSnapshot()
        }

        // Charge shot power bar while holding B
        if (shootCharging) {
            shootChargePower = (shootChargePower + dt * 1.45f).coerceAtMost(1f)
            val user = getUserPlayer()
            if (user == null || ball.ownerId != user.id) {
                shootCharging = false
                shootChargePower = 0f
            }
        }

        // Track possession
        val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
        if (owner != null) {
            if (owner.isHome) homePossessionTime += dt else awayPossessionTime += dt
        }

        // Auto-switch to nearest outfielder when defending
        if (pendingSwitch || (autoSwitch && (owner == null || !owner.isHome))) {
            if (pendingSwitch || (owner != null && !owner.isHome)) {
                autoSelectNearestHomeDefender()
                pendingSwitch = false
            }
        }

        // Process queued actions
        val user = getUserPlayer()
        if (user != null) {
            if (pendingPass && ball.ownerId == user.id) {
                executePass(user, isThrough = false)
                pendingPass = false
            }
            if (pendingThrough && ball.ownerId == user.id) {
                executePass(user, isThrough = true)
                pendingThrough = false
            }
            if (pendingTackle) {
                executeSlideTackle(user)
                pendingTackle = false
            }
        }

        // Update all human players
        for (p in players) {
            updatePlayer(p, dt)
        }

        // Player-to-player soft collision separation
        resolvePlayerCollisions()

        // Update ball physics & goals/out-of-bounds
        updateBall(dt)

        return buildSnapshot()
    }

    private fun updatePlayer(p: SimPlayer, dt: Float) {
        if (p.stunTimer > 0f) {
            p.stunTimer -= dt
            p.vx *= 0.85f
            p.vy *= 0.85f
        }

        if (p.animTimer > 0f) {
            p.animTimer -= dt
            if (p.animTimer <= 0f && (p.animState == PlayerAnimState.KICK_PASS ||
                    p.animState == PlayerAnimState.KICK_SHOOT ||
                    p.animState == PlayerAnimState.TACKLE ||
                    p.animState == PlayerAnimState.GK_DIVE ||
                    p.animState == PlayerAnimState.GK_CATCH)
            ) {
                p.animState = PlayerAnimState.IDLE
            }
        }

        // Gravity for jumping/diving height z
        if (p.z > 0f || p.vz > 0f) {
            p.vz -= 16f * dt
            p.z += p.vz * dt
            if (p.z <= 0f) {
                p.z = 0f
                p.vz = 0f
            }
        }

        val paceBase = 9.2f + (p.pace / 100f) * 4.8f
        val isSprintingNow: Boolean

        if (p.animState == PlayerAnimState.TACKLE || p.animState == PlayerAnimState.GK_DIVE) {
            // Slide / dive momentum decay
            p.vx *= (1f - 2.6f * dt).coerceAtLeast(0.75f)
            p.vy *= (1f - 2.6f * dt).coerceAtLeast(0.75f)
            isSprintingNow = false
            if (p.animState == PlayerAnimState.TACKLE && rng.nextFloat() < 0.4f) {
                spawnDust(p.x, p.y, 0xFF3E6B40, 0.25f)
            }
        } else if (p.isUserControlled && p.stunTimer <= 0f) {
            val mag = hypot(joyX, joyY)
            val wantsSprint = (sprintHeld || mag > 0.88f) && p.stamina > 0.08f && mag > 0.1f
            isSprintingNow = wantsSprint
            val speedMul = if (wantsSprint) 1.32f else if (ball.ownerId == p.id) 0.90f else 1.0f
            val targetVx = joyX * paceBase * speedMul
            val targetVy = joyY * paceBase * speedMul
            p.vx += (targetVx - p.vx) * (12f * dt).coerceAtMost(1f)
            p.vy += (targetVy - p.vy) * (12f * dt).coerceAtMost(1f)
            if (mag > 0.12f) {
                p.facingAngle = atan2(joyY, joyX)
            }
            if (wantsSprint) {
                p.stamina = (p.stamina - 0.18f * dt).coerceAtLeast(0f)
                if (rng.nextFloat() < 0.18f) spawnDust(p.x, p.y + 0.5f, 0xFFD9C7A7, 0.18f)
            } else {
                p.stamina = (p.stamina + 0.14f * dt).coerceAtMost(1f)
            }
        } else if (p.position == "GK") {
            isSprintingNow = updateGoalkeeperAI(p, dt, paceBase)
        } else {
            isSprintingNow = updateOutfielderAI(p, dt, paceBase)
        }

        // Integrate position clamped inside stadium apron
        p.x = (p.x + p.vx * dt).coerceIn(1.2f, PITCH_W - 1.2f)
        p.y = (p.y + p.vy * dt).coerceIn(1.2f, PITCH_H - 1.2f)

        // Update stride cycle & running animation
        val speed = hypot(p.vx, p.vy)
        if (p.animTimer <= 0f) {
            p.animState = when {
                speed < 0.6f -> PlayerAnimState.IDLE
                isSprintingNow && speed > 7.5f -> PlayerAnimState.SPRINT
                else -> PlayerAnimState.RUN
            }
        }
        if (speed > 0.6f) {
            p.stridePhase += speed * dt * 1.45f
        }

        // Steal/claim loose ball or tackle contact
        if (ball.ownerId != p.id && p.stunTimer <= 0f) {
            val dist = hypot(ball.x - p.x, ball.y - p.y)
            val claimRadius = if (p.position == "GK") 2.5f else if (p.animState == PlayerAnimState.TACKLE) 2.95f else 1.85f
            val canReachHeight = if (p.position == "GK") ball.z < 3.4f else ball.z < 1.9f

            if (dist < claimRadius && canReachHeight) {
                val currentOwner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
                if (currentOwner == null) {
                    // Claim loose ball!
                    if (p.position == "GK" && abs(ball.vy) > 14f) {
                        // Goalkeeper spectacular diving save!
                        p.saves++
                        p.animState = if (abs(ball.x - p.x) > 1.0f) PlayerAnimState.GK_DIVE else PlayerAnimState.GK_CATCH
                        p.animTimer = 0.45f
                        p.diveDir = if (ball.x >= p.x) 1f else -1f
                        p.vz = 3.2f
                        soundEngine.playPass(soundEnabled)
                        spawnDust(ball.x, ball.y, 0xFFF5C542, 0.35f)
                    }
                    claimBall(p)
                } else if (currentOwner.isHome != p.isHome) {
                    // Duel / Tackle interception!
                    val isSlide = p.animState == PlayerAnimState.TACKLE
                    val winProb = if (isSlide) 0.72f else (0.14f + (p.defending - currentOwner.dribbling) * 0.008f).coerceIn(0.05f, 0.35f)
                    if (isSlide || rng.nextFloat() < winProb * dt * 8f) {
                        if (isSlide && rng.nextFloat() < 0.16f) {
                            // Occasional realistic foul & yellow card
                            if (p.isHome) homeFouls++ else awayFouls++
                            p.yellowCards++
                            if (p.isHome) homeYellows++ else awayYellows++
                            currentOwner.stunTimer = 0.65f
                            soundEngine.playWhistle(soundEnabled)
                            bannerText = "FOUL! YELLOW CARD"
                            bannerSubtext = "${p.name} booked"
                            phase = MatchPhase.OUT_OF_BOUNDS
                            phaseTimer = 0.9f
                        } else {
                            if (p.isHome) homeTackles++ else awayTackles++
                            p.tackles++
                            currentOwner.stunTimer = 0.55f
                            soundEngine.playKick(soundEnabled, 0.45f)
                            claimBall(p)
                            if (p.isHome) switchControlTo(p.id)
                            spawnDust(ball.x, ball.y, 0xFF22C55E, 0.28f)
                        }
                    }
                }
            }
        }
    }

    private fun updateGoalkeeperAI(gk: SimPlayer, dt: Float, paceBase: Float): Boolean {
        val goalY = if (gk.isHome) PITCH_H - 2.6f else 2.6f
        val targetX = (PITCH_W / 2f + (ball.x - PITCH_W / 2f) * 0.36f).coerceIn(GOAL_LEFT + 0.8f, GOAL_RIGHT - 0.8f)

        // Dive reactively toward fast incoming shot!
        val ballHeadingToGoal = if (gk.isHome) ball.vy > 10f && ball.y > 72f else ball.vy < -10f && ball.y < 33f
        if (ballHeadingToGoal && ball.ownerId == null && gk.animState != PlayerAnimState.GK_DIVE) {
            val timeToLine = abs((goalY - ball.y) / ball.vy).coerceIn(0.05f, 1.5f)
            val predX = (ball.x + ball.vx * timeToLine).coerceIn(GOAL_LEFT - 1f, GOAL_RIGHT + 1f)
            val dx = predX - gk.x
            if (abs(dx) > 1.3f && timeToLine < 0.55f) {
                val reflexFactor = (gk.gkReflex / 100f) * (if (gk.isHome) 0.98f else difficulty.aiSkill + 0.08f)
                gk.animState = PlayerAnimState.GK_DIVE
                gk.animTimer = 0.52f
                gk.diveDir = if (dx >= 0f) 1f else -1f
                gk.vx = gk.diveDir * (8.5f + 6.5f * reflexFactor)
                gk.vy = (goalY - gk.y) * 2f
                gk.vz = 4.2f
                return true
            }
        }

        // If GK holds the ball, quickly punt/distribute forward to a teammate
        if (ball.ownerId == gk.id) {
            if (gk.animTimer <= 0f) {
                executePass(gk, isThrough = true)
            }
            return false
        }

        val dx = targetX - gk.x
        val dy = goalY - gk.y
        val dist = hypot(dx, dy)
        if (dist > 0.2f) {
            val speed = min(paceBase * 0.85f, dist * 5f)
            gk.vx = (dx / dist) * speed
            gk.vy = (dy / dist) * speed
            gk.facingAngle = atan2(ball.y - gk.y, ball.x - gk.x)
        } else {
            gk.vx *= 0.8f
            gk.vy *= 0.8f
        }
        return false
    }

    private fun updateOutfielderAI(p: SimPlayer, dt: Float, paceBase: Float): Boolean {
        val aiSpeedMul = if (p.isHome) 0.96f else difficulty.aiSpeedMul
        val maxSpeed = paceBase * aiSpeedMul
        val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
        val teamHasBall = owner?.isHome == p.isHome
        val attackDirY = if (p.isHome) -1f else 1f
        val opponentGoalY = if (p.isHome) 0f else PITCH_H

        // AI player carrying the ball
        if (ball.ownerId == p.id) {
            val distToGoal = hypot(PITCH_W / 2f - p.x, opponentGoalY - p.y)
            // Shoot if in good scoring range
            if (distToGoal < 24f && rng.nextFloat() < (if (p.isHome) 0.03f else 0.045f * difficulty.aiSkill)) {
                executeShoot(p, 0.72f + rng.nextFloat() * 0.25f)
                return false
            }
            // Pass if pressured by defender
            val nearestEnemy = players.filter { it.isHome != p.isHome && it.position != "GK" }
                .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
            val pressureDist = nearestEnemy?.let { hypot(it.x - p.x, it.y - p.y) } ?: 99f
            if (pressureDist < 6.0f && rng.nextFloat() < 0.05f) {
                executePass(p, isThrough = rng.nextFloat() < 0.35f)
                return false
            }
            // Dribble toward opponent goal with slight weave
            val targetX = PITCH_W / 2f + sin(timeSec * 1.4f + p.number) * 8f
            val dx = targetX - p.x
            val dy = opponentGoalY - p.y
            val dist = hypot(dx, dy).coerceAtLeast(0.1f)
            p.vx = (dx / dist) * maxSpeed * 0.88f
            p.vy = (dy / dist) * maxSpeed * 0.88f
            p.facingAngle = atan2(p.vy, p.vx)
            return false
        }

        // Off-the-ball movement
        val distToBall = hypot(ball.x - p.x, ball.y - p.y)
        val closestTeammateToBall = players.filter { it.isHome == p.isHome && it.position != "GK" && !it.isUserControlled }
            .minByOrNull { hypot(ball.x - it.x, ball.y - it.y) }

        val shouldPress = !teamHasBall && closestTeammateToBall?.id == p.id && distToBall < 24f
        val tx: Float
        val ty: Float

        if (shouldPress || (owner == null && closestTeammateToBall?.id == p.id && distToBall < 18f)) {
            tx = ball.x
            ty = ball.y
        } else if (teamHasBall) {
            // Make smart forward supporting runs!
            val pushUp = when (p.position) {
                "FWD" -> 22f * attackDirY
                "MID" -> 12f * attackDirY
                else -> 5f * attackDirY
            }
            tx = (p.homeAnchorX * 0.65f + ball.x * 0.35f).coerceIn(6f, PITCH_W - 6f)
            ty = (p.homeAnchorY + pushUp).coerceIn(10f, PITCH_H - 10f)
        } else {
            // Compact defensive shape between ball and own goal
            val shiftY = (ball.y - PITCH_H / 2f) * 0.35f
            tx = (p.homeAnchorX * 0.72f + ball.x * 0.28f).coerceIn(6f, PITCH_W - 6f)
            ty = (p.homeAnchorY + shiftY).coerceIn(10f, PITCH_H - 10f)
        }

        val dx = tx - p.x
        val dy = ty - p.y
        val dist = hypot(dx, dy)
        if (dist > 0.6f) {
            val spd = if (shouldPress) maxSpeed * 0.96f else min(maxSpeed * 0.80f, dist * 3.2f)
            p.vx += ((dx / dist) * spd - p.vx) * (6f * dt).coerceAtMost(1f)
            p.vy += ((dy / dist) * spd - p.vy) * (6f * dt).coerceAtMost(1f)
            p.facingAngle = atan2(p.vy, p.vx)
            return shouldPress && spd > 8f
        } else {
            p.vx *= 0.85f
            p.vy *= 0.85f
            p.facingAngle = atan2(ball.y - p.y, ball.x - p.x)
            return false
        }
    }

    private fun executePass(passer: SimPlayer, isThrough: Boolean) {
        val dirX = if (passer.isUserControlled && hypot(joyX, joyY) > 0.15f) joyX else cos(passer.facingAngle)
        val dirY = if (passer.isUserControlled && hypot(joyX, joyY) > 0.15f) joyY else sin(passer.facingAngle)
        val dirLen = hypot(dirX, dirY).coerceAtLeast(0.01f)
        val nx = dirX / dirLen
        val ny = dirY / dirLen

        val teammates = players.filter { it.isHome == passer.isHome && it.id != passer.id && it.position != "GK" }
        val target = teammates.maxByOrNull { tm ->
            val vx = tm.x - passer.x
            val vy = tm.y - passer.y
            val d = hypot(vx, vy).coerceAtLeast(1f)
            val align = (vx / d) * nx + (vy / d) * ny
            // Favor aligned players within good passing distance
            align * 2.2f - (d / 45f)
        }

        val speed = if (isThrough) 26f else 21f
        if (target != null) {
            val leadX = if (isThrough) target.vx * 0.55f else 0f
            val leadY = if (isThrough) (if (passer.isHome) -5.5f else 5.5f) else 0f
            val tx = (target.x + leadX) - passer.x
            val ty = (target.y + leadY) - passer.y
            val td = hypot(tx, ty).coerceAtLeast(0.1f)
            ball.vx = (tx / td) * speed
            ball.vy = (ty / td) * speed
            ball.vz = if (isThrough) 4.2f else 1.1f
            passer.facingAngle = atan2(ty, tx)
            if (passer.isHome) switchControlTo(target.id)
        } else {
            ball.vx = nx * speed
            ball.vy = ny * speed
            ball.vz = if (isThrough) 4.2f else 1.0f
        }

        ball.ownerId = null
        ball.assistCandidateId = passer.id
        ball.assistCandidateName = passer.name
        ball.lastTouchPlayerId = passer.id
        ball.lastTouchIsHome = passer.isHome
        passer.animState = PlayerAnimState.KICK_PASS
        passer.animTimer = 0.22f
        if (passer.isHome) homePasses++ else awayPasses++
        soundEngine.playPass(soundEnabled)
        soundEngine.vibrate(hapticsEnabled, 18L)
    }

    private fun executeShoot(shooter: SimPlayer, power: Float) {
        val targetGoalY = if (shooter.isHome) 0f else PITCH_H
        val aimOffset = if (shooter.isUserControlled) (joyX * GOAL_WIDTH * 0.48f) else ((rng.nextFloat() - 0.5f) * GOAL_WIDTH * 0.8f)
        val spread = (1f - shooter.shooting / 115f) * (rng.nextFloat() - 0.5f) * 5.2f
        val aimX = (PITCH_W / 2f + aimOffset + spread).coerceIn(GOAL_LEFT - 1.5f, GOAL_RIGHT + 1.5f)

        val dx = aimX - shooter.x
        val dy = targetGoalY - shooter.y
        val d = hypot(dx, dy).coerceAtLeast(0.1f)
        val shotSpeed = 24f + power * 18f

        ball.ownerId = null
        ball.vx = (dx / d) * shotSpeed
        ball.vy = (dy / d) * shotSpeed
        ball.vz = 2.0f + power * 4.4f
        ball.spin = if (shooter.isUserControlled) -joyX * 2.2f else 0f
        ball.lastTouchPlayerId = shooter.id
        ball.lastTouchIsHome = shooter.isHome
        shooter.facingAngle = atan2(dy, dx)
        shooter.animState = PlayerAnimState.KICK_SHOOT
        shooter.animTimer = 0.30f
        shooter.shots++
        if (shooter.isHome) homeShots++ else awayShots++
        if (aimX in GOAL_LEFT..GOAL_RIGHT) {
            if (shooter.isHome) homeShotsOnTarget++ else awayShotsOnTarget++
        }
        soundEngine.playKick(soundEnabled, power)
        soundEngine.vibrate(hapticsEnabled, (25 + power * 30).toLong())
        spawnDust(ball.x, ball.y, 0xFFF5C542, 0.38f)
    }

    private fun executeSlideTackle(p: SimPlayer) {
        if (p.animState == PlayerAnimState.TACKLE) return
        val dx = if (hypot(joyX, joyY) > 0.1f) joyX else cos(p.facingAngle)
        val dy = if (hypot(joyX, joyY) > 0.1f) joyY else sin(p.facingAngle)
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        p.vx = (dx / len) * 16.5f
        p.vy = (dy / len) * 16.5f
        p.facingAngle = atan2(dy, dx)
        p.animState = PlayerAnimState.TACKLE
        p.animTimer = 0.38f
        soundEngine.playKick(soundEnabled, 0.3f)
        soundEngine.vibrate(hapticsEnabled, 24L)
    }

    private fun resolvePlayerCollisions() {
        val minDist = PLAYER_RADIUS * 1.45f
        for (i in 0 until players.size) {
            for (j in i + 1 until players.size) {
                val a = players[i]
                val b = players[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d = hypot(dx, dy)
                if (d in 0.001f..minDist) {
                    val push = (minDist - d) * 0.5f
                    val nx = dx / d
                    val ny = dy / d
                    a.x -= nx * push
                    a.y -= ny * push
                    b.x += nx * push
                    b.y += ny * push
                }
            }
        }
    }

    private fun updateBall(dt: Float) {
        val owner = ball.ownerId?.let { id -> players.firstOrNull { it.id == id } }
        if (owner != null) {
            // Springy natural dribble right in front of the human player's boots
            val dribbleDist = if (owner.animState == PlayerAnimState.SPRINT) 1.7f else 1.25f
            val tx = owner.x + cos(owner.facingAngle) * dribbleDist
            val ty = owner.y + sin(owner.facingAngle) * dribbleDist
            ball.x += (tx - ball.x) * (16f * dt).coerceAtMost(1f)
            ball.y += (ty - ball.y) * (16f * dt).coerceAtMost(1f)
            ball.vx = owner.vx
            ball.vy = owner.vy
            ball.z = 0f
            ball.rollAngle += hypot(owner.vx, owner.vy) * dt * 1.8f
            ball.trail.clear()
            return
        }

        // Free flight physics with subtle Magnus spin & turf bounce friction
        ball.vx += ball.spin * dt * 2.5f
        ball.spin *= (1f - 1.2f * dt).coerceAtLeast(0.8f)

        ball.x += ball.vx * dt
        ball.y += ball.vy * dt

        if (ball.z > 0f || ball.vz > 0f) {
            ball.vz -= 12.5f * dt
            ball.z += ball.vz * dt
            if (ball.z <= 0f) {
                ball.z = 0f
                if (abs(ball.vz) > 1.8f) {
                    ball.vz = -ball.vz * 0.48f
                    spawnDust(ball.x, ball.y, 0xFF22C55E, 0.22f)
                } else {
                    ball.vz = 0f
                }
            }
        }

        val friction = if (ball.z > 0.1f) 0.48f else 1.75f
        ball.vx *= (1f - friction * dt).coerceAtLeast(0.85f)
        ball.vy *= (1f - friction * dt).coerceAtLeast(0.85f)
        val spd = hypot(ball.vx, ball.vy)
        ball.rollAngle += spd * dt * 1.6f

        // Power-shot golden trail
        if (spd > 18f) {
            ball.trail.add(ball.x to ball.y)
            if (ball.trail.size > 10) ball.trail.removeAt(0)
        } else if (ball.trail.isNotEmpty()) {
            ball.trail.removeAt(0)
        }

        // Goal Detection (top goal = HOME scores, bottom goal = AWAY scores)
        if (ball.y <= 0f) {
            if (ball.x in GOAL_LEFT..GOAL_RIGHT && ball.z < 3.4f) {
                scoreGoal(scoringTeamHome = true)
                return
            } else if (abs(ball.x - GOAL_LEFT) < 0.9f || abs(ball.x - GOAL_RIGHT) < 0.9f) {
                // Crossbar / post metallic clang!
                ball.vy = abs(ball.vy) * 0.65f
                ball.y = 0.8f
                soundEngine.playPostClang(soundEnabled)
                spawnDust(ball.x, 0.5f, 0xFFFFFFFF, 0.45f)
                bannerText = "OFF THE POST!"
                bannerSubtext = "So close!"
            } else {
                // Goal kick / Corner
                ball.y = 6.5f
                ball.x = PITCH_W / 2f
                ball.vx = 0f; ball.vy = 0f; ball.vz = 0f
                bannerText = "GOAL KICK"
                bannerSubtext = config.awayClub.shortName
                phase = MatchPhase.OUT_OF_BOUNDS
                phaseTimer = 0.7f
            }
        } else if (ball.y >= PITCH_H) {
            if (ball.x in GOAL_LEFT..GOAL_RIGHT && ball.z < 3.4f) {
                scoreGoal(scoringTeamHome = false)
                return
            } else if (abs(ball.x - GOAL_LEFT) < 0.9f || abs(ball.x - GOAL_RIGHT) < 0.9f) {
                ball.vy = -abs(ball.vy) * 0.65f
                ball.y = PITCH_H - 0.8f
                soundEngine.playPostClang(soundEnabled)
                spawnDust(ball.x, PITCH_H - 0.5f, 0xFFFFFFFF, 0.45f)
            } else {
                ball.y = PITCH_H - 6.5f
                ball.x = PITCH_W / 2f
                ball.vx = 0f; ball.vy = 0f; ball.vz = 0f
                bannerText = "GOAL KICK"
                bannerSubtext = config.homeClub.shortName
                phase = MatchPhase.OUT_OF_BOUNDS
                phaseTimer = 0.7f
            }
        }

        // Touchlines (throw-in bounce back neatly to keep match flowing smoothly)
        if (ball.x <= 0.5f || ball.x >= PITCH_W - 0.5f) {
            ball.x = ball.x.coerceIn(1.2f, PITCH_W - 1.2f)
            ball.vx = -ball.vx * 0.55f
            bannerText = "THROW-IN"
            bannerSubtext = if (ball.lastTouchIsHome) config.awayClub.shortName else config.homeClub.shortName
            phase = MatchPhase.OUT_OF_BOUNDS
            phaseTimer = 0.45f
        }
    }

    private fun scoreGoal(scoringTeamHome: Boolean) {
        if (scoringTeamHome) {
            homeScore++
            netRippleTop = 1f
        } else {
            awayScore++
            netRippleBottom = 1f
        }
        celebrationFlash = 1f
        val minute = currentClockMinute()
        val scorer = players.firstOrNull { it.id == ball.lastTouchPlayerId && it.isHome == scoringTeamHome }
            ?: players.firstOrNull { it.isHome == scoringTeamHome && it.position == "FWD" }
            ?: players.first()
        scorer.goals++

        val assister = ball.assistCandidateId?.let { id ->
            players.firstOrNull { it.id == id && it.id != scorer.id && it.isHome == scoringTeamHome }
        }
        assister?.assists = (assister?.assists ?: 0) + 1

        val event = GoalEvent(
            minute = minute,
            scorerPlayerId = scorer.id,
            scorerName = scorer.name,
            assistPlayerId = assister?.id,
            assistName = assister?.name,
            isHomeTeam = scoringTeamHome,
        )
        goalEvents.add(event)
        lastGoal = event

        bannerText = "GOAL!!"
        bannerSubtext = "${scorer.name} ${minute}'" + (if (assister != null) " (ast. ${assister.surname})" else "")
        phase = MatchPhase.GOAL_CELEBRATION
        phaseTimer = 2.4f
        ball.ownerId = null
        ball.vx = 0f; ball.vy = 0f; ball.vz = 0f
        soundEngine.playGoal(soundEnabled)
        soundEngine.vibrate(hapticsEnabled, 120L)

        // Confetti celebration particles!
        val palette = listOf(0xFF00D67D, 0xFFF5C542, 0xFFFFFFFF, 0xFF38BDF8)
        repeat(28) {
            val ang = rng.nextFloat() * PI.toFloat() * 2f
            val spd = 4f + rng.nextFloat() * 14f
            particles.add(
                MatchParticle(
                    x = scorer.x,
                    y = scorer.y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    life = 1.6f,
                    maxLife = 1.6f,
                    size = 0.45f + rng.nextFloat() * 0.4f,
                    colorHex = palette[rng.nextInt(palette.size)],
                )
            )
        }
    }

    private fun claimBall(p: SimPlayer) {
        ball.ownerId = p.id
        if (ball.lastTouchPlayerId != p.id) {
            if (p.isHome == ball.lastTouchIsHome) {
                ball.assistCandidateId = ball.lastTouchPlayerId
                ball.assistCandidateName = players.firstOrNull { it.id == ball.lastTouchPlayerId }?.name
            } else {
                ball.assistCandidateId = null
                ball.assistCandidateName = null
            }
        }
        ball.lastTouchPlayerId = p.id
        ball.lastTouchIsHome = p.isHome
        if (p.isHome && p.position != "GK") {
            switchControlTo(p.id)
        }
    }

    private fun autoSelectNearestHomeDefender() {
        val current = getUserPlayer()
        val candidate = players
            .filter { it.isHome && it.position != "GK" }
            .minByOrNull { hypot(ball.x - it.x, ball.y - it.y) }
            ?: return
        if (current?.id != candidate.id) {
            switchControlTo(candidate.id)
        }
    }

    private fun switchControlTo(playerId: Long) {
        players.forEach { it.isUserControlled = (it.id == playerId) }
    }

    private fun getUserPlayer(): SimPlayer? = players.firstOrNull { it.isUserControlled }

    private fun spawnDust(x: Float, y: Float, colorHex: Long, size: Float) {
        if (particles.size > 60) return
        particles.add(
            MatchParticle(
                x = x,
                y = y,
                vx = (rng.nextFloat() - 0.5f) * 4f,
                vy = (rng.nextFloat() - 0.5f) * 4f,
                life = 0.45f,
                maxLife = 0.45f,
                size = size,
                colorHex = colorHex,
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) it.remove()
        }
    }

    fun currentClockMinute(): Int {
        val totalMatchSec = duration.secondsPerHalf * 2f
        return ((elapsedSeconds / totalMatchSec) * 90f).toInt().coerceIn(0, 90)
    }

    fun buildSnapshot(): MatchHudSnapshot {
        val user = getUserPlayer()
        val totalPoss = (homePossessionTime + awayPossessionTime).coerceAtLeast(0.1f)
        return MatchHudSnapshot(
            homeScore = homeScore,
            awayScore = awayScore,
            clockMinute = currentClockMinute(),
            half = half,
            phase = phase,
            bannerText = bannerText,
            bannerSubtext = bannerSubtext,
            userHasBall = user != null && ball.ownerId == user.id,
            shootCharge = shootChargePower,
            isSprinting = sprintHeld,
            controlledPlayerName = user?.surname ?: "",
            controlledPlayerNumber = user?.number ?: 10,
            controlledStamina = user?.stamina ?: 1f,
            netRippleTop = netRippleTop,
            netRippleBottom = netRippleBottom,
            frameTick = frameTick,
            lastGoal = lastGoal,
            homePossessionPct = ((homePossessionTime / totalPoss) * 100f).toInt().coerceIn(10, 90),
            homeShots = homeShots,
            awayShots = awayShots,
        )
    }

    fun buildMatchResult(): MatchResultData {
        // Calculate authentic Player of the Match rating
        val motm = players.maxByOrNull { p ->
            6.0f + p.goals * 2.1f + p.assists * 1.2f + p.saves * 0.8f + p.tackles * 0.55f + p.shots * 0.25f +
                (if ((p.isHome && homeScore > awayScore) || (!p.isHome && awayScore > homeScore)) 0.6f else 0f)
        } ?: players.first()

        val motmRating = (6.4f + motm.goals * 1.1f + motm.assists * 0.65f + motm.saves * 0.45f + motm.tackles * 0.25f)
            .coerceIn(6.5f, 9.9f)
        val totalPoss = (homePossessionTime + awayPossessionTime).coerceAtLeast(0.1f)

        return MatchResultData(
            homeClubId = config.homeClub.id,
            awayClubId = config.awayClub.id,
            homeClubName = config.homeClub.name,
            awayClubName = config.awayClub.name,
            homeClubShort = config.homeClub.shortName,
            awayClubShort = config.awayClub.shortName,
            homeScore = homeScore,
            awayScore = awayScore,
            goals = goalEvents.toList(),
            homePossession = ((homePossessionTime / totalPoss) * 100f).toInt().coerceIn(10, 90),
            homeShots = homeShots,
            awayShots = awayShots,
            homeShotsOnTarget = homeShotsOnTarget,
            awayShotsOnTarget = awayShotsOnTarget,
            homePasses = homePasses,
            awayPasses = awayPasses,
            homeTackles = homeTackles,
            awayTackles = awayTackles,
            homeFouls = homeFouls,
            awayFouls = awayFouls,
            homeYellows = homeYellows,
            awayYellows = awayYellows,
            motmPlayerId = motm.id,
            motmPlayerName = motm.name,
            motmClubName = if (motm.isHome) config.homeClub.name else config.awayClub.name,
            motmRating = motmRating,
            playerStatsDeltas = players.map { p ->
                PlayerMatchDelta(
                    playerId = p.id,
                    goals = p.goals,
                    assists = p.assists,
                    shots = p.shots,
                    tackles = p.tackles,
                    saves = p.saves,
                    yellows = p.yellowCards,
                    isMotm = p.id == motm.id,
                )
            },
            mode = config.mode,
            fixtureId = config.fixtureId,
            tournamentMatchId = config.tournamentMatchId,
            leagueId = config.leagueId,
        )
    }
}
