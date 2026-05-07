package com.vaibhavsuman.weatherkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhavsuman.weatherkmp.domain.DailyForecast
import com.vaibhavsuman.weatherkmp.domain.HourlyForecast
import com.vaibhavsuman.weatherkmp.domain.WeatherLocation
import com.vaibhavsuman.weatherkmp.domain.WeatherReport
import com.vaibhavsuman.weatherkmp.domain.WeatherUiState
import com.vaibhavsuman.weatherkmp.domain.WeatherUnit
import kotlin.math.roundToInt

@Composable
fun WeatherApp(viewModel: WeatherViewModel = viewModel()) {
    val weatherState by viewModel.weatherState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val selectedUnit by viewModel.selectedUnit.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFEAF8FF), Color(0xFFF8FBF7), Color.White),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "WeatherKMP",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF143642),
            )

            SearchPanel(
                searchState = searchState,
                selectedUnit = selectedUnit,
                onSearch = viewModel::search,
                onSelect = viewModel::selectLocation,
                onUnitChange = viewModel::selectUnit,
            )

            when (val state = weatherState) {
                WeatherUiState.SearchPrompt -> EmptyState("Search for a city to load your first forecast.")
                is WeatherUiState.Loading -> LoadingState(state.cachedReport)
                is WeatherUiState.Content -> WeatherContent(state.report, onRefresh = viewModel::refresh)
                is WeatherUiState.Error -> ErrorState(
                    message = state.message,
                    cachedReport = state.cachedReport,
                    onRetry = viewModel::refresh,
                )
            }
        }
    }
}

@Composable
private fun SearchPanel(
    searchState: SearchState,
    selectedUnit: WeatherUnit,
    onSearch: (String) -> Unit,
    onSelect: (WeatherLocation) -> Unit,
    onUnitChange: (WeatherUnit) -> Unit,
) {
    var query by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                onSearch(it)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search city") },
        )

        UnitToggle(selectedUnit = selectedUnit, onUnitChange = onUnitChange)

        when (searchState) {
            SearchState.Idle -> Unit
            SearchState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Searching...")
            }
            SearchState.Empty -> Text("No matching cities found.", color = Color(0xFF6B7280))
            is SearchState.Error -> Text(searchState.message, color = MaterialTheme.colorScheme.error)
            is SearchState.Results -> LocationResults(searchState.locations, onSelect)
        }
    }
}

@Composable
private fun UnitToggle(selectedUnit: WeatherUnit, onUnitChange: (WeatherUnit) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Units",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF475467),
        )
        WeatherUnit.entries.forEach { unit ->
            FilterChip(
                selected = unit == selectedUnit,
                onClick = { onUnitChange(unit) },
                label = { Text(unit.symbol) },
            )
        }
    }
}

@Composable
private fun LocationResults(locations: List<WeatherLocation>, onSelect: (WeatherLocation) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        locations.forEach { location ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(location) },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(location.displayName, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${location.latitude}, ${location.longitude}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF667085),
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingState(cachedReport: WeatherReport?) {
    if (cachedReport != null) {
        WeatherContent(report = cachedReport, onRefresh = {})
        return
    }

    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(message: String, cachedReport: WeatherReport?, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F0)),
            shape = RoundedCornerShape(8.dp),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Could not update weather", fontWeight = FontWeight.SemiBold)
                Text(message, color = Color(0xFF8A1F11))
                Button(onClick = onRetry) { Text("Retry") }
            }
        }

        if (cachedReport != null) {
            WeatherContent(cachedReport, onRefresh = onRetry)
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(18.dp),
            color = Color(0xFF475467),
        )
    }
}

@Composable
private fun WeatherContent(report: WeatherReport, onRefresh: () -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item { CurrentWeatherCard(report, onRefresh) }
        item { HourlySection(report.hourly, report.unit.symbol) }
        item { DailySection(report.daily, report.unit.symbol) }
    }
}

@Composable
private fun CurrentWeatherCard(report: WeatherReport, onRefresh: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF143642)),
        shape = RoundedCornerShape(8.dp),
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(report.location.displayName, color = Color.White, fontSize = 20.sp)
                    Text(report.current.condition, color = Color(0xFFD7F2FF))
                }
                Button(onClick = onRefresh) { Text("Refresh") }
            }

            Text(
                text = "${report.current.temperature.roundToInt()}${report.unit.symbol}",
                color = Color.White,
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Wind ${report.current.windSpeed.roundToInt()} km/h",
                color = Color(0xFFD7F2FF),
            )
        }
    }
}

@Composable
private fun HourlySection(hourly: List<HourlyForecast>, symbol: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Next 24 hours", fontWeight = FontWeight.Bold, color = Color(0xFF143642))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(hourly) { item ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp).width(86.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(item.time.takeLast(5), color = Color(0xFF667085))
                        Text("${item.temperature.roundToInt()}$symbol", fontWeight = FontWeight.Bold)
                        Text(item.condition, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DailySection(daily: List<DailyForecast>, symbol: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("7-day forecast", fontWeight = FontWeight.Bold, color = Color(0xFF143642))
        daily.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.date, fontWeight = FontWeight.SemiBold)
                        Text(item.condition, color = Color(0xFF667085))
                    }
                    Text("${item.low.roundToInt()}$symbol / ${item.high.roundToInt()}$symbol")
                }
            }
        }
    }
}
