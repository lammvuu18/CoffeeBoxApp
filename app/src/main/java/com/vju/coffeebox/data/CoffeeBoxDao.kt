package com.vju.coffeebox.data

import androidx.room.* // Import * để lấy cả Dao, Insert, Query, Update, Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface CoffeeBoxDao {
    // Lấy danh sách tất cả các Box
    @Query("SELECT * FROM coffee_boxes")
    fun getAllBoxes(): Flow<List<CoffeeBox>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBox(box: CoffeeBox)

    // Cập nhật trạng thái của Box
    @Update
    suspend fun updateBox(box: CoffeeBox)

    // Xóa một Box
    @Delete
    suspend fun deleteBox(box: CoffeeBox)

    // Hàm lưu một giao dịch mới khi khách trả tiền
    @Insert
    suspend fun insertBooking(booking: BookingHistory)

    // Hàm lấy toàn bộ lịch sử, xếp cái mới nhất lên đầu
    @Query("SELECT * FROM booking_history ORDER BY timestamp DESC")
    fun getAllBookings(): kotlinx.coroutines.flow.Flow<List<BookingHistory>>
}