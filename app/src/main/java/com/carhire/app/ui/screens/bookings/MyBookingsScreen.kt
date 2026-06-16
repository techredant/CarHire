package com.carhire.app.ui.screens.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.data.model.Booking
import com.carhire.app.data.model.BookingStatus
import com.carhire.app.ui.components.EmptyState
import com.carhire.app.ui.components.VehicleImagePlaceholder
import com.carhire.app.ui.util.CurrencyFormatter
import com.carhire.app.ui.theme.CarHireThemeExtras
import com.carhire.app.viewmodel.BookingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(viewModel: BookingsViewModel) {
    val tabs = listOf("Upcoming", "Completed", "Cancelled")
    val bookings = when (viewModel.selectedTab) {
        0 -> viewModel.getUpcoming()
        1 -> viewModel.getCompleted()
        else -> viewModel.getCancelled()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Bookings", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = viewModel.selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = viewModel.selectedTab == index,
                        onClick = { viewModel.updateTab(index) },
                        text = { Text(title) }
                    )
                }
            }
            if (bookings.isEmpty()) {
                EmptyState(
                    title = "No ${tabs[viewModel.selectedTab].lowercase()} bookings",
                    message = "Your ${tabs[viewModel.selectedTab].lowercase()} rentals will appear here."
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bookings, key = { it.id }) { booking ->
                        BookingCard(booking = booking)
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(booking: Booking) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp)) {
            VehicleImagePlaceholder(
                vehicle = booking.vehicle,
                modifier = Modifier.width(100.dp).height(80.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(booking.vehicle.name, fontWeight = FontWeight.Bold)
                Text("${booking.pickupDate} - ${booking.dropoffDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(booking.pickupLocation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(CurrencyFormatter.format(booking.totalPrice), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    StatusBadge(status = booking.status)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: BookingStatus) {
    val (text, color) = when (status) {
        BookingStatus.UPCOMING -> "Upcoming" to MaterialTheme.colorScheme.primary
        BookingStatus.COMPLETED -> "Completed" to CarHireThemeExtras.extendedColors.success
        BookingStatus.CANCELLED -> "Cancelled" to MaterialTheme.colorScheme.error
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .then(Modifier)
    )
}
