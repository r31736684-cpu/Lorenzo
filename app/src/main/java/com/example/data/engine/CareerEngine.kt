package com.example.data.engine

import com.example.data.catalog.WorldLeaguesCatalog
import com.example.data.model.AlertCategory
import com.example.data.model.AlertSeverity
import com.example.data.model.BudgetPreset
import com.example.data.model.CareerPlayer
import com.example.data.model.CareerSave
import com.example.data.model.ClubAlert
import com.example.data.model.CountryCatalog
import com.example.data.model.CrestIcon
import com.example.data.model.CrestShape
import com.example.data.model.FacilityType
import com.example.data.model.FinanceEntry
import com.example.data.model.LeagueDivisionTemplate
import com.example.data.model.LeagueFixture
import com.example.data.model.LiveMatchEvent
import com.example.data.model.LiveMatchState
import com.example.data.model.PassingStyle
import com.example.data.model.PlayerPosition
import com.example.data.model.SponsorOffer
import com.example.data.model.StandingEntry
import com.example.data.model.TacticalMentality
import com.example.data.model.TrainingFocus
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

object CareerEngine {

    private val firstNames = listOf(
        "Lucas", "Mateo", "Hugo", "Martín", "Diego", "Adrián", "Álvaro", "Pablo",
        "Carlos", "Javier", "Sergio", "Raúl", "Nicolás", "Bruno", "Tomás", "Iker",
        "Marco", "Leo", "Enzo", "Thiago", "Gael", "Oliver", "Liam", "Noah"
    )

    private val lastNames = listOf(
        "Vega", "Mendoza", "Silva", "Rojas", "Navarro", "Morales", "Ortega", "Castillo",
        "Torres", "Domínguez", "Herrera", "Vidal", "Cano", "Molina", "Serrano", "Ramos",
        "Suárez", "Delgado", "Giménez", "Cabrera", "Paredes", "Costa", "Salazar", "Acosta"
    )

    fun createNewCareer(
        userId: String,
        clubName: String,
        clubShortName: String,
        city: String,
        stadiumName: String,
        primaryColorHex: Long,
        secondaryColorHex: Long,
        crestShape: CrestShape,
        crestIcon: CrestIcon,
        country: CountryCatalog,
        division: LeagueDivisionTemplate,
        budgetPreset: BudgetPreset
    ): CareerSave {
        val random = Random(System.currentTimeMillis())
        val baseOvr = (division.avgOverall - 2 + when (budgetPreset) {
            BudgetPreset.HUMBLE -> -2
            BudgetPreset.BALANCED -> 0
            BudgetPreset.TYCOON -> 3
        }).coerceIn(56, 86)

        val squad = generateInitialSquad(baseOvr, budgetPreset, random)
        val weeklyWages = squad.sumOf { it.wage }
        val budget = (division.baseBudget * budgetPreset.multiplier).roundToInt()

        val defaultSponsor = WorldLeaguesCatalog.sponsors
            .filter { it.minReputationTier >= division.tier }
            .maxByOrNull { it.weeklyIncome }
            ?: WorldLeaguesCatalog.sponsors.first()

        val userStanding = StandingEntry(
            teamId = CareerSave.USER_CLUB_ID,
            teamName = clubName,
            shortName = clubShortName,
            primaryColorHex = primaryColorHex,
            secondaryColorHex = secondaryColorHex,
            userClub = true,
            strength = squad.filter { it.starter }.map { it.ovr }.average().roundToInt()
        )
        val rivalStandings = division.rivals.map { r ->
            StandingEntry(
                teamId = r.id,
                teamName = r.name,
                shortName = r.shortName,
                primaryColorHex = r.primaryColorHex,
                secondaryColorHex = r.secondaryColorHex,
                userClub = false,
                strength = r.strength
            )
        }
        val allTeams = listOf(userStanding) + rivalStandings
        val fixtures = generateDoubleRoundRobin(allTeams)
        val totalMatchdays = (allTeams.size - 1) * 2
        val market = generateMarketPlayers(division.avgOverall, count = 12, random = random)

        val initialCareer = CareerSave(
            userId = userId,
            clubName = clubName.trim(),
            clubShortName = clubShortName.trim().uppercase().take(4),
            city = city.trim(),
            stadiumName = stadiumName.trim(),
            primaryColorHex = primaryColorHex,
            secondaryColorHex = secondaryColorHex,
            crestShape = crestShape.name,
            crestIcon = crestIcon.name,
            countryId = country.id,
            countryName = country.name,
            leagueId = division.id,
            leagueName = division.name,
            divisionTier = division.tier,
            seasonNumber = 1,
            currentMatchday = 1,
            totalMatchdays = totalMatchdays,
            budget = budget,
            weeklyWages = weeklyWages,
            sponsorName = defaultSponsor.name,
            sponsorWeeklyIncome = defaultSponsor.weeklyIncome,
            boardConfidence = 75,
            squadMorale = 80,
            fanSupport = 72,
            stadiumLevel = if (division.tier == 1) 3 else if (division.tier == 2) 2 else 1,
            trainingLevel = if (division.tier == 1) 2 else 1,
            academyLevel = 1,
            formation = "4-3-3",
            mentality = TacticalMentality.BALANCED.name,
            passingStyle = PassingStyle.MIXED.name,
            trainingFocus = TrainingFocus.FITNESS.name,
            lastMatchSummary = "¡Club fundado en ${division.name}! Prepara el debut de la Jornada 1.",
            squad = squad,
            standings = allTeams,
            fixtures = fixtures,
            marketPlayers = market,
            transactions = listOf(
                FinanceEntry(
                    entryId = shortId(),
                    title = "Capital inicial del club",
                    amount = budget,
                    matchday = 1,
                    income = true
                )
            )
        )
        return initialCareer.copy(alerts = recomputeAlerts(initialCareer))
    }

