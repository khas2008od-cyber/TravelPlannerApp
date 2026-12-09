package com.example.travelplannerapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "actual_expenses",

    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = RoutePointEntity::class,
            parentColumns = ["id"],
            childColumns = ["routePointId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],

    indices = [
        Index(value = ["tripId"]),
        Index(value = ["routePointId"])
    ]
)
data class ExpenseEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val tripId: Int,

    val routePointId: Int? = null,

    val title: String,

    val category: String,

    val amount: Double,

    val date: String,

    val notes: String = ""
)