package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val password: String
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val password: String,
    
    // Document photo paths / representations
    val idCardFront: String,
    val idCardBack: String,
    val driverLicense: String,
    val selfiePhoto: String,
    
    // Vehicle information
    val carBrand: String,
    val carModel: String,
    val licensePlate: String,
    val carColor: String,
    val carPhoto: String,
    
    // Approval status: pending, approved, rejected
    val approvalStatus: String = "pending"
)

@Entity(tableName = "rides")
data class RideEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val passengerId: Int,
    val passengerName: String,
    val passengerPhone: String,
    val fromAddress: String,
    val toAddress: String,
    val distanceKm: Double,
    val priceTenge: Double,
    
    // status: pending, accepted, arrived, started, completed, cancelled
    val status: String,
    
    val driverId: Int? = null,
    val driverName: String? = null,
    val driverCarInfo: String? = null, // e.g., "Toyota Camry White, 123ABC01"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rideId: Int,
    val amount: Double,
    val paymentMethod: String, // e.g., "Cash", "Card"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rideId: Int,
    val rating: Int, // 1 to 5 stars
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)