    fun generateInitialSquad(
        baseOvr: Int,
        preset: BudgetPreset,
        random: Random = Random.Default
    ): List<CareerPlayer> {
        val slots = listOf(
            PlayerPosition.GK to true,
            PlayerPosition.DEF to true,
            PlayerPosition.DEF to true,
            PlayerPosition.DEF to true,
            PlayerPosition.DEF to true,
            PlayerPosition.MID to true,
            PlayerPosition.MID to true,
            PlayerPosition.MID to true,
            PlayerPosition.FWD to true,
            PlayerPosition.FWD to true,
            PlayerPosition.FWD to true,
            PlayerPosition.GK to false,
            PlayerPosition.DEF to false,
            PlayerPosition.MID to false,
            PlayerPosition.MID to false,
            PlayerPosition.FWD to false,
            PlayerPosition.DEF to false,
            PlayerPosition.FWD to false
        )
        val usedNames = mutableSetOf<String>()
        return slots.mapIndexed { idx, (pos, starter) ->
            var name: String
            do {
                name = "${firstNames.random(random)} ${lastNames.random(random)}"
            } while (!usedNames.add(name))

            val ovrOffset = (if (starter) random.nextInt(-2, 4) else random.nextInt(-6, 1))
            val ovr = (baseOvr + ovrOffset).coerceIn(50, 92)
            val age = if (preset == BudgetPreset.HUMBLE) random.nextInt(18, 26) else random.nextInt(19, 32)
            val potential = (ovr + if (age <= 22) random.nextInt(4, 11) else random.nextInt(0, 4)).coerceIn(ovr, 95)
            val value = calculateMarketValue(ovr, age)
            val wage = calculateWeeklyWage(ovr)
            CareerPlayer(
                playerId = "p_${idx + 1}_${shortId().take(4)}",
                name = name,
                position = pos.name,
                age = age,
                number = idx + 1,
                ovr = ovr,
                potential = potential,
                energy = random.nextInt(88, 101),
                morale = random.nextInt(72, 88),
                form = random.nextInt(6, 9),
                wage = wage,
                marketValue = value,
                contractYears = random.nextInt(2, 5),
                starter = starter,
                forSale = false
            )
        }
    }

    fun generateMarketPlayers(
        divisionAvgOvr: Int,
        count: Int = 12,
        random: Random = Random.Default
    ): List<CareerPlayer> {
        val positions = listOf(
            PlayerPosition.GK, PlayerPosition.DEF, PlayerPosition.DEF, PlayerPosition.DEF,
            PlayerPosition.MID, PlayerPosition.MID, PlayerPosition.MID, PlayerPosition.MID,
            PlayerPosition.FWD, PlayerPosition.FWD, PlayerPosition.FWD, PlayerPosition.DEF
        )
        return (0 until count).map { idx ->
            val pos = positions[idx % positions.size]
            val ovr = (divisionAvgOvr + random.nextInt(-4, 7)).coerceIn(54, 91)
            val age = random.nextInt(18, 31)
            val potential = (ovr + if (age <= 23) random.nextInt(4, 10) else random.nextInt(0, 3)).coerceIn(ovr, 94)
            CareerPlayer(
                playerId = "mkt_${shortId()}",
                name = "${firstNames.random(random)} ${lastNames.random(random)}",
                position = pos.name,
                age = age,
                number = random.nextInt(1, 99),
                ovr = ovr,
                potential = potential,
                energy = 98,
                morale = 78,
                form = random.nextInt(6, 9),
                wage = calculateWeeklyWage(ovr),
                marketValue = calculateMarketValue(ovr, age),
                contractYears = random.nextInt(2, 4),
                starter = false,
                forSale = true
            )
        }.sortedByDescending { it.ovr }
    }

    fun generateDoubleRoundRobin(teams: List<StandingEntry>): List<LeagueFixture> {
        val ids = teams.map { it.teamId }
        val names = teams.associate { it.teamId to it.teamName }
        val n = ids.size
        if (n < 2) return emptyList()

        val rotating = ids.drop(1).toMutableList()
        val fixed = ids.first()
        val firstLeg = mutableListOf<LeagueFixture>()

        for (round in 1 until n) {
            val roundTeams = listOf(fixed) + rotating
            for (i in 0 until n / 2) {
                val t1 = roundTeams[i]
                val t2 = roundTeams[n - 1 - i]
                val flip = (round + i) % 2 == 1
                val home = if (flip) t2 else t1
                val away = if (flip) t1 else t2
                firstLeg.add(
                    LeagueFixture(
                        matchday = round,
                        homeTeamId = home,
                        homeTeamName = names[home].orEmpty(),
                        awayTeamId = away,
                        awayTeamName = names[away].orEmpty()
                    )
                )
            }
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(0, last)
        }

        val secondLeg = firstLeg.map { f ->
            LeagueFixture(
                matchday = f.matchday + (n - 1),
                homeTeamId = f.awayTeamId,
                homeTeamName = f.awayTeamName,
                awayTeamId = f.homeTeamId,
                awayTeamName = f.homeTeamName
            )
        }
        return firstLeg + secondLeg
    }

