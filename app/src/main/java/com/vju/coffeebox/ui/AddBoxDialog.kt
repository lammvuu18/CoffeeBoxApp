package com.vju.coffeebox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBoxDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, Double, Double?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var maxPeople by remember { mutableStateOf("") }
    val types = listOf("Study", "Date", "Sleep")
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(types[0]) }
    var pricePerHour by remember { mutableStateOf("") }
    var pricePerNight by remember { mutableStateOf("") }

    // Biến trạng thái để báo lỗi
    var nameError by remember { mutableStateOf(false) }
    var maxPeopleError by remember { mutableStateOf(false) }
    var pricePerHourError by remember { mutableStateOf(false) }
    var pricePerNightError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ADD NEW BOX", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // BOX NAME
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) nameError = false
                    },
                    label = { Text("Box name") },
                    isError = nameError,
                    supportingText = { if (nameError) Text("Name is required") },
                    modifier = Modifier.fillMaxWidth()
                )

                // PRICE PER HOUR (Bôi đỏ nếu trống)
                OutlinedTextField(
                    value = pricePerHour,
                    onValueChange = {
                        pricePerHour = it
                        if (it.isNotBlank()) pricePerHourError = false
                    },
                    label = { Text("Price per hour (VND)") },
                    isError = pricePerHourError,
                    supportingText = { if (pricePerHourError) Text("Required") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // PRICE PER NIGHT (Chỉ bôi đỏ nếu chọn loại Sleep và để trống)
                if (selectedType == "Sleep") {
                    OutlinedTextField(
                        value = pricePerNight,
                        onValueChange = {
                            pricePerNight = it
                            if (it.isNotBlank()) pricePerNightError = false
                        },
                        label = { Text("Price per night (VND)") },
                        isError = pricePerNightError,
                        supportingText = { if (pricePerNightError) Text("Required") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // BOX TYPE
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Box type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        types.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    selectedType = type
                                    expanded = false
                                    // Tắt lỗi giá đêm nếu chuyển sang loại khác
                                    if (type != "Sleep") pricePerNightError = false
                                }
                            )
                        }
                    }
                }

                // DESCRIPTION
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())

                // MAX PEOPLE
                OutlinedTextField(
                    value = maxPeople,
                    onValueChange = {
                        maxPeople = it
                        if (it.isNotBlank()) maxPeopleError = false
                    },
                    label = { Text("Max people") },
                    isError = maxPeopleError,
                    supportingText = { if (maxPeopleError) Text("Required (Number)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                //LOGIC KIỂM TRA TẤT CẢ CÁC TRƯỜNG
                val isNameBlank = name.isBlank()
                val isMaxPeopleBlank = maxPeople.isBlank()
                val isPriceHourBlank = pricePerHour.isBlank()
                val isPriceNightBlank = selectedType == "Sleep" && pricePerNight.isBlank()

                // Cập nhật trạng thái đỏ cho tất cả
                nameError = isNameBlank
                maxPeopleError = isMaxPeopleBlank
                pricePerHourError = isPriceHourBlank
                pricePerNightError = isPriceNightBlank

                // Chỉ Save khi KHÔNG CÒN LỖI nào
                if (!isNameBlank && !isMaxPeopleBlank && !isPriceHourBlank && !isPriceNightBlank) {
                    onConfirm(
                        name,
                        selectedType,
                        description,
                        maxPeople.toIntOrNull() ?: 1,
                        pricePerHour.toDoubleOrNull() ?: 0.0,
                        pricePerNight.toDoubleOrNull()
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}