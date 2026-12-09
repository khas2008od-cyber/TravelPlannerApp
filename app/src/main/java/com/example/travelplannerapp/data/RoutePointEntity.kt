package com.example.travelplannerapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "route_points",

    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["tripId"])
    ]
)
data class RoutePointEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Подорож, до якої належить точка
    val tripId: Int,

    // Назва точки маршруту
    val title: String,

    // Розташування
    val country: String,
    val city: String,

    // Дата та час відвідування
    val date: String,
    val time: String,

    // Тип точки:
    // CITY, ATTRACTION, ACCOMMODATION, TRANSFER
    val pointType: String,

    // Категорія бюджету:
    // TRANSPORT, ACCOMMODATION, FOOD, EXCURSIONS
    val category: String,

    // Запланована вартість
    val estimatedCost: Double,

    // Порядок у маршруті
    val sortOrder: Int = 0,

    // Додаткова інформація
    val notes: String = ""
)