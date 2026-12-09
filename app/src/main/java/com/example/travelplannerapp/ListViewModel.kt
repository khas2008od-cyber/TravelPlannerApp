package com.example.travelplannerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplannerapp.domain.TripRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ListUiState(
    val items: List<Trip> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isSaving: Boolean = false
) {
    val userTrips: List<Trip>
        get() = items.filter {
            it.source == "USER"
        }

    val suggestedTrips: List<Trip>
        get() = items.filter {
            it.source == "SUGGESTED"
        }

    val completedTrips: List<Trip>
        get() = userTrips.filter {
            it.status == TripStatus.COMPLETED
        }

    val activeTrips: List<Trip>
        get() = userTrips.filter {
            it.status == TripStatus.IN_PROGRESS
        }
}

class ListViewModel(
    private val repository: TripRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListUiState())

    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    init {
        observeTrips()
        refreshTrips()
    }

    private fun observeTrips() {
        viewModelScope.launch {
            try {
                repository.observeTrips().collect { trips ->
                    _uiState.update {
                        it.copy(
                            items = trips,
                            isLoading = false
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                            ?: "Не вдалося завантажити подорожі"
                    )
                }
            }
        }
    }

    fun refreshTrips() {
        viewModelScope.launch {
            try {
                repository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (_uiState.value.items.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            errorMessage =
                                "Не вдалося оновити рекомендації"
                        )
                    }
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update {
            it.copy(query = query)
        }
    }

    fun getTripById(id: Int): Trip? {
        return _uiState.value.items.firstOrNull {
            it.id == id
        }
    }

    fun createTrip(
        name: String,
        country: String,
        city: String,
        startDate: String,
        endDate: String,
        currency: String,
        budget: Double,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося створити подорож",
            onSuccess = onSuccess
        ) {
            validateTrip(
                name,
                country,
                city,
                startDate,
                endDate,
                currency,
                budget
            )

            repository.createTrip(
                Trip(
                    id = 0,
                    name = name.trim(),
                    destination = Destination(
                        country = country.trim(),
                        city = city.trim()
                    ),
                    budget = budget,
                    status = TripStatus.PLANNED,
                    expenses = emptyList(),
                    startDate = startDate,
                    endDate = endDate,
                    currency = currency.uppercase(),
                    source = "USER"
                )
            )
        }
    }

    fun updateTrip(
        trip: Trip,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося оновити подорож",
            onSuccess = onSuccess
        ) {
            requireUserTrip(trip.id)

            validateTrip(
                name = trip.name,
                country = trip.destination.country,
                city = trip.destination.city,
                startDate = trip.startDate,
                endDate = trip.endDate,
                currency = trip.currency,
                budget = trip.budget
            )

            repository.updateTrip(
                trip.copy(
                    name = trip.name.trim(),
                    source = "USER"
                )
            )
        }
    }

    fun deleteTrip(
        id: Int,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося видалити подорож",
            onSuccess = onSuccess
        ) {
            requireUserTrip(id)

            repository.deleteTrip(id)
        }
    }

    fun startTrip(
        tripId: Int,
        onSuccess: () -> Unit = {}
    ) {
        changeTripStatus(
            tripId = tripId,
            newStatus = TripStatus.IN_PROGRESS,
            onSuccess = onSuccess
        )
    }

    fun completeTrip(
        tripId: Int,
        onSuccess: () -> Unit = {}
    ) {
        changeTripStatus(
            tripId = tripId,
            newStatus = TripStatus.COMPLETED,
            onSuccess = onSuccess
        )
    }

    fun reopenTrip(
        tripId: Int,
        onSuccess: () -> Unit = {}
    ) {
        changeTripStatus(
            tripId = tripId,
            newStatus = TripStatus.PLANNED,
            onSuccess = onSuccess
        )
    }

    fun changeTripStatus(
        tripId: Int,
        newStatus: TripStatus,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError =
                "Не вдалося змінити статус подорожі",
            onSuccess = onSuccess
        ) {
            val trip = requireUserTrip(tripId)

            repository.updateTrip(
                trip.copy(
                    status = newStatus
                )
            )
        }
    }

    fun getTripTemplate(tripId: Int): Trip? {
        return getTripById(tripId)?.copy(
            id = 0,
            status = TripStatus.PLANNED,
            expenses = emptyList(),
            startDate = "",
            endDate = "",
            source = "USER"
        )
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    private suspend fun requireUserTrip(
        tripId: Int
    ): Trip {
        val trip = repository.getTrips()
            .firstOrNull { it.id == tripId }
            ?: throw IllegalArgumentException(
                "Подорож не знайдено"
            )

        require(trip.source == "USER") {
            "Можна змінювати лише власні подорожі"
        }

        return trip
    }

    private fun validateTrip(
        name: String,
        country: String,
        city: String,
        startDate: String,
        endDate: String,
        currency: String,
        budget: Double
    ) {
        require(name.isNotBlank()) {
            "Вкажіть назву подорожі"
        }

        require(country.isNotBlank()) {
            "Вкажіть країну"
        }

        require(city.isNotBlank()) {
            "Вкажіть місто"
        }

        require(currency.isNotBlank()) {
            "Оберіть валюту"
        }

        require(budget.isFinite() && budget > 0.0) {
            "Бюджет має бути більшим за нуль"
        }

        val start = runCatching {
            LocalDate.parse(startDate)
        }.getOrElse {
            throw IllegalArgumentException(
                "Некоректна дата початку"
            )
        }

        val end = runCatching {
            LocalDate.parse(endDate)
        }.getOrElse {
            throw IllegalArgumentException(
                "Некоректна дата завершення"
            )
        }

        require(!end.isBefore(start)) {
            "Дата завершення не може бути раніше початку"
        }
    }

    private fun executeAction(
        defaultError: String,
        onSuccess: () -> Unit,
        action: suspend () -> Unit
    ) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null
                )
            }

            try {
                action()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message ?: defaultError
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }
}