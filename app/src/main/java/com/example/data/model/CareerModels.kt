package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlayerPosition(val code: String, val labelEs: String) {
    GK("POR", "Portero"),
    DEF("DEF", "Defensa"),
    MID("MED", "Centrocampista"),
    FWD("DEL", "Delantero")
}

enum class CrestShape(val labelEs: String) {
    SHIELD("Escudo"),
    CIRCLE("Círculo"),
    DIAMOND("Diamante"),
    CROWN("Corona")
}

enum class CrestIcon(val labelEs: String) {
    STAR("Estrella"),
    LION("León"),
    EAGLE("Águila"),
    BOLT("Rayo"),
    BALL("Balón"),
    TOWER("Torre")
}

enum class TacticalMentality(val labelEs: String, val attackMod: Int, val defenseMod: Int, val staminaDrain: Int) {
    DEFENSIVE("Defensiva", -4, 6, 8),
    BALANCED("Equilibrada", 0, 0, 11),
    ATTACKING("Ofensiva", 6, -4, 14),
    HIGH_PRESS("Presión Alta", 4, 3, 18)
}

enum class PassingStyle(val labelEs: String) {
    SHORT("Toque Corto"),
    MIXED("Juego Mixto"),
    DIRECT("Balón Largo")
}

enum class TrainingFocus(val labelEs: String, val descriptionEs: String) {
    FITNESS("Físico y Resistencia", "Recupera energía base y reduce riesgo de lesiones."),
    DEFENSE("Orden Defensivo", "Mejora solidez atrás y concentración de porteros y defensas."),
    ATTACK("Definición y Ataque", "Potencia el olfato goleador y forma de medios y delanteros."),
    TACTICS("Pizarra y Posesión", "Aumenta cohesión del grupo, moral y control del balón."),
    REST("Descanso Total", "Maximiza la recuperación de energía y moral para el próximo choque.")
}

enum class AlertSeverity { INFO, WARNING, URGENT }

enum class AlertCategory { FITNESS, MORALE, FINANCE, CONTRACT, MATCHDAY, BOARD }

enum class BudgetPreset(val labelEs: String, val subtitleEs: String, val multiplier: Double) {
    HUMBLE("Cantera Humilde", "Presupuesto ajustado y jóvenes con hambre", 0.70),
    BALANCED("Proyecto Equilibrado", "Base competitiva acorde a la división", 1.00),
    TYCOON("Inversión Ambiciosa", "Capital fuerte para fichar estrellas rápido", 1.85)
}

enum class FacilityType(val labelEs: String, val descriptionEs: String) {
    STADIUM("Estadio", "Aumenta el aforo y los ingresos por taquilla en casa."),
    TRAINING("Ciudad Deportiva", "Acelera la progresión de jugadores y previene lesiones."),
    ACADEMY("Cantera", "Permite promover jóvenes promesas con mayor potencial.")
}

@Keep
@IgnoreExtraProperties
data class CareerPlayer(
    val playerId: String = "",
    val name: String = "",
    val position: String = PlayerPosition.MID.name,
    val age: Int = 22,
    val number: Int = 10,
    val ovr: Int = 65,
    val potential: Int = 72,
    val energy: Int = 100,
    val morale: Int = 75,
    val form: Int = 7,
    val wage: Int = 8000,
    val marketValue: Int = 400000,
    val goals: Int = 0,
    val assists: Int = 0,
    val matchesPlayed: Int = 0,
    val yellowCards: Int = 0,
    val injuredDays: Int = 0,
    val contractYears: Int = 3,
    val starter: Boolean = false,
    val forSale: Boolean = false
) {
    fun positionEnum(): PlayerPosition =
        enumValues<PlayerPosition>().firstOrNull { it.name == position } ?: PlayerPosition.MID

    fun toMap(): Map<String, Any> = mapOf(
        "playerId" to playerId,
        "name" to name,
        "position" to position,
        "age" to age,
        "number" to number,
        "ovr" to ovr,
        "potential" to potential,
        "energy" to energy,
        "morale" to morale,
        "form" to form,
        "wage" to wage,
        "marketValue" to marketValue,
        "goals" to goals,
        "assists" to assists,
        "matchesPlayed" to matchesPlayed,
        "yellowCards" to yellowCards,
        "injuredDays" to injuredDays,
        "contractYears" to contractYears,
        "starter" to starter,
        "forSale" to forSale
    )
}

@Keep
@IgnoreExtraProperties
data class StandingEntry(
    val teamId: String = "",
    val teamName: String = "",
    val shortName: String = "",
    val primaryColorHex: Long = 0xFF10E878L,
    val secondaryColorHex: Long = 0xFFFFD166L,
    val userClub: Boolean = false,
    val strength: Int = 68,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val points: Int = 0
) {
    val goalDifference: Int get() = goalsFor - goalsAgainst

    fun toMap(): Map<String, Any> = mapOf(
        "teamId" to teamId,
        "teamName" to teamName,
        "shortName" to shortName,
        "primaryColorHex" to primaryColorHex,
        "secondaryColorHex" to secondaryColorHex,
        "userClub" to userClub,
        "strength" to strength,
        "played" to played,
        "won" to won,
        "drawn" to drawn,
        "lost" to lost,
        "goalsFor" to goalsFor,
        "goalsAgainst" to goalsAgainst,
        "points" to points
    )
}

