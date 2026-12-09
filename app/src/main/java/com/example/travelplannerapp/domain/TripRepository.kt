package com.example.travelplannerapp.domain

import com.example.travelplannerapp.Trip
import kotlinx.coroutines.flow.Flow

interface TripRepository {

    // Отримання всіх подорожей
    suspend fun getTrips(): List<Trip>

    // Автоматичне оновлення списку при зміні даних у Room
    fun observeTrips(): Flow<List<Trip>>

    // Оновлення демонстраційних даних із сервера
    suspend fun refresh(): Boolean

    // Створення нової подорожі
    suspend fun createTrip(trip: Trip)

    // Редагування існуючої подорожі
    suspend fun updateTrip(trip: Trip)

    // Видалення подорожі
    suspend fun deleteTrip(id: Int)
}