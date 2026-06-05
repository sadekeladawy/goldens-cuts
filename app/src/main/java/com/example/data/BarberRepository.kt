package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class BarberRepository(private val dao: BarberShopDao) {

    // --- Flows exposed to UI ---
    val allBarbers: Flow<List<BarberProfileEntity>> = dao.getAllBarbersFlow()
    val allBookings: Flow<List<BookingEntity>> = dao.getAllBookings()

    fun getBookingsForCustomer(customerId: Int): Flow<List<BookingEntity>> =
        dao.getBookingsForCustomer(customerId)

    fun getBookingsForBarber(barberId: Int): Flow<List<BookingEntity>> =
        dao.getBookingsForBarber(barberId)

    fun getServicesForBarber(barberId: Int): Flow<List<ServiceEntity>> =
        dao.getServicesForBarber(barberId)

    fun getWorkingHoursForBarber(barberId: Int): Flow<List<WorkingHoursEntity>> =
        dao.getWorkingHoursForBarber(barberId)

    fun getFavoritesForCustomer(customerId: Int): Flow<List<FavoriteBarberEntity>> =
        dao.getFavoritesForCustomer(customerId)

    fun isFavorite(customerId: Int, barberId: Int): Flow<Boolean> =
        dao.isFavorite(customerId, barberId)

    fun getChatMessages(bookingId: Int): Flow<List<ChatMessageEntity>> =
        dao.getChatMessagesByBookingFlow(bookingId)

    // --- Suspend operations ---
    suspend fun getUserById(id: Int): UserEntity? = withContext(Dispatchers.IO) {
        dao.getUserById(id)
    }

    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        dao.getUserByEmail(email)
    }

    suspend fun registerUser(user: UserEntity): Long = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun updateUserProfile(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.updateUser(user)
    }

    suspend fun getBarberProfileByUserId(userId: Int): BarberProfileEntity? = withContext(Dispatchers.IO) {
        dao.getBarberProfileByUserId(userId)
    }

    suspend fun saveBarberProfile(profile: BarberProfileEntity): Long = withContext(Dispatchers.IO) {
        dao.insertBarberProfile(profile)
    }

    suspend fun updateBarberProfile(profile: BarberProfileEntity) = withContext(Dispatchers.IO) {
        dao.updateBarberProfile(profile)
    }

    suspend fun addService(service: ServiceEntity) = withContext(Dispatchers.IO) {
        dao.insertService(service)
    }

    suspend fun deleteService(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteServiceById(id)
    }

    suspend fun createBooking(booking: BookingEntity): Long = withContext(Dispatchers.IO) {
        // Increment user loyalty points on booking creation
        dao.getUserById(booking.customerId)?.let { user ->
            dao.updateUser(user.copy(loyaltyPoints = user.loyaltyPoints + 15)) // 15 points per book!
        }
        dao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: BookingEntity) = withContext(Dispatchers.IO) {
        dao.updateBooking(booking)
    }

    suspend fun toggleFavorite(customerId: Int, barberId: Int) = withContext(Dispatchers.IO) {
        val favorites = dao.getFavoritesForCustomer(customerId).first()
        val exists = favorites.any { it.barberId == barberId }
        if (exists) {
            dao.deleteFavorite(customerId, barberId)
        } else {
            dao.insertFavorite(FavoriteBarberEntity(customerId = customerId, barberId = barberId))
        }
    }

    suspend fun addChatMessage(msg: ChatMessageEntity) = withContext(Dispatchers.IO) {
        dao.insertChatMessage(msg)
    }

    // --- Pre-populate DB with premium items if empty ---
    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        val existing = dao.getAllBarbersList()
        if (existing.isNotEmpty()) return@withContext

        // Create some default users who are barbers
        val barberUser1Id = dao.insertUser(
            UserEntity(
                email = "ahmed.scissor@goldencuts.com",
                fullName = "Ahmed El-Khoury",
                role = "BARBER",
                phone = "+966 50 123 4567",
                profilePhoto = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=400",
                isVerified = true,
                referralCode = "AHMDG4"
            )
        ).toInt()

        val barberUser2Id = dao.insertUser(
            UserEntity(
                email = "marcus.blade@goldencuts.com",
                fullName = "Marcus 'Blade' Sterling",
                role = "BARBER",
                phone = "+971 50 765 4321",
                profilePhoto = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=400",
                isVerified = true,
                referralCode = "MRCSB8"
            )
        ).toInt()

        val barberUser3Id = dao.insertUser(
            UserEntity(
                email = "samir.oasis@goldencuts.com",
                fullName = "Samir Al-Mansour",
                role = "BARBER",
                phone = "+966 55 987 6543",
                profilePhoto = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=400",
                isVerified = true,
                referralCode = "SAMIR9"
            )
        ).toInt()

        // Create standard customer
        dao.insertUser(
            UserEntity(
                email = "demo@example.com",
                fullName = "Sharif Al-Otaibi",
                role = "CUSTOMER",
                phone = "+966 54 000 1111",
                loyaltyPoints = 45,
                isVerified = false,
                referralCode = "DEMO55"
            )
        )

        // Create Admin user
        dao.insertUser(
            UserEntity(
                email = "admin@goldencuts.com",
                fullName = "System Administrator",
                role = "ADMIN",
                phone = "+1 800 555 GOLD",
                isVerified = true
            )
        )

        // Add Barber Profiles
        val p1Id = dao.insertBarberProfile(
            BarberProfileEntity(
                userId = barberUser1Id,
                shopName = "The Golden Scissor Lounge",
                bio = "A master-level grooming experience. Specializing in high-contrast skin fades, hot towel infusions, and traditional goldrazor face massages.",
                locationName = "Riyadh Boulevard, Riyadh",
                latitude = 24.7742,
                longitude = 46.7385,
                rating = 4.9f,
                reviewCount = 58,
                isVerified = true,
                imageUrl = "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?w=500"
            )
        ).toInt()

        val p2Id = dao.insertBarberProfile(
            BarberProfileEntity(
                userId = barberUser2Id,
                shopName = "Royal Blade Parlor",
                bio = "Ancient Turkish blade alignment meets modern urban styling. Sip on espresso or relax under gold facial steam masks.",
                locationName = "Dubai Marina Luxury G17, Dubai",
                latitude = 25.0805,
                longitude = 55.1403,
                rating = 4.8f,
                reviewCount = 42,
                isVerified = true,
                imageUrl = "https://images.unsplash.com/photo-1621605815971-fbc98d665033?w=500"
            )
        ).toInt()

        val p3Id = dao.insertBarberProfile(
            BarberProfileEntity(
                userId = barberUser3Id,
                shopName = "Gentleman’s Oasis Spa",
                bio = "Unwind in true comfort. Offering shear-only classic styles, charcoal detoxification, scalp nutrition treatment, and luxury organic beard therapy.",
                locationName = "Tahlia Street, Jeddah",
                latitude = 21.5433,
                longitude = 39.1727,
                rating = 4.7f,
                reviewCount = 31,
                isVerified = false,
                imageUrl = "https://images.unsplash.com/photo-1599351431202-1e0f0137899a?w=500"
            )
        ).toInt()

        // Services for Ahmed Profile (p1)
        dao.insertService(ServiceEntity(barberId = p1Id, name = "Golden Scissors Signature Fade", price = 120.0, durationMinutes = 45, description = "A modern precision edge hair grooming, finished with raw alignment oils and gold hair spray."))
        dao.insertService(ServiceEntity(barberId = p1Id, name = "Royal Hot Towel Shave", price = 80.0, durationMinutes = 30, description = "Warm lavender steam towels, deep face oil lathering, finished with real luxury traditional double-edge safety blades."))
        dao.insertService(ServiceEntity(barberId = p1Id, name = "Ultimate Grooming Package", price = 180.0, durationMinutes = 75, description = "Golden haircut, classic hot towel shave, ear/nose waxing, scalp detox, and VIP refreshing skin toner."))

        // Services for Marcus Profile (p2)
        dao.insertService(ServiceEntity(barberId = p2Id, name = "Imperial Beard Sculpting", price = 90.0, durationMinutes = 35, description = "Beard trim with detailing, lined with traditional Turkish blade and massaged with premium dynamic sandalwood oils."))
        dao.insertService(ServiceEntity(barberId = p2Id, name = "Exquisite Charcoal Facial", price = 70.0, durationMinutes = 30, description = "Deep charcoal pore vacuuming mask, gold leaf vapor steam, finished with moisturizing hyaluronic acid gel."))

        // Services for Samir Profile (p3)
        dao.insertService(ServiceEntity(barberId = p3Id, name = "Classic Scissor Silhouette", price = 100.0, durationMinutes = 40, description = "A full shear hand-cropped hair styling tailored to fit your skull alignment, standard wash, and clean blow-dry."))
        dao.insertService(ServiceEntity(barberId = p3Id, name = "Antioxidant Scalp Massage", price = 60.0, durationMinutes = 20, description = "Stress relieving pressure point head rub with organic tea tree and rosemary extracts to increase hair density."))

        // Create Working Hours (All week)
        for (barberId in listOf(p1Id, p2Id, p3Id)) {
            for (day in 1..7) {
                dao.insertWorkingHours(
                    WorkingHoursEntity(
                        barberId = barberId,
                        dayOfWeek = day,
                        startTime = "09:00",
                        endTime = "21:00",
                        isAvailable = true
                    )
                )
            }
        }

        // Add sample booking histories & reviews
        dao.insertBooking(
            BookingEntity(
                customerId = 5, // Demo customer user ID
                customerName = "Sharif Al-Otaibi",
                barberId = p1Id,
                barberName = "Ahmed El-Khoury",
                barberShopName = "The Golden Scissor Lounge",
                serviceId = 1,
                serviceName = "Golden Scissors Signature Fade",
                price = 120.0,
                appointmentDate = "2026-06-01",
                appointmentTime = "14:30",
                status = "COMPLETED",
                paymentMethod = "CARD",
                paymentStatus = "PAID",
                notes = "Keep sideburns medium length",
                customerRating = 5.0f,
                customerReview = "Absolutely spectacular. Best razor fade I have ever had! أحمد is a master of his craft. Loved the espresso as well!"
            )
        )

        dao.insertBooking(
            BookingEntity(
                customerId = 5,
                customerName = "Sharif Al-Otaibi",
                barberId = p2Id,
                barberName = "Marcus 'Blade' Sterling",
                barberShopName = "Royal Blade Parlor",
                serviceId = 4,
                serviceName = "Imperial Beard Sculpting",
                price = 90.0,
                appointmentDate = "2026-05-24",
                appointmentTime = "11:00",
                status = "COMPLETED",
                paymentMethod = "CASH",
                paymentStatus = "PAID",
                notes = "First-time beard detailing",
                customerRating = 4.0f,
                customerReview = "Great Turkish razor trim and beautiful gold facial steam. Will definitely return!"
            )
        )
    }
}
