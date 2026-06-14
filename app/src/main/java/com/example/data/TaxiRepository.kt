package com.example.data

import kotlinx.coroutines.flow.Flow

class TaxiRepository(private val taxiDao: TaxiDao) {

    // --- Passenger User operations ---
    suspend fun getUserByPhone(phone: String): UserEntity? = taxiDao.getUserByPhone(phone)
    suspend fun insertUser(user: UserEntity): Long = taxiDao.insertUser(user)
    suspend fun getUserById(id: Int): UserEntity? = taxiDao.getUserById(id)

    // --- Driver operations ---
    suspend fun getDriverByPhone(phone: String): DriverEntity? = taxiDao.getDriverByPhone(phone)
    suspend fun getDriverByEmail(email: String): DriverEntity? = taxiDao.getDriverByEmail(email)
    fun getAllDrivers(): Flow<List<DriverEntity>> = taxiDao.getAllDriversFlow()
    suspend fun insertDriver(driver: DriverEntity): Long = taxiDao.insertDriver(driver)
    suspend fun updateDriver(driver: DriverEntity) = taxiDao.updateDriver(driver)
    suspend fun updateDriverApproval(driverId: Int, status: String) = taxiDao.updateDriverApprovalStatus(driverId, status)
    suspend fun getDriverById(id: Int): DriverEntity? = taxiDao.getDriverById(id)

    // --- Ride operations ---
    fun getAllRides(): Flow<List<RideEntity>> = taxiDao.getAllRidesFlow()
    fun getPassengerRides(passengerId: Int): Flow<List<RideEntity>> = taxiDao.PassengerRidesFlow(passengerId)
    fun getDriverRides(driverId: Int): Flow<List<RideEntity>> = taxiDao.DriverRidesFlow(driverId)
    fun getAvailableActiveRides(): Flow<List<RideEntity>> = taxiDao.getAvailableActiveRidesFlow()
    suspend fun getRideById(id: Int): RideEntity? = taxiDao.getRideById(id)
    
    fun getActivePassengerRide(passengerId: Int): Flow<RideEntity?> = taxiDao.getActivePassengerRideFlow(passengerId)
    fun getActiveDriverRide(driverId: Int): Flow<RideEntity?> = taxiDao.getActiveDriverRideFlow(driverId)

    suspend fun insertRide(ride: RideEntity): Long = taxiDao.insertRide(ride)
    suspend fun updateRide(ride: RideEntity) = taxiDao.updateRide(ride)

    // --- Payments & Reviews ---
    suspend fun insertPayment(payment: PaymentEntity): Long = taxiDao.insertPayment(payment)
    suspend fun insertReview(review: ReviewEntity): Long = taxiDao.insertReview(review)
    suspend fun getReviewByRideId(rideId: Int): ReviewEntity? = taxiDao.getReviewByRideId(rideId)
}
