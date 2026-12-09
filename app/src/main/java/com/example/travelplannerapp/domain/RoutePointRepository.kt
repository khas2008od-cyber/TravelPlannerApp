package com.example.travelplannerapp.domain

import com.example.travelplannerapp.RoutePoint
import kotlinx.coroutines.flow.Flow

interface RoutePointRepository {

    // Спостереження за маршрутом конкретної подорожі
    fun observePoints(tripId: Int): Flow<List<RoutePoint>>

    // Отримання всіх точок маршруту
    suspend fun getPoints(tripId: Int): List<RoutePoint>

    // Додавання нової точки
    suspend fun addPoint(point: RoutePoint): Long

    // Редагування існуючої точки
    suspend fun updatePoint(point: RoutePoint)

    // Видалення точки
    suspend fun deletePoint(id: Int)

    // Загальна запланована вартість маршруту
    fun observePlannedTotal(tripId: Int): Flow<Double>
}