package com.example.cafe_management_app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
    return "${formatter.format(amount)} VND"
}

fun formatOrderTime(timestamp: Long): String {
    return SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale("vi", "VN")).format(Date(timestamp))
}
