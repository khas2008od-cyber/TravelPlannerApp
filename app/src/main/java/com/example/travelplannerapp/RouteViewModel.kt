package com.example.travelplannerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplannerapp.domain.RoutePointRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RouteUiState(
    val points: List<RoutePoint> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val plannedTotal: Double
        get() = points.plannedTotal()

    val plannedByCategory: Map<BudgetCategory, Double>
        get() = points.plannedByCategory()

    val plannedByDay: Map<String, Double>
        get() = points.plannedByDay()

    val pointsByDay: Map<String, List<RoutePoint>>
        get() = points
            .groupBy { it.date }
            .toSortedMap()
}

class RouteViewModel(
    private val repository: RoutePointRepository,
    private val tripId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(RouteUiState())

    val uiState: StateFlow<RouteUiState> = _uiState.asStateFlow()

    init {
        observePoints()
    }

    private fun observePoints() {
        viewModelScope.launch {
            try {
                repository.observePoints(tripId).collect { points ->
                    _uiState.update {
                        it.copy(
                            points = points,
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
                            ?: "Не вдалося завантажити маршрут"
                    )
                }
            }
        }
    }

    fun addPoint(
        title: String,
        country: String,
        city: String,
        date: String,
        time: String,
        pointType: RoutePointType,
        category: BudgetCategory,
        estimatedCost: Double,
        notes: String = "",
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося додати точку",
            onSuccess = onSuccess
        ) {
            validatePoint(
                title = title,
                date = date,
                estimatedCost = estimatedCost
            )

            val existing = repository.getPoints(tripId)

            val nextOrder = (
                    existing
                        .filter { it.date == date }
                        .maxOfOrNull { it.sortOrder } ?: -1
                    ) + 1

            repository.addPoint(
                RoutePoint(
                    tripId = tripId,
                    title = title.trim(),
                    country = country.trim(),
                    city = city.trim(),
                    date = date,
                    time = time,
                    pointType = pointType,
                    category = category,
                    estimatedCost = estimatedCost,
                    sortOrder = nextOrder,
                    notes = notes.trim()
                )
            )
        }
    }

    fun updatePoint(
        point: RoutePoint,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося оновити точку",
            onSuccess = onSuccess
        ) {
            require(point.tripId == tripId) {
                "Точка належить іншій подорожі"
            }

            validatePoint(
                title = point.title,
                date = point.date,
                estimatedCost = point.estimatedCost
            )

            val existing = repository.getPoints(tripId)
                .firstOrNull { it.id == point.id }
                ?: throw IllegalArgumentException(
                    "Точку маршруту не знайдено"
                )

            val updated = if (existing.date != point.date) {
                val points = repository.getPoints(tripId)

                val nextOrder = (
                        points
                            .filter { it.date == point.date }
                            .maxOfOrNull { it.sortOrder } ?: -1
                        ) + 1

                point.copy(sortOrder = nextOrder)
            } else {
                point
            }

            repository.updatePoint(updated)
        }
    }

    fun deletePoint(
        pointId: Int,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося видалити точку",
            onSuccess = onSuccess
        ) {
            val point = repository.getPoints(tripId)
                .firstOrNull { it.id == pointId }

            requireNotNull(point) {
                "Точку маршруту не знайдено"
            }

            repository.deletePoint(pointId)
        }
    }

    fun movePointUp(
        pointId: Int,
        onSuccess: () -> Unit = {}
    ) {
        movePoint(
            pointId = pointId,
            direction = -1,
            onSuccess = onSuccess
        )
    }

    fun movePointDown(
        pointId: Int,
        onSuccess: () -> Unit = {}
    ) {
        movePoint(
            pointId = pointId,
            direction = 1,
            onSuccess = onSuccess
        )
    }

    private fun movePoint(
        pointId: Int,
        direction: Int,
        onSuccess: () -> Unit
    ) {
        executeAction(
            defaultError = "Не вдалося змінити порядок",
            onSuccess = onSuccess
        ) {
            val allPoints = repository.getPoints(tripId)

            val selected = allPoints.firstOrNull {
                it.id == pointId
            } ?: throw IllegalArgumentException(
                "Точку маршруту не знайдено"
            )

            val dayPoints = allPoints
                .filter { it.date == selected.date }
                .sortedWith(
                    compareBy<RoutePoint> { it.sortOrder }
                        .thenBy { it.time }
                        .thenBy { it.id }
                )

            val currentIndex = dayPoints.indexOfFirst {
                it.id == pointId
            }

            val targetIndex = currentIndex + direction

            require(
                targetIndex in dayPoints.indices
            ) {
                "Точку вже розташовано на краю списку"
            }

            val reordered = dayPoints.toMutableList()

            val moved = reordered.removeAt(currentIndex)

            reordered.add(targetIndex, moved)

            reordered.forEachIndexed { index, point ->
                repository.updatePoint(
                    point.copy(sortOrder = index)
                )
            }
        }
    }

    fun movePointToDate(
        pointId: Int,
        newDate: String,
        newPosition: Int = Int.MAX_VALUE,
        onSuccess: () -> Unit = {}
    ) {
        executeAction(
            defaultError = "Не вдалося перенести точку",
            onSuccess = onSuccess
        ) {
            LocalDate.parse(newDate)

            val allPoints = repository.getPoints(tripId)

            val selected = allPoints.firstOrNull {
                it.id == pointId
            } ?: throw IllegalArgumentException(
                "Точку маршруту не знайдено"
            )

            val destination = allPoints
                .filter {
                    it.date == newDate && it.id != pointId
                }
                .sortedWith(
                    compareBy<RoutePoint> { it.sortOrder }
                        .thenBy { it.time }
                        .thenBy { it.id }
                )
                .toMutableList()

            val position = newPosition.coerceIn(
                0,
                destination.size
            )

            destination.add(
                position,
                selected.copy(date = newDate)
            )

            destination.forEachIndexed { index, point ->
                repository.updatePoint(
                    point.copy(sortOrder = index)
                )
            }

            if (selected.date != newDate) {
                val source = allPoints
                    .filter {
                        it.date == selected.date &&
                                it.id != pointId
                    }
                    .sortedWith(
                        compareBy<RoutePoint> { it.sortOrder }
                            .thenBy { it.time }
                            .thenBy { it.id }
                    )

                source.forEachIndexed { index, point ->
                    repository.updatePoint(
                        point.copy(sortOrder = index)
                    )
                }
            }
        }
    }

    fun getPointById(pointId: Int): RoutePoint? {
        return _uiState.value.points.firstOrNull {
            it.id == pointId
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    private fun validatePoint(
        title: String,
        date: String,
        estimatedCost: Double
    ) {
        require(title.isNotBlank()) {
            "Вкажіть назву точки маршруту"
        }

        require(estimatedCost.isFinite() && estimatedCost >= 0.0) {
            "Запланована сума не може бути від'ємною"
        }

        try {
            LocalDate.parse(date)
        } catch (e: Exception) {
            throw IllegalArgumentException(
                "Некоректна дата точки маршруту"
            )
        }
    }

    private fun executeAction(
        defaultError: String,
        onSuccess: () -> Unit = {},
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