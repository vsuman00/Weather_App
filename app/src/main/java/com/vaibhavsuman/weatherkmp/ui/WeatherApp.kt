package com.vaibhavsuman.weatherkmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhavsuman.weatherkmp.domain.*
import kotlin.math.roundToInt

@Composable
fun WeatherApp(viewModel: WeatherViewModel = viewModel()) {
    val weatherState by viewModel.weatherState.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val selectedUnit by viewModel.selectedUnit.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    val currentWeatherCode = when (val state = weatherState) {
        is WeatherUiState.Content -> state.report.current.weatherCode
        is WeatherUiState.Loading -> state.cachedReport?.current?.weatherCode ?: 0
        is WeatherUiState.Error -> state.cachedReport?.current?.weatherCode ?: 0
        else -> 0
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        WeatherBackground(weatherCode = currentWeatherCode)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            SearchPanel(
                searchState = searchState,
                selectedUnit = selectedUnit,
                onSearch = viewModel::search,
                onSelect = viewModel::selectLocation,
                onUnitChange = viewModel::selectUnit,
            )

            Spacer(Modifier.height(24.dp))

            when (val state = weatherState) {
                WeatherUiState.SearchPrompt -> EmptyState("Search for a city to begin")
                is WeatherUiState.Loading -> WeatherContent(state.cachedReport, isLoading = true, onRefresh = {})
                is WeatherUiState.Content -> WeatherContent(state.report, isLoading = false, onRefresh = viewModel::refresh)
                is WeatherUiState.Error -> ErrorState(state.message, state.cachedReport, viewModel::refresh)
            }
        }
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassColors.Border, RoundedCornerShape(16.dp)),
        color = GlassColors.Surface,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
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
    var isExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                onSearch(it)
                isExpanded = it.isNotEmpty()
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search City", color = GlassColors.TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = GlassColors.Surface,
                unfocusedContainerColor = GlassColors.Surface,
                focusedBorderColor = GlassColors.Border,
                unfocusedBorderColor = GlassColors.Border,
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        if (isExpanded) {
            when (searchState) {
                is SearchState.Results -> {
                    GlassCard {
                        searchState.locations.take(5).forEach { location ->
                            Text(
                                text = location.displayName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { 
                                        onSelect(location)
                                        isExpanded = false
                                        query = ""
                                    }
                                    .padding(vertical = 12.dp),
                                color = Color.White
                            )
                        }
                    }
                }
                SearchState.Loading -> LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Color.White)
                else -> Unit
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WeatherUnit.entries.forEach { unit ->
                TextButton(onClick = { onUnitChange(unit) }) {
                    Text(
                        text = unit.symbol,
                        color = if (unit == selectedUnit) Color.White else GlassColors.TextSecondary,
                        fontWeight = if (unit == selectedUnit) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherContent(report: WeatherReport?, isLoading: Boolean, onRefresh: () -> Unit) {
    if (report == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = report.location.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${report.current.temperature.roundToInt()}°",
                    fontSize = 96.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Thin
                )
                Text(
                    text = report.current.condition,
                    style = MaterialTheme.typography.titleLarge,
                    color = GlassColors.TextSecondary
                )
                Text(
                    text = "H:${report.daily.firstOrNull()?.high?.roundToInt()}° L:${report.daily.firstOrNull()?.low?.roundToInt()}°",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }

        item {
            GlassCard {
                Text(
                    text = "HOURLY FORECAST",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    items(report.hourly) { hour ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(hour.time.takeLast(5), color = Color.White, fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("${hour.temperature.roundToInt()}°", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = "7-DAY FORECAST",
                    style = MaterialTheme.typography.labelMedium,
                    color = GlassColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                report.daily.forEachIndexed { index, day ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (index == 0) "Today" else day.date.takeLast(5),
                            modifier = Modifier.weight(1f),
                            color = Color.White
                        )
                        Text(
                            text = day.condition,
                            modifier = Modifier.weight(2f),
                            color = GlassColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "L:${day.low.roundToInt()}° H:${day.high.roundToInt()}°",
                            modifier = Modifier.weight(1.5f),
                            color = Color.White,
                            textAlign = TextAlign.End
                        )
                    }
                    if (index < report.daily.size - 1) {
                        HorizontalDivider(color = GlassColors.Border, thickness = 0.5.dp)
                    }
                }
            }
        }
        
        item {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Refresh", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = GlassColors.TextSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ErrorState(message: String, cachedReport: WeatherReport?, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GlassCard {
            Text("Error: $message", color = MaterialTheme.colorScheme.error)
            Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
                Text("Retry")
            }
        }
        if (cachedReport != null) {
            WeatherContent(cachedReport, isLoading = false, onRefresh = onRetry)
        }
    }
}
