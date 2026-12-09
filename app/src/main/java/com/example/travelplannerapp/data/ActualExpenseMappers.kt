package com.example.travelplannerapp.data

import com.example.travelplannerapp.ActualExpense
import com.example.travelplannerapp.BudgetCategory

fun ExpenseEntity.toDomain(): ActualExpense {

    val expenseCategory = BudgetCategory.entries
        .firstOrNull { it.name == category }
        ?: BudgetCategory.EXCURSIONS

    return ActualExpense(
        id = id,
        tripId = tripId,
        routePointId = routePointId,
        title = title,
        category = expenseCategory,
        amount = amount,
        date = date,
        notes = notes
    )
}

fun ActualExpense.toEntity(): ExpenseEntity {

    return ExpenseEntity(
        id = id,
        tripId = tripId,
        routePointId = routePointId,
        title = title.trim(),
        category = category.name,
        amount = amount,
        date = date,
        notes = notes.trim()
    )
}