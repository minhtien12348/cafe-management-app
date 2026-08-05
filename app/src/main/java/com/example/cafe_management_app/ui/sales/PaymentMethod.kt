package com.example.cafe_management_app.ui.sales

object PaymentMethod {
    const val CASH = "Cash"
    const val CARD = "Card"
    const val TRANSFER = "Transfer"
    const val QR = "QR Code"

    val ALL = listOf(CASH, CARD, TRANSFER, QR)
}
