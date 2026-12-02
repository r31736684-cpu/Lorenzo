package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.engine.CareerEngine
import com.example.data.model.BudgetPreset
import com.example.data.model.CareerPlayer
import com.example.data.model.CareerSave
import com.example.data.model.CountryCatalog
import com.example.data.model.CrestIcon
import com.example.data.model.CrestShape
import com.example.data.model.FacilityType
import com.example.data.model.LeagueDivisionTemplate
import com.example.data.model.LiveMatchState
import com.example.data.model.PassingStyle
import com.example.data.model.SponsorOffer
import com.example.data.model.TacticalMentality
import com.example.data.model.TrainingFocus
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CareerRepository
import com.example.ui.theme.ThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class ManagerViewModel(
    private val repository: CareerRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val currentUserId: String
) : ViewModel() {

    val careersState: StateFlow<UiState<List<CareerSave>>> = repository.observeCareers(currentUserId)
        .map<List<CareerSave>, UiState<List<CareerSave>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing careers", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Error al cargar tus clubes"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _selectedCareerId = MutableStateFlow<String?>(null)

    val activeCareer: StateFlow<CareerSave?> = combine(
        careersState,
        _selectedCareerId,
        prefsRepository.activeCareerId
    ) { state, selectedId, storedId ->
        val list = (state as? UiState.Success)?.data.orEmpty()
        if (list.isEmpty()) null
        else list.firstOrNull { it.id == selectedId }
            ?: list.firstOrNull { it.id == storedId }
            ?: list.first()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )

    private val _showClubCreator = MutableStateFlow(false)
    val showClubCreator: StateFlow<Boolean> = _showClubCreator.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _liveMatch = MutableStateFlow<LiveMatchState?>(null)
    val liveMatch: StateFlow<LiveMatchState?> = _liveMatch.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var matchTickerJob: Job? = null

    fun openClubCreator() {
        _showClubCreator.value = true
    }

    fun closeClubCreator() {
        _showClubCreator.value = false
    }

    fun selectCareer(careerId: String) {
        _selectedCareerId.value = careerId
        _showClubCreator.value = false
        viewModelScope.launch {
            prefsRepository.setActiveCareerId(careerId)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun createClub(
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
    ) {
        val cleanName = clubName.trim()
        val cleanShort = clubShortName.trim().uppercase().take(4)
        val cleanCity = city.trim()
        val cleanStadium = stadiumName.trim()

        if (cleanName.length < 2 || cleanShort.length < 2 || cleanCity.length < 2 || cleanStadium.length < 2) {
            _snackbarMessage.value = "Completa nombre, siglas, ciudad y estadio (mín. 2 caracteres)."
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            val newCareer = CareerEngine.createNewCareer(
                userId = currentUserId,
                clubName = cleanName,
                clubShortName = cleanShort,
                city = cleanCity,
                stadiumName = cleanStadium,
                primaryColorHex = primaryColorHex,
                secondaryColorHex = secondaryColorHex,
                crestShape = crestShape,
                crestIcon = crestIcon,
                country = country,
                division = division,
                budgetPreset = budgetPreset
            )
            repository.createCareer(newCareer)
                .onSuccess { newId ->
                    _selectedCareerId.value = newId
                    prefsRepository.setActiveCareerId(newId)
                    _showClubCreator.value = false
                    _snackbarMessage.value = "¡Bienvenido a ${newCareer.clubName}!"
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "No se pudo crear el club"
                }
            _isSaving.value = false
        }
    }

    fun deleteCareer(careerId: String) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.deleteCareer(careerId)
                .onSuccess {
                    if (_selectedCareerId.value == careerId) {
                        _selectedCareerId.value = null
                    }
                    _snackbarMessage.value = "Club eliminado"
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Error al eliminar el club"
                }
            _isSaving.value = false
        }
    }

    fun swapLineupPlayers(starterId: String, benchId: String) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(CareerEngine.swapLineupPlayers(career, starterId, benchId), "Alineación actualizada")
    }

    fun setFormation(formation: String) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(career.copy(formation = formation), "Formación $formation activada")
    }

    fun setMentality(mentality: TacticalMentality) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(career.copy(mentality = mentality.name), "Mentalidad: ${mentality.labelEs}")
    }

    fun setPassingStyle(passing: PassingStyle) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(career.copy(passingStyle = passing.name))
    }

    fun setTrainingFocus(focus: TrainingFocus) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(
            career.copy(trainingFocus = focus.name).let { it.copy(alerts = CareerEngine.recomputeAlerts(it)) },
            "Entrenamiento: ${focus.labelEs}"
        )
    }

    fun restPlayer(playerId: String) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(CareerEngine.restPlayer(career, playerId), "Sesión de recuperación aplicada")
    }

    fun renewContract(playerId: String) {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.renewContract(career, playerId)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "Contrato renovado por 3 años")
        }
    }

    fun toggleForSale(playerId: String) {
        val career = activeCareer.value ?: return
        val updatedSquad = career.squad.map { p ->
            if (p.playerId == playerId) p.copy(forSale = !p.forSale) else p
        }
        persistCareerUpdate(career.copy(squad = updatedSquad))
    }

    fun signMarketPlayer(player: CareerPlayer) {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.signMarketPlayer(career, player)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "¡Fichaje completado: ${player.name}!")
        }
    }

    fun sellPlayer(playerId: String) {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.sellPlayer(career, playerId)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "Traspaso cerrado con éxito")
        }
    }

    fun scoutMarket() {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.scoutMarket(career)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "Ojeadores enviaron nuevos informes")
        }
    }

    fun upgradeFacility(type: FacilityType) {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.upgradeFacility(career, type)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "${type.labelEs} mejorado")
        }
    }

    fun promoteYouthPlayer() {
        val career = activeCareer.value ?: return
        val (updated, error) = CareerEngine.promoteYouthPlayer(career)
        if (error != null) {
            _snackbarMessage.value = error
        } else {
            persistCareerUpdate(updated, "¡Canterano ascendido al primer equipo!")
        }
    }

    fun selectSponsor(offer: SponsorOffer) {
        val career = activeCareer.value ?: return
        persistCareerUpdate(CareerEngine.selectSponsor(career, offer), "Patrocinio firmado con ${offer.name}")
    }

    // --- Live Matchday Engine ---
    fun startLiveMatch() {
        val career = activeCareer.value ?: return
        val initial = CareerEngine.startLiveMatch(career)
        if (initial == null) {
            _snackbarMessage.value = "No hay partido pendiente en esta jornada"
            return
        }
        _liveMatch.value = initial
        startTickerLoop()
    }

    fun quickSimulateMatchday() {
        val career = activeCareer.value ?: return
        var state = CareerEngine.startLiveMatch(career) ?: return
        while (!state.finished) {
            state = CareerEngine.advanceLiveMatchStep(state.copy(pausedAtHalftime = false), career, minutesToAdvance = 5)
        }
        val finalized = CareerEngine.finalizeMatchday(career, state)
        persistCareerUpdate(finalized, finalized.lastMatchSummary)
    }

    fun resumeAfterHalftime() {
        val current = _liveMatch.value ?: return
        _liveMatch.value = current.copy(pausedAtHalftime = false)
        startTickerLoop()
    }

    fun setLiveMatchSpeed(multiplier: Int) {
        val current = _liveMatch.value ?: return
        _liveMatch.value = current.copy(speedMultiplier = multiplier)
    }

    fun changeLiveMentality(mentality: TacticalMentality) {
        val current = _liveMatch.value ?: return
        _liveMatch.value = current.copy(mentality = mentality)
    }

    fun simulateRemainingMatch() {
        matchTickerJob?.cancel()
        val career = activeCareer.value ?: return
        var state = _liveMatch.value ?: return
        while (!state.finished) {
            state = CareerEngine.advanceLiveMatchStep(state.copy(pausedAtHalftime = false), career, minutesToAdvance = 5)
        }
        _liveMatch.value = state
    }

    fun makeLiveSubstitution(starterId: String, benchId: String) {
        val career = activeCareer.value ?: return
        val state = _liveMatch.value ?: return
        if (state.substitutionsUsed >= 5) {
            _snackbarMessage.value = "Límite de 5 cambios alcanzado"
            return
        }
        val starter = career.squad.firstOrNull { it.playerId == starterId } ?: return
        val bench = career.squad.firstOrNull { it.playerId == benchId } ?: return
        val updatedCareer = CareerEngine.swapLineupPlayers(career, starterId, benchId)
        persistCareerUpdate(updatedCareer)

        val newEnergies = state.liveEnergies.toMutableMap()
        newEnergies.remove(starterId)
        newEnergies[benchId] = bench.energy
        val subEvent = com.example.data.model.LiveMatchEvent(
            minute = state.minute.coerceAtLeast(1),
            text = "Cambio en ${career.clubShortName}: entra ${bench.name} por ${starter.name}.",
            userTeamEvent = true
        )
        _liveMatch.value = state.copy(
            liveEnergies = newEnergies,
            substitutionsUsed = state.substitutionsUsed + 1,
            events = (listOf(subEvent) + state.events).take(25)
        )
    }

    fun finishAndSaveLiveMatch() {
        matchTickerJob?.cancel()
        val career = activeCareer.value ?: return
        val matchState = _liveMatch.value ?: return
        val finalized = CareerEngine.finalizeMatchday(career, matchState)
        _liveMatch.value = null
        persistCareerUpdate(finalized, finalized.lastMatchSummary)
    }

    fun dismissLiveMatch() {
        matchTickerJob?.cancel()
        _liveMatch.value = null
    }

    fun advanceToNextSeason() {
        val career = activeCareer.value ?: return
        if (!career.isSeasonFinished()) return
        val nextCareer = CareerEngine.advanceToNextSeason(career)
        persistCareerUpdate(nextCareer, "¡Temporada ${nextCareer.seasonNumber} iniciada en ${nextCareer.leagueName}!")
    }

    private fun startTickerLoop() {
        matchTickerJob?.cancel()
        matchTickerJob = viewModelScope.launch {
            while (true) {
                val state = _liveMatch.value ?: break
                if (state.finished || state.pausedAtHalftime) break
                val career = activeCareer.value ?: break
                val delayMs = if (state.speedMultiplier >= 3) 220L else 600L
                delay(delayMs)
                val latest = _liveMatch.value ?: break
                if (latest.finished || latest.pausedAtHalftime) break
                _liveMatch.value = CareerEngine.advanceLiveMatchStep(latest, career, minutesToAdvance = 3)
            }
        }
    }

    private fun persistCareerUpdate(updated: CareerSave, toastMessage: String? = null) {
        viewModelScope.launch {
            _isSaving.value = true
            repository.updateCareer(updated)
                .onSuccess {
                    if (toastMessage != null) {
                        _snackbarMessage.value = toastMessage
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Error al guardar cambios"
                }
            _isSaving.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        matchTickerJob?.cancel()
    }

    private companion object {
        const val TAG = "ManagerViewModel"
    }
}
