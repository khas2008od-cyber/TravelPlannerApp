package com.example.travelplannerapp.data

import com.example.travelplannerapp.BudgetCategory
import com.example.travelplannerapp.RoutePoint
import com.example.travelplannerapp.RoutePointType

fun RoutePointEntity.toDomain(): RoutePoint {

    val type = RoutePointType.entries
        .firstOrNull { it.name == pointType }
        ?: RoutePointType.ATTRACTION

    val budgetCategory = BudgetCategory.entries
        .firstOrNull { it.name == category }
        ?: BudgetCategory.EXCURSIONS

    return RoutePoint(
        id = id,
        tripId = tripId,
        title = title,
        country = country,
        city = city,
        date = date,
        time = time,
        pointType = type,
        category = budgetCategory,
        estimatedCost = estimatedCost,
        sortOrder = sortOrder,
        notes = notes
    )
}

fun RoutePoint.toEntity(): RoutePointEntity {

    return RoutePointEntity(
        id = id,
        tripId = tripId,
        title = title,
        country = country,
        city = city,
        date = date,
        time = time,
        pointType = pointType.name,
        category = category.name,
        estimatedCost = estimatedCost,
        sortOrder = sortOrder,
        notes = notes
    )
}