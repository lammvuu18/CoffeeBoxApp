package com.vju.coffeebox.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vju.coffeebox.data.CoffeeBox

@Composable
fun PaymentDialog(
    box: CoffeeBox,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val unit = if (box.isNightRental) "night" else "hour"
    val price = if (box.isNightRental) (box.pricePerNight ?: 0.0) else box.pricePerHour
    val total = price * box.rentedDuration

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PAYMENT CONFIRMATION") },
        text = {
            Column {
                Text("Guests are using: ${box.name}")
                Text("Rental period: ${box.rentedDuration} $unit")
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "TOTAL AMOUNT: ${String.format("%,.0f", total)} VND",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Please confirm that the guest has paid before checking out.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) { Text("Payment collected and check-out") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Return") } }
    )
}