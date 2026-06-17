package com.vju.coffeebox.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vju.coffeebox.data.CoffeeBox


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CoffeeBoxItem(
    box: CoffeeBox,
    onBoxClick: () -> Unit, // Hàm xử lý khi Admin chạm vào box
    onEditClick: () -> Unit,   // Thêm sự kiện sửa
    onDeleteClick: () -> Unit  // Thêm sự kiện xóa
) {
    // Biến để đóng mở Menu
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onBoxClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (box.isOccupied) Color(0xFFFFCDD2) else Color(0xFFC8E6C9)
        )
    ) {
        // Dùng Box để có thể xếp chồng cái nút 3 chấm lên trên cùng
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                // Tên và Loại
                Column {
                    Text(
                        text = box.name, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = box.type, style = MaterialTheme.typography.bodySmall)
                }
                // Hiển thị giá tiền
                Column {
                    Text(
                        text = "Price: ${String.format("%,.0f", box.pricePerHour)} VND/h",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    // Nếu là loại Sleep và có giá đêm thì mới hiện
                    if (box.type == "Sleep" && box.pricePerNight != null) {
                        Text(
                            text = "Night: ${String.format("%,.0f", box.pricePerNight)} VND",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF5C6BC0) // Màu xanh tím nhẹ cho giá đêm
                        )
                    }
                }
                // Trạng thái
                Text(text = if (box.isOccupied) "Occupied" else "Available",
                    color = if (box.isOccupied) Color.Red else Color(0xFF2E7D32),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Nút 3 chấm nằm ở góc phải trên
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
                        contentDescription = "Options"
                    )
                }
                // Menu xổ xuống
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false })
                {
                    DropdownMenuItem(text = { Text("Edit") },
                        onClick = {
                            showMenu = false
                            onEditClick()
                        }
                    )
                    DropdownMenuItem(text = { Text("Delete", color = Color.Red) },
                        onClick = {
                            showMenu = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}


