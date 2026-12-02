package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.WorldLeaguesCatalog
import com.example.data.engine.CareerEngine
import com.example.data.model.BudgetPreset
import com.example.data.model.CountryCatalog
import com.example.data.model.CrestIcon
import com.example.data.model.CrestShape
import com.example.data.model.LeagueDivisionTemplate
import com.example.ui.components.ClubCrest
import com.example.ui.components.RivalMiniBadge
import kotlin.math.roundToInt

@Composable
fun ClubCreatorScreen(
    canCancel: Boolean,
    isSaving: Boolean,
    onCancel: () -> Unit,
    onCreateClub: (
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
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    var clubName by remember { mutableStateOf("Atlético Horizonte") }
    var shortName by remember { mutableStateOf("AHZ") }
    var city by remember { mutableStateOf("Valencia") }
    var stadiumName by remember { mutableStateOf("Arena Horizonte") }
    var primaryHex by remember { mutableLongStateOf(0xFF10E878L) }
    var secondaryHex by remember { mutableLongStateOf(0xFFFFD166L) }
    var crestShape by remember { mutableStateOf(CrestShape.SHIELD) }
    var crestIcon by remember { mutableStateOf(CrestIcon.STAR) }

    var selectedCountry by remember { mutableStateOf(WorldLeaguesCatalog.countries.first()) }
    var selectedDivision by remember { mutableStateOf(selectedCountry.divisions[1]) }
    var selectedBudget by remember { mutableStateOf(BudgetPreset.BALANCED) }

    BackHandler(enabled = step > 0 || canCancel) {
        if (step > 0) step-- else if (canCancel) onCancel()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0 || canCancel) {
                    IconButton(
                        onClick = { if (step > 0) step-- else onCancel() },
                        modifier = Modifier.testTag("creator_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FUNDAR NUEVO CLUB",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (step) {
                            0 -> "Paso 1 de 3 · Identidad y Escudo"
                            1 -> "Paso 2 de 3 · País, Liga y División"
                            else -> "Paso 3 de 3 · Proyecto y Confirmación"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1) / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (step) {
                    0 -> {
                        item {
                            // Live Crest Preview Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ClubCrest(
                                        primaryHex = primaryHex,
                                        secondaryHex = secondaryHex,
                                        shape = crestShape,
                                        icon = crestIcon,
                                        shortName = shortName,
                                        size = 76.dp
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = clubName.ifBlank { "Tu Nuevo Club" },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${city.ifBlank { "Ciudad" }} · ${stadiumName.ifBlank { "Estadio" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = clubName,
                                onValueChange = { if (it.length <= 30) clubName = it },
                                label = { Text("Nombre del Club") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("club_name_input")
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = shortName,
                                    onValueChange = {
                                        if (it.length <= 4) shortName = it.uppercase()
                                    },
                                    label = { Text("Siglas (2-4)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.35f)
                                        .testTag("club_short_input")
                                )
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { if (it.length <= 28) city = it },
                                    label = { Text("Ciudad") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(0.65f)
                                        .testTag("club_city_input")
                                )
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = stadiumName,
                                onValueChange = { if (it.length <= 36) stadiumName = it },
                                label = { Text("Nombre del Estadio") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("club_stadium_input")
                            )
                        }

                        item {
                            Text(
                                text = "Forma e Icono del Escudo",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CrestShape.entries.forEach { shape ->
                                    FilterChip(
                                        selected = crestShape == shape,
                                        onClick = { crestShape = shape },
                                        label = { Text(shape.labelEs) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CrestIcon.entries.forEach { icon ->
                                    FilterChip(
                                        selected = crestIcon == icon,
                                        onClick = { crestIcon = icon },
                                        label = { Text(icon.labelEs) }
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Color Principal",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WorldLeaguesCatalog.clubColorPalette.forEach { (label, hex) ->
                                    ColorDotChip(
                                        color = Color(hex),
                                        selected = primaryHex == hex,
                                        label = label,
                                        onClick = { primaryHex = hex }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Color Secundario",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WorldLeaguesCatalog.clubColorPalette.forEach { (label, hex) ->
                                    ColorDotChip(
                                        color = Color(hex),
                                        selected = secondaryHex == hex,
                                        label = label,
                                        onClick = { secondaryHex = hex }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Text(
                                text = "Selecciona País y Liga",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WorldLeaguesCatalog.countries.forEach { country ->
                                    FilterChip(
                                        selected = selectedCountry.id == country.id,
                                        onClick = {
                                            selectedCountry = country
                                            selectedDivision = country.divisions.first()
                                        },
                                        label = { Text("${country.flagEmoji} ${country.name}") }
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Elige la División",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        items(selectedCountry.divisions, key = { it.id }) { div ->
                            val isSelected = selectedDivision.id == div.id
                            Card(
                                onClick = { selectedDivision = div },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("division_card_${div.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = div.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "Nivel ${div.tier}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Media rival: ${div.avgOverall} OVR · Presupuesto base: ${CareerEngine.formatCurrency(div.baseBudget)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        div.rivals.take(6).forEach { r ->
                                            RivalMiniBadge(
                                                primaryHex = r.primaryColorHex,
                                                secondaryHex = r.secondaryColorHex,
                                                shortName = r.shortName,
                                                size = 28.dp
                                            )
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "+${div.rivals.size - 6} más",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Text(
                                text = "Modelo Financiero Inicial",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        items(BudgetPreset.entries) { preset ->
                            val isSelected = selectedBudget == preset
                            val estimatedBudget = (selectedDivision.baseBudget * preset.multiplier).roundToInt()
                            Card(
                                onClick = { selectedBudget = preset },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.labelEs,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = preset.subtitleEs,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = CareerEngine.formatCurrency(estimatedBudget),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ClubCrest(
                                            primaryHex = primaryHex,
                                            secondaryHex = secondaryHex,
                                            shape = crestShape,
                                            icon = crestIcon,
                                            shortName = shortName,
                                            size = 64.dp
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = clubName.ifBlank { "Tu Club" },
                                                style = MaterialTheme.typography.headlineSmall
                                            )
                                            Text(
                                                text = "${selectedCountry.flagEmoji} ${selectedDivision.name}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "$city · $stadiumName",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    SummaryLine(
                                        icon = Icons.Default.Groups,
                                        text = "Plantilla inicial generada de 18 jugadores (2 POR, 5 DEF, 6 MED, 5 DEL)"
                                    )
                                    SummaryLine(
                                        icon = Icons.Default.EmojiEvents,
                                        text = "Liga de 10 equipos · 18 jornadas con ascensos y descensos"
                                    )
                                    SummaryLine(
                                        icon = Icons.Default.Shield,
                                        text = "Control total: alineación, entrenamientos, fichajes, estadio y finanzas"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                tonalElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Anterior")
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 2) {
                                step++
                            } else {
                                onCreateClub(
                                    clubName,
                                    shortName,
                                    city,
                                    stadiumName,
                                    primaryHex,
                                    secondaryHex,
                                    crestShape,
                                    crestIcon,
                                    selectedCountry,
                                    selectedDivision,
                                    selectedBudget
                                )
                            }
                        },
                        enabled = !isSaving && clubName.trim().length >= 2 && shortName.trim().length >= 2,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("creator_next_or_finish_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (step < 2) "Siguiente" else "Fundar Club",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (step < 2) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorDotChip(
    color: Color,
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SummaryLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
