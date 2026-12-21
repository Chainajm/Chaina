package com.example.game

import com.example.data.local.ClubEntity
import com.example.data.local.PlayerEntity
import com.example.data.model.GoalEvent
import com.example.data.model.HairStyle
import com.example.data.model.MatchMode

const val PITCH_W = 68f
const val PITCH_H = 105f
const val GOAL_WIDTH = 10.6f
const val GOAL_DEPTH = 3.2f
const val GOAL_LEFT = (PITCH_W - GOAL_WIDTH) / 2f
const val GOAL_RIGHT = (PITCH_W + GOAL_WIDTH) / 2f
const val BALL_RADIUS = 0.65f
const val PLAYER_RADIUS = 1.65f

enum class PlayerAnimState {
    IDLE,
    RUN,
    SPRINT,
    KICK_PASS,
    KICK_SHOOT,
    TACKLE,
    GK_DIVE,
    GK_CATCH,
    JUMP_HEAD,
    CELEBRATE,
}

enum class MatchPhase {
    KICKOFF,
    PLAYING,
    GOAL_CELEBRATION,
    HALF_TIME,
    OUT_OF_BOUNDS,
    FULL_TIME,
    PAUSED,
}

data class SimPlayer(
    val id: Long,
    val name: String,
    val surname: String,
    val number: Int,
    val position: String, // GK, DEF, MID, FWD
    val isHome: Boolean,
    var isUserControlled: Boolean,
    // Appearance
    val skinToneHex: Long,
    val hairStyle: HairStyle,
    val hairColorHex: Long,
    val bootColorHex: Long,
    val heightScale: Float,
    // Ratings
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val defending: Int,
    val dribbling: Int,
    val gkReflex: Int,
    // Spatial state (in meters, 0..68 x 0..105)
    var x: Float,
    var y: Float,
    var z: Float = 0f, // jump height
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var facingAngle: Float = -Math.PI.toFloat() / 2f, // radians, -PI/2 = up pitch
    var homeAnchorX: Float,
    var homeAnchorY: Float,
    // Animation state
    var animState: PlayerAnimState = PlayerAnimState.IDLE,
    var animTimer: Float = 0f,
    var stridePhase: Float = 0f,
    var diveDir: Float = 0f, // -1 left, +1 right for GK dive
    var stamina: Float = 1f,
    var stunTimer: Float = 0f,
    // Match stats
    var goals: Int = 0,
    var assists: Int = 0,
    var shots: Int = 0,
    var tackles: Int = 0,
    var saves: Int = 0,
    var yellowCards: Int = 0,
)

data class SimBall(
    var x: Float = PITCH_W / 2f,
    var y: Float = PITCH_H / 2f,
    var z: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var vz: Float = 0f,
    var spin: Float = 0f,
    var rollAngle: Float = 0f,
    var ownerId: Long? = null,
    var lastTouchPlayerId: Long? = null,
    var lastTouchIsHome: Boolean = true,
    var assistCandidateId: Long? = null,
    var assistCandidateName: String? = null,
    var trail: MutableList<Pair<Float, Float>> = mutableListOf(),
)

data class MatchParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    val colorHex: Long,
)

data class MatchHudSnapshot(
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val clockMinute: Int = 0,
    val half: Int = 1,
    val phase: MatchPhase = MatchPhase.KICKOFF,
    val bannerText: String = "",
    val bannerSubtext: String = "",
    val userHasBall: Boolean = false,
    val shootCharge: Float = 0f,
    val isSprinting: Boolean = false,
    val controlledPlayerName: String = "",
    val controlledPlayerNumber: Int = 10,
    val controlledStamina: Float = 1f,
    val netRippleTop: Float = 0f,
    val netRippleBottom: Float = 0f,
    val frameTick: Long = 0L,
    val lastGoal: GoalEvent? = null,
    val homePossessionPct: Int = 50,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
)

data class MatchLaunchConfig(
    val mode: MatchMode,
    val homeClub: ClubEntity,
    val awayClub: ClubEntity,
    val homeSquad: List<PlayerEntity>,
    val awaySquad: List<PlayerEntity>,
    val useAwayKitForHome: Boolean = false,
    val fixtureId: Long? = null,
    val tournamentMatchId: Long? = null,
    val leagueId: String? = null,
    val leagueName: String = "CHAINA SUPER LEAGUE",
)