@Keep
@IgnoreExtraProperties
data class LeagueFixture(
    val matchday: Int = 1,
    val homeTeamId: String = "",
    val homeTeamName: String = "",
    val awayTeamId: String = "",
    val awayTeamName: String = "",
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val played: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "matchday" to matchday,
        "homeTeamId" to homeTeamId,
        "homeTeamName" to homeTeamName,
        "awayTeamId" to awayTeamId,
        "awayTeamName" to awayTeamName,
        "homeGoals" to homeGoals,
        "awayGoals" to awayGoals,
        "played" to played
    )
}

@Keep
@IgnoreExtraProperties
data class ClubAlert(
    val alertId: String = "",
    val title: String = "",
    val detail: String = "",
    val severity: String = AlertSeverity.INFO.name,
    val category: String = AlertCategory.MATCHDAY.name
) {
    fun severityEnum(): AlertSeverity =
        enumValues<AlertSeverity>().firstOrNull { it.name == severity } ?: AlertSeverity.INFO

    fun categoryEnum(): AlertCategory =
        enumValues<AlertCategory>().firstOrNull { it.name == category } ?: AlertCategory.MATCHDAY

    fun toMap(): Map<String, Any> = mapOf(
        "alertId" to alertId,
        "title" to title,
        "detail" to detail,
        "severity" to severity,
        "category" to category
    )
}

@Keep
@IgnoreExtraProperties
data class FinanceEntry(
    val entryId: String = "",
    val title: String = "",
    val amount: Int = 0,
    val matchday: Int = 1,
    val income: Boolean = true
) {
    fun toMap(): Map<String, Any> = mapOf(
        "entryId" to entryId,
        "title" to title,
        "amount" to amount,
        "matchday" to matchday,
        "income" to income
    )
}

