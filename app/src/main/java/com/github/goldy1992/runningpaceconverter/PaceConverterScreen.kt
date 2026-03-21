package com.github.goldy1992.runningpaceconverter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

enum class PaceUnit(val label: String) {
    MinPerKm("min/km"),
    MinPerMile("min/mile")
}

data class RaceDistance(val name: String, val distanceKm: Double)

val raceDistances = listOf(
    RaceDistance("2 km", 2.0),
    RaceDistance("5 km", 5.0),
    RaceDistance("10 km", 10.0),
    RaceDistance("15 km", 15.0),
    RaceDistance("10 miles", 16.0934),
    RaceDistance("Half Marathon", 21.0975),
    RaceDistance("Marathon", 42.195)
)

@Composable
fun PaceConverterScreen(modifier: Modifier = Modifier) {
    var selectedUnit by remember { mutableStateOf(PaceUnit.MinPerKm) }
    var hours by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    var seconds by remember { mutableStateOf("") }

    val totalSecondsPerUnit = (hours.toIntOrNull() ?: 0) * 3600 +
            (minutes.toIntOrNull() ?: 0) * 60 +
            (seconds.toIntOrNull() ?: 0)

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Convert Running Paces",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Units", fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            PaceUnit.values().forEach { unit ->
                RadioButton(
                    selected = (selectedUnit == unit),
                    onClick = { selectedUnit = unit }
                )
                Text(text = unit.label, modifier = Modifier.padding(end = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Input Pace", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaceInput(value = hours, onValueChange = { hours = it }, label = "hrs")
            PaceInput(value = minutes, onValueChange = { minutes = it }, label = "mins")
            PaceInput(value = seconds, onValueChange = { seconds = it }, label = "secs")
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Pace in ${selectedUnit.label}",
            fontWeight = FontWeight.Bold
        )
        Text(
            text = formatTime(totalSecondsPerUnit),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(text = "(h : m : s)", fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Summary of race distance times running at this pace.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(8.dp))

        RaceDistanceTable(totalSecondsPerUnit, selectedUnit)
    }
}

@Composable
fun PaceInput(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 2) onValueChange(it.filter { char -> char.isDigit() }) },
        label = { Text(label) },
        modifier = Modifier.width(80.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}

@Composable
fun RaceDistanceTable(totalSecondsPerUnit: Int, unit: PaceUnit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Race Distance", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(text = "Time (h:m:s)", fontWeight = FontWeight.Bold)
            }
            HorizontalDivider()
            
            raceDistances.forEach { race ->
                val distanceInUnits = if (unit == PaceUnit.MinPerKm) {
                    race.distanceKm
                } else {
                    race.distanceKm / 1.60934
                }
                
                val totalRaceSeconds = (totalSecondsPerUnit * distanceInUnits).toInt()
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = race.name, modifier = Modifier.weight(1f))
                    Text(text = formatTime(totalRaceSeconds))
                }
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

fun formatTime(totalSeconds: Int): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
}

@Preview(showBackground = true)
@Composable
fun PaceConverterPreview() {
    Surface {
        PaceConverterScreen()
    }
}