    fun startLiveMatch(career: CareerSave): LiveMatchState? {
        val fixture = career.nextUserFixture() ?: return null
        val homeEntry = career.standings.firstOrNull { it.teamId == fixture.homeTeamId } ?: return null
        val awayEntry = career.standings.firstOrNull { it.teamId == fixture.awayTeamId } ?: return null
        val starters = career.squad.filter { it.starter }
        val energies = starters.associate { it.playerId to it.energy }
        return LiveMatchState(
            matchday = fixture.matchday,
            homeTeamId = homeEntry.teamId,
            homeName = homeEntry.teamName,
            homeShort = homeEntry.shortName,
            homePrimaryHex = homeEntry.primaryColorHex,
            homeSecondaryHex = homeEntry.secondaryColorHex,
            awayTeamId = awayEntry.teamId,
            awayName = awayEntry.teamName,
            awayShort = awayEntry.shortName,
            awayPrimaryHex = awayEntry.primaryColorHex,
            awaySecondaryHex = awayEntry.secondaryColorHex,
            userIsHome = fixture.homeTeamId == CareerSave.USER_CLUB_ID,
            mentality = career.mentalityEnum(),
            liveEnergies = energies,
            events = listOf(
                LiveMatchEvent(
                    minute = 1,
                    text = "¡Comienza el partido! ${homeEntry.teamName} vs ${awayEntry.teamName}",
                    userTeamEvent = true
                )
            )
        )
    }

    fun advanceLiveMatchStep(
        state: LiveMatchState,
        career: CareerSave,
        minutesToAdvance: Int = 3
    ): LiveMatchState {
        if (state.finished) return state

        val random = Random.Default
        val nextMinute = (state.minute + minutesToAdvance).coerceAtMost(90)
        val starters = career.squad.filter { it.starter && it.injuredDays == 0 }
        val userPower = computeEffectiveTeamPower(career, starters, state.mentality)
        val rivalId = if (state.userIsHome) state.awayTeamId else state.homeTeamId
        val rivalPower = career.standings.firstOrNull { it.teamId == rivalId }?.strength ?: 70

        val homePower = if (state.userIsHome) userPower + 2 else rivalPower + 2
        val awayPower = if (state.userIsHome) rivalPower else userPower

        var homeGoals = state.homeGoals
        var awayGoals = state.awayGoals
        var homeShots = state.homeShots
        var awayShots = state.awayShots
        var homeSot = state.homeShotsOnTarget
        var awaySot = state.awayShotsOnTarget
        val newEvents = state.events.toMutableList()
        val scorers = state.userScorerIds.toMutableList()
        val assists = state.userAssistIds.toMutableList()
        val cards = state.userYellowCardIds.toMutableList()

        // Evaluate chance generation for this interval
        val roll = random.nextInt(100)
        val attackBonus = state.mentality.attackMod
        val defenseBonus = state.mentality.defenseMod
        val userAttackChance = (22 + (userPower - rivalPower) + attackBonus).coerceIn(10, 42)
        val rivalAttackChance = (20 + (rivalPower - userPower) - defenseBonus).coerceIn(8, 38)

        if (roll < userAttackChance) {
            val isOnTarget = random.nextInt(100) < 52
            if (state.userIsHome) {
                homeShots++
                if (isOnTarget) homeSot++
            } else {
                awayShots++
                if (isOnTarget) awaySot++
            }
            val goalProb = (32 + (userPower - rivalPower)).coerceIn(16, 52)
            if (isOnTarget && random.nextInt(100) < goalProb) {
                if (state.userIsHome) homeGoals++ else awayGoals++
                val scorer = pickAttacker(starters, random)
                val assister = starters.filter { it.playerId != scorer?.playerId }.randomOrNull(random)
                if (scorer != null) scorers.add(scorer.playerId)
                if (assister != null && random.nextInt(100) < 75) assists.add(assister.playerId)
                newEvents.add(
                    0,
                    LiveMatchEvent(
                        minute = nextMinute,
                        text = "¡GOL de ${career.clubName}! ${scorer?.name ?: "Delantero"} define con clase.",
                        userTeamEvent = true,
                        isGoal = true
                    )
                )
            } else if (isOnTarget) {
                newEvents.add(
                    0,
                    LiveMatchEvent(
                        minute = nextMinute,
                        text = "Gran ocasión de ${career.clubName}, ataja el portero rival.",
                        userTeamEvent = true
                    )
                )
            }
        } else if (roll < userAttackChance + rivalAttackChance) {
            val isOnTarget = random.nextInt(100) < 48
            if (state.userIsHome) {
                awayShots++
                if (isOnTarget) awaySot++
            } else {
                homeShots++
                if (isOnTarget) homeSot++
            }
            val goalProb = (30 + (rivalPower - userPower)).coerceIn(14, 48)
            if (isOnTarget && random.nextInt(100) < goalProb) {
                if (state.userIsHome) awayGoals++ else homeGoals++
                val rivalName = if (state.userIsHome) state.awayName else state.homeName
                newEvents.add(
                    0,
                    LiveMatchEvent(
                        minute = nextMinute,
                        text = "Gol de $rivalName tras un desajuste defensivo.",
                        userTeamEvent = false,
                        isGoal = true
                    )
                )
            }
        } else if (random.nextInt(100) < 8 && starters.isNotEmpty()) {
            val carded = starters.random(random)
            cards.add(carded.playerId)
            newEvents.add(
                0,
                LiveMatchEvent(
                    minute = nextMinute,
                    text = "Tarjeta amarilla para ${carded.name} (${career.clubShortName}).",
                    userTeamEvent = true,
                    isCard = true
                )
            )
        }

        val possessionBase = (50 + (homePower - awayPower) + if (career.passingStyleEnum() == PassingStyle.SHORT) 4 else 0)
            .coerceIn(34, 68)

        val updatedEnergies = state.liveEnergies.mapValues { (_, e) ->
            (e - random.nextInt(0, 2)).coerceIn(25, 100)
        }

        val hitHalftime = state.minute < 45 && nextMinute >= 45 && !state.pausedAtHalftime
        val reachedFullTime = nextMinute >= 90

        if (hitHalftime) {
            newEvents.add(
                0,
                LiveMatchEvent(
                    minute = 45,
                    text = "Descanso en el estadio. Revisa energía o ajusta tu táctica.",
                    userTeamEvent = true
                )
            )
        }
        if (reachedFullTime) {
            newEvents.add(
                0,
                LiveMatchEvent(
                    minute = 90,
                    text = "Final del partido: ${state.homeShort} $homeGoals - $awayGoals ${state.awayShort}",
                    userTeamEvent = true
                )
            )
        }

        return state.copy(
            minute = nextMinute,
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            homePossession = possessionBase,
            homeShots = homeShots,
            awayShots = awayShots,
            homeShotsOnTarget = homeSot,
            awayShotsOnTarget = awaySot,
            pausedAtHalftime = hitHalftime,
            finished = reachedFullTime,
            events = newEvents.take(25),
            userScorerIds = scorers,
            userAssistIds = assists,
            userYellowCardIds = cards,
            liveEnergies = updatedEnergies
        )
    }

