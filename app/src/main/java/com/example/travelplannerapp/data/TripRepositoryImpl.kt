package com.example.travelplannerapp.data

import android.util.Log
import com.example.travelplannerapp.Trip
import com.example.travelplannerapp.domain.TripRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(
    private val api: CountriesApi,
    private val dao: TripDao
) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> {
        return dao.getAll().map { savedTrips ->
            savedTrips.map { it.toDomain() }
        }
    }

    override suspend fun getTrips(): List<Trip> {
        return observeTrips().first()
    }

    override suspend fun refresh(): Boolean {
        return try {
            val countries = api.getCountries()

            val selectedCountries = listOf(
                "France",
                "Italy",
                "Czechia",
                "Spain",
                "Slovakia",
                "Germany",
                "Austria",
                "Japan"
            )

            val trips = selectedCountries.mapIndexedNotNull { index, countryName ->
                val country = countries.find {
                    it.name.common.equals(
                        countryName,
                        ignoreCase = true
                    )
                }

                country?.toEntity(index + 1)
            }

            if (trips.isNotEmpty()) {
                // Не перезаписуємо існуючі подорожі
                dao.insertAll(trips)
                true
            } else {
                false
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "TravelPlanner",
                "Помилка синхронізації",
                e
            )
            false
        }
    }

    // Створення нової подорожі
    override suspend fun createTrip(trip: Trip) {

        val nextId = maxOf(
            1000,
            (dao.getMaxId() ?: 0) + 1
        )

        val entity = TripEntity(
            id = nextId,
            name = trip.name,
            country = trip.destination.country,
            city = trip.destination.city,
            region = "",
            budget = trip.budget,
            status = trip.status.name,

            // Зберігаємо дати та валюту
            startDate = trip.startDate,
            endDate = trip.endDate,
            currency = trip.currency
        )

        dao.insertTrip(entity)
    }

    // Редагування подорожі
    override suspend fun updateTrip(trip: Trip) {

        val existing = dao.getById(trip.id)
            ?: throw IllegalArgumentException(
                "Подорож не знайдена"
            )

        val updated = existing.copy(
            name = trip.name,
            country = trip.destination.country,
            city = trip.destination.city,
            budget = trip.budget,
            status = trip.status.name,
            startDate = trip.startDate,
            endDate = trip.endDate,
            currency = trip.currency
        )

        dao.updateTrip(updated)
    }

    // Видалення подорожі
    override suspend fun deleteTrip(id: Int) {
        dao.deleteTrip(id)
    }
}