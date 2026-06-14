package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxiDao {
    // --- Passanger User Operations ---
    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): UserEntity?


    // --- Driver Operations ---
    @Query("SELECT * FROM drivers WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getDriverByPhone(phone: String): DriverEntity?

    @Query("SELECT * FROM drivers WHERE email = :email LIMIT 1")
    suspend fun getDriverByEmail(email: String): DriverEntity?

    @Query("SELECT * FROM drivers ORDER BY id DESC")
    fun getAllDriversFlow(): Flow<List<DriverEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity): Long

    @Update
    suspend fun updateDriver(driver: DriverEntity)

    @Query("UPDATE drivers SET approvalStatus = :status WHERE id = :driverId")
    suspend fun updateDriverApprovalStatus(driverId: Int, status: String)

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun getDriverById(id: Int): DriverEntity?


    // --- Ride Operations ---
    @Query("SELECT * FROM rides ORDER BY timestamp DESC")
    fun getAllRidesFlow(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE passengerId = :passengerId ORDER BY timestamp DESC")
    fun PassengerRidesFlow(passengerId: Int): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE driverId = :driverId ORDER BY timestamp DESC")
    fun DriverRidesFlow(driverId: Int): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE status = 'pending' ORDER BY timestamp DESC")
    fun getAvailableActiveRidesFlow(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE id = :id")
    suspend fun getRideById(id: Int): RideEntity?

    @Query("SELECT * FROM rides WHERE passengerId = :passengerId AND status != 'completed' AND status != 'cancelled' ORDER BY timestamp DESC LIMIT 1")
    fun getActivePassengerRideFlow(passengerId: Int): Flow<RideEntity?>

    @Query("SELECT * FROM rides WHERE driverId = :driverId AND status != 'completed' AND status != 'cancelled' ORDER BY timestamp DESC LIMIT 1")
    fun getActiveDriverRideFlow(driverId: Int): Flow<RideEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideEntity): Long

    @Update
    suspend fun updateRide(ride: RideEntity)


    // --- Payments & Reviews ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Query("SELECT * FROM reviews WHERE rideId = :rideId LIMIT 1")
    suspend fun getReviewByRideId(rideId: Int): ReviewEntity?
}