    fun finalizeMatchday(career: CareerSave, matchState: LiveMatchState): CareerSave {
        val random = Random.Default
        val md = matchState.matchday

        // 1. Update all fixtures for this matchday
        val updatedFixtures = career.fixtures.map { f ->
            if (f.matchday != md || f.played) f
            else if (f.homeTeamId == CareerSave.USER_CLUB_ID || f.awayTeamId == CareerSave.USER_CLUB_ID) {
                f.copy(
                    homeGoals = matchState.homeGoals,
                    awayGoals = matchState.awayGoals,
                    played = true
                )
            } else {
                val hStr = career.standings.firstOrNull { it.teamId == f.homeTeamId }?.strength ?: 70
                val aStr = career.standings.firstOrNull { it.teamId == f.awayTeamId }?.strength ?: 70
                val (hg, ag) = simulateAiScore(hStr + 2, aStr, random)
                f.copy(homeGoals = hg, awayGoals = ag, played = true)
            }
        }

        // 2. Recompute standings from all played fixtures
        val standingMap = career.standings.associateBy { it.teamId }.mapValues { (_, s) ->
            s.copy(played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0)
        }.toMutableMap()

        updatedFixtures.filter { it.played }.forEach { f ->
            val h = standingMap[f.homeTeamId] ?: return@forEach
            val a = standingMap[f.awayTeamId] ?: return@forEach
            val hWin = f.homeGoals > f.awayGoals
            val draw = f.homeGoals == f.awayGoals
            standingMap[f.homeTeamId] = h.copy(
                played = h.played + 1,
                won = h.won + if (hWin) 1 else 0,
                drawn = h.drawn + if (draw) 1 else 0,
                lost = h.lost + if (!hWin && !draw) 1 else 0,
                goalsFor = h.goalsFor + f.homeGoals,
                goalsAgainst = h.goalsAgainst + f.awayGoals,
                points = h.points + if (hWin) 3 else if (draw) 1 else 0
            )
            standingMap[f.awayTeamId] = a.copy(
                played = a.played + 1,
                won = a.won + if (!hWin && !draw) 1 else 0,
                drawn = a.drawn + if (draw) 1 else 0,
                lost = a.lost + if (hWin) 1 else 0,
                goalsFor = a.goalsFor + f.awayGoals,
                goalsAgainst = a.goalsAgainst + f.homeGoals,
                points = a.points + if (!hWin && !draw) 3 else if (draw) 1 else 0
            )
        }

        val userGf = if (matchState.userIsHome) matchState.homeGoals else matchState.awayGoals
        val userGa = if (matchState.userIsHome) matchState.awayGoals else matchState.homeGoals
        val userWon = userGf > userGa
        val userDraw = userGf == userGa

        // 3. Apply squad match stats, training focus & recovery
        val training = career.trainingFocusEnum()
        val drain = career.mentalityEnum().staminaDrain
        val updatedSquad = career.squad.map { p ->
            val played = p.starter && p.injuredDays == 0
            val goals = matchState.userScorerIds.count { it == p.playerId }
            val assists = matchState.userAssistIds.count { it == p.playerId }
            val yellows = matchState.userYellowCardIds.count { it == p.playerId }

            val baseRecovery = when (training) {
                TrainingFocus.REST -> 22
                TrainingFocus.FITNESS -> 15 + career.trainingLevel * 2
                else -> 10 + career.trainingLevel
            }
            val newEnergy = if (played) {
                (p.energy - drain + baseRecovery / 2).coerceIn(30, 100)
            } else {
                (p.energy + baseRecovery).coerceIn(40, 100)
            }
            val newInjured = when {
                p.injuredDays > 0 -> (p.injuredDays - 1).coerceAtLeast(0)
                played && p.energy < 55 && random.nextInt(100) < (16 - career.trainingLevel * 2) -> 2
                else -> 0
            }
            val moraleDelta = when {
                userWon && played -> 4
                userWon -> 2
                userDraw -> 0
                played -> -3
                else -> -1
            } + if (training == TrainingFocus.REST) 2 else 0

            val growthChance = (if (p.age <= 23) 18 else 6) + career.trainingLevel * 3
            val shouldGrow = p.ovr < p.potential && random.nextInt(100) < growthChance &&
                ((training == TrainingFocus.DEFENSE && p.positionEnum() in listOf(PlayerPosition.GK, PlayerPosition.DEF)) ||
                    (training == TrainingFocus.ATTACK && p.positionEnum() in listOf(PlayerPosition.MID, PlayerPosition.FWD)) ||
                    training == TrainingFocus.TACTICS)
            val newOvr = if (shouldGrow) (p.ovr + 1).coerceAtMost(p.potential) else p.ovr

            p.copy(
                ovr = newOvr,
                marketValue = calculateMarketValue(newOvr, p.age),
                energy = newEnergy,
                morale = (p.morale + moraleDelta).coerceIn(25, 100),
                form = (p.form + if (goals > 0 || userWon) 1 else if (!userDraw) -1 else 0).coerceIn(4, 10),
                goals = p.goals + goals,
                assists = p.assists + assists,
                matchesPlayed = p.matchesPlayed + if (played) 1 else 0,
                yellowCards = p.yellowCards + yellows,
                injuredDays = newInjured
            )
        }

        // 4. Finances for the week
        val ticketIncome = if (matchState.userIsHome) {
            (career.stadiumLevel * 95_000 + career.fanSupport * 1_400 + if (userWon) 35_000 else 0)
        } else 0
        val sponsorIncome = career.sponsorWeeklyIncome
        val wages = updatedSquad.sumOf { it.wage }
        val upkeep = (career.stadiumLevel + career.trainingLevel + career.academyLevel) * 14_000
        val netWeek = ticketIncome + sponsorIncome - wages - upkeep
        val newBudget = career.budget + netWeek

        val newEntries = buildList {
            if (ticketIncome > 0) {
                add(FinanceEntry(shortId(), "Taquilla J$md (${career.stadiumName})", ticketIncome, md, true))
            }
            add(FinanceEntry(shortId(), "Patrocinio (${career.sponsorName})", sponsorIncome, md, true))
            add(FinanceEntry(shortId(), "Salarios y mantenimiento J$md", -(wages + upkeep), md, false))
        }
        val combinedTx = (newEntries + career.transactions).take(20)

        val confidenceDelta = when {
            userWon -> 3
            userDraw -> 0
            else -> -4
        }
        val fanDelta = when {
            userWon -> 3
            userDraw -> 0
            else -> -2
        }

        val rivalName = if (matchState.userIsHome) matchState.awayName else matchState.homeName
        val outcomeVerb = when {
            userWon -> "Victoria"
            userDraw -> "Empate"
            else -> "Derrota"
        }
        val summary = "J$md: $outcomeVerb $userGf-$userGa frente a $rivalName".take(180)

        // Update user club strength in standings
        val newUserStrength = updatedSquad.filter { it.starter }.map { it.ovr }.average().roundToInt()
        standingMap[CareerSave.USER_CLUB_ID]?.let {
            standingMap[CareerSave.USER_CLUB_ID] = it.copy(strength = newUserStrength)
        }

        val updatedCareer = career.copy(
            currentMatchday = md + 1,
            budget = newBudget,
            weeklyWages = wages,
            boardConfidence = (career.boardConfidence + confidenceDelta).coerceIn(10, 100),
            squadMorale = updatedSquad.map { it.morale }.average().roundToInt().coerceIn(20, 100),
            fanSupport = (career.fanSupport + fanDelta).coerceIn(15, 100),
            lastMatchSummary = summary,
            squad = updatedSquad,
            standings = standingMap.values.toList(),
            fixtures = updatedFixtures,
            marketPlayers = if (md % 3 == 0) generateMarketPlayers(
                WorldLeaguesCatalog.findDivision(career.countryId, career.leagueId)?.avgOverall ?: 72,
                count = 12,
                random = random
            ) else career.marketPlayers,
            transactions = combinedTx
        )

        return updatedCareer.copy(alerts = recomputeAlerts(updatedCareer))
    }

