package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldLeaguesCatalog
import com.example.data.model.CareerSave
import com.example.data.model.StandingEntry
import com.example.ui.components.PositionBadge
import com.example.ui.components.RivalMiniBadge

@Composable
fun CompetitionScreen(
    career: CareerSave,
    onAdvanceSeason: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewedMatchday by remember(career.currentMatchday) {
        mutableIntStateOf(career.currentMatchday.coerceIn(1, career.totalMatchdays))
    }

    val standings = remember(career.standings) { career.sortedStandings() }
    val divTemplate = WorldLeaguesCatalog.findDivision(career.countryId, career.leagueId)
    val promoSpots = divTemplate?.promotionSpots ?: 2
    val relegSpots = divTemplate?.relegationSpots ?: 2

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Clasificación") },
                    modifier = Modifier.testTag("tab_standings")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Jornadas") },
                    modifier = Modifier.testTag("tab_fixtures")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Goleadores") },
                    modifier = Modifier.testTag("tab_scorers")
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (career.isSeasonFinished()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Temporada Finalizada · Puesto #${career.userPosition()}",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                        Button(
                                            onClick = onAdvanceSeason,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Avanzar a Temporada ${career.seasonNumber + 1}")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            StandingsHeaderRow()
                        }

                        itemsIndexed(standings, key = { _, s -> s.teamId }) { index, row ->
                            val pos = index + 1
                            val zoneColor = when {
                                pos <= promoSpots -> MaterialTheme.colorScheme.primary
                                pos > standings.size - relegSpots -> MaterialTheme.colorScheme.error
                                else -> Color.Transparent
                            }
                            StandingsTeamRow(pos = pos, entry = row, zoneColor = zoneColor)
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                LegendItem(
                                    color = MaterialTheme.colorScheme.primary,
                                    label = if (career.divisionTier == 1) "Campeón" else "Ascenso"
                                )
                                LegendItem(
                                    color = MaterialTheme.colorScheme.error,
                                    label = "Descenso"
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val dayFixtures = career.fixtures.filter { it.matchday == viewedMatchday }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { if (viewedMatchday > 1) viewedMatchday-- },
                                        enabled = viewedMatchday > 1
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Anterior")
                                    }
                                    Text(
                                        text = "Jornada $viewedMatchday de ${career.totalMatchdays}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    IconButton(
                                        onClick = { if (viewedMatchday < career.totalMatchdays) viewedMatchday++ },
                                        enabled = viewedMatchday < career.totalMatchdays
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Siguiente")
                                    }
                                }
                            }
                        }

                        items(dayFixtures) { f ->
                            val involvesUser = f.homeTeamId == CareerSave.USER_CLUB_ID || f.awayTeamId == CareerSave.USER_CLUB_ID
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (involvesUser) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = f.homeTeamName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (f.homeTeamId == CareerSave.USER_CLUB_ID) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = if (f.played) "${f.homeGoals} - ${f.awayGoals}" else "vs",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = f.awayTeamName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (f.awayTeamId == CareerSave.USER_CLUB_ID) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    val scorers = career.squad.sortedWith(
                        compareByDescending<com.example.data.model.CareerPlayer> { it.goals }
                            .thenByDescending { it.assists }
                            .thenByDescending { it.ovr }
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(scorers, key = { it.playerId }) { p ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PositionBadge(position = p.positionEnum())
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${p.matchesPlayed} partidos · ${p.ovr} OVR",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${p.goals} G · ${p.assists} A",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingsHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("#", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(24.dp))
        Text("Club", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
        Text("PJ", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(28.dp))
        Text("DG", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
        Text("PTS", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
    }
}

@Composable
private fun StandingsTeamRow(pos: Int, entry: StandingEntry, zoneColor: Color) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.userClub) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .background(zoneColor, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$pos",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.width(20.dp)
            )
            RivalMiniBadge(
                primaryHex = entry.primaryColorHex,
                secondaryHex = entry.secondaryColorHex,
                shortName = entry.shortName,
                size = 24.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = entry.teamName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (entry.userClub) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${entry.played}",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp)
            )
            Text(
                text = if (entry.goalDifference > 0) "+${entry.goalDifference}" else "${entry.goalDifference}",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = "${entry.points}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (entry.userClub) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp)
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(12.dp)
                .height(12.dp)
                .background(color, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
