package com.carhire.app.ui.screens.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.carhire.app.ui.components.CarHireBottomActionBar
import com.carhire.app.ui.components.CarHireTextField
import com.carhire.app.ui.components.EmptyState
import com.carhire.app.ui.util.CurrencyFormatter
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    vehicleId: String,
    viewModel: BookingViewModel,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onContinueToPayment: () -> Unit
) {
    val vehicle = viewModel.getVehicle(vehicleId)
    val draft = appViewModel.bookingDraft

    if (vehicle == null) {
        EmptyState(title = "Vehicle not found", message = "Unable to create booking.", modifier = Modifier.fillMaxSize())
        return
    }

    val priceBreakdown = viewModel.calculateTotal(vehicle, draft)
    var promoInput by remember { mutableStateOf(draft.promoCode) }
    var promoMessage by remember { mutableStateOf<String?>(null) }

    val dates = listOf("Jun 15, 2026", "Jun 16, 2026", "Jun 18, 2026", "Jun 20, 2026", "Jun 25, 2026")
    val times = listOf("8:00 AM", "9:00 AM", "10:00 AM", "12:00 PM", "3:00 PM", "6:00 PM")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book ${vehicle.name}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            CarHireBottomActionBar {
                Button(
                    onClick = onContinueToPayment,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Continue to Payment · ${CurrencyFormatter.format(priceBreakdown.total)}")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DropdownSelector(
                label = "Pick-up Location",
                value = draft.pickupLocation,
                options = viewModel.locations,
                onSelect = { appViewModel.updateBookingDraft { copy(pickupLocation = it) } }
            )
            DropdownSelector(
                label = "Drop-off Location",
                value = draft.dropoffLocation,
                options = viewModel.locations,
                onSelect = { appViewModel.updateBookingDraft { copy(dropoffLocation = it) } }
            )
            DropdownSelector(
                label = "Pick-up Date",
                value = draft.pickupDate,
                options = dates,
                onSelect = { appViewModel.updateBookingDraft { copy(pickupDate = it) } }
            )
            DropdownSelector(
                label = "Drop-off Date",
                value = draft.dropoffDate,
                options = dates,
                onSelect = { appViewModel.updateBookingDraft { copy(dropoffDate = it) } }
            )
            DropdownSelector(
                label = "Pick-up Time",
                value = draft.pickupTime,
                options = times,
                onSelect = { appViewModel.updateBookingDraft { copy(pickupTime = it) } }
            )
            DropdownSelector(
                label = "Drop-off Time",
                value = draft.dropoffTime,
                options = times,
                onSelect = { appViewModel.updateBookingDraft { copy(dropoffTime = it) } }
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Promo Code", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("e.g. NAIROBI20") },
                            singleLine = true
                        )
                        OutlinedButton(onClick = {
                            val applied = appViewModel.applyPromoCode(promoInput, com.carhire.app.data.repository.UserRepository())
                            promoMessage = if (applied) "Promo applied!" else "Invalid promo code"
                        }) {
                            Text("Apply")
                        }
                    }
                    promoMessage?.let {
                        Text(it, color = if (draft.promoApplied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Price Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryRow("Vehicle (${priceBreakdown.days} days)", CurrencyFormatter.format(priceBreakdown.subtotal))
                    SummaryRow("Service fee", CurrencyFormatter.format(priceBreakdown.serviceFee))
                    SummaryRow("Insurance", CurrencyFormatter.format(priceBreakdown.insurance))
                    if (priceBreakdown.discount > 0) {
                        SummaryRow("Discount", "-${CurrencyFormatter.format(priceBreakdown.discount)}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryRow("Total", CurrencyFormatter.format(priceBreakdown.total), bold = true)
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownSelector(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    }
}
