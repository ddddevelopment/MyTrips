package com.example.mytrips.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mytrips.ui.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: TripViewModel) {
    val trips by viewModel.trips.collectAsState()
    
    val totalTrips = trips.size
    val totalExpenses = trips.sumOf { it.totalExpenses }
    val averageExpenses = if (totalTrips > 0) totalExpenses / totalTrips else 0.0

    Scaffold(
        topBar = { TopAppBar(title = { Text("Статистика") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard(label = "Всего поездок", value = totalTrips.toString())
            StatCard(label = "Общие расходы", value = "${String.format("%.2f", totalExpenses)} ₽")
            StatCard(label = "Средние расходы", value = "${String.format("%.2f", averageExpenses)} ₽")
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}
