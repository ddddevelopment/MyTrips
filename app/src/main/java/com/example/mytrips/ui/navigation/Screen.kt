package com.example.mytrips.ui.navigation

import kotlinx.serialization.Serializable

sealed class Screen {
    @Serializable
    object TripList : Screen()
    
    @Serializable
    data class TripDetail(val tripId: Int = 0) : Screen()
    
    @Serializable
    object Stats : Screen()
    
    @Serializable
    object Settings : Screen()
}
