package com.carhire.app.ui.screens.home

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.data.mock.MockData
import com.carhire.app.data.model.Vehicle
import com.carhire.app.data.model.VehicleCategory
import com.carhire.app.ui.components.PriceTag
import com.carhire.app.ui.components.RatingBadge
import com.carhire.app.ui.components.VehicleCard
import com.carhire.app.ui.components.VehicleCardSkeleton
import com.carhire.app.ui.components.VehicleImagePlaceholder
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    appViewModel: AppViewModel,
    onOpenDrawer: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToVehicleList: (VehicleCategory) -> Unit,
    onNavigateToVehicleDetail: (String) -> Unit,
    onNavigateToSearchResults: () -> Unit
) {
    var showLocationMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(800)
        viewModel.updateLoading(false)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 72.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                    Text(
                        text = "CarHire",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Hello, ${appViewModel.currentUser.fullName.split(" ").first()}!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Find your perfect ride today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search vehicles, brands...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { showLocationMenu = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = appViewModel.selectedLocation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    DropdownMenu(expanded = showLocationMenu, onDismissRequest = { showLocationMenu = false }) {
                        MockData.locations.forEach { location ->
                            DropdownMenuItem(
                                text = { Text(location) },
                                onClick = {
                                    appViewModel.setLocation(location)
                                    showLocationMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (viewModel.isLoading) {
            item {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        VehicleCardSkeleton(modifier = Modifier.weight(1f))
                        VehicleCardSkeleton(modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        VehicleCardSkeleton(modifier = Modifier.weight(1f))
                        VehicleCardSkeleton(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            if (viewModel.searchQuery.isNotBlank()) {
                val results = viewModel.searchResults()
                item {
                    SectionTitle(
                        title = "Search Results (${results.size})",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                }
                items(results.take(3), key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        isFavorite = appViewModel.isFavorite(vehicle.id),
                        onFavoriteToggle = { appViewModel.toggleFavorite(vehicle.id) },
                        onClick = { onNavigateToVehicleDetail(vehicle.id) },
                        compact = true,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                if (results.size > 3) {
                    item {
                        TextButton(
                            onClick = onNavigateToSearchResults,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            Text("See all ${results.size} results")
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    title = "Categories",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.categories) { category ->
                        CategoryChip(category = category, onClick = { onNavigateToVehicleList(category) })
                    }
                }
            }

            item {
                SectionTitle(title = "Featured Vehicles", modifier = Modifier.padding(16.dp))
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.featuredVehicles, key = { it.id }) { vehicle ->
                        FeaturedVehicleCard(
                            vehicle = vehicle,
                            onClick = { onNavigateToVehicleDetail(vehicle.id) }
                        )
                    }
                }
            }

            item {
                SectionTitle(title = "Popular Near You", modifier = Modifier.padding(16.dp))
            }
            items(viewModel.popularVehicles, key = { it.id }) { vehicle ->
                VehicleCard(
                    vehicle = vehicle,
                    isFavorite = appViewModel.isFavorite(vehicle.id),
                    onFavoriteToggle = { appViewModel.toggleFavorite(vehicle.id) },
                    onClick = { onNavigateToVehicleDetail(vehicle.id) },
                    compact = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
private fun CategoryChip(category: VehicleCategory, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Text(
            text = category.displayName,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FeaturedVehicleCard(
    vehicle: Vehicle,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(280.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            VehicleImagePlaceholder(
                vehicle = vehicle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = vehicle.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                RatingBadge(rating = vehicle.rating, reviewCount = vehicle.reviewCount)
                Spacer(modifier = Modifier.height(8.dp))
                PriceTag(pricePerDay = vehicle.pricePerDay)
            }
        }
    }
}
