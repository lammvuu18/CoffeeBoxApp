package com.vju.coffeebox.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "booking_history")
data class BookingHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val boxName: String,
    val boxType: String,
    val totalAmount: Double,
    val duration: Double,
    val isNightRental: Boolean,
    val timestamp: Long // Lưu thời gian thanh toán (Dùng để lọc theo ngày)
)