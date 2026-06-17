package com.vju.coffeebox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.vju.coffeebox.data.CoffeeBox
import com.vju.coffeebox.data.CoffeeBoxDatabase
import com.vju.coffeebox.ui.MainScreen
import com.vju.coffeebox.ui.theme.CoffeeBoxTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = CoffeeBoxDatabase.getDatabase(this)
        val dao = database.coffeeBoxDao()

        setContent {
            CoffeeBoxTheme {
                val scope = rememberCoroutineScope()
                val boxes by dao.getAllBoxes().collectAsState(initial = emptyList())
                val history by dao.getAllBookings().collectAsState(initial = emptyList()) //Lấy danh sách lịch sử thanh toán

                LaunchedEffect(boxes) {
                    if (boxes.isEmpty()) {
                        scope.launch {
                            val sampleBoxes = listOf(
                                CoffeeBox(name = "Box 1", type = "Study", description = "A table with 2 chairs", maxPeople = 2, isOccupied = false, pricePerHour = 30000.0, pricePerNight = null),
                                CoffeeBox(name = "Box 2", type = "Study", description = "Small, have a board", maxPeople = 3, isOccupied = true, pricePerHour = 45000.0, pricePerNight = null, rentedDuration = 2.0, isNightRental = false),
                                CoffeeBox(name = "Box 3", type = "Sleep", description = "A bed (1,9x0,8m)", maxPeople = 1, isOccupied = true, pricePerHour = 50000.0, pricePerNight = 150000.0, rentedDuration = 2.0, isNightRental = true),
                                CoffeeBox(name = "Box 4", type = "Sleep", description = "", maxPeople = 2, isOccupied = false, pricePerHour = 60000.0, pricePerNight = 200000.0),
                                CoffeeBox(name = "Box 5", type = "Dating", description = "Have a PS5", maxPeople = 2, isOccupied = true, pricePerHour = 80000.0, pricePerNight = null, rentedDuration = 3.5, isNightRental = false),
                                CoffeeBox(name = "Box 6", type = "Dating", description = "Have a large window", maxPeople = 2, isOccupied = false, pricePerHour = 70000.0, pricePerNight = null)
                            )
                            sampleBoxes.forEach { dao.insertBox(it) }
                        }
                    }
                }

                // --- ĐÂY LÀ ĐOẠN THAY THẾ ---
                // Thay vì gọi CoffeeBoxScreen, ta gọi MainScreen (cái phễu chứa Navigation)
                MainScreen(
                    boxes = boxes,
                    history = history,
                    onToggleStatus = { clickedBox ->
                        scope.launch {
                            // Khi bạn làm xong phần Rent/Payment Dialog,
                            // đoạn này sẽ nhận dữ liệu đã cập nhật từ Dialog gửi về
                            dao.updateBox(clickedBox)
                        }
                    },
                    onAddBox = { name, type, desc, max, pPerHour, pPerNight ->
                        scope.launch {
                            val newBox = CoffeeBox(
                                name = name, type = type, description = desc,
                                maxPeople = max, pricePerHour = pPerHour,
                                pricePerNight = pPerNight, isOccupied = false
                            )
                            dao.insertBox(newBox)
                        }
                    },
                    onEditBox = { updatedBox ->
                        scope.launch {
                            dao.updateBox(updatedBox)
                        }
                    },
                    onDeleteBox = { boxToDelete ->
                        scope.launch {
                            dao.deleteBox(boxToDelete)
                        }
                    },
                    onSaveHistory = { history ->
                        scope.launch {
                            dao.insertBooking(history)
                        }
                    }

                )
            }
        }
    }
}