package com.example.data.seed

import com.example.data.local.ClubEntity
import com.example.data.local.LeagueEntity
import com.example.data.local.PlayerEntity
import com.example.data.model.BadgeStyle
import com.example.data.model.HairStyle
import com.example.data.model.KitPattern
import kotlin.random.Random

object LeagueSeedData {
    const val LEAGUE_CSL = "CSL"
    const val LEAGUE_ENG = "ENG"
    const val LEAGUE_ESP = "ESP"
    const val LEAGUE_ITA = "ITA"
    const val LEAGUE_GER = "GER"
    const val LEAGUE_FRA = "FRA"

    fun buildLeagues(): List<LeagueEntity> = listOf(
        LeagueEntity(
            id = LEAGUE_CSL,
            name = "CHAINA SUPER LEAGUE",
            shortCode = "CSL",
            country = "Global",
            primaryColorHex = 0xFF00D67D,
            accentColorHex = 0xFFF5C542,
            trophyName = "Chaina Sovereign Cup",
            hasPromotionRelegation = true,
            relegatedCount = 3,
            isCustomOwned = true,
        ),
        LeagueEntity(
            id = LEAGUE_ENG,
            name = "Premier League",
            shortCode = "EPL",
            country = "England",
            primaryColorHex = 0xFF6B21A8,
            accentColorHex = 0xFF38BDF8,
            trophyName = "Premier Crown Trophy",
            hasPromotionRelegation = true,
            relegatedCount = 3,
        ),
        LeagueEntity(
            id = LEAGUE_ESP,
            name = "La Liga",
            shortCode = "LAL",
            country = "Spain",
            primaryColorHex = 0xFFEF4444,
            accentColorHex = 0xFFF59E0B,
            trophyName = "Iberian Shield Trophy",
            hasPromotionRelegation = true,
            relegatedCount = 3,
        ),
        LeagueEntity(
            id = LEAGUE_ITA,
            name = "Serie A",
            shortCode = "SEA",
            country = "Italy",
            primaryColorHex = 0xFF0EA5E9,
            accentColorHex = 0xFF10B981,
            trophyName = "Scudetto Gold Cup",
            hasPromotionRelegation = true,
            relegatedCount = 3,
        ),
        LeagueEntity(
            id = LEAGUE_GER,
            name = "Bundesliga",
            shortCode = "BUN",
            country = "Germany",
            primaryColorHex = 0xFFDC2626,
            accentColorHex = 0xFFF8FAFC,
            trophyName = "Silver Meisterschale",
            hasPromotionRelegation = true,
            relegatedCount = 2,
        ),
        LeagueEntity(
            id = LEAGUE_FRA,
            name = "Ligue 1",
            shortCode = "LI1",
            country = "France",
            primaryColorHex = 0xFF2563EB,
            accentColorHex = 0xFFF5C542,
            trophyName = "Hexagon Champion Cup",
            hasPromotionRelegation = true,
            relegatedCount = 2,
        ),
    )

    private data class ClubSpec(
        val name: String,
        val shortName: String,
        val city: String,
        val stadium: String,
        val capacity: Int,
        val badge: BadgeStyle,
        val homeP: Long,
        val homeS: Long,
        val homeShorts: Long,
        val homeSocks: Long,
        val homePat: KitPattern,
        val awayP: Long,
        val awayS: Long,
        val awayShorts: Long,
        val awaySocks: Long,
        val awayPat: KitPattern,
        val ovr: Int,
    )

    private fun makeClub(id: Long, leagueId: String, s: ClubSpec): ClubEntity {
        val jitter = ((id * 7) % 5).toInt() - 2
        val att = (s.ovr + jitter).coerceIn(66, 94)
        val mid = (s.ovr - (jitter / 2)).coerceIn(66, 94)
        val def = (s.ovr - jitter).coerceIn(65, 93)
        return ClubEntity(
            id = id,
            leagueId = leagueId,
            name = s.name,
            shortName = s.shortName,
            city = s.city,
            stadiumName = s.stadium,
            stadiumCapacity = s.capacity,
            badgeStyle = s.badge.name,
            homeKitPrimaryHex = s.homeP,
            homeKitSecondaryHex = s.homeS,
            homeKitShortsHex = s.homeShorts,
            homeKitSocksHex = s.homeSocks,
            homeKitPattern = s.homePat.name,
            awayKitPrimaryHex = s.awayP,
            awayKitSecondaryHex = s.awayS,
            awayKitShortsHex = s.awayShorts,
            awayKitSocksHex = s.awaySocks,
            awayKitPattern = s.awayPat.name,
            attackRating = att,
            midfieldRating = mid,
            defenseRating = def,
            overallRating = s.ovr,
        )
    }

    fun buildAllClubs(): List<ClubEntity> {
        val result = mutableListOf<ClubEntity>()
        cslClubs.forEachIndexed { i, spec -> result.add(makeClub(100L + i, LEAGUE_CSL, spec)) }
        eplClubs.forEachIndexed { i, spec -> result.add(makeClub(200L + i, LEAGUE_ENG, spec)) }
        lalClubs.forEachIndexed { i, spec -> result.add(makeClub(300L + i, LEAGUE_ESP, spec)) }
        itaClubs.forEachIndexed { i, spec -> result.add(makeClub(400L + i, LEAGUE_ITA, spec)) }
        gerClubs.forEachIndexed { i, spec -> result.add(makeClub(500L + i, LEAGUE_GER, spec)) }
        fraClubs.forEachIndexed { i, spec -> result.add(makeClub(600L + i, LEAGUE_FRA, spec)) }
        return result
    }

    // Reserve promotion replacement clubs per league (used automatically during season rollover)
    val promotedPoolNames: Map<String, List<Triple<String, String, String>>> = mapOf(
        LEAGUE_CSL to listOf(
            Triple("Crescent Harbor FC", "CRH", "Crescent Arena"),
            Triple("Kestrel Athletic", "KES", "Kestrel Park"),
            Triple("Vanguard Spire", "VSP", "Spire Ground"),
            Triple("Canyon Rovers", "CNY", "Red Canyon Dome"),
            Triple("Timberline FC", "TMB", "Timberline Stadium"),
        ),
        LEAGUE_ENG to listOf(
            Triple("Wearside Black Cats", "WRS", "Wearside Stadium"),
            Triple("South Coast Saints", "SCS", "St. Mary Park"),
            Triple("Lancashire Clarets", "LNC", "Moorland Field"),
            Triple("Steel City Blades", "SCB", "Bramall Park"),
            Triple("Teesside Smoggies", "TSD", "Riverside Arena"),
        ),
        LEAGUE_ESP to listOf(
            Triple("Asturias Blue FC", "AST", "Tartiere Ground"),
            Triple("Cantabria Green", "CNT", "Sardinero Field"),
            Triple("Granada Nazaris", "GRN", "Carmenes Park"),
            Triple("Levante Frogs", "LVT", "Orriols Stadium"),
            Triple("Aragon Maños", "ARG", "Romareda Arena"),
        ),
        LEAGUE_ITA to listOf(
            Triple("Sassuolo Green", "SAS", "Mapei Park"),
            Triple("Pisa Towers FC", "PIS", "Garibaldi Arena"),
            Triple("Palermo Eagles", "PLM", "Barbera Stadium"),
            Triple("Bari Galletti", "BAR", "San Nicola Dome"),
            Triple("Cremona Violins", "CRM", "Zini Ground"),
        ),
        LEAGUE_GER to listOf(
            Triple("Rhineland Goats", "RHG", "Rhine Energy Park"),
            Triple("Hamburg Blues", "HMB", "Volkspark Arena"),
            Triple("Hanover Reds", "HNV", "Leine Stadium"),
            Triple("Dusseldorf Fort", "DSF", "Merkur Arena"),
        ),
        LEAGUE_FRA to listOf(
            Triple("Lorraine Maroons", "LRM", "Moselle Arena"),
            Triple("Breton Hakes", "BRH", "Moustoir Park"),
            Triple("Capital FC II", "CPF", "Charlety Ground"),
            Triple("Mediterranean Red", "MDR", "Velo Park"),
        ),
    )

