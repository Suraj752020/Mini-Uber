package com.example.projectandroid.model

data class RideOption(
    val id: String,
    val name: String,
    val eta: String,
    val price: String,
    val iconResId: Int? = null,
    val capacity: String = "4 seats",
    val description: String = "Affordable, everyday rides"
)

data class Driver(
    val name: String,
    val rating: Float,
    val carModel: String,
    val plateNumber: String,
    val eta: String,
    val phone: String = "+91 98765 43210"
)

data class FareBreakdown(
    val baseFare: String,
    val distanceCharge: String,
    val taxes: String,
    val discount: String = "₹0",
    val total: String
)

data class UserProfile(
    val name: String = "Suraj Sharma",
    val email: String = "suraj.sharma@example.com",
    val phone: String = "+91 98765 43210",
    val rating: Float = 4.92f,
    val totalRides: Int = 48,
    val walletBalance: Double = 650.00,
    val rewardsPoints: Int = 1280,
    val memberTier: String = "Gold Member"
)

data class SavedPlace(
    val id: String,
    val title: String,
    val address: String,
    val iconType: String, // "home", "work", "favorite"
    val lat: Double,
    val lng: Double
)

data class RecentTrip(
    val id: String,
    val destination: String,
    val date: String,
    val fare: String,
    val status: String,
    val driverName: String,
    val rideType: String
)

data class RentalVehicle(
    val id: String,
    val name: String,
    val type: String, // "Car" or "Bike"
    val dailyRate: String,
    val transmission: String, // "Manual", "Automatic"
    val seats: String,
    val rating: Float,
    val distanceAway: String,
    val isAvailable: Boolean = true
)