    fun recomputeAlerts(career: CareerSave): List<ClubAlert> {
        val alerts = mutableListOf<ClubAlert>()
        val starters = career.squad.filter { it.starter }
        val injuredStarters = starters.filter { it.injuredDays > 0 }
        val tiredStarters = starters.filter { it.energy < 65 && it.injuredDays == 0 }
        val expiringContracts = career.squad.filter { it.contractYears <= 1 }
        val lowMoralePlayers = career.squad.filter { it.morale < 50 }

        if (career.isSeasonFinished()) {
            val pos = career.userPosition()
            alerts.add(
                ClubAlert(
                    alertId = "season_end",
                    title = "Fin de Temporada ${career.seasonNumber} (Posición #$pos)",
                    detail = "La liga ha concluido. Abre Competición para celebrar el cierre e iniciar la siguiente temporada.",
                    severity = AlertSeverity.URGENT.name,
                    category = AlertCategory.MATCHDAY.name
                )
            )
        } else {
            val next = career.nextUserFixture()
            if (next != null) {
                val rival = if (next.homeTeamId == CareerSave.USER_CLUB_ID) next.awayTeamName else next.homeTeamName
                val venue = if (next.homeTeamId == CareerSave.USER_CLUB_ID) "En casa" else "Visitante"
                alerts.add(
                    ClubAlert(
                        alertId = "next_match",
                        title = "Jornada ${next.matchday}: vs $rival ($venue)",
                        detail = "Entrenamiento actual: ${career.trainingFocusEnum().labelEs}. ¡Todo listo para jugar!",
                        severity = AlertSeverity.INFO.name,
                        category = AlertCategory.MATCHDAY.name
                    )
                )
            }
        }

        if (injuredStarters.isNotEmpty()) {
            alerts.add(
                ClubAlert(
                    alertId = "injured_starter",
                    title = "${injuredStarters.size} titular(es) lesionado(s)",
                    detail = "${injuredStarters.joinToString { it.name }} necesita(n) reemplazo en el XI.",
                    severity = AlertSeverity.URGENT.name,
                    category = AlertCategory.FITNESS.name
                )
            )
        }

        if (tiredStarters.isNotEmpty()) {
            alerts.add(
                ClubAlert(
                    alertId = "tired_starter",
                    title = "${tiredStarters.size} titular(es) con fatiga",
                    detail = "${tiredStarters.take(2).joinToString { it.name }} está(n) bajo el 65% de energía. Considera rotar o descansar.",
                    severity = AlertSeverity.WARNING.name,
                    category = AlertCategory.FITNESS.name
                )
            )
        }

        if (career.budget < 0) {
            alerts.add(
                ClubAlert(
                    alertId = "budget_negative",
                    title = "Alerta financiera: saldo negativo",
                    detail = "Vende jugadores transferibles o mejora tu patrocinador para equilibrar las cuentas.",
                    severity = AlertSeverity.URGENT.name,
                    category = AlertCategory.FINANCE.name
                )
            )
        }

        if (expiringContracts.isNotEmpty()) {
            alerts.add(
                ClubAlert(
                    alertId = "expiring_contracts",
                    title = "${expiringContracts.size} contrato(s) por vencer",
                    detail = "Renueva a ${expiringContracts.take(2).joinToString { it.name }} en Plantilla antes de fin de año.",
                    severity = AlertSeverity.WARNING.name,
                    category = AlertCategory.CONTRACT.name
                )
            )
        }

        if (lowMoralePlayers.isNotEmpty()) {
            alerts.add(
                ClubAlert(
                    alertId = "low_morale",
                    title = "Moral baja en el vestuario",
                    detail = "${lowMoralePlayers.size} jugador(es) descontento(s). Gana partidos o usa entrenamiento de descanso.",
                    severity = AlertSeverity.WARNING.name,
                    category = AlertCategory.MORALE.name
                )
            )
        }

        if (career.boardConfidence < 45) {
            alerts.add(
                ClubAlert(
                    alertId = "board_pressure",
                    title = "La directiva exige resultados",
                    detail = "Confianza en ${career.boardConfidence}%. Suma puntos en las próximas jornadas.",
                    severity = AlertSeverity.URGENT.name,
                    category = AlertCategory.BOARD.name
                )
            )
        }

        return alerts.take(16)
    }

