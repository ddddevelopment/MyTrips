package com.example.mytrips.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val destination: String,
    val startDate: Long, // Timestamp
    val endDate: Long,   // Timestamp
    val hotelAddress: String = "",
    val notes: String = "",
    val totalExpenses: Double = 0.0
)
