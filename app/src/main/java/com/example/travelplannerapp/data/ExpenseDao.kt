package com.example.travelplannerapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query(
        """
        SELECT * FROM actual_expenses
        WHERE tripId = :tripId
        ORDER BY date DESC, id DESC
        """
    )
    fun observeByTrip(tripId: Int): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT * FROM actual_expenses
        WHERE tripId = :tripId
        ORDER BY date DESC, id DESC
        """
    )
    suspend fun getByTrip(tripId: Int): List<ExpenseEntity>

    @Query(
        """
        SELECT * FROM actual_expenses
        WHERE id = :id
        """
    )
    suspend fun getById(id: Int): ExpenseEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query(
        """
        DELETE FROM actual_expenses
        WHERE id = :id
        """
    )
    suspend fun delete(id: Int)

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0)
        FROM actual_expenses
        WHERE tripId = :tripId
        """
    )
    fun observeActualTotal(tripId: Int): Flow<Double>

    @Query(
        """
        SELECT * FROM actual_expenses
        WHERE tripId = :tripId
        AND category = :category
        ORDER BY date DESC, id DESC
        """
    )
    fun observeByCategory(
        tripId: Int,
        category: String
    ): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT * FROM actual_expenses
        WHERE routePointId = :routePointId
        ORDER BY date DESC, id DESC
        """
    )
    fun observeByRoutePoint(
        routePointId: Int
    ): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0)
        FROM actual_expenses
        WHERE tripId = :tripId
        AND category = :category
        """
    )
    fun observeCategoryTotal(
        tripId: Int,
        category: String
    ): Flow<Double>

    @Query(
        """
        SELECT COUNT(*)
        FROM actual_expenses
        WHERE tripId = :tripId
        """
    )
    fun observeExpenseCount(tripId: Int): Flow<Int>
}