@Keep
@IgnoreExtraProperties
data class CareerSave(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clubName: String = "",
    val clubShortName: String = "",
    val city: String = "",
    val stadiumName: String = "",
    val primaryColorHex: Long = 0xFF10E878L,
    val secondaryColorHex: Long = 0xFFFFD166L,
    val crestShape: String = CrestShape.SHIELD.name,
    val crestIcon: String = CrestIcon.STAR.name,
    val countryId: String = "es",
    val countryName: String = "España",
    val leagueId: String = "es_2",
    val leagueName: String = "Segunda División",
    val divisionTier: Int = 2,
    val seasonNumber: Int = 1,
    val currentMatchday: Int = 1,
    val totalMatchdays: Int = 18,
    val budget: Int = 3500000,
    val weeklyWages: Int = 110000,
    val sponsorName: String = "Banco Atlántico",
    val sponsorWeeklyIncome: Int = 130000,
    val boardConfidence: Int = 75,
    val squadMorale: Int = 78,
    val fanSupport: Int = 70,
    val stadiumLevel: Int = 1,
    val trainingLevel: Int = 1,
    val academyLevel: Int = 1,
    val formation: String = "4-3-3",
    val mentality: String = TacticalMentality.BALANCED.name,
    val passingStyle: String = PassingStyle.MIXED.name,
    val trainingFocus: String = TrainingFocus.FITNESS.name,
    val lastMatchSummary: String = "",
    val squad: List<CareerPlayer> = emptyList(),
    val standings: List<StandingEntry> = emptyList(),
    val fixtures: List<LeagueFixture> = emptyList(),
    val marketPlayers: List<CareerPlayer> = emptyList(),
    val alerts: List<ClubAlert> = emptyList(),
    val transactions: List<FinanceEntry> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun crestShapeEnum(): CrestShape =
        enumValues<CrestShape>().firstOrNull { it.name == crestShape } ?: CrestShape.SHIELD

    fun crestIconEnum(): CrestIcon =
        enumValues<CrestIcon>().firstOrNull { it.name == crestIcon } ?: CrestIcon.STAR

    fun mentalityEnum(): TacticalMentality =
        enumValues<TacticalMentality>().firstOrNull { it.name == mentality } ?: TacticalMentality.BALANCED

    fun passingStyleEnum(): PassingStyle =
        enumValues<PassingStyle>().firstOrNull { it.name == passingStyle } ?: PassingStyle.MIXED

    fun trainingFocusEnum(): TrainingFocus =
        enumValues<TrainingFocus>().firstOrNull { it.name == trainingFocus } ?: TrainingFocus.FITNESS

    fun teamOverall(): Int {
        val starters = squad.filter { it.starter }
        return if (starters.isNotEmpty()) starters.map { it.ovr }.average().toInt()
        else squad.take(11).map { it.ovr }.average().toInt().coerceAtLeast(50)
    }

    fun isSeasonFinished(): Boolean = currentMatchday > totalMatchdays

    fun userPosition(): Int {
        val sorted = sortedStandings()
        val idx = sorted.indexOfFirst { it.userClub }
        return if (idx >= 0) idx + 1 else 1
    }

    fun sortedStandings(): List<StandingEntry> =
        standings.sortedWith(
            compareByDescending<StandingEntry> { it.points }
                .thenByDescending { it.goalDifference }
                .thenByDescending { it.goalsFor }
                .thenBy { it.teamName }
        )

    fun nextUserFixture(): LeagueFixture? =
        fixtures.firstOrNull {
            !it.played && it.matchday == currentMatchday &&
                (it.homeTeamId == USER_CLUB_ID || it.awayTeamId == USER_CLUB_ID)
        }

    fun toCreateMap(ownerUid: String): Map<String, Any> =
        toMutableFieldsMap() + mapOf(
            "userId" to ownerUid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

    fun toUpdateMap(): Map<String, Any> =
        toMutableFieldsMap() + mapOf(
            "updatedAt" to FieldValue.serverTimestamp()
        )

    private fun toMutableFieldsMap(): Map<String, Any> = mapOf(
        "clubName" to clubName,
        "clubShortName" to clubShortName,
        "city" to city,
        "stadiumName" to stadiumName,
        "primaryColorHex" to primaryColorHex,
        "secondaryColorHex" to secondaryColorHex,
        "crestShape" to crestShape,
        "crestIcon" to crestIcon,
        "countryId" to countryId,
        "countryName" to countryName,
        "leagueId" to leagueId,
        "leagueName" to leagueName,
        "divisionTier" to divisionTier,
        "seasonNumber" to seasonNumber,
        "currentMatchday" to currentMatchday,
        "totalMatchdays" to totalMatchdays,
        "budget" to budget,
        "weeklyWages" to weeklyWages,
        "sponsorName" to sponsorName,
        "sponsorWeeklyIncome" to sponsorWeeklyIncome,
        "boardConfidence" to boardConfidence,
        "squadMorale" to squadMorale,
        "fanSupport" to fanSupport,
        "stadiumLevel" to stadiumLevel,
        "trainingLevel" to trainingLevel,
        "academyLevel" to academyLevel,
        "formation" to formation,
        "mentality" to mentality,
        "passingStyle" to passingStyle,
        "trainingFocus" to trainingFocus,
        "lastMatchSummary" to lastMatchSummary.take(180),
        "squad" to squad.take(30).map { it.toMap() },
        "standings" to standings.take(16).map { it.toMap() },
        "fixtures" to fixtures.take(120).map { it.toMap() },
        "marketPlayers" to marketPlayers.take(20).map { it.toMap() },
        "alerts" to alerts.take(16).map { it.toMap() },
        "transactions" to transactions.take(20).map { it.toMap() }
    )

    companion object {
        const val USER_CLUB_ID = "user_club"
    }
}

// Static catalog & Live Matchday UI models
data class RivalClubTemplate(
    val id: String,
    val name: String,
    val shortName: String,
    val strength: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long
)

data class LeagueDivisionTemplate(
    val id: String,
    val countryId: String,
    val name: String,
    val tier: Int,
    val avgOverall: Int,
    val baseBudget: Int,
    val promotionSpots: Int,
    val relegationSpots: Int,
    val rivals: List<RivalClubTemplate>
)

data class CountryCatalog(
    val id: String,
    val name: String,
    val flagEmoji: String,
    val divisions: List<LeagueDivisionTemplate>
)

data class SponsorOffer(
    val name: String,
    val weeklyIncome: Int,
    val minReputationTier: Int,
    val tagline: String
)

data class LiveMatchEvent(
    val minute: Int,
    val text: String,
    val userTeamEvent: Boolean,
    val isGoal: Boolean = false,
    val isCard: Boolean = false
)

data class LiveMatchState(
    val matchday: Int,
    val homeTeamId: String,
    val homeName: String,
    val homeShort: String,
    val homePrimaryHex: Long,
    val homeSecondaryHex: Long,
    val awayTeamId: String,
    val awayName: String,
    val awayShort: String,
    val awayPrimaryHex: Long,
    val awaySecondaryHex: Long,
    val userIsHome: Boolean,
    val minute: Int = 0,
    val homeGoals: Int = 0,
    val awayGoals: Int = 0,
    val homePossession: Int = 50,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeShotsOnTarget: Int = 0,
    val awayShotsOnTarget: Int = 0,
    val mentality: TacticalMentality = TacticalMentality.BALANCED,
    val finished: Boolean = false,
    val pausedAtHalftime: Boolean = false,
    val speedMultiplier: Int = 1,
    val events: List<LiveMatchEvent> = emptyList(),
    val userScorerIds: List<String> = emptyList(),
    val userAssistIds: List<String> = emptyList(),
    val userYellowCardIds: List<String> = emptyList(),
    val liveEnergies: Map<String, Int> = emptyMap(),
    val substitutionsUsed: Int = 0
)