    // 1. CHAINA SUPER LEAGUE (20 Completely Original Fictional Clubs)
    private val cslClubs = listOf(
        ClubSpec("Chaina United", "CHU", "Chaina Metro", "Chaina Sovereign Arena", 82000, BadgeStyle.CREST_CROWN, 0xFF00C86F, 0xFFF5C542, 0xFF0E1B16, 0xFF00C86F, KitPattern.CHEVRON, 0xFFF4F7F5, 0xFF00A85D, 0xFF00A85D, 0xFFF4F7F5, KitPattern.SASH, 89),
        ClubSpec("Solaris City", "SOL", "Solaris", "Helios Dome", 68000, BadgeStyle.CIRCLE_STAR, 0xFFF59E0B, 0xFF1E293B, 0xFF0F172A, 0xFFF59E0B, KitPattern.STRIPES, 0xFF1E293B, 0xFFF59E0B, 0xFF1E293B, 0xFFF59E0B, KitPattern.SOLID, 87),
        ClubSpec("Monarch Rovers", "MNR", "Kingsport", "Crown Pavilion", 64000, BadgeStyle.CREST_CROWN, 0xFF7C3AED, 0xFFF5C542, 0xFFF8FAFC, 0xFF7C3AED, KitPattern.SASH, 0xFFF5C542, 0xFF4C1D95, 0xFF4C1D95, 0xFFF5C542, KitPattern.HALVES, 86),
        ClubSpec("Red Peak Athletic", "RPK", "Highland", "Summit Caldera", 58000, BadgeStyle.SHIELD, 0xFFDC2626, 0xFF111827, 0xFF111827, 0xFFDC2626, KitPattern.HALVES, 0xFFF8FAFC, 0xFFDC2626, 0xFFDC2626, 0xFFF8FAFC, KitPattern.HOOPS, 85),
        ClubSpec("Ironwood FC", "IRW", "Ironwood", "The Foundry", 52000, BadgeStyle.HEXAGON, 0xFF334155, 0xFFF97316, 0xFF0F172A, 0xFF334155, KitPattern.STRIPES, 0xFFF97316, 0xFF0F172A, 0xFF0F172A, 0xFFF97316, KitPattern.CHEVRON, 84),
        ClubSpec("Emerald Coast", "EMC", "Verdant Bay", "Tidecrest Stadium", 55000, BadgeStyle.DIAMOND, 0xFF059669, 0xFFECFEFF, 0xFF064E3B, 0xFF10B981, KitPattern.HOOPS, 0xFFECFEFF, 0xFF059669, 0xFF059669, 0xFFECFEFF, KitPattern.STRIPES, 83),
        ClubSpec("Apex Vanguard", "APX", "Apex City", "Vanguard Park", 60000, BadgeStyle.HEXAGON, 0xFF0EA5E9, 0xFF0F172A, 0xFF0F172A, 0xFF0EA5E9, KitPattern.CHEVRON, 0xFF0F172A, 0xFF38BDF8, 0xFF0F172A, 0xFF38BDF8, KitPattern.SOLID, 83),
        ClubSpec("Nova Pulse FC", "NVP", "Novagrad", "Pulse Colosseum", 51000, BadgeStyle.CIRCLE_STAR, 0xFFEC4899, 0xFF1E1B4B, 0xFF1E1B4B, 0xFFEC4899, KitPattern.SASH, 0xFF1E1B4B, 0xFFEC4899, 0xFF1E1B4B, 0xFFF472B6, KitPattern.STRIPES, 82),
        ClubSpec("Sapphire Bay", "SPB", "Sapphire", "Blue Reef Arena", 49000, BadgeStyle.SHIELD, 0xFF1D4ED8, 0xFF93C5FD, 0xFFF8FAFC, 0xFF1D4ED8, KitPattern.SOLID, 0xFFF8FAFC, 0xFF1D4ED8, 0xFF1D4ED8, 0xFFF8FAFC, KitPattern.HOOPS, 81),
        ClubSpec("Obsidian Vale", "OBV", "Darkhaven", "Basalt Fortress", 46000, BadgeStyle.DIAMOND, 0xFF18181B, 0xFF10B981, 0xFF09090B, 0xFF10B981, KitPattern.SASH, 0xFFD1FAE5, 0xFF18181B, 0xFF18181B, 0xFFD1FAE5, KitPattern.HALVES, 81),
        ClubSpec("Delta Strikers", "DLT", "Delta Port", "Confluence Ground", 44000, BadgeStyle.PENNANT, 0xFFEA580C, 0xFFFEF3C7, 0xFF1F2937, 0xFFEA580C, KitPattern.STRIPES, 0xFFFEF3C7, 0xFFEA580C, 0xFFEA580C, 0xFF1F2937, KitPattern.SOLID, 80),
        ClubSpec("Horizon Town", "HRZ", "Horizon", "Skyline Stadium", 42000, BadgeStyle.CIRCLE_STAR, 0xFF14B8A6, 0xFF042F2E, 0xFFF8FAFC, 0xFF14B8A6, KitPattern.HALVES, 0xFF042F2E, 0xFF2DD4BF, 0xFF042F2E, 0xFF2DD4BF, KitPattern.CHEVRON, 79),
        ClubSpec("Titan Harbors", "TTN", "Port Titan", "Anvil Dockyard", 48000, BadgeStyle.HEXAGON, 0xFF475569, 0xFFEF4444, 0xFF1E293B, 0xFFEF4444, KitPattern.SOLID, 0xFFEF4444, 0xFF1E293B, 0xFF1E293B, 0xFFF8FAFC, KitPattern.STRIPES, 79),
        ClubSpec("Crownridge", "CWR", "Ridgeview", "Highcrest Park", 39000, BadgeStyle.CREST_CROWN, 0xFF991B1B, 0xFFF5C542, 0xFFF8FAFC, 0xFF991B1B, KitPattern.STRIPES, 0xFFF8FAFC, 0xFF991B1B, 0xFF991B1B, 0xFFF8FAFC, KitPattern.SASH, 78),
        ClubSpec("Stormbridge", "STB", "Stormford", "Lightning Arch", 37000, BadgeStyle.SHIELD, 0xFF4338CA, 0xFF38BDF8, 0xFF1E1B4B, 0xFF4338CA, KitPattern.HOOPS, 0xFF38BDF8, 0xFF1E1B4B, 0xFF1E1B4B, 0xFF38BDF8, KitPattern.SOLID, 77),
        ClubSpec("Amberfield", "AMB", "Amberton", "Golden Meadow", 35000, BadgeStyle.PENNANT, 0xFFD97706, 0xFF78350F, 0xFF451A03, 0xFFD97706, KitPattern.SOLID, 0xFFFDF2F8, 0xFFD97706, 0xFF78350F, 0xFFD97706, KitPattern.STRIPES, 76),
        ClubSpec("Zephyr Wanderers", "ZPH", "Windmere", "Gale Field", 33000, BadgeStyle.DIAMOND, 0xFF0284C7, 0xFFF8FAFC, 0xFF0369A1, 0xFFF8FAFC, KitPattern.STRIPES, 0xFF0F172A, 0xFF38BDF8, 0xFF0284C7, 0xFF0F172A, KitPattern.HOOPS, 76),
        ClubSpec("Vortex Albion", "VTX", "Vortex", "Cyclone Arena", 32000, BadgeStyle.HEXAGON, 0xFFBE123C, 0xFFFDE047, 0xFF4C0519, 0xFFBE123C, KitPattern.CHEVRON, 0xFFFDE047, 0xFF4C0519, 0xFF4C0519, 0xFFFDE047, KitPattern.SOLID, 75),
        ClubSpec("Cobalt Stars", "CBS", "Cobalt", "Starlight Bowl", 30000, BadgeStyle.CIRCLE_STAR, 0xFF2563EB, 0xFFFFFFFF, 0xFF1E3A8A, 0xFF2563EB, KitPattern.HALVES, 0xFFFFFFFF, 0xFF2563EB, 0xFF2563EB, 0xFFFFFFFF, KitPattern.CHEVRON, 74),
        ClubSpec("Summit City", "SMC", "Peakside", "Cloudtop Ground", 28000, BadgeStyle.SHIELD, 0xFF65A30D, 0xFF1A2E05, 0xFF1A2E05, 0xFF65A30D, KitPattern.SASH, 0xFFF7FEE7, 0xFF3F6212, 0xFF3F6212, 0xFFF7FEE7, KitPattern.SOLID, 73),
    )

