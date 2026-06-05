package com.example.viewmodel

import android.app.Application
import com.example.ui.Loc
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GroomingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = BarberRepository(db.barberShopDao())

    // --- Active Admin/User States ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentBarberProfile = MutableStateFlow<BarberProfileEntity?>(null)
    val currentBarberProfile: StateFlow<BarberProfileEntity?> = _currentBarberProfile.asStateFlow()

    // --- Search & Exploration Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _locationFilter = MutableStateFlow("")
    val locationFilter: StateFlow<String> = _locationFilter.asStateFlow()

    private val _priceFilter = MutableStateFlow<Double?>(null)
    val priceFilter: StateFlow<Double?> = _priceFilter.asStateFlow()

    private val _minRatingFilter = MutableStateFlow<Float?>(null)
    val minRatingFilter: StateFlow<Float?> = _minRatingFilter.asStateFlow()

    private val _verifiedOnlyFilter = MutableStateFlow(false)
    val verifiedOnlyFilter: StateFlow<Boolean> = _verifiedOnlyFilter.asStateFlow()

    // --- Exposed Data Flows from Room ---
    val allBarbers: StateFlow<List<BarberProfileEntity>> = repository.allBarbers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerBookings: StateFlow<List<BookingEntity>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getBookingsForCustomer(user.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val barberBookings: StateFlow<List<BookingEntity>> = _currentBarberProfile
        .filterNotNull()
        .flatMapLatest { profile -> repository.getBookingsForBarber(profile.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI recommendation results state ---
    private val _aiRecommendation = MutableStateFlow<String?>(null)
    val aiRecommendation: StateFlow<String?> = _aiRecommendation.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Chat Room state ---
    private val _activeBookingForChat = MutableStateFlow<BookingEntity?>(null)
    val activeBookingForChat: StateFlow<BookingEntity?> = _activeBookingForChat.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessageEntity>> = _activeBookingForChat
        .filterNotNull()
        .flatMapLatest { booking -> repository.getChatMessages(booking.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Favorites list for current guest ---
    val favoriteBarberIds: StateFlow<Set<Int>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getFavoritesForCustomer(user.id) }
        .map { list -> list.map { it.barberId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    init {
        // Ensure Database pre-population runs safely on startup
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // --- Search / Filter set helpers ---
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setLocationFilter(loc: String) { _locationFilter.value = loc }
    fun setPriceFilter(price: Double?) { _priceFilter.value = price }
    fun setMinRatingFilter(rating: Float?) { _minRatingFilter.value = rating }
    fun setVerifiedOnly(onlyVerified: Boolean) { _verifiedOnlyFilter.value = onlyVerified }

    // --- Authentication ---
    fun authenticate(email: String, fullName: String, role: String) {
        viewModelScope.launch {
            // Check if user exists
            var user = repository.getUserByEmail(email)
            if (user == null) {
                // Register new user
                val newUserId = repository.registerUser(
                    UserEntity(
                        email = email,
                        fullName = fullName,
                        role = role,
                        referralCode = "REF${(100000..999999).random()}"
                    )
                )
                user = repository.getUserById(newUserId.toInt())
            } else {
                // Update existing user with name or role matching if necessary
                if (user.fullName != fullName || user.role != role) {
                    val updated = user.copy(fullName = fullName, role = role)
                    repository.updateUserProfile(updated)
                    user = updated
                }
            }

            _currentUser.value = user

            // If user is barber, fetch or create their shop profile
            if (role == "BARBER" && user != null) {
                var profile = repository.getBarberProfileByUserId(user.id)
                if (profile == null) {
                    // Create base default barbershop profile
                    val newProfileId = repository.saveBarberProfile(
                        BarberProfileEntity(
                            userId = user.id,
                            shopName = "${fullName}'s Grooming Parlor",
                            bio = "Welcome to my sanctuary. Standard precision cuts and warm aromatherapy lathers tailored around classic shapes.",
                            locationName = "Tahlia Boulevard, Riyadh",
                            latitude = 24.7136,
                            longitude = 46.6753,
                            imageUrl = "https://images.unsplash.com/photo-1585747860715-2ba37e788b70?w=500",
                            isVerified = false
                        )
                    )
                    profile = repository.getBarberProfileByUserId(user.id)
                }
                _currentBarberProfile.value = profile
            } else {
                _currentBarberProfile.value = null
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentBarberProfile.value = null
        _aiRecommendation.value = null
    }

    // --- Booking actions ---
    fun bookAppointment(
        barber: BarberProfileEntity,
        service: ServiceEntity,
        date: String,
        time: String,
        notes: String,
        paymentMethod: String,
        referralCodeAttempt: String = ""
    ) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            val booking = BookingEntity(
                customerId = customer.id,
                customerName = customer.fullName,
                barberId = barber.id,
                barberName = barber.shopName,
                barberShopName = barber.shopName,
                serviceId = service.id,
                serviceName = service.name,
                price = service.price,
                appointmentDate = date,
                appointmentTime = time,
                status = "PENDING", // Awaiting barber confirmation
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "CARD") "PAID" else "PENDING",
                notes = notes
            )
            repository.createBooking(booking)

            // Grant referral points if code is matched
            if (referralCodeAttempt.isNotEmpty()) {
                val dbUsersFlow = db.barberShopDao().getAllUsers()
                // Safely grab users
                val list = dbUsersFlow.first()
                val match = list.find { it.referralCode.lowercase() == referralCodeAttempt.lowercase() }
                if (match != null) {
                    db.barberShopDao().updateUser(match.copy(loyaltyPoints = match.loyaltyPoints + 20))
                    // Also reward the current client
                    db.barberShopDao().updateUser(customer.copy(loyaltyPoints = customer.loyaltyPoints + 20))
                    // Let's reload current user
                    _currentUser.value = db.barberShopDao().getUserById(customer.id)
                }
            }
        }
    }

    fun updateBookingStatus(booking: BookingEntity, nextStatus: String) {
        viewModelScope.launch {
            val updated = booking.copy(status = nextStatus)
            repository.updateBooking(updated)
        }
    }

    fun rescheduleBooking(booking: BookingEntity, nextDate: String, nextTime: String) {
        viewModelScope.launch {
            val updated = booking.copy(
                appointmentDate = nextDate,
                appointmentTime = nextTime,
                status = "RESCHEDULED"
            )
            repository.updateBooking(updated)
        }
    }

    fun submitBookingReview(booking: BookingEntity, rating: Float, comment: String) {
        viewModelScope.launch {
            // Update booking with the rating & review
            val updatedBooking = booking.copy(
                customerRating = rating,
                customerReview = comment,
                status = "COMPLETED"
            )
            repository.updateBooking(updatedBooking)

            // Recalculate average rating of the barber
            val barber = db.barberShopDao().getBarberProfileById(booking.barberId) ?: return@launch
            val bookings = repository.allBookings.first().filter { it.barberId == barber.id && it.customerRating > 0f }
            
            // Collect total sum
            val count = bookings.size + 1
            val sum = bookings.sumOf { it.customerRating.toDouble() } + rating
            val averageRating = (sum / count).toFloat()

            onUpdateBarberProfileRating(barber.id, averageRating, count)
        }
    }

    private suspend fun onUpdateBarberProfileRating(barberId: Int, rating: Float, reviewCount: Int) {
        val profile = db.barberShopDao().getBarberProfileById(barberId) ?: return
        repository.updateBarberProfile(profile.copy(rating = rating, reviewCount = reviewCount))
    }

    fun toggleFavorite(barberId: Int) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            repository.toggleFavorite(customer.id, barberId)
        }
    }

    // --- Barber-specific actions ---
    fun updateBarberBioAndLocation(bioText: String, location: String) {
        viewModelScope.launch {
            val profile = _currentBarberProfile.value ?: return@launch
            val updated = profile.copy(bio = bioText, locationName = location)
            repository.updateBarberProfile(updated)
            _currentBarberProfile.value = updated
        }
    }

    fun addNewService(name: String, price: Double, duration: Int, desc: String) {
        viewModelScope.launch {
            val profile = _currentBarberProfile.value ?: return@launch
            val service = ServiceEntity(
                barberId = profile.id,
                name = name,
                price = price,
                durationMinutes = duration,
                description = desc
            )
            repository.addService(service)
        }
    }

    fun removeService(id: Int) {
        viewModelScope.launch {
            repository.deleteService(id)
        }
    }

    // --- Admin-specific actions ---
    fun verifyBarberProfile(profileId: Int, state: Boolean) {
        viewModelScope.launch {
            val profile = db.barberShopDao().getBarberProfileById(profileId) ?: return@launch
            val updated = profile.copy(isVerified = state)
            repository.updateBarberProfile(updated)
        }
    }

    // --- AI Haircut recommendation ---
    fun getAiHaircutRecommendation(faceShape: String, hairType: String, preference: String, language: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiRecommendation.value = null

            // Build historical context from past bookings
            val pastBookings = customerBookings.value.filter { it.status == "COMPLETED" }
            val historyContext = if (pastBookings.isEmpty()) {
                "First-time styled guest. No previous cut history in database."
            } else {
                pastBookings.joinToString { "- Selected style '${it.serviceName}' on ${it.appointmentDate} priced SAR ${it.price}" }
            }

            // Request from API client
            val result = HaircutAIRecommender.getRecommendation(
                faceShape = faceShape,
                hairType = hairType,
                preference = preference,
                historySummary = historyContext,
                language = language
            )

            _aiRecommendation.value = result
            _isAiLoading.value = false
        }
    }

    // --- Services Access ---
    fun getServicesForBarber(barberId: Int): Flow<List<ServiceEntity>> = repository.getServicesForBarber(barberId)

    // --- Chat integration ---
    fun openChatRoom(booking: BookingEntity?) {
        _activeBookingForChat.value = booking
    }

    fun sendChatMessage(messageText: String, role: String) {
        viewModelScope.launch {
            val booking = _activeBookingForChat.value ?: return@launch
            val customerMsg = ChatMessageEntity(
                bookingId = booking.id,
                senderRole = role,
                message = messageText
            )
            repository.addChatMessage(customerMsg)

            // If customer sends, simulate an automated friendly response from the master barber as requested!
            if (role == "CUSTOMER") {
                delay(1200) // Realistic typing delay!
                val sampleReplies = listOf(
                    "Greetings from the chair! I have noted this special request down on your booking passport. See you soon!",
                    "A magnificent choice! I'm prepping the warm oil infusion and razor balance right now. Travel safely!",
                    "Excellent details. We'll consult together on the face-frame geometry when you sit down. Looking forward to our session!"
                )
                val replyText = sampleReplies.random()
                val arabicReplyText = when (replyText) {
                    sampleReplies[0] -> "تحياتي الحارة! لقد قمت بتدوين طلبك الخاص في سجل الحجز الخاص بك ليكون جاهزاً. أراك قريباً!"
                    sampleReplies[1] -> "اختيار ممتاز ومميز! أقوم الآن بتدفئة غلاية الزيوت وأمواس توازن العناية. نصل بالسلامة!"
                    else -> "تفاصيل رائعة. سنتشاور معاً حول هندسة إطار الوجه والقصة المناسبة بمجرد جلوسك على كرسي الصالون الفاخر. أتطلع لجلستنا الموقرة!"
                }

                val barberMsg = ChatMessageEntity(
                    bookingId = booking.id,
                    senderRole = "BARBER",
                    message = if (Loc.isArabic) arabicReplyText else replyText
                )
                repository.addChatMessage(barberMsg)
            }
        }
    }
}
