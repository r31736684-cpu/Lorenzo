package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldLeaguesCatalog
import com.example.data.engine.CareerEngine
import com.example.data.model.CareerPlayer
import com.example.data.model.CareerSave
import com.example.data.model.PassingStyle
import com.example.data.model.TacticalMentality
import com.example.ui.components.PositionBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadTacticsScreen(
    career: CareerSave,
    onSwapPlayers: (starterId: String, benchId: String) -> Unit,
    onSetFormation: (String) -> Unit,
    onSetMentality: (TacticalMentality) -> Unit,
    onSetPassingStyle: (PassingStyle) -> Unit,
    onRestPlayer: (String) -> Unit,
    onRenewContract: (String) -> Unit,
    onToggleForSale: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedStarterId by remember { mutableStateOf<String?>(null) }
    var inspectedPlayer by remember { mutableStateOf<CareerPlayer?>(null) }

    val starters = remember(career.squad) {
        career.squad.filter { it.starter }.sortedBy { it.positionEnum().ordinal }
    }
    val bench = remember(career.squad) {
        career.squad.filterNot { it.starter }.sortedByDescending { it.ovr }
    }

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
                    text = { Text("Pizarra y XI") },
                    modifier = Modifier.testTag("tab_tactics")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Plantilla (${career.squad.size})") },
                    modifier = Modifier.testTag("tab_squad")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text("Formación", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WorldLeaguesCatalog.formations.forEach { form ->
                                FilterChip(
                                    selected = career.formation == form,
                                    onClick = { onSetFormation(form) },
                                    label = { Text(form) }
                                )
                            }
                        }
                    }

                    item {
                        PitchFormationView(
                            formation = career.formation,
                            starters = starters,
                            clubColor = Color(career.primaryColorHex),
                            selectedStarterId = selectedStarterId,
                            onSelectStarter = { id ->
                                selectedStarterId = if (selectedStarterId == id) null else id
                            }
                        )
                    }

                    item {
                        Text("Mentalidad Táctica", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TacticalMentality.entries.forEach { m ->
                                FilterChip(
                                    selected = career.mentalityEnum() == m,
                                    onClick = { onSetMentality(m) },
                                    label = { Text(m.labelEs) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Estilo de Pase", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PassingStyle.entries.forEach { p ->
                                FilterChip(
                                    selected = career.passingStyleEnum() == p,
                                    onClick = { onSetPassingStyle(p) },
                                    label = { Text(p.labelEs) }
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedStarterId == null) {
                                        "Toca un titular arriba o abajo y luego un suplente para cambiar."
                                    } else {
                                        "Titular seleccionado: ahora toca un suplente para hacer el cambio."
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item {
                        Text("XI Titular", style = MaterialTheme.typography.titleMedium)
                    }
                    items(starters, key = { it.playerId }) { player ->
                        PlayerCompactRow(
                            player = player,
                            selected = selectedStarterId == player.playerId,
                            onClick = {
                                selectedStarterId = if (selectedStarterId == player.playerId) null else player.playerId
                            }
                        )
                    }

                    item {
                        Text("Banquillo y Reservas", style = MaterialTheme.typography.titleMedium)
                    }
                    items(bench, key = { it.playerId }) { player ->
                        PlayerCompactRow(
                            player = player,
                            selected = false,
                            onClick = {
                                val starter = selectedStarterId
                                if (starter != null) {
                                    onSwapPlayers(starter, player.playerId)
                                    selectedStarterId = null
                                } else {
                                    inspectedPlayer = player
                                }
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(career.squad.sortedByDescending { it.ovr }, key = { it.playerId }) { player ->
                        PlayerRosterCard(
                            player = player,
                            onClick = { inspectedPlayer = player }
                        )
                    }
                }
            }
        }
    }

    val currentInspected = inspectedPlayer?.let { target ->
        career.squad.firstOrNull { it.playerId == target.playerId }
    }
    if (currentInspected != null) {
        ModalBottomSheet(onDismissRequest = { inspectedPlayer = null }) {
            PlayerActionSheetContent(
                player = currentInspected,
                onRest = {
                    onRestPlayer(currentInspected.playerId)
                    inspectedPlayer = null
                },
                onRenew = {
                    onRenewContract(currentInspected.playerId)
                    inspectedPlayer = null
                },
                onToggleForSale = {
                    onToggleForSale(currentInspected.playerId)
                    inspectedPlayer = null
                }
            )
        }
    }
}

@Composable
private fun PitchFormationView(
    formation: String,
    starters: List<CareerPlayer>,
    clubColor: Color,
    selectedStarterId: String?,
    onSelectStarter: (String) -> Unit
) {
    val coords = remember(formation) { formationCoordinates(formation) }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E3A24))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            val w = maxWidth
            val h = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Color.White.copy(alpha = 0.25f)
                drawRect(
                    color = stroke,
                    topLeft = Offset(18f, 18f),
                    size = Size(size.width - 36f, size.height - 36f),
                    style = Stroke(width = 3f)
                )
                drawLine(
                    color = stroke,
                    start = Offset(18f, size.height / 2f),
                    end = Offset(size.width - 18f, size.height / 2f),
                    strokeWidth = 2.5f
                )
                drawCircle(
                    color = stroke,
                    radius = size.minDimension * 0.14f,
                    center = Offset(size.width / 2f, size.height / 2f),
                    style = Stroke(width = 2.5f)
                )
            }

            starters.take(11).forEachIndexed { index, player ->
                val (nx, ny) = coords.getOrElse(index) { 0.5f to 0.5f }
                val isSelected = selectedStarterId == player.playerId
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset(x = (w * nx) - 28.dp, y = (h * ny) - 22.dp)
                        .width(56.dp)
                ) {
                    Surface(
                        onClick = { onSelectStarter(player.playerId) },
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else clubColor,
                        border = BorderStroke(
                            2.dp,
                            if (player.injuredDays > 0) Color.Red else Color.White
                        ),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${player.ovr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = player.name.substringAfterLast(" "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formationCoordinates(formation: String): List<Pair<Float, Float>> {
    val lines = when (formation) {
        "4-4-2" -> listOf(1, 4, 4, 2)
        "3-5-2" -> listOf(1, 3, 5, 2)
        "4-2-3-1" -> listOf(1, 4, 2, 3, 1)
        "5-3-2" -> listOf(1, 5, 3, 2)
        else -> listOf(1, 4, 3, 3)
    }
    val yPositions = when (lines.size) {
        5 -> listOf(0.86f, 0.68f, 0.50f, 0.32f, 0.14f)
        else -> listOf(0.86f, 0.64f, 0.40f, 0.16f)
    }
    val result = mutableListOf<Pair<Float, Float>>()
    lines.forEachIndexed { lineIdx, count ->
        val y = yPositions[lineIdx]
        for (i in 0 until count) {
            val x = (i + 1f) / (count + 1f)
            result.add(x to y)
        }
    }
    return result
}

@Composable
private fun PlayerCompactRow(
    player: CareerPlayer,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PositionBadge(position = player.positionEnum())
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "#${player.number} ${player.name}",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (player.injuredDays > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = "Lesionado",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${player.age} años · Energía ${player.energy}% · Moral ${player.morale}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${player.ovr}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerRosterCard(
    player: CareerPlayer,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PositionBadge(position = player.positionEnum())
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "#${player.number} ${player.name}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${player.age} años · Potencial ${player.potential} · Contrato ${player.contractYears}a",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${player.ovr} OVR",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = CareerEngine.formatCurrency(player.wage) + "/sem",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Energía ${player.energy}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { player.energy / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (player.energy < 65) Color(0xFFF59E0B) else MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "G:${player.goals} · A:${player.assists} · PJ:${player.matchesPlayed}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PlayerActionSheetContent(
    player: CareerPlayer,
    onRest: () -> Unit,
    onRenew: () -> Unit,
    onToggleForSale: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PositionBadge(position = player.positionEnum())
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(player.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${player.ovr} OVR (Pot. ${player.potential}) · Valor ${CareerEngine.formatCurrency(player.marketValue)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = "Energía: ${player.energy}% · Moral: ${player.morale}% · Contrato: ${player.contractYears} año(s) · Salario: ${CareerEngine.formatCurrency(player.wage)}/sem",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = onRest,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.BatteryChargingFull, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sesión de Recuperación (+18% Energía)")
        }
        OutlinedButton(
            onClick = onRenew,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Autorenew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Renovar Contrato (+3 años)")
        }
        OutlinedButton(
            onClick = onToggleForSale,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.Sell, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (player.forSale) "Quitar de Transferibles" else "Declarar Transferible")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
