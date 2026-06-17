package com.vju.coffeebox.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vju.coffeebox.data.CoffeeBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBoxDialog(
    box: CoffeeBox,
    onDismiss: () -> Unit,
    onConfirm: (CoffeeBox) -> Unit
) {
    // Khởi tạo dữ liệu từ đối tượng box cũ
    var name by remember { mutableStateOf(box.name) }
    var description by remember { mutableStateOf(box.description) }
    var maxPeople by remember { mutableStateOf(box.maxPeople.toString()) }
    val types = listOf("Study", "Date", "Sleep")
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(box.type) }
    var pricePerHour by remember { mutableStateOf(box.pricePerHour.toString()) }
    var pricePerNight by remember { mutableStateOf(box.pricePerNight?.toString() ?: "") }

    //Các biến trạng thái báo lỗi
    var nameError by remember { mutableStateOf(false) }
    var maxPeopleError by remember { mutableStateOf(false) }
    var pricePerHourError by remember { mutableStateOf(false) }
    var pricePerNightError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("EDIT BOX INFO", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Tên Box
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; if (it.isNotBlank()) nameError = false },
                    label = { Text("Box name") },
                    isError = nameError,
                    supportingText = { if (nameError) Text("Name is required") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Giá theo giờ
                OutlinedTextField(
                    value = pricePerHour,
                    onValueChange = { pricePerHour = it; if (it.isNotBlank()) pricePerHourError = false },
                    label = { Text("Price per hour (VND)") },
                    isError = pricePerHourError,
                    supportingText = { if (pricePerHourError) Text("Required") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Giá theo đêm (Chỉ hiện nếu chọn loại Sleep)
                if (selectedType == "Sleep") {
                    OutlinedTextField(
                        value = pricePerNight,
                        onValueChange = { pricePerNight = it; if (it.isNotBlank()) pricePerNightError = false },
                        label = { Text("Price per night (VND)") },
                        isError = pricePerNightError,
                        supportingText = { if (pricePerNightError) Text("Required") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Dropdown chọn loại Box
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
                                    if (type != "Sleep") pricePerNightError = false
                                }
                            )
                        }
                    }
                }

                // Mô tả
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Số người tối đa
                OutlinedTextField(
                    value = maxPeople,
                    onValueChange = { maxPeople = it; if (it.isNotBlank()) maxPeopleError = false },
                    label = { Text("Max people") },
                    isError = maxPeopleError,
                    supportingText = { if (maxPeopleError) Text("Required") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                // Logic kiểm tra trước khi Update
                val isNameBlank = name.isBlank()
                val isMaxPeopleBlank = maxPeople.isBlank()
                val isPriceHourBlank = pricePerHour.isBlank()
                val isPriceNightBlank = selectedType == "Sleep" && pricePerNight.isBlank()

                nameError = isNameBlank
                maxPeopleError = isMaxPeopleBlank
                pricePerHourError = isPriceHourBlank
                pricePerNightError = isPriceNightBlank

                if (!isNameBlank && !isMaxPeopleBlank && !isPriceHourBlank && !isPriceNightBlank) {
                    onConfirm(box.copy(
                        name = name,
                        type = selectedType,
                        description = description,
                        maxPeople = maxPeople.toIntOrNull() ?: box.maxPeople,
                        pricePerHour = pricePerHour.toDoubleOrNull() ?: 0.0,
                        pricePerNight = if (selectedType == "Sleep") pricePerNight.toDoubleOrNull() else null
                    ))
                }
            }) { Text("Update") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}