    // 2. PREMIER LEAGUE FORMAT (20 English clubs with original non-trademarked identities)
    private val eplClubs = listOf(
        ClubSpec("East Manchester Sky", "EMS", "Manchester", "Etihad East Park", 53400, BadgeStyle.CIRCLE_STAR, 0xFF6CABDD, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF6CABDD, KitPattern.SOLID, 0xFF1E1B4B, 0xFFF5C542, 0xFF1E1B4B, 0xFFF5C542, KitPattern.SASH, 89),
        ClubSpec("North London Red", "NLR", "London", "Holloway Arena", 60700, BadgeStyle.SHIELD, 0xFFEF0107, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFEF0107, KitPattern.SOLID, 0xFF111827, 0xFF00D67D, 0xFF111827, 0xFF111827, KitPattern.CHEVRON, 88),
        ClubSpec("Mersey Red FC", "MRD", "Liverpool", "Anfield Road End", 61200, BadgeStyle.CREST_CROWN, 0xFFC8102E, 0xFFF6EB61, 0xFFC8102E, 0xFFC8102E, KitPattern.SOLID, 0xFF0F172A, 0xFF38BDF8, 0xFF0F172A, 0xFF38BDF8, KitPattern.SOLID, 88),
        ClubSpec("West London Blues", "WLB", "London", "Fulham Bridge", 40300, BadgeStyle.CIRCLE_STAR, 0xFF034694, 0xFFFFFFFF, 0xFF034694, 0xFFFFFFFF, KitPattern.SOLID, 0xFFFDE68A, 0xFF034694, 0xFF034694, 0xFFFDE68A, KitPattern.SOLID, 84),
        ClubSpec("Manchester Devils", "MND", "Manchester", "Trafford Theatre", 74300, BadgeStyle.SHIELD, 0xFFDA291C, 0xFF000000, 0xFFFFFFFF, 0xFF000000, KitPattern.SOLID, 0xFF1E3A5F, 0xFF93C5FD, 0xFF1E3A5F, 0xFF1E3A5F, KitPattern.HALVES, 83),
        ClubSpec("North London White", "NLW", "London", "Seven Sisters Dome", 62800, BadgeStyle.PENNANT, 0xFFF8FAFC, 0xFF132257, 0xFF132257, 0xFFF8FAFC, KitPattern.SOLID, 0xFF132257, 0xFF60A5FA, 0xFF132257, 0xFF60A5FA, KitPattern.STRIPES, 83),
        ClubSpec("Birmingham Villa", "BMV", "Birmingham", "Aston Grounds", 42600, BadgeStyle.SHIELD, 0xFF670E36, 0xFF95BFE5, 0xFFFFFFFF, 0xFF95BFE5, KitPattern.SOLID, 0xFFFFFFFF, 0xFF670E36, 0xFF670E36, 0xFFFFFFFF, KitPattern.HOOPS, 82),
        ClubSpec("Tyneside Magpies", "TNM", "Newcastle", "Tyne Park", 52300, BadgeStyle.CREST_CROWN, 0xFF111827, 0xFFFFFFFF, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFF065F46, 0xFFFFFFFF, 0xFF065F46, 0xFFFFFFFF, KitPattern.SOLID, 82),
        ClubSpec("Sussex Seagulls", "SXG", "Brighton", "Falmer Bowl", 31800, BadgeStyle.CIRCLE_STAR, 0xFF0057B8, 0xFFFFFFFF, 0xFF0057B8, 0xFFFFFFFF, KitPattern.STRIPES, 0xFFFACC15, 0xFF111827, 0xFF111827, 0xFFFACC15, KitPattern.SOLID, 80),
        ClubSpec("East London Hammers", "ELH", "London", "Stratford Oval", 62500, BadgeStyle.HEXAGON, 0xFF7A263A, 0xFF1BB1E7, 0xFFFFFFFF, 0xFF7A263A, KitPattern.SOLID, 0xFF111827, 0xFFF5C542, 0xFF111827, 0xFFF5C542, KitPattern.SASH, 79),
        ClubSpec("West London Cottagers", "WLC", "London", "Thames Cottage", 25700, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFF111827, 0xFF111827, 0xFFFFFFFF, KitPattern.SOLID, 0xFFDC2626, 0xFF111827, 0xFF111827, 0xFFDC2626, KitPattern.SOLID, 78),
        ClubSpec("South London Eagles", "SLE", "London", "Selhurst Hill", 25500, BadgeStyle.DIAMOND, 0xFF1B458F, 0xFFC4122E, 0xFF1B458F, 0xFF1B458F, KitPattern.STRIPES, 0xFFFACC15, 0xFF1B458F, 0xFF1B458F, 0xFFFACC15, KitPattern.SASH, 78),
        ClubSpec("West London Bees", "WLB2", "London", "Kew Bridge Field", 17200, BadgeStyle.CIRCLE_STAR, 0xFFE30613, 0xFFFFFFFF, 0xFF111827, 0xFFE30613, KitPattern.STRIPES, 0xFFF472B6, 0xFF1E293B, 0xFF1E293B, 0xFFF472B6, KitPattern.HALVES, 78),
        ClubSpec("Coastal Cherries", "CCH", "Bournemouth", "Dean Court", 11300, BadgeStyle.SHIELD, 0xFFB50E12, 0xFF000000, 0xFF000000, 0xFFB50E12, KitPattern.STRIPES, 0xFFF8FAFC, 0xFF6B21A8, 0xFF6B21A8, 0xFFF8FAFC, KitPattern.SOLID, 77),
        ClubSpec("Trent Forest", "TRF", "Nottingham", "River Trent Ground", 30400, BadgeStyle.PENNANT, 0xFFDD0000, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFDD0000, KitPattern.SOLID, 0xFF1E3A8A, 0xFFFACC15, 0xFF1E3A8A, 0xFF1E3A8A, KitPattern.SOLID, 78),
        ClubSpec("Midlands Wolves", "MDW", "Wolverhampton", "Black Country Park", 31700, BadgeStyle.HEXAGON, 0xFFFDB913, 0xFF231F20, 0xFF231F20, 0xFFFDB913, KitPattern.SOLID, 0xFF1E293B, 0xFFFDB913, 0xFF1E293B, 0xFFFDB913, KitPattern.CHEVRON, 76),
        ClubSpec("Mersey Blue FC", "MBL", "Liverpool", "Bramley Dock Arena", 52800, BadgeStyle.SHIELD, 0xFF003399, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF003399, KitPattern.SOLID, 0xFF111827, 0xFF38BDF8, 0xFF111827, 0xFF38BDF8, KitPattern.HOOPS, 76),
        ClubSpec("Yorkshire Whites", "YKW", "Leeds", "Elland Field", 37600, BadgeStyle.CREST_CROWN, 0xFFF8FAFC, 0xFFFFCD00, 0xFFF8FAFC, 0xFF1D4ED8, KitPattern.SOLID, 0xFFFFCD00, 0xFF1D4ED8, 0xFF1D4ED8, 0xFFFFCD00, KitPattern.SOLID, 75),
        ClubSpec("Leicester Foxes", "LCF", "Leicester", "Shire Power Dome", 32200, BadgeStyle.CIRCLE_STAR, 0xFF0053A0, 0xFFFDBE11, 0xFFFFFFFF, 0xFF0053A0, KitPattern.SOLID, 0xFF0F172A, 0xFFEC4899, 0xFF0F172A, 0xFF0F172A, KitPattern.SASH, 74),
        ClubSpec("Suffolk Tractors", "SFT", "Ipswich", "Portman Meadows", 30000, BadgeStyle.SHIELD, 0xFF3A64A3, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF3A64A3, KitPattern.SOLID, 0xFF7F1D1D, 0xFFF8FAFC, 0xFF7F1D1D, 0xFF7F1D1D, KitPattern.STRIPES, 73),
    )

