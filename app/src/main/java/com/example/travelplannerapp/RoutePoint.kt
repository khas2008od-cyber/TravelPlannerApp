package com.example.travelplannerapp

enum class RoutePointType {
    CITY,
    ATTRACTION,
    ACCOMMODATION,
    TRANSFER
}

enum class BudgetCategory {
    TRANSPORT,
    ACCOMMODATION,
    FOOD,
    EXCURSIONS
}

data class RoutePoint(
    val id: Int = 0,
    val tripId: Int,
    val title: String,
    val country: String,
    val city: String,
    val date: String,
    val time: String,
    val pointType: RoutePointType,
    val category: BudgetCategory,
    val estimatedCost: Double,
    val sortOrder: Int = 0,
    val notes: String = ""
)

fun RoutePointType.label(): String {
    return when (this) {
        RoutePointType.CITY -> "Місто"
        RoutePointType.ATTRACTION -> "Пам'ятка"
        RoutePointType.ACCOMMODATION -> "Проживання"
        RoutePointType.TRANSFER -> "Переїзд"
    }
}

fun BudgetCategory.label(): String {
    return when (this) {
        BudgetCategory.TRANSPORT -> "Транспорт"
        BudgetCategory.ACCOMMODATION -> "Проживання"
        BudgetCategory.FOOD -> "Харчування"
        BudgetCategory.EXCURSIONS -> "Екскурсії"
    }
}

fun List<RoutePoint>.plannedTotal(): Double {
    return sumOf { it.estimatedCost }
}

fun List<RoutePoint>.plannedByCategory(): Map<BudgetCategory, Double> {
    return BudgetCategory.entries.associateWith { category ->
        filter { it.category == category }
            .sumOf { it.estimatedCost }
    }
}

fun List<RoutePoint>.plannedByDay(): Map<String, Double> {
    return groupBy { it.date }
        .mapValues { (_, points) ->
            points.sumOf { it.estimatedCost }
        }
        .toSortedMap()
}