package com.example.travelplannerapp.domain

import com.example.travelplannerapp.ActualExpense
import com.example.travelplannerapp.BudgetCategory
import kotlinx.coroutines.flow.Flow

interface ActualExpenseRepository {

    // Усі фактичні витрати конкретної подорожі
    fun observeExpenses(
        tripId: Int
    ): Flow<List<ActualExpense>>

    // Одноразове отримання витрат
    suspend fun getExpenses(
        tripId: Int
    ): List<ActualExpense>

    // Отримання окремої витрати
    suspend fun getExpenseById(
        id: Int
    ): ActualExpense?

    // Додавання нової витрати
    suspend fun addExpense(
        expense: ActualExpense
    ): Long

    // Редагування витрати
    suspend fun updateExpense(
        expense: ActualExpense
    )

    // Видалення витрати
    suspend fun deleteExpense(
        id: Int
    )

    // Загальна сума фактичних витрат
    fun observeActualTotal(
        tripId: Int
    ): Flow<Double>

    // Витрати за категорією
    fun observeByCategory(
        tripId: Int,
        category: BudgetCategory
    ): Flow<List<ActualExpense>>

    // Загальна сума за категорією
    fun observeCategoryTotal(
        tripId: Int,
        category: BudgetCategory
    ): Flow<Double>

    // Витрати, пов'язані з точкою маршруту
    fun observeByRoutePoint(
        routePointId: Int
    ): Flow<List<ActualExpense>>

    // Кількість записаних витрат
    fun observeExpenseCount(
        tripId: Int
    ): Flow<Int>
}