    // 3. LA LIGA FORMAT (20 Spanish clubs)
    private val lalClubs = listOf(
        ClubSpec("Madrid Blancos", "MRB", "Madrid", "Castellana Arena", 81000, BadgeStyle.CREST_CROWN, 0xFFF8FAFC, 0xFFF5C542, 0xFFF8FAFC, 0xFFF8FAFC, KitPattern.SOLID, 0xFFF97316, 0xFF111827, 0xFF111827, 0xFFF97316, KitPattern.SOLID, 90),
        ClubSpec("Catalonia Blaugrana", "CBL", "Barcelona", "Les Corts Bowl", 99000, BadgeStyle.SHIELD, 0xFF004D98, 0xFFA50044, 0xFF004D98, 0xFFA50044, KitPattern.HALVES, 0xFF111827, 0xFF004D98, 0xFF111827, 0xFFA50044, KitPattern.SOLID, 89),
        ClubSpec("Madrid Rojiblancos", "MRJ", "Madrid", "Metropolis Field", 70400, BadgeStyle.SHIELD, 0xFFCB3524, 0xFFFFFFFF, 0xFF272E61, 0xFFCB3524, KitPattern.STRIPES, 0xFF1E293B, 0xFFCB3524, 0xFF1E293B, 0xFFCB3524, KitPattern.SOLID, 85),
        ClubSpec("Basque Lions", "BSL", "Bilbao", "San Mames Citadel", 53300, BadgeStyle.CREST_CROWN, 0xFFEE2523, 0xFFFFFFFF, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFF1D4ED8, 0xFFFFFFFF, 0xFF1D4ED8, 0xFFFFFFFF, KitPattern.SOLID, 82),
        ClubSpec("Basque Blue", "BSB", "San Sebastian", "Anoeta Arena", 40000, BadgeStyle.CIRCLE_STAR, 0xFF0067B1, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF0067B1, KitPattern.STRIPES, 0xFF0F172A, 0xFFF5C542, 0xFF0F172A, 0xFFF5C542, KitPattern.SOLID, 81),
        ClubSpec("Submarine Yellow", "SBY", "Villarreal", "Ceramic Bowl", 23500, BadgeStyle.HEXAGON, 0xFFFFE667, 0xFF005187, 0xFFFFE667, 0xFFFFE667, KitPattern.SOLID, 0xFF7F1D1D, 0xFFFDE68A, 0xFF7F1D1D, 0xFFFDE68A, KitPattern.SOLID, 81),
        ClubSpec("Sevilla Verdiblancos", "SVV", "Seville", "Heliopolis Park", 60700, BadgeStyle.PENNANT, 0xFF0BB363, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF0BB363, KitPattern.STRIPES, 0xFF14532D, 0xFFF5C542, 0xFF14532D, 0xFF14532D, KitPattern.SASH, 80),
        ClubSpec("Girona Red", "GRR", "Girona", "Montilivi Hill", 14600, BadgeStyle.DIAMOND, 0xFFCD2534, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFCD2534, KitPattern.STRIPES, 0xFF0F172A, 0xFFF472B6, 0xFF0F172A, 0xFFF472B6, KitPattern.CHEVRON, 79),
        ClubSpec("Sevilla Nervion", "SVN", "Seville", "Nervion Stadium", 43800, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFFF43333, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, 0xFFB91C1C, 0xFFFFFFFF, 0xFFB91C1C, 0xFFB91C1C, KitPattern.SOLID, 79),
        ClubSpec("Valencia Bats", "VLB", "Valencia", "Mestalla Arch", 49400, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFF111827, 0xFF111827, 0xFFFFFFFF, KitPattern.SOLID, 0xFF111827, 0xFFF97316, 0xFF111827, 0xFFF97316, KitPattern.SOLID, 78),
        ClubSpec("Galicia Celts", "GLC", "Vigo", "Balaidos Park", 29000, BadgeStyle.CIRCLE_STAR, 0xFF8AC3EE, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF8AC3EE, KitPattern.SOLID, 0xFF0F172A, 0xFF8AC3EE, 0xFF0F172A, 0xFF8AC3EE, KitPattern.SASH, 77),
        ClubSpec("Navarre Reds", "NVR", "Pamplona", "El Sadar Field", 23500, BadgeStyle.CREST_CROWN, 0xFFD91A21, 0xFF0A346F, 0xFF0A346F, 0xFF111827, KitPattern.SOLID, 0xFFF8FAFC, 0xFFD91A21, 0xFF0A346F, 0xFFF8FAFC, KitPattern.HOOPS, 77),
        ClubSpec("Island Mallorquins", "IML", "Palma", "Son Moix Bowl", 23100, BadgeStyle.DIAMOND, 0xFFE20613, 0xFF111827, 0xFF111827, 0xFF111827, KitPattern.SOLID, 0xFFF8FAFC, 0xFFE20613, 0xFF111827, 0xFFF8FAFC, KitPattern.SASH, 76),
        ClubSpec("Madrid Franja", "MFJ", "Madrid", "Vallecas Ground", 14700, BadgeStyle.PENNANT, 0xFFFFFFFF, 0xFFEF4444, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.SASH, 0xFF111827, 0xFFEF4444, 0xFF111827, 0xFF111827, KitPattern.SASH, 76),
        ClubSpec("Madrid Blues", "MDB", "Getafe", "Coliseum South", 17300, BadgeStyle.CIRCLE_STAR, 0xFF005999, 0xFFFFFFFF, 0xFF005999, 0xFF005999, KitPattern.SOLID, 0xFFDC2626, 0xFF111827, 0xFFDC2626, 0xFFDC2626, KitPattern.SOLID, 75),
        ClubSpec("Canary Yellows", "CNY", "Las Palmas", "Gran Canaria Bowl", 32400, BadgeStyle.SHIELD, 0xFFFACC15, 0xFF0369A1, 0xFF0369A1, 0xFF0369A1, KitPattern.SOLID, 0xFF0369A1, 0xFFFACC15, 0xFF0369A1, 0xFFFACC15, KitPattern.HOOPS, 74),
        ClubSpec("Vitoria Gloriosos", "VGL", "Vitoria", "Mendizorrotza Park", 19800, BadgeStyle.HEXAGON, 0xFF0761AF, 0xFFFFFFFF, 0xFF0761AF, 0xFFFFFFFF, KitPattern.STRIPES, 0xFF7F1D1D, 0xFFF8FAFC, 0xFF7F1D1D, 0xFF7F1D1D, KitPattern.SOLID, 74),
        ClubSpec("Barcelona Pericos", "BCP", "Barcelona", "Cornella Arena", 40500, BadgeStyle.CIRCLE_STAR, 0xFF007FC8, 0xFFFFFFFF, 0xFF007FC8, 0xFFFFFFFF, KitPattern.STRIPES, 0xFF111827, 0xFF38BDF8, 0xFF111827, 0xFF38BDF8, KitPattern.SOLID, 74),
        ClubSpec("Andalusia Whites", "ADW", "Cadiz", "Mirandilla Field", 21000, BadgeStyle.SHIELD, 0xFFF5C542, 0xFF1E3A8A, 0xFF1E3A8A, 0xFFF5C542, KitPattern.SOLID, 0xFF1E3A8A, 0xFFF5C542, 0xFF1E3A8A, 0xFF1E3A8A, KitPattern.CHEVRON, 73),
        ClubSpec("Valladolid Violet", "VLV", "Valladolid", "Zorrilla Stadium", 27600, BadgeStyle.CREST_CROWN, 0xFF7B2F8E, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF7B2F8E, KitPattern.STRIPES, 0xFF1E293B, 0xFFC084FC, 0xFF1E293B, 0xFFC084FC, KitPattern.SOLID, 72),
    )

