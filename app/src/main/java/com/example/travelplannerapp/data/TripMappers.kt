package com.example.travelplannerapp.data

import com.example.travelplannerapp.Destination
import com.example.travelplannerapp.Trip
import com.example.travelplannerapp.TripStatus

fun CountryDto.toEntity(id: Int): TripEntity {

    val budgets = listOf(
        1500.0, 900.0, 400.0, 1300.0,
        250.0, 600.0, 700.0, 3000.0
    )

    val statuses = listOf(
        "PLANNED",
        "COMPLETED",
        "PLANNED",
        "IN_PROGRESS",
        "COMPLETED",
        "PLANNED",
        "COMPLETED",
        "PLANNED"
    )

    val index = id - 1

    require(index in budgets.indices) {
        "Невідомий ID демонстраційної подорожі: $id"
    }

    return TripEntity(
        id = id,
        name = "Подорож до ${name.common}",
        country = name.common,
        city = capital?.firstOrNull() ?: "Невідомо",
        region = region ?: "Невідомо",
        budget = budgets[index],
        status = statuses[index],
        startDate = "",
        endDate = "",
        currency = "EUR",
        source = "SUGGESTED"
    )
}

fun TripEntity.toDomain(): Trip {

    val tripStatus = TripStatus.entries
        .firstOrNull { it.name == status }
        ?: TripStatus.PLANNED

    return Trip(
        id = id,
        name = name,
        destination = Destination(
            country = country,
            city = city
        ),
        budget = budget,
        status = tripStatus,
        expenses = emptyList(),
        notes = if (region.isNotBlank()) {
            "Регіон: $region"
        } else {
            null
        },
        startDate = startDate,
        endDate = endDate,
        currency = currency,
        source = source
    )
}