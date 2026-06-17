package com.vju.coffeebox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vju.coffeebox.data.CoffeeBox

@Composable
fun RentBoxDialog(
    box: CoffeeBox,
    onDismiss: () -> Unit,
    onConfirm: (Double, Boolean) -> Unit // Trả về số lượng và loại thuê (Giờ/Đêm)
) {
    var duration by remember { mutableStateOf("") }
    var isNight by remember { mutableStateOf(false) }

    // Tính tổng tiền tạm tính
    val totalPrice = if (isNight) {
        (box.pricePerNight ?: 0.0) * (duration.toDoubleOrNull() ?: 0.0)
    } else {
        box.pricePerHour * (duration.toDoubleOrNull() ?: 0.0)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("RENTAL ${box.name.uppercase()}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Price: ${String.format("%,.0f", box.pricePerHour)} VND/h")
                if (box.type == "Sleep") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isNight, onCheckedChange = { isNight = it })
                        Text("Rent by night (${String.format("%,.0f", box.pricePerNight)} VND/night)")
                    }
                }

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text(if (isNight) "Rental night" else "Rental hours") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "TOTAL AMOUNT: ${String.format("%,.0f", totalPrice)} VND",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFE91E63),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (duration.isNotBlank()) onConfirm(duration.toDoubleOrNull() ?: 0.0, isNight)
            }) { Text("Rental confirmation") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}