    // 4. SERIE A FORMAT (20 Italian clubs)
    private val itaClubs = listOf(
        ClubSpec("Milano Nerazzurri", "MNR", "Milan", "San Siro East", 75900, BadgeStyle.CIRCLE_STAR, 0xFF010E80, 0xFF0A0A0A, 0xFF0A0A0A, 0xFF010E80, KitPattern.STRIPES, 0xFFF8FAFC, 0xFF010E80, 0xFFF8FAFC, 0xFF010E80, KitPattern.SASH, 88),
        ClubSpec("Milano Rossoneri", "MRN", "Milan", "San Siro West", 75900, BadgeStyle.SHIELD, 0xFFFB090B, 0xFF111111, 0xFF111111, 0xFF111111, KitPattern.STRIPES, 0xFFF8FAFC, 0xFFFB090B, 0xFFF8FAFC, 0xFFF8FAFC, KitPattern.SOLID, 85),
        ClubSpec("Torino Bianconeri", "TRB", "Turin", "Alps Arena", 41500, BadgeStyle.HEXAGON, 0xFFFFFFFF, 0xFF111111, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.STRIPES, 0xFFFACC15, 0xFF111827, 0xFF111827, 0xFFFACC15, KitPattern.SOLID, 85),
        ClubSpec("Napoli Azzurri", "NPA", "Naples", "Vesuvio Stadium", 54700, BadgeStyle.CIRCLE_STAR, 0xFF12A0D7, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF12A0D7, KitPattern.SOLID, 0xFF0F172A, 0xFF12A0D7, 0xFF0F172A, 0xFF0F172A, KitPattern.CHEVRON, 84),
        ClubSpec("Bergamo Goddess", "BGG", "Bergamo", "Orobica Park", 24000, BadgeStyle.SHIELD, 0xFF1E71B8, 0xFF111827, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFFFFFFFF, 0xFF1E71B8, 0xFFFFFFFF, 0xFF1E71B8, KitPattern.HOOPS, 83),
        ClubSpec("Roma Giallorossi", "RMG", "Rome", "Tiber Olympic", 70600, BadgeStyle.CREST_CROWN, 0xFF8E1F2F, 0xFFF0BC42, 0xFF8E1F2F, 0xFF8E1F2F, KitPattern.SOLID, 0xFFF8FAFC, 0xFF8E1F2F, 0xFF8E1F2F, 0xFFF8FAFC, KitPattern.SASH, 82),
        ClubSpec("Roma Biancocelesti", "RMB", "Rome", "Olimpico North", 70600, BadgeStyle.PENNANT, 0xFF87D8F7, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF87D8F7, KitPattern.SOLID, 0xFF1E293B, 0xFFF5C542, 0xFF1E293B, 0xFFF5C542, KitPattern.SOLID, 81),
        ClubSpec("Firenze Viola", "FRV", "Florence", "Arno Field", 43100, BadgeStyle.DIAMOND, 0xFF4F2B93, 0xFFFFFFFF, 0xFF4F2B93, 0xFF4F2B93, KitPattern.SOLID, 0xFFFFFFFF, 0xFF4F2B93, 0xFFFFFFFF, 0xFF4F2B93, KitPattern.SASH, 80),
        ClubSpec("Bologna Rossoblu", "BLR", "Bologna", "Dall'Ara Arch", 38200, BadgeStyle.SHIELD, 0xFF1A2F48, 0xFFA21C26, 0xFFFFFFFF, 0xFF1A2F48, KitPattern.STRIPES, 0xFFFFFFFF, 0xFFA21C26, 0xFF1A2F48, 0xFFFFFFFF, KitPattern.SASH, 79),
        ClubSpec("Torino Granata", "TRG", "Turin", "Superga Bowl", 28100, BadgeStyle.SHIELD, 0xFF8A1E03, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF111827, KitPattern.SOLID, 0xFFFFFFFF, 0xFF8A1E03, 0xFF8A1E03, 0xFFFFFFFF, KitPattern.SOLID, 78),
        ClubSpec("Monza Biancorossi", "MZB", "Monza", "Brianteo Arena", 17100, BadgeStyle.DIAMOND, 0xFFE3001B, 0xFFFFFFFF, 0xFFE3001B, 0xFFE3001B, KitPattern.SOLID, 0xFFFFFFFF, 0xFFE3001B, 0xFFFFFFFF, 0xFFE3001B, KitPattern.STRIPES, 76),
        ClubSpec("Genova Grifone", "GNG", "Genoa", "Ferraris Stadium", 36500, BadgeStyle.CREST_CROWN, 0xFF991B1B, 0xFF1E3A8A, 0xFF1E3A8A, 0xFF1E3A8A, KitPattern.HALVES, 0xFFFFFFFF, 0xFF991B1B, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.HOOPS, 76),
        ClubSpec("Udine Bianconeri", "UDB", "Udine", "Friuli Arena", 25100, BadgeStyle.HEXAGON, 0xFFFFFFFF, 0xFF111827, 0xFF111827, 0xFFFFFFFF, KitPattern.STRIPES, 0xFF1E3A8A, 0xFFF5C542, 0xFF1E3A8A, 0xFFF5C542, KitPattern.SOLID, 76),
        ClubSpec("Parma Crociati", "PRC", "Parma", "Tardini Field", 22300, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFF111827, 0xFF111827, 0xFFFFFFFF, KitPattern.CHEVRON, 0xFFFACC15, 0xFF1E3A8A, 0xFF1E3A8A, 0xFFFACC15, KitPattern.HOOPS, 75),
        ClubSpec("Como Lariani", "CML", "Como", "Lakefront Ground", 13600, BadgeStyle.CIRCLE_STAR, 0xFF0055A4, 0xFFFFFFFF, 0xFF0055A4, 0xFF0055A4, KitPattern.SOLID, 0xFFFFFFFF, 0xFF0055A4, 0xFFFFFFFF, 0xFF0055A4, KitPattern.SOLID, 75),
        ClubSpec("Verona Mastini", "VRM", "Verona", "Bentegodi Bowl", 39200, BadgeStyle.PENNANT, 0xFF005395, 0xFFFFED00, 0xFF005395, 0xFF005395, KitPattern.SOLID, 0xFFFFED00, 0xFF005395, 0xFFFFED00, 0xFF005395, KitPattern.SOLID, 74),
        ClubSpec("Empoli Azzurri", "EMA", "Empoli", "Castellani Park", 16200, BadgeStyle.CIRCLE_STAR, 0xFF00579C, 0xFFFFFFFF, 0xFF00579C, 0xFF00579C, KitPattern.SOLID, 0xFFFFFFFF, 0xFF00579C, 0xFF00579C, 0xFFFFFFFF, KitPattern.HOOPS, 74),
        ClubSpec("Cagliari Rossoblu", "CGR", "Cagliari", "Sardinia Arena", 16400, BadgeStyle.SHIELD, 0xFF002350, 0xFF9F1239, 0xFF002350, 0xFF002350, KitPattern.HALVES, 0xFFFFFFFF, 0xFF002350, 0xFF9F1239, 0xFFFFFFFF, KitPattern.SOLID, 73),
        ClubSpec("Lecce Giallorossi", "LCG", "Lecce", "Via del Mare", 31500, BadgeStyle.PENNANT, 0xFFDC2626, 0xFFFACC15, 0xFF1E3A8A, 0xFFDC2626, KitPattern.STRIPES, 0xFFF8FAFC, 0xFFDC2626, 0xFF1E3A8A, 0xFFF8FAFC, KitPattern.SOLID, 73),
        ClubSpec("Venezia Lagunari", "VNL", "Venice", "Lagoon Stadium", 11100, BadgeStyle.DIAMOND, 0xFF111827, 0xFFEA580C, 0xFF111827, 0xFF15803D, KitPattern.HOOPS, 0xFFF8FAFC, 0xFF15803D, 0xFF111827, 0xFFEA580C, KitPattern.SOLID, 72),
    )

