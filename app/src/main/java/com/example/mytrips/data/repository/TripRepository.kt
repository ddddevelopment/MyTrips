package com.example.mytrips.data.repository

import com.example.mytrips.data.db.TripDao
import com.example.mytrips.data.model.Trip
import kotlinx.coroutines.flow.Flow

class TripRepository(private val tripDao: TripDao) {
    val allTrips: Flow<List<Trip>> = tripDao.getAllTrips()

    fun searchTrips(query: String): Flow<List<Trip>> = tripDao.searchTrips(query)

    fun filterTripsByDate(from: Long, to: Long): Flow<List<Trip>> = tripDao.filterTripsByDate(from, to)

    suspend fun getTripById(id: Int): Trip? = tripDao.getTripById(id)

    suspend fun insertTrip(trip: Trip) = tripDao.insertTrip(trip)

    suspend fun updateTrip(trip: Trip) = tripDao.updateTrip(trip)

    suspend fun deleteTrip(trip: Trip) = tripDao.deleteTrip(trip)

    suspend fun deleteAllTrips() = tripDao.deleteAllTrips()
}
