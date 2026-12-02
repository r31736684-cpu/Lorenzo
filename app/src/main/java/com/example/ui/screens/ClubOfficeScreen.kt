package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldLeaguesCatalog
import com.example.data.engine.CareerEngine
import com.example.data.model.CareerSave
import com.example.data.model.FacilityType
import com.example.data.model.SponsorOffer
import com.example.data.model.TrainingFocus

@Composable
fun ClubOfficeScreen(
    career: CareerSave,
    onSetTrainingFocus: (TrainingFocus) -> Unit,
    onUpgradeFacility: (FacilityType) -> Unit,
    onPromoteYouth: () -> Unit,
    onSelectSponsor: (SponsorOffer) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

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
                    text = { Text("Entreno") },
                    modifier = Modifier.testTag("tab_training")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Instalaciones") },
                    modifier = Modifier.testTag("tab_facilities")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Finanzas") },
                    modifier = Modifier.testTag("tab_finances")
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Plan de Entrenamiento Semanal",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Se aplica automáticamente al avanzar cada jornada junto al nivel de tu Ciudad Deportiva (Nv.${career.trainingLevel}).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(TrainingFocus.entries) { focus ->
                            val selected = career.trainingFocusEnum() == focus
                            Card(
                                onClick = { onSetTrainingFocus(focus) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(focus.labelEs, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            focus.descriptionEs,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            FacilityUpgradeCard(
                                title = "Estadio: ${career.stadiumName}",
                                description = FacilityType.STADIUM.descriptionEs,
                                level = career.stadiumLevel,
                                icon = Icons.Default.Stadium,
                                onUpgrade = { onUpgradeFacility(FacilityType.STADIUM) }
                            )
                        }
                        item {
                            FacilityUpgradeCard(
                                title = FacilityType.TRAINING.labelEs,
                                description = FacilityType.TRAINING.descriptionEs,
                                level = career.trainingLevel,
                                icon = Icons.Default.FitnessCenter,
                                onUpgrade = { onUpgradeFacility(FacilityType.TRAINING) }
                            )
                        }
                        item {
                            FacilityUpgradeCard(
                                title = FacilityType.ACADEMY.labelEs,
                                description = FacilityType.ACADEMY.descriptionEs,
                                level = career.academyLevel,
                                icon = Icons.Default.ChildCare,
                                onUpgrade = { onUpgradeFacility(FacilityType.ACADEMY) }
                            )
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Subir Canterano al Primer Equipo",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "Genera un jugador joven (17-19 años) con potencial acorde a tu Cantera Nv.${career.academyLevel}. Coste: €180K.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Button(
                                        onClick = onPromoteYouth,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Promover Canterano (€180K)")
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val upkeep = (career.stadiumLevel + career.trainingLevel + career.academyLevel) * 14_000
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Estado Financiero", style = MaterialTheme.typography.titleMedium)
                                    }
                                    FinanceLine("Presupuesto Actual", CareerEngine.formatCurrency(career.budget), true)
                                    FinanceLine("Patrocinador (${career.sponsorName})", "+${CareerEngine.formatCurrency(career.sponsorWeeklyIncome)}/sem", true)
                                    FinanceLine("Salarios Plantilla", "-${CareerEngine.formatCurrency(career.weeklyWages)}/sem", false)
                                    FinanceLine("Mantenimiento Instalaciones", "-${CareerEngine.formatCurrency(upkeep)}/sem", false)
                                }
                            }
                        }

                        item {
                            Text("Ofertas de Patrocinio", style = MaterialTheme.typography.titleMedium)
                        }

                        items(WorldLeaguesCatalog.sponsors.filter { it.minReputationTier >= career.divisionTier }) { offer ->
                            val isCurrent = career.sponsorName == offer.name
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(offer.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            offer.tagline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "+${CareerEngine.formatCurrency(offer.weeklyIncome)}/semana",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (isCurrent) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                "Activo",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        OutlinedButton(onClick = { onSelectSponsor(offer) }) {
                                            Text("Firmar")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Movimientos Recientes", style = MaterialTheme.typography.titleMedium)
                        }

                        items(career.transactions, key = { it.entryId }) { tx ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.title, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "Jornada ${tx.matchday}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = (if (tx.amount >= 0) "+" else "") + CareerEngine.formatCurrency(tx.amount),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (tx.amount >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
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
private fun FacilityUpgradeCard(
    title: String,
    description: String,
    level: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onUpgrade: () -> Unit
) {
    val cost = CareerEngine.facilityUpgradeCost(level)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Nv. $level/5",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (level < 5) {
                Button(
                    onClick = onUpgrade,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mejorar a Nv.${level + 1} (${CareerEngine.formatCurrency(cost)})")
                }
            } else {
                Text(
                    text = "Nivel máximo alcanzado",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FinanceLine(label: String, amount: String, positive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            amount,
            style = MaterialTheme.typography.titleSmall,
            color = if (positive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
    }
}