    // 5. BUNDESLIGA FORMAT (20 German clubs)
    private val gerClubs = listOf(
        ClubSpec("Munich Red", "MNR", "Munich", "Bavaria Allianz Bowl", 75000, BadgeStyle.CIRCLE_STAR, 0xFFDC052D, 0xFFFFFFFF, 0xFFDC052D, 0xFFDC052D, KitPattern.SOLID, 0xFF111827, 0xFFDC052D, 0xFF111827, 0xFF111827, KitPattern.CHEVRON, 89),
        ClubSpec("Rhineland Werkself", "RHW", "Leverkusen", "Bay Arena West", 30200, BadgeStyle.CREST_CROWN, 0xFFE32221, 0xFF111827, 0xFF111827, 0xFF111827, KitPattern.SOLID, 0xFFF8FAFC, 0xFFE32221, 0xFF111827, 0xFFE32221, KitPattern.SASH, 87),
        ClubSpec("Westphalia Yellow", "WPY", "Dortmund", "Ruhr Signal Wall", 81300, BadgeStyle.HEXAGON, 0xFFFDE100, 0xFF111827, 0xFF111827, 0xFFFDE100, KitPattern.STRIPES, 0xFF111827, 0xFFFDE100, 0xFF111827, 0xFFFDE100, KitPattern.CHEVRON, 85),
        ClubSpec("Saxony Bulls", "SXB", "Leipzig", "Red Arena East", 47000, BadgeStyle.DIAMOND, 0xFFFFFFFF, 0xFFDD0741, 0xFFDD0741, 0xFFFFFFFF, KitPattern.CHEVRON, 0xFFDD0741, 0xFF1E3A8A, 0xFF1E3A8A, 0xFFDD0741, KitPattern.SOLID, 84),
        ClubSpec("Stuttgart Whites", "STW", "Stuttgart", "Neckar Park", 60400, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFFE32219, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.HOOPS, 0xFFE32219, 0xFF111827, 0xFFE32219, 0xFFE32219, KitPattern.HOOPS, 82),
        ClubSpec("Frankfurt Eagles", "FKE", "Frankfurt", "Main Bank Arena", 58000, BadgeStyle.CIRCLE_STAR, 0xFF111827, 0xFFE1000F, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFFFFFFFF, 0xFF111827, 0xFF111827, 0xFFFFFFFF, KitPattern.SOLID, 81),
        ClubSpec("Freiburg Breisgau", "FRB", "Freiburg", "Black Forest Park", 34700, BadgeStyle.SHIELD, 0xFFE2001A, 0xFF111827, 0xFF111827, 0xFFE2001A, KitPattern.SOLID, 0xFFFFFFFF, 0xFFE2001A, 0xFF111827, 0xFFFFFFFF, KitPattern.SASH, 79),
        ClubSpec("Lower Saxony Wolves", "LSW", "Wolfsburg", "VW North Arena", 30000, BadgeStyle.HEXAGON, 0xFF65B32E, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF65B32E, KitPattern.SOLID, 0xFF0F172A, 0xFF65B32E, 0xFF0F172A, 0xFF65B32E, KitPattern.CHEVRON, 78),
        ClubSpec("Gladbach Foals", "GLF", "Monchengladbach", "Borussia Park", 54000, BadgeStyle.DIAMOND, 0xFFFFFFFF, 0xFF111827, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.STRIPES, 0xFF15803D, 0xFF111827, 0xFF111827, 0xFF15803D, KitPattern.SOLID, 78),
        ClubSpec("Bremen River", "BRR", "Bremen", "Weser Stadium", 42100, BadgeStyle.DIAMOND, 0xFF1D9053, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF1D9053, KitPattern.CHEVRON, 0xFF111827, 0xFF1D9053, 0xFF111827, 0xFF1D9053, KitPattern.SOLID, 77),
        ClubSpec("Mainz Carnival", "MZC", "Mainz", "Mewa Field", 33300, BadgeStyle.CIRCLE_STAR, 0xFFC3141E, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFC3141E, KitPattern.HALVES, 0xFF0F172A, 0xFFFACC15, 0xFF0F172A, 0xFFFACC15, KitPattern.SOLID, 77),
        ClubSpec("Bavaria Fuggers", "BVF", "Augsburg", "WWK Arena", 30600, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFFBA3733, 0xFFFFFFFF, 0xFF15803D, KitPattern.SASH, 0xFF14532D, 0xFFFFFFFF, 0xFF14532D, 0xFF14532D, KitPattern.SOLID, 76),
        ClubSpec("Berlin Iron", "BLI", "Berlin", "Old Forester Park", 22000, BadgeStyle.PENNANT, 0xFFED1C24, 0xFFFFFFFF, 0xFFED1C24, 0xFFED1C24, KitPattern.SOLID, 0xFF1E293B, 0xFFED1C24, 0xFF1E293B, 0xFFED1C24, KitPattern.STRIPES, 76),
        ClubSpec("Krautheim Village", "KRV", "Sinsheim", "PreZero Bowl", 30100, BadgeStyle.SHIELD, 0xFF1961B5, 0xFFFFFFFF, 0xFF1961B5, 0xFF1961B5, KitPattern.SOLID, 0xFFF8FAFC, 0xFF1961B5, 0xFF1961B5, 0xFFF8FAFC, KitPattern.HOOPS, 76),
        ClubSpec("Heidenheim Peak", "HDP", "Heidenheim", "Voith Hill Arena", 15000, BadgeStyle.HEXAGON, 0xFFE2001A, 0xFF003B7E, 0xFF003B7E, 0xFFE2001A, KitPattern.HALVES, 0xFF003B7E, 0xFFE2001A, 0xFF003B7E, 0xFF003B7E, KitPattern.SOLID, 75),
        ClubSpec("Hamburg Pirates", "HMP", "Hamburg", "Millerntor Dock", 29500, BadgeStyle.SHIELD, 0xFF624839, 0xFFFFFFFF, 0xFF624839, 0xFF624839, KitPattern.SOLID, 0xFFFFFFFF, 0xFF624839, 0xFFFFFFFF, 0xFF624839, KitPattern.STRIPES, 74),
        ClubSpec("Ruhr Blues", "RHB", "Bochum", "Ruhrstadion", 26000, BadgeStyle.PENNANT, 0xFF005CA9, 0xFFFFFFFF, 0xFF005CA9, 0xFF005CA9, KitPattern.SOLID, 0xFFFFFFFF, 0xFF005CA9, 0xFF005CA9, 0xFFFFFFFF, KitPattern.CHEVRON, 73),
        ClubSpec("Kiel Storks", "KLS", "Kiel", "Holstein Park", 15000, BadgeStyle.CIRCLE_STAR, 0xFF0057A3, 0xFFDC2626, 0xFFFFFFFF, 0xFFDC2626, KitPattern.SOLID, 0xFFFFFFFF, 0xFF0057A3, 0xFF0057A3, 0xFFFFFFFF, KitPattern.SASH, 73),
        ClubSpec("Cologne Goats", "CLG", "Cologne", "Mungersdorf Dome", 50000, BadgeStyle.CREST_CROWN, 0xFFFFFFFF, 0xFFED1C24, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.STRIPES, 0xFFED1C24, 0xFFFFFFFF, 0xFFED1C24, 0xFFED1C24, KitPattern.SOLID, 74),
        ClubSpec("Hamburg Sailors", "HMS", "Hamburg", "Elbe Volkspark", 57000, BadgeStyle.DIAMOND, 0xFF0A3F86, 0xFFFFFFFF, 0xFFDC2626, 0xFF0A3F86, KitPattern.SOLID, 0xFF111827, 0xFF38BDF8, 0xFF111827, 0xFF38BDF8, KitPattern.HOOPS, 74),
    )

