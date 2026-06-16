package com.carhire.app.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.data.mock.MockData
import com.carhire.app.ui.components.EmptyState
import com.carhire.app.ui.components.VehicleCard
import com.carhire.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    appViewModel: AppViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val favorites = MockData.vehicles.filter { appViewModel.isFavorite(it.id) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Favorites", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        if (favorites.isEmpty()) {
            EmptyState(
                title = "No favorites yet",
                message = "Tap the heart icon on any vehicle to save it here.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        isFavorite = true,
                        onFavoriteToggle = { appViewModel.toggleFavorite(vehicle.id) },
                        onClick = { onNavigateToDetail(vehicle.id) }
                    )
                }
            }
        }
    }
}