    fun advanceToNextSeason(career: CareerSave): CareerSave {
        val random = Random.Default
        val pos = career.userPosition()
        val currentDiv = WorldLeaguesCatalog.findDivision(career.countryId, career.leagueId)
        val promoSpots = currentDiv?.promotionSpots ?: 2
        val relegSpots = currentDiv?.relegationSpots ?: 2
        val totalTeams = career.standings.size

        var targetDiv = currentDiv
        var seasonResultMsg = "Mantenimiento en ${career.leagueName}."
        var prizeBonus = 600_000 * (4 - career.divisionTier).coerceAtLeast(1)

        if (pos <= promoSpots && career.divisionTier > 1) {
            val upper = WorldLeaguesCatalog.findDivisionByTier(career.countryId, career.divisionTier - 1)
            if (upper != null) {
                targetDiv = upper
                seasonResultMsg = "¡ASCENSO HISTÓRICO a ${upper.name}! Premio por objetivo."
                prizeBonus += 2_000_000
            }
        } else if (pos == 1 && career.divisionTier == 1) {
            seasonResultMsg = "¡CAMPEÓN de ${career.leagueName}! Gloria absoluta."
            prizeBonus += 6_000_000
        } else if (pos > totalTeams - relegSpots) {
            val lower = WorldLeaguesCatalog.findDivisionByTier(career.countryId, career.divisionTier + 1)
            if (lower != null) {
                targetDiv = lower
                seasonResultMsg = "Descenso a ${lower.name}. Hora de reconstruir el proyecto."
                prizeBonus = 300_000
            }
        }

        val finalDiv = targetDiv ?: currentDiv
        val agedSquad = career.squad.map { p ->
            val newAge = p.age + 1
            val delta = when {
                newAge <= 23 && p.ovr < p.potential -> 2
                newAge >= 33 -> -2
                else -> 0
            }
            val newOvr = (p.ovr + delta).coerceIn(50, 95)
            p.copy(
                age = newAge,
                ovr = newOvr,
                energy = 100,
                injuredDays = 0,
                goals = 0,
                assists = 0,
                matchesPlayed = 0,
                yellowCards = 0,
                contractYears = (p.contractYears - 1).coerceAtLeast(1),
                marketValue = calculateMarketValue(newOvr, newAge)
            )
        }

        val userStanding = StandingEntry(
            teamId = CareerSave.USER_CLUB_ID,
            teamName = career.clubName,
            shortName = career.clubShortName,
            primaryColorHex = career.primaryColorHex,
            secondaryColorHex = career.secondaryColorHex,
            userClub = true,
            strength = agedSquad.filter { it.starter }.map { it.ovr }.average().roundToInt()
        )
        val rivalStandings = finalDiv?.rivals?.map { r ->
            StandingEntry(
                teamId = r.id,
                teamName = r.name,
                shortName = r.shortName,
                primaryColorHex = r.primaryColorHex,
                secondaryColorHex = r.secondaryColorHex,
                userClub = false,
                strength = r.strength
            )
        } ?: career.standings.filter { !it.userClub }.map {
            it.copy(played = 0, won = 0, drawn = 0, lost = 0, goalsFor = 0, goalsAgainst = 0, points = 0)
        }

        val allTeams = listOf(userStanding) + rivalStandings
        val newFixtures = generateDoubleRoundRobin(allTeams)
        val nextSeasonNum = career.seasonNumber + 1

        val nextCareer = career.copy(
            leagueId = finalDiv?.id ?: career.leagueId,
            leagueName = finalDiv?.name ?: career.leagueName,
            divisionTier = finalDiv?.tier ?: career.divisionTier,
            seasonNumber = nextSeasonNum,
            currentMatchday = 1,
            totalMatchdays = (allTeams.size - 1) * 2,
            budget = career.budget + prizeBonus,
            boardConfidence = if (pos <= promoSpots) 85 else 70,
            lastMatchSummary = seasonResultMsg.take(180),
            squad = agedSquad,
            standings = allTeams,
            fixtures = newFixtures,
            marketPlayers = generateMarketPlayers(finalDiv?.avgOverall ?: 72, 12, random),
            transactions = (listOf(
                FinanceEntry(shortId(), "Premio Temp. ${career.seasonNumber}", prizeBonus, 1, true)
            ) + career.transactions).take(20)
        )
        return nextCareer.copy(alerts = recomputeAlerts(nextCareer))
    }

