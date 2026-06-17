package com.vju.coffeebox.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "coffee_boxes")
data class CoffeeBox(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String,
    val isOccupied: Boolean = false,
    val description: String,
    val maxPeople: Int,
    val pricePerHour: Double,
    val pricePerNight: Double?, // Giá qua đêm (có thể null nếu không phải Sleep)
    val rentedDuration: Double = 0.0, // Số giờ hoặc số đêm khách thuê
    val isNightRental: Boolean = false // Thuê theo giờ (false) hay theo đêm (true)
)