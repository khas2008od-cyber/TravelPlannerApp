package com.example.travelplannerapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutePointDao {

    @Query(
        """
        SELECT * FROM route_points
        WHERE tripId = :tripId
        ORDER BY date ASC, sortOrder ASC, time ASC, id ASC
        """
    )
    fun observeByTrip(
        tripId: Int
    ): Flow<List<RoutePointEntity>>

    @Query(
        """
        SELECT * FROM route_points
        WHERE tripId = :tripId
        ORDER BY date ASC, sortOrder ASC, time ASC, id ASC
        """
    )
    suspend fun getByTrip(
        tripId: Int
    ): List<RoutePointEntity>

    @Query(
        """
        SELECT * FROM route_points
        WHERE id = :id
        """
    )
    suspend fun getById(
        id: Int
    ): RoutePointEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(
        point: RoutePointEntity
    ): Long

    @Update
    suspend fun update(
        point: RoutePointEntity
    )

    @Update
    suspend fun updateAll(
        points: List<RoutePointEntity>
    )

    @Query(
        """
        DELETE FROM route_points
        WHERE id = :id
        """
    )
    suspend fun delete(
        id: Int
    )

    @Query(
        """
        SELECT COALESCE(SUM(estimatedCost), 0.0)
        FROM route_points
        WHERE tripId = :tripId
        """
    )
    fun observePlannedTotal(
        tripId: Int
    ): Flow<Double>

    @Query(
        """
        SELECT COALESCE(MAX(sortOrder), -1)
        FROM route_points
        WHERE tripId = :tripId
        AND date = :date
        """
    )
    suspend fun getMaxSortOrder(
        tripId: Int,
        date: String
    ): Int

    @Transaction
    suspend fun reorderPoints(
        tripId: Int,
        orderedPointIds: List<Int>
    ) {
        require(orderedPointIds.size == orderedPointIds.distinct().size) {
            "Список містить повторювані точки маршруту"
        }

        val existingPoints = getByTrip(tripId)

        require(
            existingPoints.size == orderedPointIds.size &&
                    existingPoints.map { it.id }.toSet() ==
                    orderedPointIds.toSet()
        ) {
            "Список точок маршруту не відповідає подорожі"
        }

        val pointsById = existingPoints.associateBy { it.id }

        val updatedPoints = orderedPointIds.mapIndexed { index, id ->
            requireNotNull(pointsById[id]).copy(
                sortOrder = index
            )
        }

        updateAll(updatedPoints)
    }

    @Transaction
    suspend fun movePointToDate(
        pointId: Int,
        newDate: String,
        newSortOrder: Int
    ) {
        val point = getById(pointId)
            ?: throw IllegalArgumentException(
                "Точку маршруту не знайдено"
            )

        require(newDate.isNotBlank()) {
            "Дата не може бути порожньою"
        }

        require(newSortOrder >= 0) {
            "Некоректна позиція точки"
        }

        val destinationPoints = getByTrip(point.tripId)
            .filter {
                it.date == newDate && it.id != pointId
            }
            .toMutableList()

        val targetIndex = newSortOrder.coerceIn(
            0,
            destinationPoints.size
        )

        val movedPoint = point.copy(
            date = newDate
        )

        destinationPoints.add(
            targetIndex,
            movedPoint
        )

        val updatedDestination = destinationPoints.mapIndexed {
                index, item ->
            item.copy(sortOrder = index)
        }

        val updatedSource = if (point.date != newDate) {
            getByTrip(point.tripId)
                .filter {
                    it.date == point.date && it.id != pointId
                }
                .mapIndexed { index, item ->
                    item.copy(sortOrder = index)
                }
        } else {
            emptyList()
        }

        updateAll(updatedDestination + updatedSource)
    }
}