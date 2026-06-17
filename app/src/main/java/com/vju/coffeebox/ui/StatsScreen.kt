package com.vju.coffeebox.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vju.coffeebox.data.BookingHistory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(history: List<BookingHistory>) {
    val totalRevenue = history.sumOf { it.totalAmount }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("REVENUE STATISTICS", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        // Sử dụng LazyColumn cho toàn bộ màn hình để biểu đồ và danh sách cùng cuộn
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            //Thẻ tổng doanh thu
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD17B92))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total income", color = Color.White.copy(alpha = 0.8f))
                        Text(
                            text = "${String.format("%,.0f", totalRevenue)} VND",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            //BIỂU ĐỒ DONUT
            item {
                RevenueDonutChart(history = history)
            }

            // Tiêu đề danh sách
            item {
                Text(
                    text = "Transaction history",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Danh sách các giao dịch
            items(history) { booking ->
                TransactionItem(booking)
            }
        }
    }
}

@Composable
fun RevenueDonutChart(history: List<BookingHistory>) {
    val revenueData = history.groupBy { it.boxType }
        .mapValues { it.value.sumOf { item -> item.totalAmount } }

    val totalRevenue = revenueData.values.sum().toFloat()
    val colorMap = mapOf(
        "Study" to Color(0xFF2196F3),
        "Sleep" to Color(0xFFF6C45C),
        "Dating" to Color(0xFFDB3E8C)
    )

    if (totalRevenue == 0f) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // BIỂU ĐỒ DONUT
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                Canvas(modifier = Modifier.size(110.dp)) {
                    var startAngle = -90f
                    revenueData.forEach { (type, amount) ->
                        val sweepAngle = (amount.toFloat() / totalRevenue) * 360f
                        drawArc(
                            color = colorMap[type] ?: Color.Gray,
                            startAngle = startAngle,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = 30f, cap = StrokeCap.Round)
                        )
                        startAngle += sweepAngle
                    }
                }
                Text("Type", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }

            Spacer(modifier = Modifier.width(16.dp))

            //CHÚ THÍCH %
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                revenueData.forEach { (type, amount) ->
                    // Tính toán phần trăm
                    val percentage = (amount.toFloat() / totalRevenue) * 100
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(colorMap[type] ?: Color.Gray, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            // HIỂN THỊ TÊN LOẠI VÀ %
                            Text(
                                text = "$type (${String.format("%.1f%%", percentage)})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "${String.format("%,.0f", amount)}VND",
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 18.dp),
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(booking: BookingHistory) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val dateString = sdf.format(Date(booking.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = booking.boxName, fontWeight = FontWeight.Bold)
                Text(
                    text = "$dateString | ${booking.duration} ${if (booking.isNightRental) "night" else "hour"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Text(
                text = "+${String.format("%,.0f", booking.totalAmount)}đ",
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}