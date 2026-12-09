package com.example.travelplannerapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelplannerapp.domain.ActualExpenseRepository
import com.example.travelplannerapp.domain.RoutePointRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ExpenseUiState(
    val expenses: List<ActualExpense> = emptyList(),
    val routePoints: List<RoutePoint> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val actualTotal: Double
        get() = expenses.actualTotal()

    val plannedTotal: Double
        get() = routePoints.plannedTotal()

    val actualByCategory: Map<BudgetCategory, Double>
        get() = expenses.actualByCategory()

    val plannedByCategory: Map<BudgetCategory, Double>
        get() = routePoints.plannedByCategory()

    val comparisons: List<CategoryBudgetComparison>
        get() = compareBudgetByCategory(
            routePoints = routePoints,
            expenses = expenses
        )

    val overspentCategories: List<CategoryBudgetComparison>
        get() = comparisons.filter { it.isOverspent }

    val actualByDay: Map<String, Double>
        get() = expenses.actualByDay()

    val plannedByDay: Map<String, Double>
        get() = routePoints.plannedByDay()

    fun remainingBudget(totalBudget: Double): Double {
        return totalBudget - actualTotal
    }

    fun remainingPlannedBudget(totalBudget: Double): Double {
        return totalBudget - plannedTotal
    }

    fun isOverallBudgetExceeded(totalBudget: Double): Boolean {
        return actualTotal > totalBudget
    }
}

class ExpenseViewModel(
    private val expenseRepository: ActualExpenseRepository,
    private val routeRepository: RoutePointRepository,
    private val tripId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())

    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            try {
                combine(
                    expenseRepository.observeExpenses(tripId),
                    routeRepository.observePoints(tripId)
                ) { expenses, routePoints ->
                    expenses to routePoints
                }.collect { (expenses, routePoints) ->

                    _uiState.update { current ->
                        current.copy(
                            expenses = expenses,
                            routePoints = routePoints,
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
                        errorMessage = "Не вдалося завантажити витрати"
                    )
                }
            }
        }
    }

    fun addExpense(
        title: String,
        category: BudgetCategory,
        amount: Double,
        date: String,
        routePointId: Int? = null,
        notes: String = "",
        onSuccess: () -> Unit = {}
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
                validateInput(
                    title = title,
                    amount = amount,
                    date = date
                )

                val expense = ActualExpense(
                    id = 0,
                    tripId = tripId,
                    routePointId = routePointId,
                    title = title.trim(),
                    category = category,
                    amount = amount,
                    date = date,
                    notes = notes.trim()
                )

                expenseRepository.addExpense(expense)

                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Не вдалося додати витрату"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun updateExpense(
        expense: ActualExpense,
        onSuccess: () -> Unit = {}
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
                require(expense.tripId == tripId) {
                    "Витрата належить іншій подорожі"
                }

                validateInput(
                    title = expense.title,
                    amount = expense.amount,
                    date = expense.date
                )

                expenseRepository.updateExpense(expense)

                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Не вдалося оновити витрату"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun deleteExpense(
        expenseId: Int,
        onSuccess: () -> Unit = {}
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
                val expense = _uiState.value.expenses
                    .firstOrNull { it.id == expenseId }

                requireNotNull(expense) {
                    "Витрату не знайдено в цій подорожі"
                }

                expenseRepository.deleteExpense(expenseId)

                onSuccess()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message
                            ?: "Не вдалося видалити витрату"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun getExpenseById(id: Int): ActualExpense? {
        return _uiState.value.expenses.firstOrNull {
            it.id == id
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(errorMessage = null)
        }
    }

    private fun validateInput(
        title: String,
        amount: Double,
        date: String
    ) {
        require(title.isNotBlank()) {
            "Вкажіть назву витрати"
        }

        require(amount.isFinite() && amount > 0.0) {
            "Сума витрати має бути більшою за нуль"
        }

        require(date.isNotBlank()) {
            "Оберіть дату витрати"
        }

        try {
            LocalDate.parse(date)
        } catch (e: Exception) {
            throw IllegalArgumentException(
                "Некоректна дата витрати"
            )
        }
    }
}