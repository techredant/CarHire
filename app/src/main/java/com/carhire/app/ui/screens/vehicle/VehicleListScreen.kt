package com.carhire.app.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.data.model.FuelType
import com.carhire.app.data.model.SortOption
import com.carhire.app.data.model.Transmission
import com.carhire.app.data.model.VehicleCategory
import com.carhire.app.ui.components.EmptyState
import com.carhire.app.ui.components.VehicleCard
import com.carhire.app.ui.components.VehicleCardSkeleton
import com.carhire.app.ui.util.CurrencyFormatter
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.VehicleListViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    viewModel: VehicleListViewModel,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        delay(600)
        viewModel.updateLoading(false)
    }

    val vehicles = remember(viewModel.category, viewModel.filterState, viewModel.sortOption, viewModel.searchQuery) {
        viewModel.getVehicles()
    }

    if (viewModel.showFilterSheet) {
        FilterBottomSheet(viewModel = viewModel, onDismiss = { viewModel.showFilters(false) })
    }
    if (viewModel.showSortSheet) {
        SortBottomSheet(viewModel = viewModel, onDismiss = { viewModel.showSort(false) })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (viewModel.category == VehicleCategory.ALL) "All Vehicles" else viewModel.category.displayName,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showFilters(true) }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                    IconButton(onClick = { viewModel.showSort(true) }) {
                        Icon(Icons.Default.Sort, contentDescription = "Sort")
                    }
                    IconButton(onClick = viewModel::toggleViewMode) {
                        Icon(
                            imageVector = if (viewModel.isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = "Toggle view"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (viewModel.isLoading) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(6) { VehicleCardSkeleton() }
            }
        } else if (vehicles.isEmpty()) {
            EmptyState(
                title = "No vehicles found",
                message = "Try adjusting your filters or search criteria.",
                modifier = Modifier.padding(padding)
            )
        } else if (viewModel.isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehicles, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        isFavorite = appViewModel.isFavorite(vehicle.id),
                        onFavoriteToggle = { appViewModel.toggleFavorite(vehicle.id) },
                        onClick = { onNavigateToDetail(vehicle.id) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehicles, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        isFavorite = appViewModel.isFavorite(vehicle.id),
                        onFavoriteToggle = { appViewModel.toggleFavorite(vehicle.id) },
                        onClick = { onNavigateToDetail(vehicle.id) },
                        compact = true
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(viewModel: VehicleListViewModel, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Filters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Category", style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VehicleCategory.entries.filter { it != VehicleCategory.ALL }.forEach { cat ->
                    FilterChip(
                        selected = cat in viewModel.filterState.categories,
                        onClick = {
                            viewModel.updateFilter {
                                copy(categories = if (cat in categories) categories - cat else categories + cat)
                            }
                        },
                        label = { Text(cat.displayName) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Price Range: ${CurrencyFormatter.format(viewModel.filterState.minPrice.toDouble())} - ${CurrencyFormatter.format(viewModel.filterState.maxPrice.toDouble())}")
            RangeSlider(
                value = viewModel.filterState.minPrice..viewModel.filterState.maxPrice,
                onValueChange = { range ->
                    viewModel.updateFilter { copy(minPrice = range.start, maxPrice = range.endInclusive) }
                },
                valueRange = 0f..50_000f
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = viewModel.filterState.availableOnly,
                    onCheckedChange = { checked ->
                        viewModel.updateFilter { copy(availableOnly = checked) }
                    }
                )
                Text("Available only")
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = viewModel::resetFilters) { Text("Reset") }
                TextButton(onClick = onDismiss) { Text("Apply") }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortBottomSheet(viewModel: VehicleListViewModel, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Sort By", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            SortOption.entries.forEach { option ->
                TextButton(
                    onClick = { viewModel.updateSortOption(option) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = option.displayName,
                        color = if (viewModel.sortOption == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
