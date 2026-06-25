package com.example.mytrips.data.db

import androidx.room.*
import com.example.mytrips.data.model.Trip
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY startDate DESC")
    fun getAllTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTripById(id: Int): Trip?

    @Query("SELECT * FROM trips WHERE title LIKE '%' || :query || '%' OR destination LIKE '%' || :query || '%'")
    fun searchTrips(query: String): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE startDate >= :from AND endDate <= :to")
    fun filterTripsByDate(from: Long, to: Long): Flow<List<Trip>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip)

    @Update
    suspend fun updateTrip(trip: Trip)

    @Delete
    suspend fun deleteTrip(trip: Trip)

    @Query("DELETE FROM trips")
    suspend fun deleteAllTrips()
}