    fun swapLineupPlayers(career: CareerSave, starterId: String, benchId: String): CareerSave {
        val updated = career.squad.map { p ->
            when (p.playerId) {
                starterId -> p.copy(starter = false)
                benchId -> p.copy(starter = true)
                else -> p
            }
        }
        val next = career.copy(squad = updated)
        return next.copy(alerts = recomputeAlerts(next))
    }

    fun restPlayer(career: CareerSave, playerId: String): CareerSave {
        val updated = career.squad.map { p ->
            if (p.playerId == playerId) {
                p.copy(energy = (p.energy + 18).coerceAtMost(100), morale = (p.morale + 5).coerceAtMost(100))
            } else p
        }
        val next = career.copy(squad = updated)
        return next.copy(alerts = recomputeAlerts(next))
    }

    fun renewContract(career: CareerSave, playerId: String): Pair<CareerSave, String?> {
        val player = career.squad.firstOrNull { it.playerId == playerId } ?: return career to "Jugador no encontrado"
        val bonus = (player.wage * 4).coerceAtLeast(25_000)
        if (career.budget < bonus) return career to "Presupuesto insuficiente para prima de renovación"
        val newWage = (player.wage * 1.12).roundToInt()
        val updatedSquad = career.squad.map { p ->
            if (p.playerId == playerId) {
                p.copy(
                    contractYears = (p.contractYears + 3).coerceAtMost(5),
                    wage = newWage,
                    morale = (p.morale + 10).coerceAtMost(100)
                )
            } else p
        }
        val next = career.copy(
            budget = career.budget - bonus,
            weeklyWages = updatedSquad.sumOf { it.wage },
            squad = updatedSquad,
            transactions = (listOf(
                FinanceEntry(shortId(), "Renovación ${player.name}", -bonus, career.currentMatchday, false)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun signMarketPlayer(career: CareerSave, target: CareerPlayer): Pair<CareerSave, String?> {
        if (career.squad.size >= 28) return career to "Plantilla llena (máximo 28 jugadores)"
        if (career.budget < target.marketValue) return career to "Presupuesto insuficiente"
        val nextNumber = ((1..99).firstOrNull { num -> career.squad.none { it.number == num } }) ?: 99
        val signed = target.copy(
            playerId = "p_${shortId()}",
            number = nextNumber,
            starter = false,
            forSale = false
        )
        val newSquad = career.squad + signed
        val next = career.copy(
            budget = career.budget - target.marketValue,
            weeklyWages = newSquad.sumOf { it.wage },
            squad = newSquad,
            marketPlayers = career.marketPlayers.filterNot { it.playerId == target.playerId },
            transactions = (listOf(
                FinanceEntry(shortId(), "Fichaje ${target.name}", -target.marketValue, career.currentMatchday, false)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun sellPlayer(career: CareerSave, playerId: String): Pair<CareerSave, String?> {
        if (career.squad.size <= 14) return career to "Necesitas al menos 14 jugadores en plantilla"
        val target = career.squad.firstOrNull { it.playerId == playerId } ?: return career to "Jugador no encontrado"
        if (target.starter) return career to "Retíralo primero del XI titular para venderlo"
        val saleFee = (target.marketValue * 0.90).roundToInt()
        val newSquad = career.squad.filterNot { it.playerId == playerId }
        val next = career.copy(
            budget = career.budget + saleFee,
            weeklyWages = newSquad.sumOf { it.wage },
            squad = newSquad,
            transactions = (listOf(
                FinanceEntry(shortId(), "Venta de ${target.name}", saleFee, career.currentMatchday, true)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun upgradeFacility(career: CareerSave, type: FacilityType): Pair<CareerSave, String?> {
        val currentLevel = when (type) {
            FacilityType.STADIUM -> career.stadiumLevel
            FacilityType.TRAINING -> career.trainingLevel
            FacilityType.ACADEMY -> career.academyLevel
        }
        if (currentLevel >= 5) return career to "${type.labelEs} ya está al nivel máximo (5)"
        val cost = facilityUpgradeCost(currentLevel)
        if (career.budget < cost) return career to "Presupuesto insuficiente (${formatCurrency(cost)})"

        val next = when (type) {
            FacilityType.STADIUM -> career.copy(
                stadiumLevel = currentLevel + 1,
                fanSupport = (career.fanSupport + 5).coerceAtMost(100)
            )
            FacilityType.TRAINING -> career.copy(trainingLevel = currentLevel + 1)
            FacilityType.ACADEMY -> career.copy(academyLevel = currentLevel + 1)
        }.copy(
            budget = career.budget - cost,
            transactions = (listOf(
                FinanceEntry(shortId(), "Mejora ${type.labelEs} Nv.${currentLevel + 1}", -cost, career.currentMatchday, false)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun promoteYouthPlayer(career: CareerSave): Pair<CareerSave, String?> {
        if (career.squad.size >= 28) return career to "Plantilla llena (máximo 28 jugadores)"
        val fee = 180_000
        if (career.budget < fee) return career to "Necesitas ${formatCurrency(fee)} para promoción juvenil"
        val random = Random.Default
        val divAvg = WorldLeaguesCatalog.findDivision(career.countryId, career.leagueId)?.avgOverall ?: 68
        val ovr = (divAvg - 8 + career.academyLevel * 2 + random.nextInt(-2, 3)).coerceIn(52, 78)
        val pot = (ovr + 8 + career.academyLevel * 2).coerceIn(ovr + 4, 94)
        val pos = PlayerPosition.entries.random(random)
        val nextNum = ((1..99).firstOrNull { num -> career.squad.none { it.number == num } }) ?: 99
        val youth = CareerPlayer(
            playerId = "yth_${shortId()}",
            name = "${firstNames.random(random)} ${lastNames.random(random)}",
            position = pos.name,
            age = random.nextInt(17, 20),
            number = nextNum,
            ovr = ovr,
            potential = pot,
            energy = 100,
            morale = 90,
            form = 7,
            wage = calculateWeeklyWage(ovr),
            marketValue = calculateMarketValue(ovr, 18),
            contractYears = 4,
            starter = false,
            forSale = false
        )
        val newSquad = career.squad + youth
        val next = career.copy(
            budget = career.budget - fee,
            weeklyWages = newSquad.sumOf { it.wage },
            squad = newSquad,
            transactions = (listOf(
                FinanceEntry(shortId(), "Cantera: sube ${youth.name}", -fee, career.currentMatchday, false)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun scoutMarket(career: CareerSave): Pair<CareerSave, String?> {
        val fee = 120_000
        if (career.budget < fee) return career to "Necesitas ${formatCurrency(fee)} para enviar ojeadores"
        val divAvg = WorldLeaguesCatalog.findDivision(career.countryId, career.leagueId)?.avgOverall ?: 70
        val freshMarket = generateMarketPlayers(divAvg + 2, 12, Random.Default)
        val next = career.copy(
            budget = career.budget - fee,
            marketPlayers = freshMarket,
            transactions = (listOf(
                FinanceEntry(shortId(), "Red de Ojeadores", -fee, career.currentMatchday, false)
            ) + career.transactions).take(20)
        )
        return next.copy(alerts = recomputeAlerts(next)) to null
    }

    fun selectSponsor(career: CareerSave, offer: SponsorOffer): CareerSave {
        val next = career.copy(
            sponsorName = offer.name,
            sponsorWeeklyIncome = offer.weeklyIncome
        )
        return next.copy(alerts = recomputeAlerts(next))
    }

    fun facilityUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 650_000
        2 -> 1_400_000
        3 -> 2_800_000
        4 -> 5_000_000
        else -> 9_000_000
    }

    fun formatCurrency(amount: Int): String {
        val absVal = kotlin.math.abs(amount)
        val prefix = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000 -> "${prefix}€${String.format(java.util.Locale.US, "%.2f", absVal / 1_000_000.0)}M"
            absVal >= 1_000 -> "${prefix}€${absVal / 1_000}K"
            else -> "${prefix}€$absVal"
        }
    }

    private fun computeEffectiveTeamPower(
        career: CareerSave,
        starters: List<CareerPlayer>,
        mentality: TacticalMentality
    ): Int {
        if (starters.isEmpty()) return 55
        val avgOvr = starters.map { p ->
            val fatiguePenalty = if (p.energy < 60) -4 else 0
            p.ovr + fatiguePenalty
        }.average()
        val moraleMod = ((career.squadMorale - 70) / 10.0)
        val tacticBalance = (mentality.attackMod + mentality.defenseMod) / 4.0
        return (avgOvr + moraleMod + tacticBalance).roundToInt().coerceIn(45, 96)
    }

    private fun pickAttacker(starters: List<CareerPlayer>, random: Random): CareerPlayer? {
        val weighted = starters.flatMap { p ->
            val w = when (p.positionEnum()) {
                PlayerPosition.FWD -> 6
                PlayerPosition.MID -> 3
                PlayerPosition.DEF -> 1
                PlayerPosition.GK -> 0
            }
            List(w) { p }
        }
        return weighted.randomOrNull(random) ?: starters.randomOrNull(random)
    }

    private fun simulateAiScore(homeStr: Int, awayStr: Int, random: Random): Pair<Int, Int> {
        val diff = (homeStr - awayStr).coerceIn(-15, 15)
        val homeExp = (1.35 + diff * 0.05).coerceIn(0.4, 3.2)
        val awayExp = (1.10 - diff * 0.04).coerceIn(0.3, 2.9)
        return sampleGoals(homeExp, random) to sampleGoals(awayExp, random)
    }

    private fun sampleGoals(lambda: Double, random: Random): Int {
        var goals = 0
        repeat(5) {
            if (random.nextDouble() < lambda / 4.2) goals++
        }
        return goals
    }

    private fun calculateMarketValue(ovr: Int, age: Int): Int {
        val base = when {
            ovr >= 85 -> 18_000_000 + (ovr - 85) * 4_500_000
            ovr >= 78 -> 4_500_000 + (ovr - 78) * 1_600_000
            ovr >= 70 -> 1_100_000 + (ovr - 70) * 420_000
            else -> 220_000 + (ovr - 50).coerceAtLeast(0) * 42_000
        }
        val ageFactor = when {
            age <= 21 -> 1.25
            age <= 26 -> 1.10
            age <= 30 -> 0.85
            else -> 0.55
        }
        return (base * ageFactor).roundToInt().coerceAtLeast(100_000)
    }

    private fun calculateWeeklyWage(ovr: Int): Int = when {
        ovr >= 85 -> 95_000 + (ovr - 85) * 18_000
        ovr >= 78 -> 38_000 + (ovr - 78) * 7_500
        ovr >= 70 -> 12_000 + (ovr - 70) * 3_200
        else -> 2_800 + (ovr - 50).coerceAtLeast(0) * 450
    }

    private fun shortId(): String = UUID.randomUUID().toString().replace("-", "").take(10)
}
