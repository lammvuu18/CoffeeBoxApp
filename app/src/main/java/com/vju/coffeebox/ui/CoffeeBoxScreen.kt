package com.vju.coffeebox.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vju.coffeebox.data.BookingHistory
import com.vju.coffeebox.data.CoffeeBox
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoffeeBoxScreen(
    boxes: List<CoffeeBox>,
    onToggleStatus: (CoffeeBox) -> Unit, // Hiện tại được thay thế bởi logic click mới
    onAddBox: (String, String, String, Int, Double, Double?) -> Unit,
    onEditBox: (CoffeeBox) -> Unit,
    onDeleteBox: (CoffeeBox) -> Unit,
    onSaveHistory: (BookingHistory) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var boxToEdit by remember { mutableStateOf<CoffeeBox?>(null) }
    var boxToDelete by remember { mutableStateOf<CoffeeBox?>(null) }

    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    var boxToRent by remember { mutableStateOf<CoffeeBox?>(null) }
    var boxToPay by remember { mutableStateOf<CoffeeBox?>(null) }

    val closeSheet : () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                boxToRent = null
                boxToPay = null
            }
        }
    }

    // Danh sách các lựa chọn lọc
    val filterOptions = listOf("All", "Study", "Sleep", "Dating")
    var selectedFilter by remember { mutableStateOf("All") }
    var expandedFilter by remember { mutableStateOf(false) } // Trạng thái đóng/mở menu

    // MODAL BOTTOM SHEET CHO THUÊ
    if (boxToRent != null) {
        ModalBottomSheet(
            onDismissRequest = { boxToRent = null },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            RentBoxContent(
                box = boxToRent!!,
                onDismiss = closeSheet,
                onConfirm = { duration, isNight ->
                    onEditBox(boxToRent!!.copy(
                        isOccupied = true,
                        rentedDuration = duration,
                        isNightRental = isNight
                    ))
                    closeSheet()
                }
            )
        }
    }

    // MODAL BOTTOM SHEET THANH TOÁN
    if (boxToPay != null) {
        ModalBottomSheet(
            onDismissRequest = { boxToPay = null },
            sheetState = sheetState
        ) {
            PaymentContent(
                box = boxToPay!!,
                onDismiss = closeSheet,
                onConfirm = {
                    val price = if (boxToPay!!.isNightRental) (boxToPay!!.pricePerNight ?: 0.0) else boxToPay!!.pricePerHour
                    val total = price * boxToPay!!.rentedDuration

                    // TẠO LỊCH SỬ VỚI BOXTYPE MỚI
                    val history = BookingHistory(
                        boxName = boxToPay!!.name,
                        boxType = boxToPay!!.type,
                        totalAmount = total,
                        duration = boxToPay!!.rentedDuration,
                        isNightRental = boxToPay!!.isNightRental,
                        timestamp = System.currentTimeMillis()
                    )

                    onSaveHistory(history) //lưu vào db
                    //trả phòng
                    onEditBox(boxToPay!!.copy(isOccupied = false, rentedDuration = 0.0, isNightRental = false))
                    closeSheet()
                }
            )
        }
    }

    // DIALOGS THÊM/SỬA/XÓA
    if (showAddDialog) {
        AddBoxDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, type, desc, max, p1, p2 ->
                onAddBox(name, type, desc, max, p1, p2)
                showAddDialog = false
            }
        )
    }

    boxToEdit?.let { box ->
        EditBoxDialog(
            box = box,
            onDismiss = { boxToEdit = null },
            onConfirm = { updatedBox ->
                onEditBox(updatedBox)
                boxToEdit = null
            }
        )
    }

    boxToDelete?.let { box ->
        AlertDialog(
            onDismissRequest = { boxToDelete = null },
            title = { Text("Confirm Delete") },
            text = { Text("Are you sure you want to delete ${box.name}?") },
            confirmButton = {
                Button(
                    onClick = { onDeleteBox(box); boxToDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { boxToDelete = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Coffee Box Admin", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFD17B92),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Box")
            }
        }
    ) { paddingValues ->
        // Dùng Column để xếp Thanh lọc nằm TRÊN danh sách phòng
        Column(modifier = Modifier.padding(paddingValues)) {

            // GỌI THANH LỌC Ở ĐÂY
            FilterBar(
                selectedFilter = selectedFilter,
                filterOptions = filterOptions,
                expanded = expandedFilter,
                onExpandedChange = { expandedFilter = it },
                onFilterSelected = { selectedFilter = it }
            )

            // LOGIC LỌC DANH SÁCH
            val filteredBoxes = if (selectedFilter == "All") {
                boxes
            } else {
                boxes.filter { it.type == selectedFilter }
            }

            // HIỂN THỊ DANH SÁCH ĐÃ LỌC
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredBoxes) { box -> // Dùng filteredBoxes thay vì boxes
                    CoffeeBoxItem(
                        box = box,
                        onBoxClick = { if (box.isOccupied) boxToPay = box else boxToRent = box },
                        onEditClick = {
                            if (box.isOccupied) Toast.makeText(context, "Cannot edit: Box is occupied!", Toast.LENGTH_SHORT).show()
                            else boxToEdit = box
                        },
                        onDeleteClick = {
                            if (box.isOccupied) Toast.makeText(context, "Cannot delete: Box is occupied!", Toast.LENGTH_SHORT).show()
                            else boxToDelete = box
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBar(
    selectedFilter: String,
    filterOptions: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onFilterSelected: (String) -> Unit
) {
    // ExposedDropdownMenuBox là chuẩn Material 3 cho menu đổ xuống
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = "Filter: $selectedFilter",
            onValueChange = {},
            readOnly = true, // Chỉ để chọn, không cho nhập chữ
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor() // Quan trọng để menu hiện đúng vị trí
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            filterOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onFilterSelected(option)
                        onExpandedChange(false)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

// HÀM RUỘT: NỘI DUNG CHO THUÊ
@Composable
fun RentBoxContent(
    box: CoffeeBox,
    onDismiss: () -> Unit,
    onConfirm: (Double, Boolean) -> Unit
) {
    var duration by remember { mutableStateOf("") }
    var isNight by remember { mutableStateOf(false) }

    // Tự động cập nhật đơn giá khi người dùng tích chọn "Thuê đêm"
    val currentUnitPrice = if (isNight) (box.pricePerNight ?: 0.0) else box.pricePerHour
    val totalPrice = currentUnitPrice * (duration.toDoubleOrNull() ?: 0.0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 24.dp), // Khoảng cách an toàn dưới đáy
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dòng tiêu đề Renting
        Text(
            text = "Renting: ${box.name}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // DÒNG GIÁ TIỀN MỚI THÊM (Nằm ngay dưới tên Box)
        Text(
            text = if (isNight)
                "Price: ${String.format("%,.0f", box.pricePerNight)} VND/night"
            else "Price: ${String.format("%,.0f", box.pricePerHour)} VND/hour",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )

        // Tùy chọn thuê đêm (Chỉ hiện nếu Box thuộc loại Sleep)
        if (box.type == "Sleep") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isNight,
                    onCheckedChange = {
                        isNight = it
                        duration = "" // Reset để nhập lại số đêm/giờ cho đúng
                    }
                )
                Text("Rent overnight", style = MaterialTheme.typography.bodyLarge)
            }
        }

        // Ô nhập liệu thời gian
        OutlinedTextField(
            value = duration,
            onValueChange = { duration = it },
            label = { Text(if (isNight) "Number of nights" else "Number of hours") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Tổng tiền
        Text(
            text = "TOTAL: ${String.format("%,.0f", totalPrice)} VND",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFFE91E63),
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Nút xác nhận
        Button(
            onClick = {
                val d = duration.toDoubleOrNull()
                if (d != null && d > 0) onConfirm(d, isNight)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4A5D8A) // Màu xanh Denim/Navy
            )
        ) {
            Text(
                text = "Confirm Rental",
                modifier = Modifier.padding(vertical = 8.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// HÀM RUỘT: NỘI DUNG THANH TOÁN
@Composable
fun PaymentContent(
    box: CoffeeBox,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val unit = if (box.isNightRental) "nights" else "hours"
    val price = if (box.isNightRental) (box.pricePerNight ?: 0.0) else box.pricePerHour
    val total = price * box.rentedDuration

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PAYMENT CONFIRMATION", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        // Hiển thị tên Box và Loại Box
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Box: ${box.name}", fontWeight = FontWeight.Medium)
            // Thêm Badge hoặc text hiển thị Loại phòng ở đây
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = box.type,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Text("Duration: ${box.rentedDuration} $unit")

        HorizontalDivider() // Dùng HorizontalDivider

        Text(
            text = "TOTAL AMOUNT: ${String.format("%,.0f", total)} VND",
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFF2E7D32),
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Please ensure the customer has paid before clearing the box.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Paid and clear box", fontWeight = FontWeight.Bold)
        }
    }
}