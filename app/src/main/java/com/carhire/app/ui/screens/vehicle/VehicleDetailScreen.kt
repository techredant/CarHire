package com.carhire.app.ui.screens.vehicle

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.data.model.Vehicle
import com.carhire.app.ui.components.CarHireBottomActionBar
import com.carhire.app.ui.components.AvailabilityBadge
import com.carhire.app.ui.components.EmptyState
import com.carhire.app.ui.components.FavoriteButton
import com.carhire.app.ui.components.PriceTag
import com.carhire.app.ui.components.RatingBadge
import com.carhire.app.ui.components.VehicleImagePlaceholder
import com.carhire.app.ui.util.CurrencyFormatter
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.VehicleDetailViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun VehicleDetailScreen(
    vehicleId: String,
    viewModel: VehicleDetailViewModel,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onRentNow: (String) -> Unit
) {
    val vehicle = viewModel.getVehicle(vehicleId)
    val reviews = viewModel.getReviews(vehicleId)

    if (vehicle == null) {
        EmptyState(title = "Vehicle not found", message = "This vehicle may no longer be available.", modifier = Modifier.fillMaxSize())
        return
    }

    val pagerState = rememberPagerState(pageCount = { vehicle.imageUrls.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vehicle.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FavoriteButton(
                        isFavorite = appViewModel.isFavorite(vehicle.id),
                        onToggle = { appViewModel.toggleFavorite(vehicle.id) }
                    )
                }
            )
        },
        bottomBar = {
            CarHireBottomActionBar(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PriceTag(pricePerDay = vehicle.pricePerDay)
                Button(
                    onClick = { onRentNow(vehicle.id) },
                    enabled = vehicle.isAvailable
                ) {
                    Text("Rent Now")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    VehicleImagePlaceholder(
                        vehicle = vehicle,
                        imageIndex = page,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(pagerState.pageCount) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(vehicle.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("${vehicle.brand} · ${vehicle.year}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    AvailabilityBadge(isAvailable = vehicle.isAvailable)
                }
                Spacer(modifier = Modifier.height(8.dp))
                RatingBadge(rating = vehicle.rating, reviewCount = vehicle.reviewCount)

                Spacer(modifier = Modifier.height(24.dp))
                Text("Specifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                SpecRow(icon = Icons.Default.LocalGasStation, label = "Fuel", value = vehicle.fuelType.displayName)
                SpecRow(icon = Icons.Default.Settings, label = "Transmission", value = vehicle.transmission.displayName)
                SpecRow(icon = Icons.Default.People, label = "Seats", value = "${vehicle.seats} seats")
                SpecRow(icon = Icons.Default.Settings, label = "Doors", value = "${vehicle.doors} doors")
                SpecRow(icon = Icons.Default.LocalGasStation, label = "Mileage", value = vehicle.mileage)

                Spacer(modifier = Modifier.height(24.dp))
                Text("Features", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vehicle.features.forEach { feature ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Text(feature, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Reviews", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                reviews.forEach { review ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(review.userName, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Text(String.format("%.1f", review.rating), style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(review.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(review.comment, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Price Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                PriceRow("Daily rate", CurrencyFormatter.formatPerDay(vehicle.pricePerDay))
                PriceRow("Service fee (5%)", CurrencyFormatter.format(vehicle.pricePerDay * 0.05))
                PriceRow("Insurance", CurrencyFormatter.formatPerDay(2_000.0))
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                PriceRow(
                    "Estimated total (3 days)",
                    CurrencyFormatter.format(vehicle.pricePerDay * 3 * 1.05 + 2_000.0 * 3),
                    bold = true
                )
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun SpecRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, modifier = Modifier.width(100.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PriceRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}
