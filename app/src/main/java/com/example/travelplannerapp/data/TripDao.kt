package com.example.travelplannerapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    // Отримати всі подорожі
    @Query("SELECT * FROM trips ORDER BY id")
    fun getAll(): Flow<List<TripEntity>>

    // Отримати подорож за ID
    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getById(id: Int): TripEntity?

    // Збереження демонстраційних подорожей
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(trips: List<TripEntity>)

    // Створення нової подорожі
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTrip(trip: TripEntity)

    // Оновлення існуючої подорожі
    @Update
    suspend fun updateTrip(trip: TripEntity)

    // Видалення подорожі за ID
    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun deleteTrip(id: Int)

    // Найбільший ID у таблиці
    @Query("SELECT MAX(id) FROM trips")
    suspend fun getMaxId(): Int?
}