    // 6. LIGUE 1 FORMAT (20 French clubs)
    private val fraClubs = listOf(
        ClubSpec("Paris Capitals", "PRC", "Paris", "Parc des Rois", 48500, BadgeStyle.CIRCLE_STAR, 0xFF004170, 0xFFDA291C, 0xFF004170, 0xFF004170, KitPattern.CHEVRON, 0xFFFFFFFF, 0xFF004170, 0xFFFFFFFF, 0xFFDA291C, KitPattern.SASH, 89),
        ClubSpec("Principality Red", "PRR", "Monaco", "Louis Harbor Park", 18500, BadgeStyle.CREST_CROWN, 0xFFE51B22, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.HALVES, 0xFF111827, 0xFFF5C542, 0xFF111827, 0xFF111827, KitPattern.SOLID, 84),
        ClubSpec("Mediterranean Blue", "MDB", "Marseille", "Velodrome Bowl", 67300, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFF2FAEE0, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.SOLID, 0xFF2FAEE0, 0xFFFFFFFF, 0xFF2FAEE0, 0xFF2FAEE0, KitPattern.SOLID, 83),
        ClubSpec("Northern Dogs", "NRD", "Lille", "Pierre Mauroy Dome", 50100, BadgeStyle.HEXAGON, 0xFFDA121A, 0xFF1E3A8A, 0xFF1E3A8A, 0xFFDA121A, KitPattern.CHEVRON, 0xFFFFFFFF, 0xFFDA121A, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.SOLID, 81),
        ClubSpec("Rhone Kids", "RHK", "Lyon", "Decines Groupama", 59100, BadgeStyle.SHIELD, 0xFFFFFFFF, 0xFF0E4194, 0xFFFFFFFF, 0xFFDA291C, KitPattern.STRIPES, 0xFF0E4194, 0xFFDA291C, 0xFF0E4194, 0xFF0E4194, KitPattern.SOLID, 81),
        ClubSpec("Riviera Eagles", "RVE", "Nice", "Allianz Riviera", 36100, BadgeStyle.DIAMOND, 0xFF111827, 0xFFD2122E, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFFFFFFFF, 0xFFD2122E, 0xFFFFFFFF, 0xFFD2122E, KitPattern.SASH, 80),
        ClubSpec("Blood & Gold FC", "BGF", "Lens", "Bollaert Arena", 38200, BadgeStyle.PENNANT, 0xFFFFE100, 0xFFEC1C24, 0xFFEC1C24, 0xFF111827, KitPattern.STRIPES, 0xFF111827, 0xFFFFE100, 0xFF111827, 0xFFFFE100, KitPattern.SOLID, 79),
        ClubSpec("Brittany Red", "BTR", "Rennes", "Roazhon Park", 29700, BadgeStyle.CIRCLE_STAR, 0xFFE30613, 0xFF111827, 0xFF111827, 0xFF111827, KitPattern.HALVES, 0xFFFFFFFF, 0xFFE30613, 0xFF111827, 0xFFFFFFFF, KitPattern.HOOPS, 78),
        ClubSpec("Brittany Pirates", "BTP", "Brest", "Francis Le Ble", 15900, BadgeStyle.SHIELD, 0xFFE2001A, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFE2001A, KitPattern.SOLID, 0xFFF8FAFC, 0xFF1E293B, 0xFF1E293B, 0xFFF8FAFC, KitPattern.STRIPES, 78),
        ClubSpec("Northeast Champagne", "NEC", "Reims", "Auguste Delaune", 21000, BadgeStyle.CREST_CROWN, 0xFFDA291C, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFDA291C, KitPattern.SOLID, 0xFF1E293B, 0xFFF5C542, 0xFF1E293B, 0xFFF5C542, KitPattern.SASH, 77),
        ClubSpec("Alsace Racing", "ALR", "Strasbourg", "Meinau Field", 26100, BadgeStyle.CIRCLE_STAR, 0xFF009FE3, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF009FE3, KitPattern.SOLID, 0xFFFFFFFF, 0xFF009FE3, 0xFF009FE3, 0xFFFFFFFF, KitPattern.SOLID, 77),
        ClubSpec("Pink City FC", "PKC", "Toulouse", "Garonne Stadium", 33100, BadgeStyle.HEXAGON, 0xFF663399, 0xFFFFFFFF, 0xFF663399, 0xFF663399, KitPattern.STRIPES, 0xFFF8FAFC, 0xFF663399, 0xFFF8FAFC, 0xFF663399, KitPattern.SOLID, 76),
        ClubSpec("Canal Canaries", "CCN", "Nantes", "Beaujoire Park", 35300, BadgeStyle.SHIELD, 0xFFFDF001, 0xFF007A33, 0xFFFDF001, 0xFF007A33, KitPattern.SOLID, 0xFF007A33, 0xFFFDF001, 0xFF007A33, 0xFF007A33, KitPattern.STRIPES, 75),
        ClubSpec("Burgundy Auxerre", "BGA", "Auxerre", "Abbe Deschamps", 18500, BadgeStyle.DIAMOND, 0xFFFFFFFF, 0xFF0055A4, 0xFFFFFFFF, 0xFFFFFFFF, KitPattern.CHEVRON, 0xFF0055A4, 0xFFFFFFFF, 0xFF0055A4, 0xFF0055A4, KitPattern.SOLID, 74),
        ClubSpec("Rhone Greens", "RHG", "Saint-Etienne", "Geoffroy Cauldron", 41900, BadgeStyle.PENNANT, 0xFF009045, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF009045, KitPattern.SOLID, 0xFF111827, 0xFF009045, 0xFF111827, 0xFF009045, KitPattern.SOLID, 74),
        ClubSpec("Coastal Havre", "CSH", "Le Havre", "Oceane Arena", 25100, BadgeStyle.CIRCLE_STAR, 0xFF00205B, 0xFF6CABDD, 0xFF00205B, 0xFF00205B, KitPattern.HALVES, 0xFFFFFFFF, 0xFF6CABDD, 0xFF00205B, 0xFFFFFFFF, KitPattern.SOLID, 73),
        ClubSpec("Southern Herault", "SHR", "Montpellier", "Mosson Bowl", 22000, BadgeStyle.SHIELD, 0xFF003B7E, 0xFFEA580C, 0xFF003B7E, 0xFFEA580C, KitPattern.HALVES, 0xFFFFFFFF, 0xFF003B7E, 0xFFEA580C, 0xFFFFFFFF, KitPattern.SOLID, 73),
        ClubSpec("Western Angers", "WTA", "Angers", "Raymond Kopa", 19800, BadgeStyle.HEXAGON, 0xFF111827, 0xFFFFFFFF, 0xFF111827, 0xFF111827, KitPattern.STRIPES, 0xFFF8FAFC, 0xFF111827, 0xFFF8FAFC, 0xFF111827, KitPattern.CHEVRON, 72),
        ClubSpec("Hauts-de-France", "HDF", "Amiens", "Licorne Field", 12000, BadgeStyle.DIAMOND, 0xFFFFFFFF, 0xFF1E3A8A, 0xFF1E3A8A, 0xFFFFFFFF, KitPattern.SOLID, 0xFF1E3A8A, 0xFFF5C542, 0xFF1E3A8A, 0xFFF5C542, KitPattern.SASH, 72),
        ClubSpec("Loire Blanc", "LRB", "Tours", "Vallee Stadium", 16200, BadgeStyle.SHIELD, 0xFF60A5FA, 0xFFFFFFFF, 0xFF1E3A8A, 0xFF60A5FA, KitPattern.HOOPS, 0xFF1E3A8A, 0xFFF8FAFC, 0xFF1E3A8A, 0xFF60A5FA, KitPattern.SOLID, 71),
    )

