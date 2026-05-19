package com.example.projectandroid.model

data class RideOption(
    val id: String,
    val name: String,
    val eta: String,
    val price: String,
    val iconResId: Int? = null
)

data class Driver(
    val name: String,
    val rating: Float,
    val carModel: String,
    val plateNumber: String,
    val eta: String
)

data class FareBreakdown(
    val baseFare: String,
    val distanceCharge: String,
    val taxes: String,
    val total: String
)
