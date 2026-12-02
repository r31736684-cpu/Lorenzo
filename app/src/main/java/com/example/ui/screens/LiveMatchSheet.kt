package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CareerSave
import com.example.data.model.LiveMatchState
import com.example.data.model.TacticalMentality
import com.example.ui.components.RivalMiniBadge

@Composable
fun LiveMatchDialog(
    career: CareerSave,
    matchState: LiveMatchState,
    onResumeHalftime: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onChangeMentality: (TacticalMentality) -> Unit,
    onMakeSub: (starterId: String, benchId: String) -> Unit,
    onSimToEnd: () -> Unit,
    onFinishAndSave: () -> Unit
) {
    var showSubPicker by remember { mutableStateOf(false) }
    var selectedStarterId by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Scoreboard Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = if (matchState.finished) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    matchState.finished -> "FINAL · JORNADA ${matchState.matchday}"
                                    matchState.pausedAtHalftime -> "DESCANSO · 45'"
                                    else -> "EN VIVO · ${matchState.minute}'"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (matchState.finished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                RivalMiniBadge(
                                    primaryHex = matchState.homePrimaryHex,
                                    secondaryHex = matchState.homeSecondaryHex,
                                    shortName = matchState.homeShort,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = matchState.homeName,
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "${matchState.homeGoals}  -  ${matchState.awayGoals}",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                RivalMiniBadge(
                                    primaryHex = matchState.awayPrimaryHex,
                                    secondaryHex = matchState.awaySecondaryHex,
                                    shortName = matchState.awayShort,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = matchState.awayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { matchState.minute / 90f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        // Match Stats Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Text(
                                "Posesión ${matchState.homePossession}% - ${100 - matchState.homePossession}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Tiros ${matchState.homeShots} - ${matchState.awayShots}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "A puerta ${matchState.homeShotsOnTarget} - ${matchState.awayShotsOnTarget}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live Tactical Mentality Controls
                if (!matchState.finished) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TacticalMentality.entries.forEach { m ->
                            FilterChip(
                                selected = matchState.mentality == m,
                                onClick = { onChangeMentality(m) },
                                label = { Text(m.labelEs) }
                            )
                        }
                    }
                }

                // Sub picker or live commentary
                if (showSubPicker && !matchState.finished) {
                    val starters = career.squad.filter { it.starter }
                    val bench = career.squad.filterNot { it.starter }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (selectedStarterId == null) "Elige titular a sustituir (${matchState.substitutionsUsed}/5)"
                                    else "Ahora elige quién entra del banquillo",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                OutlinedButton(onClick = {
                                    showSubPicker = false
                                    selectedStarterId = null
                                }) { Text("Cerrar") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val list = if (selectedStarterId == null) starters else bench
                                items(list, key = { it.playerId }) { p ->
                                    val energy = matchState.liveEnergies[p.playerId] ?: p.energy
                                    Surface(
                                        onClick = {
                                            val sId = selectedStarterId
                                            if (sId == null) {
                                                selectedStarterId = p.playerId
                                            } else {
                                                onMakeSub(sId, p.playerId)
                                                selectedStarterId = null
                                                showSubPicker = false
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${p.positionEnum().code} · ${p.name} (${p.ovr})", style = MaterialTheme.typography.bodySmall)
                                            Text("Energía $energy%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(matchState.events) { ev ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        ev.isGoal && ev.userTeamEvent -> MaterialTheme.colorScheme.primaryContainer
                                        ev.isGoal -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${ev.minute}'",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(36.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.SportsSoccer,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (ev.isGoal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = ev.text,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Controls
                if (matchState.finished) {
                    Button(
                        onClick = onFinishAndSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("finish_match_button")
                    ) {
                        Text("Guardar Resultado y Avanzar Jornada")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (matchState.pausedAtHalftime) {
                            Button(
                                onClick = onResumeHalftime,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("2ª Parte")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    val nextSpeed = if (matchState.speedMultiplier == 1) 3 else 1
                                    onSetSpeed(nextSpeed)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Vel. ${matchState.speedMultiplier}x")
                            }
                        }

                        OutlinedButton(
                            onClick = { showSubPicker = !showSubPicker },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cambios")
                        }

                        Button(
                            onClick = onSimToEnd,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Final")
                        }
                    }
                }
            }
        }
    }
}
