package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.model.CareerSave
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CareerRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.ClubCrest
import com.example.ui.screens.ClubCreatorScreen
import com.example.ui.screens.ClubOfficeScreen
import com.example.ui.screens.CompetitionScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LiveMatchDialog
import com.example.ui.screens.SquadTacticsScreen
import com.example.ui.screens.TransfersScreen
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.ManagerViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun GolazoManagerRoot(
    themeMode: ThemeMode,
    prefsRepository: UserPreferencesRepository
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: ManagerViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        ManagerViewModel(
                            repository = CareerRepository(db),
                            prefsRepository = prefsRepository,
                            currentUserId = user.uid
                        )
                    }
                }
            )
            AuthenticatedManagerShell(
                viewModel = viewModel,
                themeMode = themeMode
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedManagerShell(
    viewModel: ManagerViewModel,
    themeMode: ThemeMode
) {
    val careersState by viewModel.careersState.collectAsStateWithLifecycle()
    val activeCareer by viewModel.activeCareer.collectAsStateWithLifecycle()
    val showClubCreator by viewModel.showClubCreator.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val liveMatch by viewModel.liveMatch.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var showClubSwitcher by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    val navItems = listOf(
        Triple("Panel", Icons.Default.Home, "nav_dashboard"),
        Triple("Plantilla", Icons.Default.Groups, "nav_squad"),
        Triple("Liga", Icons.Default.EmojiEvents, "nav_league"),
        Triple("Club", Icons.Default.AccountBalance, "nav_club"),
        Triple("Mercado", Icons.Default.ShoppingBag, "nav_market")
    )

    val careersList = (careersState as? UiState.Success)?.data.orEmpty()
    val mustCreateFirstClub = careersState is UiState.Success && careersList.isEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (!showClubCreator && !mustCreateFirstClub && activeCareer != null) {
                    val club = activeCareer!!
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ClubCrest(
                                    primaryHex = club.primaryColorHex,
                                    secondaryHex = club.secondaryColorHex,
                                    shape = club.crestShapeEnum(),
                                    icon = club.crestIconEnum(),
                                    shortName = club.clubShortName,
                                    size = 34.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = club.clubName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${club.leagueName} · J${club.currentMatchday.coerceAtMost(club.totalMatchdays)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showClubSwitcher = true },
                                modifier = Modifier.testTag("switch_club_button")
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "Cambiar o crear club")
                            }
                            IconButton(
                                onClick = {
                                    val next = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                    viewModel.setThemeMode(next)
                                },
                                modifier = Modifier.testTag("toggle_theme_button")
                            ) {
                                Icon(
                                    imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Cambiar tema"
                                )
                            }
                            IconButton(
                                onClick = { signOut(credentialManager, scope) },
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail && !showClubCreator && !mustCreateFirstClub && activeCareer != null) {
                    NavigationBar {
                        navItems.forEachIndexed { index, (label, icon, tag) ->
                            NavigationBarItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !showClubCreator && !mustCreateFirstClub && activeCareer != null) {
                    NavigationRail {
                        navItems.forEachIndexed { index, (label, icon, tag) ->
                            NavigationRailItem(
                                selected = currentTab == index,
                                onClick = { currentTab = index },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = careersState) {
                        UiState.Loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Cargando tus clubes…", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "No se pudo sincronizar con la nube",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Button(onClick = { signOut(credentialManager, scope) }) {
                                        Text("Cerrar sesión")
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            if (showClubCreator || mustCreateFirstClub) {
                                ClubCreatorScreen(
                                    canCancel = careersList.isNotEmpty(),
                                    isSaving = isSaving,
                                    onCancel = { viewModel.closeClubCreator() },
                                    onCreateClub = { name, short, city, stadium, pHex, sHex, shape, icon, country, div, preset ->
                                        viewModel.createClub(
                                            clubName = name,
                                            clubShortName = short,
                                            city = city,
                                            stadiumName = stadium,
                                            primaryColorHex = pHex,
                                            secondaryColorHex = sHex,
                                            crestShape = shape,
                                            crestIcon = icon,
                                            country = country,
                                            division = div,
                                            budgetPreset = preset
                                        )
                                        currentTab = 0
                                    }
                                )
                            } else if (activeCareer != null) {
                                val career = activeCareer!!
                                when (currentTab) {
                                    0 -> DashboardScreen(
                                        career = career,
                                        onPlayLiveMatch = { viewModel.startLiveMatch() },
                                        onQuickSimMatch = { viewModel.quickSimulateMatchday() },
                                        onAdvanceSeason = { viewModel.advanceToNextSeason() },
                                        onNavigateToTab = { tab -> currentTab = tab }
                                    )
                                    1 -> SquadTacticsScreen(
                                        career = career,
                                        onSwapPlayers = { s, b -> viewModel.swapLineupPlayers(s, b) },
                                        onSetFormation = { viewModel.setFormation(it) },
                                        onSetMentality = { viewModel.setMentality(it) },
                                        onSetPassingStyle = { viewModel.setPassingStyle(it) },
                                        onRestPlayer = { viewModel.restPlayer(it) },
                                        onRenewContract = { viewModel.renewContract(it) },
                                        onToggleForSale = { viewModel.toggleForSale(it) }
                                    )
                                    2 -> CompetitionScreen(
                                        career = career,
                                        onAdvanceSeason = { viewModel.advanceToNextSeason() }
                                    )
                                    3 -> ClubOfficeScreen(
                                        career = career,
                                        onSetTrainingFocus = { viewModel.setTrainingFocus(it) },
                                        onUpgradeFacility = { viewModel.upgradeFacility(it) },
                                        onPromoteYouth = { viewModel.promoteYouthPlayer() },
                                        onSelectSponsor = { viewModel.selectSponsor(it) }
                                    )
                                    else -> TransfersScreen(
                                        career = career,
                                        onSignPlayer = { viewModel.signMarketPlayer(it) },
                                        onSellPlayer = { viewModel.sellPlayer(it) },
                                        onScoutMarket = { viewModel.scoutMarket() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val currentLive = liveMatch
    val currentClub = activeCareer
    if (currentLive != null && currentClub != null) {
        LiveMatchDialog(
            career = currentClub,
            matchState = currentLive,
            onResumeHalftime = { viewModel.resumeAfterHalftime() },
            onSetSpeed = { viewModel.setLiveMatchSpeed(it) },
            onChangeMentality = { viewModel.changeLiveMentality(it) },
            onMakeSub = { s, b -> viewModel.makeLiveSubstitution(s, b) },
            onSimToEnd = { viewModel.simulateRemainingMatch() },
            onFinishAndSave = { viewModel.finishAndSaveLiveMatch() }
        )
    }

    if (showClubSwitcher) {
        ModalBottomSheet(onDismissRequest = { showClubSwitcher = false }) {
            ClubSwitcherSheetContent(
                careers = careersList,
                activeCareerId = activeCareer?.id,
                onSelectCareer = { id ->
                    viewModel.selectCareer(id)
                    showClubSwitcher = false
                },
                onDeleteCareer = { id ->
                    viewModel.deleteCareer(id)
                },
                onCreateNew = {
                    showClubSwitcher = false
                    viewModel.openClubCreator()
                }
            )
        }
    }
}

@Composable
private fun ClubSwitcherSheetContent(
    careers: List<CareerSave>,
    activeCareerId: String?,
    onSelectCareer: (String) -> Unit,
    onDeleteCareer: (String) -> Unit,
    onCreateNew: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Tus Clubes", style = MaterialTheme.typography.titleLarge)
        careers.forEach { club ->
            val selected = club.id == activeCareerId
            Card(
                onClick = { onSelectCareer(club.id) },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClubCrest(
                        primaryHex = club.primaryColorHex,
                        secondaryHex = club.secondaryColorHex,
                        shape = club.crestShapeEnum(),
                        icon = club.crestIconEnum(),
                        shortName = club.clubShortName,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(club.clubName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${club.leagueName} · Temp. ${club.seasonNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteCareer(club.id) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar club",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        Button(
            onClick = onCreateNew,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_new_club_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Crear Nuevo Club en Otra Liga")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