    // Realistic global footballer name pool
    private val firstNames = listOf(
        "Lucas", "Mateo", "Daniel", "Samuel", "Julian", "Victor", "Marcus", "Gabriel",
        "Rafael", "David", "Adrian", "Leon", "Kai", "Tariq", "Enzo", "Hugo",
        "Sami", "Kofi", "Owen", "Isaac", "Nolan", "Diego", "Bruno", "Felix",
        "Arthur", "Jude", "Omar", "Theo", "Rohan", "Tomas", "Nico", "Emil",
        "Liam", "Andre", "Yusuf", "Pedro", "Marco", "Soren", "Darius", "Caleb",
        "Kieran", "Malik", "Stefan", "Milo", "Renato", "Ibrahim", "Carlos", "Jonas",
    )

    private val lastNames = listOf(
        "Silva", "Reyes", "Kowalski", "Diallo", "Bauer", "Okafor", "Moretti", "Santos",
        "Vance", "Mendez", "Lindholm", "Boateng", "Navarro", "Kante", "Rossi", "Varga",
        "Delgado", "Sterling", "Tavares", "Ndiaye", "Ferri", "Pacheco", "Mensah", "Keller",
        "Bello", "Moreno", "Alvarez", "Camara", "Costa", "Mercer", "Ortega", "Sato",
        "Ferreira", "Solis", "Benitez", "Diaz", "Bianchi", "Gruber", "Kalu", "Lopes",
        "Cardoso", "Barrett", "Vidal", "Touré", "Esposito", "Richter", "Mora", "Hayes",
    )

    private val skinTones = listOf(
        0xFFF2C9A5, 0xFFE5B48A, 0xFFD29B6E, 0xFFB87B4C, 0xFF965D36, 0xFF6F4225,
    )

    private val hairColors = listOf(
        0xFF1A1412, 0xFF2B1D14, 0xFF4A3121, 0xFF7A5634, 0xFFB58A4A, 0xFF362219,
    )

    private val bootColors = listOf(
        0xFF00D67D, 0xFF38BDF8, 0xFFEF4444, 0xFFF5C542, 0xFFFFFFFF, 0xFFEC4899, 0xFF111827, 0xFFF97316,
    )

    fun buildSquadForClub(club: ClubEntity): List<PlayerEntity> {
        val rng = Random(club.id * 9973L + 31L)
        val positions = listOf(
            "GK", "DEF", "DEF", "DEF", "DEF",
            "MID", "MID", "MID",
            "FWD", "FWD", "FWD",
            // 4 bench substitutes
            "GK", "DEF", "MID", "FWD",
        )
        val numbers = listOf(1, 2, 4, 5, 3, 6, 8, 10, 7, 9, 11, 13, 14, 16, 19)
        val styles = HairStyle.entries
        val usedNames = mutableSetOf<String>()

        return positions.mapIndexed { idx, pos ->
            var name: String
            do {
                val fn = firstNames[rng.nextInt(firstNames.size)]
                val ln = lastNames[rng.nextInt(lastNames.size)]
                name = "$fn $ln"
            } while (!usedNames.add(name))

            val isBench = idx >= 11
            val base = club.overallRating + (if (isBench) -5 else 0) + rng.nextInt(-3, 5)
            val ovr = base.coerceIn(60, 95)

            val pace = (ovr + when (pos) { "FWD" -> 4; "MID" -> 1; "DEF" -> -1; else -> -12 } + rng.nextInt(-4, 5)).coerceIn(45, 96)
            val shoot = (ovr + when (pos) { "FWD" -> 6; "MID" -> 0; "DEF" -> -16; else -> -30 } + rng.nextInt(-4, 5)).coerceIn(35, 96)
            val pass = (ovr + when (pos) { "MID" -> 5; "FWD" -> 0; "DEF" -> -3; else -> -10 } + rng.nextInt(-4, 5)).coerceIn(45, 95)
            val def = (ovr + when (pos) { "DEF" -> 6; "MID" -> -4; "FWD" -> -22; else -> -18 } + rng.nextInt(-4, 5)).coerceIn(35, 95)
            val drib = (ovr + when (pos) { "FWD" -> 4; "MID" -> 4; "DEF" -> -8; else -> -20 } + rng.nextInt(-4, 5)).coerceIn(40, 96)
            val gk = if (pos == "GK") (ovr + rng.nextInt(0, 5)).coerceIn(62, 95) else rng.nextInt(15, 35)

            PlayerEntity(
                id = club.id * 100L + idx + 1,
                clubId = club.id,
                name = name,
                number = numbers[idx],
                position = pos,
                skinToneHex = skinTones[rng.nextInt(skinTones.size)],
                hairStyle = styles[rng.nextInt(styles.size)].name,
                hairColorHex = hairColors[rng.nextInt(hairColors.size)],
                bootColorHex = bootColors[rng.nextInt(bootColors.size)],
                heightScale = 0.94f + rng.nextFloat() * 0.14f,
                pace = pace,
                shooting = shoot,
                passing = pass,
                defending = def,
                dribbling = drib,
                gkReflex = gk,
                overall = ovr,
            )
        }
    }

    fun buildAllPlayers(clubs: List<ClubEntity>): List<PlayerEntity> {
        return clubs.flatMap { buildSquadForClub(it) }
    }
}
