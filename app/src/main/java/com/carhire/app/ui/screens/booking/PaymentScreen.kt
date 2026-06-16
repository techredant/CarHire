package com.carhire.app.ui.screens.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.carhire.app.data.repository.BookingRepository
import com.carhire.app.ui.util.CurrencyFormatter
import com.carhire.app.ui.components.CarHireBottomActionBar
import com.carhire.app.ui.components.CarHireTextField
import com.carhire.app.viewmodel.AppViewModel
import com.carhire.app.viewmodel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    vehicleId: String,
    bookingViewModel: BookingViewModel,
    appViewModel: AppViewModel,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    val vehicle = bookingViewModel.getVehicle(vehicleId) ?: return
    val draft = appViewModel.bookingDraft
    val breakdown = bookingViewModel.calculateTotal(vehicle, draft)
    val paymentMethod = appViewModel.selectedPaymentMethod

    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var paypalEmail by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment") },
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
                    onClick = {
                        val bookingRepo = BookingRepository()
                        appViewModel.completeBooking(vehicle, bookingRepo, com.carhire.app.data.repository.UserRepository())
                        onPaymentSuccess()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirm Payment · ${CurrencyFormatter.format(breakdown.total)}")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentMethodChip("card", "Card", Icons.Default.CreditCard, paymentMethod) {
                    appViewModel.setPaymentMethod("card")
                }
                PaymentMethodChip("mobile", "Mobile", Icons.Default.PhoneAndroid, paymentMethod) {
                    appViewModel.setPaymentMethod("mobile")
                }
                PaymentMethodChip("paypal", "PayPal", Icons.Default.CreditCard, paymentMethod) {
                    appViewModel.setPaymentMethod("paypal")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (paymentMethod) {
                "card" -> {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Credit / Debit Card", fontWeight = FontWeight.SemiBold)
                            CarHireTextField(value = cardNumber, onValueChange = { cardNumber = it }, label = "Card Number", keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                            CarHireTextField(value = cardName, onValueChange = { cardName = it }, label = "Cardholder Name")
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CarHireTextField(value = expiry, onValueChange = { expiry = it }, label = "MM/YY", modifier = Modifier.weight(1f))
                                CarHireTextField(value = cvv, onValueChange = { cvv = it }, label = "CVV", modifier = Modifier.weight(1f), isPassword = true)
                            }
                        }
                    }
                }
                "mobile" -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Mobile Money", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(12.dp))
                            CarHireTextField(value = mobileNumber, onValueChange = { mobileNumber = it }, label = "Mobile Number", keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                            Text("Supported: M-Pesa, MTN, Airtel Money", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
                "paypal" -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("PayPal", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(12.dp))
                            CarHireTextField(value = paypalEmail, onValueChange = { paypalEmail = it }, label = "PayPal Email", keyboardType = androidx.compose.ui.text.input.KeyboardType.Email)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Booking Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryLine("Vehicle", vehicle.name)
                    SummaryLine("Pick-up", "${draft.pickupDate} · ${draft.pickupTime}")
                    SummaryLine("Drop-off", "${draft.dropoffDate} · ${draft.dropoffTime}")
                    SummaryLine("Location", draft.pickupLocation)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SummaryLine("Total", CurrencyFormatter.format(breakdown.total), bold = true)
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodChip(
    id: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: String,
    onClick: () -> Unit
) {
    val isSelected = id == selected
    Column(
        modifier = Modifier
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun SummaryLine(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}
