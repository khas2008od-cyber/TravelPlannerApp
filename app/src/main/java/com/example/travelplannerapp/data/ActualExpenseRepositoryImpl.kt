package com.example.travelplannerapp.data

import com.example.travelplannerapp.ActualExpense
import com.example.travelplannerapp.BudgetCategory
import com.example.travelplannerapp.domain.ActualExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActualExpenseRepositoryImpl(
    private val expenseDao: ExpenseDao,
    private val tripDao: TripDao,
    private val routePointDao: RoutePointDao
) : ActualExpenseRepository {

    override fun observeExpenses(
        tripId: Int
    ): Flow<List<ActualExpense>> {
        return expenseDao.observeByTrip(tripId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getExpenses(
        tripId: Int
    ): List<ActualExpense> {
        return expenseDao.getByTrip(tripId).map {
            it.toDomain()
        }
    }

    override suspend fun getExpenseById(
        id: Int
    ): ActualExpense? {
        return expenseDao.getById(id)?.toDomain()
    }

    override suspend fun addExpense(
        expense: ActualExpense
    ): Long {
        validateExpense(expense)

        require(expense.id == 0) {
            "Нова витрата не повинна мати ID"
        }

        return expenseDao.insert(expense.toEntity())
    }

    override suspend fun updateExpense(
        expense: ActualExpense
    ) {
        require(expense.id > 0) {
            "Некоректний ID витрати"
        }

        validateExpense(expense)

        val existing = expenseDao.getById(expense.id)
            ?: throw IllegalArgumentException(
                "Витрату не знайдено"
            )

        require(existing.tripId == expense.tripId) {
            "Не можна перенести витрату до іншої подорожі"
        }

        expenseDao.update(expense.toEntity())
    }

    override suspend fun deleteExpense(id: Int) {
        require(id > 0) {
            "Некоректний ID витрати"
        }

        val existing = expenseDao.getById(id)
            ?: throw IllegalArgumentException(
                "Витрату не знайдено"
            )

        expenseDao.delete(existing.id)
    }

    override fun observeActualTotal(
        tripId: Int
    ): Flow<Double> {
        return expenseDao.observeActualTotal(tripId)
    }

    override fun observeByCategory(
        tripId: Int,
        category: BudgetCategory
    ): Flow<List<ActualExpense>> {
        return expenseDao.observeByCategory(
            tripId,
            category.name
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeCategoryTotal(
        tripId: Int,
        category: BudgetCategory
    ): Flow<Double> {
        return expenseDao.observeCategoryTotal(
            tripId,
            category.name
        )
    }

    override fun observeByRoutePoint(
        routePointId: Int
    ): Flow<List<ActualExpense>> {
        return expenseDao.observeByRoutePoint(
            routePointId
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeExpenseCount(
        tripId: Int
    ): Flow<Int> {
        return expenseDao.observeExpenseCount(tripId)
    }

    private suspend fun validateExpense(
        expense: ActualExpense
    ) {
        require(expense.tripId > 0) {
            "Некоректний ID подорожі"
        }

        require(expense.title.isNotBlank()) {
            "Вкажіть назву витрати"
        }

        require(
            expense.amount.isFinite() &&
                    expense.amount > 0.0
        ) {
            "Сума витрати має бути більшою за нуль"
        }

        val trip = tripDao.getById(expense.tripId)
            ?: throw IllegalArgumentException(
                "Подорож не знайдена"
            )

        require(trip.source == "USER") {
            "Витрати можна додавати лише до власних подорожей"
        }

        if (expense.routePointId != null) {
            val point = routePointDao.getById(
                expense.routePointId
            ) ?: throw IllegalArgumentException(
                "Точку маршруту не знайдено"
            )

            require(point.tripId == expense.tripId) {
                "Точка маршруту належить іншій подорожі"
            }
        }
    }
}