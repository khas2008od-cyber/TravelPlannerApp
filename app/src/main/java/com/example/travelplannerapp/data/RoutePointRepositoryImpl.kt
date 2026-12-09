package com.example.travelplannerapp.data

import com.example.travelplannerapp.RoutePoint
import com.example.travelplannerapp.domain.RoutePointRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutePointRepositoryImpl(
    private val dao: RoutePointDao
) : RoutePointRepository {

    override fun observePoints(tripId: Int): Flow<List<RoutePoint>> {
        return dao.observeByTrip(tripId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getPoints(tripId: Int): List<RoutePoint> {
        return dao.getByTrip(tripId).map { it.toDomain() }
    }

    override suspend fun addPoint(point: RoutePoint): Long {
        require(point.tripId > 0) {
            "Некоректний ідентифікатор подорожі"
        }

        require(point.title.isNotBlank()) {
            "Вкажіть назву точки маршруту"
        }

        require(point.estimatedCost.isFinite() && point.estimatedCost >= 0.0) {
            "Запланована вартість має бути невід'ємною"
        }

        return dao.insert(
            point.copy(id = 0).toEntity()
        )
    }

    override suspend fun updatePoint(point: RoutePoint) {
        require(point.id > 0) {
            "Некоректний ідентифікатор точки маршруту"
        }

        require(point.title.isNotBlank()) {
            "Вкажіть назву точки маршруту"
        }

        require(point.estimatedCost.isFinite() && point.estimatedCost >= 0.0) {
            "Запланована вартість має бути невід'ємною"
        }

        val existing = dao.getById(point.id)
            ?: throw IllegalArgumentException("Точку маршруту не знайдено")

        require(existing.tripId == point.tripId) {
            "Не можна перемістити точку до іншої подорожі"
        }

        dao.update(point.toEntity())
    }

    override suspend fun deletePoint(id: Int) {
        require(id > 0) {
            "Некоректний ідентифікатор точки маршруту"
        }

        dao.delete(id)
    }

    override fun observePlannedTotal(tripId: Int): Flow<Double> {
        return dao.observePlannedTotal(tripId)
    }
}