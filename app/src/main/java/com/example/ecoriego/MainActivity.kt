package com.example.ecoriego

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ecoriego.ui.theme.EcoRiegoTheme
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

val cardModifier = Modifier
    .fillMaxWidth()
    .padding(vertical = 6.dp)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            EcoRiegoTheme {
                EcoRiegoApp()
            }
        }
    }
}

@Composable
fun EcoRiegoApp() {

    val context = LocalContext.current

    var selectedTab by remember { mutableStateOf(0) }

    var plants by remember {
        mutableStateOf(PlantStorage.loadPlants(context))
    }

    var temperature by remember { mutableStateOf("--") }
    var humidity by remember { mutableStateOf("--") }

    LaunchedEffect(Unit) {
        try {
            val weather = WeatherRepository.getWeather("Villahermosa")
            temperature = weather.main.temp.toString()
            humidity = weather.main.humidity.toString()
        } catch (_: Exception) {}
    }

    fun savePlants(newPlants: List<Plant>) {
        plants = newPlants
        PlantStorage.savePlants(context, newPlants)
    }

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, null) },
                    label = { Text("Plantas") }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.WaterDrop, null) },
                    label = { Text("Stats") }
                )
            }
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = { selectedTab = 1 },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text("➕", color = MaterialTheme.colorScheme.onPrimary)
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(padding)
        ) {

            when (selectedTab) {

                0 -> HomeScreen(plants, temperature, humidity)

                1 -> PlantScreen(
                    plants = plants,
                    onPlantsChanged = { savePlants(it) }
                )

                2 -> StatsScreen(plants)
            }
        }
    }
}


// HOME SCREEN


@Composable
fun HomeScreen(
    plants: List<Plant>,
    temperature: String,
    humidity: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "🌱 EcoRiego Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = cardModifier,
            elevation = CardDefaults.cardElevation(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "🌱 EcoRiego Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(16.dp))
                Column {
                    Text("Plantas")
                    Text("${plants.size}", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = cardModifier,
            elevation = CardDefaults.cardElevation(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🌡", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Clima actual")
                    Text("$temperature°C | $humidity%", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(
            modifier = cardModifier,
            elevation = CardDefaults.cardElevation(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💧", style = MaterialTheme.typography.headlineMedium)

                Spacer(Modifier.width(12.dp))

                val total = plants.sumOf { it.waterings }

                Column {
                    Text("Riego total")
                    Text("$total riegos | ${total * 2} L ahorrados",
                        style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}


// PLANT SCREEN


@Composable
fun PlantScreen(
    plants: List<Plant>,
    onPlantsChanged: (List<Plant>) -> Unit
) {

    var plantName by remember { mutableStateOf("") }
    var indoor by remember { mutableStateOf(true) }
    var editPlantId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = plantName,
            onValueChange = { plantName = it },
            label = { Text("Nombre de la planta") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {

            RadioButton(selected = indoor, onClick = { indoor = true })
            Text("Interior")

            Spacer(Modifier.width(16.dp))

            RadioButton(selected = !indoor, onClick = { indoor = false })
            Text("Exterior")
        }

        Spacer(Modifier.height(12.dp))

        Button(onClick = {

            if (plantName.isBlank()) return@Button

            if (editPlantId == null) {

                val newPlant = Plant(
                    name = plantName,
                    indoor = indoor
                )

                onPlantsChanged(plants + newPlant)

            } else {

                val updated = plants.map {
                    if (it.id == editPlantId) {
                        it.copy(name = plantName, indoor = indoor)
                    } else it
                }

                onPlantsChanged(updated)
                editPlantId = null
            }

            plantName = ""

        }) {
            Text(if (editPlantId == null) "Agregar Planta" else "Guardar Cambios")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {

            items(plants) { plant ->

                Card(
                    modifier = cardModifier,
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {

                    Column(Modifier.padding(16.dp)) {

                        Text("🌿 ${plant.name}")
                        Text(if (plant.indoor) "🏠 Interior" else "☀️ Exterior")
                        Text("💧 Riegos: ${plant.waterings}")
                        Text("🕒 Último: ${plant.lastWatering}")

                        Row {

                            Button(onClick = {
                                val date = SimpleDateFormat(
                                    "dd/MM HH:mm",
                                    Locale.getDefault()
                                ).format(Date())

                                val updated = plants.map {
                                    if (it.id == plant.id) {
                                        it.copy(
                                            lastWatering = date,
                                            waterings = it.waterings + 1,
                                            history = it.history + date
                                        )
                                    } else it
                                }

                                onPlantsChanged(updated)
                            }) {
                                Text("💧 Regar")
                            }

                            Spacer(Modifier.width(8.dp))

                            IconButton(onClick = {
                                plantName = plant.name
                                indoor = plant.indoor
                                editPlantId = plant.id
                            }) {
                                Icon(Icons.Default.Edit, null)
                            }

                            IconButton(onClick = {
                                onPlantsChanged(plants.filter { it.id != plant.id })
                            }) {
                                Icon(Icons.Default.Delete, null)
                            }
                        }
                    }
                }
            }
        }
    }
}


// STATS SCREEN


@Composable
fun StatsScreen(plants: List<Plant>) {

    val indoorWaterings = plants
        .filter { it.indoor }
        .sumOf { it.waterings }

    val outdoorWaterings = plants
        .filter { !it.indoor }
        .sumOf { it.waterings }


    val waterSaved = plants.sumOf {
        if (it.indoor) it.waterings * 1 else it.waterings * 3
    }
    val totalWaterings = plants.sumOf { it.waterings }
    val indoorPlants = plants.count { it.indoor }
    val outdoorPlants = plants.count { !it.indoor }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "📊 Estadísticas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        StatCard(
            icon = "🌱",
            title = "Plantas totales",
            value = plants.size.toString()
        )

        StatCard(
            icon = "🏠",
            title = "Interior",
            value = indoorPlants.toString()
        )

        StatCard(
            icon = "☀️",
            title = "Exterior",
            value = outdoorPlants.toString()
        )

        StatCard(
            icon = "💧",
            title = "Total de riegos",
            value = totalWaterings.toString()
        )

        StatCard(
            icon = "🚰",
            title = "Agua ahorrada",
            value = "$waterSaved L"
        )

        Spacer(Modifier.height(16.dp))

        if (plants.isNotEmpty()) {

            Text(
                "🏆 Top plantas",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            plants
                .sortedByDescending { it.waterings }
                .take(5)
                .forEach {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Text(
                            text = "🌿 ${it.name} — ${it.waterings} riegos",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
        }
    }
}

@Composable
fun StatCard(
    icon: String,
    title: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = icon,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(title)
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}


