package com.github.goldy1992.runningpaceconverter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.truncate
import com.github.goldy1992.runningpaceconverter.R

const val conversionConst = 1.60934460

enum class PaceUnit(val labelRes: Int) {
    MinPerKm(R.string.min_per_km),
    MinPerMile(R.string.min_per_mile)
}

data class RaceDistance(val nameRes: Int, val distanceKm: Double)

@Composable
fun getRaceDistances() = listOf(
    RaceDistance(R.string.dist_2km, 2.0),
    RaceDistance(R.string.dist_5km, 5.0),
    RaceDistance(R.string.dist_10km, 10.0),
    RaceDistance(R.string.dist_15km, 15.0),
    RaceDistance(R.string.dist_10miles, 16.0934),
    RaceDistance(R.string.half_marathon, 21.0975),
    RaceDistance(R.string.marathon, 42.195)
)

@Composable
fun PaceConverterScreen(modifier: Modifier = Modifier) {
    var selectedUnit by rememberSaveable { mutableStateOf(PaceUnit.MinPerKm) }
    var hours by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf("") }
    var seconds by rememberSaveable { mutableStateOf("") }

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

        Text(text = stringResource(R.string.units_label), fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            PaceUnit.values().forEach { unit ->
                RadioButton(
                    selected = (selectedUnit == unit),
                    onClick = { selectedUnit = unit }
                )
                Text(text = stringResource(unit.labelRes), modifier = Modifier.padding(end = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = stringResource(R.string.input_pace_label), fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PaceInput(value = hours, onValueChange = { hours = it }, label = stringResource(R.string.hrs_label))
            PaceInput(value = minutes, onValueChange = { minutes = it }, label = stringResource(R.string.mins_label))
            PaceInput(value = seconds, onValueChange = { seconds = it }, label = stringResource(R.string.secs_label))
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        val isKm = selectedUnit == PaceUnit.MinPerKm

        val convertedText = if (isKm) stringResource(R.string.minutes_per_mile) else stringResource(R.string.minutes_per_km)
        Text(
            text = stringResource(R.string.pace_in_format, convertedText),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = formatTime(totalSecondsPerUnit, isKm),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(text = stringResource(R.string.h_m_s_hint), fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.summary_text),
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
    val distances = getRaceDistances()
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
                Text(text = stringResource(R.string.race_distance_header), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(text = stringResource(R.string.time_header), fontWeight = FontWeight.Bold)
            }
            HorizontalDivider()
            
            distances.forEach { race ->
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
                    Text(text = stringResource(race.nameRes), modifier = Modifier.weight(1f))
                    Text(text = formatTimeSimplified(totalRaceSeconds))
                }
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

fun formatTime(totalSeconds: Int, isKm: Boolean = true): String {
    var modifier = if(isKm) (totalSeconds * conversionConst) else (totalSeconds / conversionConst)
    val h: Int = truncate(modifier / (60 * 60)).toInt()
    modifier -= (h * 60 * 60)
    val m: Int = if (totalSeconds > 60 ) truncate(modifier / 60).toInt() else 0
    val s: Int = ceil(modifier).toInt() % 60
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
}

fun formatTimeSimplified(totalSeconds: Int): String {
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
