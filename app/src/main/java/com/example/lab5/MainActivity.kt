package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab5.ui.theme.Lab5Theme

data class Trip(
    val id: Int,
    val city: String,
    val dates: String,
    val transport: String,
    val notes: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab5Theme {
                TravelPlannerApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelPlannerApp() {
    // State to hold the list of trips
    var trips by remember { mutableStateOf(listOf<Trip>()) }
    // State for showing the add trip dialog
    var showAddDialog by remember { mutableStateOf(false) }
    // State for showing the trip details dialog
    var selectedTrip by remember { mutableStateOf<Trip?>(null) }
    // State for generating unique IDs
    var nextId by remember { mutableStateOf(1) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Планувальник подорожей") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Додати поїздку")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (trips.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Немає запланованих поїздок.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(trips) { trip ->
                        TripCard(trip = trip, onDetailsClick = { selectedTrip = trip })
                    }
                }
            }
        }

        if (showAddDialog) {
            AddTripDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { city, dates, transport, notes ->
                    trips = trips + Trip(nextId++, city, dates, transport, notes)
                    showAddDialog = false
                }
            )
        }

        selectedTrip?.let { trip ->
            TripDetailsDialog(
                trip = trip,
                onDismiss = { selectedTrip = null }
            )
        }
    }
}

@Composable
fun TripCard(trip: Trip, onDetailsClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = trip.city,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = trip.dates,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(onClick = onDetailsClick) {
                Text("Деталі")
            }
        }
    }
}

@Composable
fun AddTripDialog(onDismiss: () -> Unit, onAdd: (String, String, String, String) -> Unit) {
    var city by remember { mutableStateOf("") }
    var dates by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Нова поїздка") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Місто") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dates,
                    onValueChange = { dates = it },
                    label = { Text("Дати") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = transport,
                    onValueChange = { transport = it },
                    label = { Text("Транспорт") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Нотатки") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(city, dates, transport, notes) },
                enabled = city.isNotBlank() && dates.isNotBlank()
            ) {
                Text("Зберегти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Скасувати")
            }
        }
    )
}

@Composable
fun TripDetailsDialog(trip: Trip, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Деталі поїздки") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Місто: ${trip.city}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Дати: ${trip.dates}", style = MaterialTheme.typography.bodyLarge)
                Text("Транспорт: ${trip.transport}", style = MaterialTheme.typography.bodyLarge)
                if (trip.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Нотатки:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(trip.notes, style = MaterialTheme.typography.bodyLarge)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрити")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun TravelPlannerPreview() {
    Lab5Theme {
        TravelPlannerApp()
    }
}