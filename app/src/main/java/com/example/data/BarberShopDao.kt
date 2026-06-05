package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BarberShopDao {

    // --- Users ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    // --- Barber Profiles ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBarberProfile(profile: BarberProfileEntity): Long

    @Update
    suspend fun updateBarberProfile(profile: BarberProfileEntity)

    @Query("SELECT * FROM barber_profiles WHERE id = :id LIMIT 1")
    suspend fun getBarberProfileById(id: Int): BarberProfileEntity?

    @Query("SELECT * FROM barber_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getBarberProfileByUserId(userId: Int): BarberProfileEntity?

    @Query("SELECT * FROM barber_profiles")
    fun getAllBarbersFlow(): Flow<List<BarberProfileEntity>>

    @Query("SELECT * FROM barber_profiles")
    suspend fun getAllBarbersList(): List<BarberProfileEntity>

    // --- Services ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Query("SELECT * FROM services WHERE barberId = :barberId")
    fun getServicesForBarber(barberId: Int): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services WHERE barberId = :barberId")
    suspend fun getServicesListForBarber(barberId: Int): List<ServiceEntity>

    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteServiceById(id: Int)

    // --- Bookings ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun getBookingById(id: Int): BookingEntity?

    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY appointmentDate DESC, appointmentTime DESC")
    fun getBookingsForCustomer(customerId: Int): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE barberId = :barberId ORDER BY appointmentDate DESC, appointmentTime DESC")
    fun getBookingsForBarber(barberId: Int): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings ORDER BY appointmentDate DESC, appointmentTime DESC")
    fun getAllBookings(): Flow<List<BookingEntity>>

    // --- Working Hours ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkingHours(hours: WorkingHoursEntity): Long

    @Query("SELECT * FROM working_hours WHERE barberId = :barberId")
    fun getWorkingHoursForBarber(barberId: Int): Flow<List<WorkingHoursEntity>>

    @Query("SELECT * FROM working_hours WHERE barberId = :barberId")
    suspend fun getWorkingHoursListForBarber(barberId: Int): List<WorkingHoursEntity>

    // --- Favorites ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteBarberEntity): Long

    @Query("DELETE FROM favorite_barbers WHERE customerId = :customerId AND barberId = :barberId")
    suspend fun deleteFavorite(customerId: Int, barberId: Int)

    @Query("SELECT * FROM favorite_barbers WHERE customerId = :customerId")
    fun getFavoritesForCustomer(customerId: Int): Flow<List<FavoriteBarberEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_barbers WHERE customerId = :customerId AND barberId = :barberId)")
    fun isFavorite(customerId: Int, barberId: Int): Flow<Boolean>

    // --- Chats ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("SELECT * FROM chat_messages WHERE bookingId = :bookingId ORDER BY timestamp ASC")
    fun getChatMessagesByBookingFlow(bookingId: Int): Flow<List<ChatMessageEntity>>
}
