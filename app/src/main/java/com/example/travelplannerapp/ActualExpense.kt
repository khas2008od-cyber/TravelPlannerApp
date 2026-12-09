package com.example.travelplannerapp

data class ActualExpense(
    val id: Int = 0,
    val tripId: Int,
    val routePointId: Int? = null,
    val title: String,
    val category: BudgetCategory,
    val amount: Double,
    val date: String,
    val notes: String = ""
)

fun List<ActualExpense>.actualTotal(): Double {
    return sumOf { it.amount }
}

fun List<ActualExpense>.actualByCategory(): Map<BudgetCategory, Double> {
    return BudgetCategory.entries.associateWith { category ->
        filter { it.category == category }
            .sumOf { it.amount }
    }
}

fun List<ActualExpense>.actualByDay(): Map<String, Double> {
    return groupBy { it.date }
        .mapValues { (_, expenses) ->
            expenses.sumOf { it.amount }
        }
        .toSortedMap()
}

data class CategoryBudgetComparison(
    val category: BudgetCategory,
    val planned: Double,
    val actual: Double
) {
    val difference: Double
        get() = actual - planned

    val isOverspent: Boolean
        get() = difference > 0.0
}

fun compareBudgetByCategory(
    routePoints: List<RoutePoint>,
    expenses: List<ActualExpense>
): List<CategoryBudgetComparison> {

    val planned = routePoints.plannedByCategory()
    val actual = expenses.actualByCategory()

    return BudgetCategory.entries.map { category ->
        CategoryBudgetComparison(
            category = category,
            planned = planned[category] ?: 0.0,
            actual = actual[category] ?: 0.0
        )
    }
}