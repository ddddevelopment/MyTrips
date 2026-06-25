package com.example.mytrips.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mytrips.data.model.Trip
import com.example.mytrips.ui.util.DateUtils
import com.example.mytrips.ui.viewmodel.TripViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    tripId: Int,
    viewModel: TripViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var trip by remember { mutableStateOf<Trip?>(null) }
    
    // Form states
    var title by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var startDateStr by remember { mutableStateOf("") }
    var endDateStr by remember { mutableStateOf("") }
    var hotelAddress by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf("") }
    
    var showError by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(tripId) {
        if (tripId != 0) {
            val existingTrip = viewModel.getTripById(tripId)
            existingTrip?.let {
                trip = it
                title = it.title
                destination = it.destination
                startDateStr = DateUtils.format(it.startDate)
                endDateStr = DateUtils.format(it.endDate)
                hotelAddress = it.hotelAddress
                notes = it.notes
                expenses = it.totalExpenses.toString()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (tripId == 0) "Новая поездка" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (tripId != 0) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && title.isBlank()
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Место назначения *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && destination.isBlank()
            )
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = startDateStr,
                    onValueChange = { startDateStr = it },
                    label = { Text("Начало (ДД.ММ.ГГГГ) *") },
                    modifier = Modifier.weight(1f),
                    isError = showError && DateUtils.parse(startDateStr) == null
                )
                OutlinedTextField(
                    value = endDateStr,
                    onValueChange = { endDateStr = it },
                    label = { Text("Конец (ДД.ММ.ГГГГ) *") },
                    modifier = Modifier.weight(1f),
                    isError = showError && DateUtils.parse(endDateStr) == null
                )
            }
            
            OutlinedTextField(
                value = hotelAddress,
                onValueChange = { hotelAddress = it },
                label = { Text("Адрес гостиницы") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = expenses,
                onValueChange = { expenses = it },
                label = { Text("Расходы (₽)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Заметки о проживании") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            if (showError) {
                Text(
                    text = "Пожалуйста, заполните все обязательные поля корректно",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            
            Button(
                onClick = {
                    val sDate = DateUtils.parse(startDateStr)
                    val eDate = DateUtils.parse(endDateStr)
                    val exp = expenses.toDoubleOrNull() ?: 0.0
                    
                    if (title.isNotBlank() && destination.isNotBlank() && sDate != null && eDate != null) {
                        viewModel.saveTrip(
                            Trip(
                                id = tripId,
                                title = title,
                                destination = destination,
                                startDate = sDate,
                                endDate = eDate,
                                hotelAddress = hotelAddress,
                                notes = notes,
                                totalExpenses = exp
                            )
                        )
                        onBack()
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить")
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить поездку?") },
            text = { Text("Это действие нельзя будет отменить.") },
            confirmButton = {
                TextButton(onClick = {
                    trip?.let { viewModel.deleteTrip(it) }
                    showDeleteDialog = false
                    onBack()
                }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
