package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val fullName: String,
    val role: String, // "CUSTOMER", "BARBER", "ADMIN"
    val phone: String = "",
    val profilePhoto: String = "",
    val loyaltyPoints: Int = 0,
    val isVerified: Boolean = false,
    val referralCode: String = ""
)

@Entity(tableName = "barber_profiles")
data class BarberProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val shopName: String,
    val bio: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Float = 5.0f,
    val reviewCount: Int = 0,
    val isVerified: Boolean = false,
    val imageUrl: String = ""
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val barberId: Int,
    val name: String,
    val price: Double,
    val durationMinutes: Int,
    val description: String
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val customerName: String,
    val barberId: Int,
    val barberName: String,
    val barberShopName: String,
    val serviceId: Int,
    val serviceName: String,
    val price: Double,
    val appointmentDate: String, // "YYYY-MM-DD"
    val appointmentTime: String, // "HH:MM"
    val status: String, // "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED", "RESCHEDULED"
    val paymentMethod: String, // "CARD", "CASH"
    val paymentStatus: String, // "PAID", "PENDING"
    val notes: String = "",
    val customerRating: Float = 0.0f, // 0 means not rated yet
    val customerReview: String = ""
)

@Entity(tableName = "working_hours")
data class WorkingHoursEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val barberId: Int,
    val dayOfWeek: Int, // 1 = Sunday, 7 = Saturday
    val startTime: String, // "09:00"
    val endTime: String, // "18:00"
    val isAvailable: Boolean = true
)

@Entity(tableName = "favorite_barbers")
data class FavoriteBarberEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val barberId: Int
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingId: Int,
    val senderRole: String, // "CUSTOMER", "BARBER"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
