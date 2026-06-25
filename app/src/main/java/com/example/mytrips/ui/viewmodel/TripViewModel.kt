package com.example.mytrips.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mytrips.data.model.Trip
import com.example.mytrips.data.repository.TripRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TripViewModel(private val repository: TripRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _dateFilter = MutableStateFlow<Pair<Long, Long>?>(null)
    val dateFilter = _dateFilter.asStateFlow()

    val trips: StateFlow<List<Trip>> = combine(
        searchQuery,
        dateFilter,
        repository.allTrips
    ) { query, dates, allTrips ->
        var filtered = allTrips
        if (query.isNotEmpty()) {
            filtered = filtered.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.destination.contains(query, ignoreCase = true) 
            }
        }
        if (dates != null) {
            filtered = filtered.filter { it.startDate >= dates.first && it.endDate <= dates.second }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateDateFilter(from: Long?, to: Long?) {
        _dateFilter.value = if (from != null && to != null) from to to else null
    }

    fun saveTrip(trip: Trip) {
        viewModelScope.launch {
            if (trip.id == 0) {
                repository.insertTrip(trip)
            } else {
                repository.updateTrip(trip)
            }
        }
    }

    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
    }

    fun deleteAllTrips() {
        viewModelScope.launch {
            repository.deleteAllTrips()
        }
    }

    suspend fun getTripById(id: Int): Trip? {
        return repository.getTripById(id)
    }
}

class TripViewModelFactory(private val repository: TripRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TripViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
