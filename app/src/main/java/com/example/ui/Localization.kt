package com.example.ui

object Loc {
    var isArabic = false

    fun t(en: String, ar: String): String {
        return if (isArabic) ar else en
    }

    // --- Main strings ---
    val appName get() = t("Golden Cuts", "قصات ذهبية")
    val tagline get() = t("Luxury Grooming & Styling Concierge", "فخامة رعاية وتصفيف الشعر للرجال")
    
    // --- Roles ---
    val customer get() = t("Grooming Guest", "ضيف الصالون")
    val barber get() = t("Master Barber", "حلاق محترف")
    val admin get() = t("Concierge Admin", "مشرف المنصة")
    
    // --- Authentication ---
    val loginTitle get() = t("Unveil Luxury", "بوابة الفخامة")
    val loginSubtitle get() = t("Sign in to schedule your next premium session", "سجل دخولك لجدولة جلستك الفاخرة القادمة")
    val emailLabel get() = t("Master Key (Email)", "المفتاح الرئيسي (البريد الإللكتروني)")
    val nameLabel get() = t("Your Noble Name", "الاسم الكريم")
    val registerAs get() = t("Grooming Role", "الرتبة في المنصة")
    val loginBtn get() = t("Enter The Parlor", "دخول الصالون")
    val registerBtn get() = t("Initiate Membership", "تسجيل العضوية")
    val noAccount get() = t("New guest?", "هل أنت ضيف جديد؟")
    val hasAccount get() = t("Already a member?", "هل أنت عضو لدينا بالفعل؟")
    val createAccountTitle get() = t("Establish Membership", "تأسيس العضوية")
    val logout get() = t("Depart Parlor", "تسجيل الخروج")
    
    // --- Search & Exploration ---
    val searchPlaceholder get() = t("Search master barbers, locations or services...", "ابحث عن حلاقين، مواقع أو خدمات...")
    val locationFilter get() = t("Location", "الموقع")
    val servicesFilter get() = t("Services", "الخدمات")
    val priceFilter get() = t("Price Rank", "فئة السعر")
    val ratingFilter get() = t("Minimum Rating", "التقييم الأدنى")
    val nearbyTitle get() = t("Elite Parlors Nearby", "الصالونات النخبوية القريبة")
    val verifiedOnly get() = t("Verified Master Barbers", "حلاقون معتمدون فقط")
    val bookNow get() = t("Book Session", "حجز جلسة")
    val favoritesList get() = t("Your Favorites", "قائمتك المفضلة")
    val noFavs get() = t("Your luxury collection is empty.", "مجموعتك المفضلة فارغة حالياً")
    val bio get() = t("Our Story & Philosophy", "قصتنا وفلسفتنا")
    val servicesOffered get() = t("Offered Services", "الخدمات المقدمة")
    val clientReviews get() = t("Client Chronicles (Reviews)", "سجلات الضيوف (التقييمات)")
    val noReviews get() = t("No chronicles left for this master yet.", "لا توجد سجلات تقييم لهذا الحلاق بعد.")
    
    // --- Booking Screen ---
    val selectServices get() = t("Select Services", "اختر الخدمات")
    val selectBarber get() = t("Select Master Barber", "اختر الحلاق المحترف")
    val selectDateTime get() = t("Select Date & Hour", "اختر التاريخ والساعة")
    val paymentTitle get() = t("Secure Gold Checkouts", "بوابة الدفع الذهبية الآمنة")
    val cashOption get() = t("Cash (Pay at Parlor)", "دفع نقدي (في الصالون)")
    val cardOption get() = t("Stripe (Secure Card Reservation)", "بطاقة ائتمانية (حجز عبر Stripe الآمن)")
    val promoLabel get() = t("Promo Code", "كود الخصم (بروموكود)")
    val promoSuccess get() = t("Promo applied successfully! 15% discount.", "تم تطبيق الرمز بنجاح! خصم 15%.")
    val notesLabel get() = t("Grooming Special Requests / Notes", "طلبات خاصة أو ملاحظات للحلاق")
    val checkoutPrice get() = t("Total Premium Price", "السعر الكلي الفاخر")
    val confirmBookingBtn get() = t("Confirm & Fund Session", "تأكيد وتمويل الجلسة")
    val bookingSuccessTitle get() = t("Session Reserved!", "تم تأكيد مقعدك الفاخر!")
    val bookingSuccessSubtitle get() = t("Your master barber has been notified. Live code sent to your mobile.", "تم إشعار حلاقك الخاص. أُرسل رابط اللقاء الوجاهي لهاتفك.")
    val appointmentCode get() = t("Appointment Luxury Pass", "رقم العبور للجلسة")
    val dismiss get() = t("Return To Lounge", "العودة إلى الصالة الرئيسية")
    
    // --- Appointment History & Management ---
    val bookingHistoryTitle get() = t("Your Session Log", "سجل جلساتك")
    val statusPending get() = t("Awaiting Confirmation", "في انتظار التأكيد")
    val statusConfirmed get() = t("Elite Confirmed", "مؤكدة ذهبياً")
    val statusCompleted get() = t("Fulfilled", "مكتملة ومقصوصة")
    val statusCancelled get() = t("Cancelled", "ملغية")
    val statusRescheduled get() = t("Rescheduled", "معاد جدولتها")
    val reschedBtn get() = t("Reschedule Hour", "تعديل موعد الساعة")
    val cancelSessionBtn get() = t("Cancel Session", "إلغاء الجلسة")
    val leaveReviewBtn get() = t("Chronicle Your Experience", "كتابة تقييم لتجربتك")
    val ratingFieldLabel get() = t("Rate execution /5", "قيم جودة العمل /5")
    val reviewFieldLabel get() = t("Leave your elegant thoughts...", "اكتب رأيك الراقي...")
    val submitReviewBtn get() = t("Submit Review", "إرسال التقييم")
    
    // --- Barber Dashboard ---
    val dashboardTitle get() = t("Barber Sanctuary Studio", "أستوديو الحلاق النخبوي")
    val manageHours get() = t("Configure Sanctuary Hours", "تهيئة ساعات العمل ومواعيد التوفر")
    val activeBookings get() = t("Incoming Grooming Requests", "طلبات الحلاقة الواردة")
    val earningsOverview get() = t("Imperial Earnings Analytics", "تحليلات الأرباح الملكية")
    val servicesEdit get() = t("Sculpt Services", "تهيئة أسعار وخدمات القص")
    val customerDatabase get() = t("Patron Registry", "سجل العملاء الأوفياء")
    val accept get() = t("Accept", "قبول")
    val reject get() = t("Reject", "رفض")
    val totalEarnings get() = t("Total Hand-Crafted Income", "مجموع الدخل المصنوع يدوياً")
    val totalConsultations get() = t("Total Styled Patrons", "مجموع الزوار المنسقين")
    val verifyRequired get() = t("Studio Verification Pending", "عضويتك قيد التحقق والتوثيق من الإدارة")
    val workingHoursLabel get() = t("Select active working span", "حدد نطاق التوافر اليومي")
    val addServiceBtn get() = t("Add Gold Service", "إضافة خدمة حلاقة جديدة")
    
    // --- Admin Dashboard ---
    val adminTitle get() = t("Concierge Control Palace", "قصر تحكم المشرف العام")
    val verifyBarbers get() = t("Sanctuary Verification Desk", "مكتب توثيق المحترفين والطلبات")
    val platformAnalytics get() = t("Empire Global Analytics", "تحليلات أداء إمبراطورية الحلاقة")
    val handleDisputes get() = t("Resolve Guest Disputes", "حل نزاعات وتقارير الضيوف")
    val totalUsers get() = t("Total Registered Nobles", "مجموع النبلاء المسجلين")
    val activeBookingsCount get() = t("Global Scheduled Chairs", "إجمالي الكراسي المحجوزة حالياً")
    
    // --- Loyalty & Referral ---
    val loyaltyCardTitle get() = t("Imperial Loyalty Program", "برنامج ولاء العائلة المالكة")
    val pointsText get() = t("Grooming Gold Points", "نقاط الحلاقة الذهبية")
    val rewardsStatus get() = t("Next status reward unlock at 100 points: Free Gold Facial Shave", "الجائزة التالية عند 100 نقطة: قناع الذهب المجاني وصنفرة الوجه")
    val referralBanner get() = t("Invite Friends - Command Rewards", "ادعُ الأصدقاء - واحصد الجوائز")
    val referralDesc get() = t("Share your elite referral code. Both receive 20 gold loyalty points upon their first booked shear session.", "شارك كود الإحالة الفاخر الخاص بك. ستحصل أنت وصديقك على 20 نقطة ولاء ذهبية فور حجز جلستهم الأولى.")
    
    // --- AI Recommendations ---
    val aiTitle get() = t("AI Crown Portraitist", "كاشف وهيئة الوجه بالذكاء الاصطناعي")
    val aiSubtitle get() = t("Generative Gemini Haircut Diagnostics", "توصيات قصات الشعر التوليدية عبر محرك Gemini")
    val aiFaceShapePrompt get() = t("Select Face Structure", "حدد بنية هيكل وجهك الكريم")
    val aiHairTypePrompt get() = t("Select Hair Density/Texture", "حدد كثافة وملمس شعرك")
    val aiPreferencePrompt get() = t("Select Preferred Aura / Style", "حدد الهالة والنمط المفضل للقص")
    val getAiRecommendationBtn get() = t("Initiate AI Crown Analysis", "ابدأ التحليل الذكي للتاج الرأسي")
    val virtualSelfie get() = t("Virtual Premium Selfie Scanner", "ماسح صورة السيلفي الفاخرة الافتراضي")
    val scanningComplete get() = t("Virtual Scan: Chiseled jawline detected.", "المسح الافتراضي: تم الكشف عن عظم فك منحوت بنجاح.")
    
    // --- Conversational Chat ---
    val chatTitle get() = t("Guest Sanctuary Direct Chat", "الدردشة المباشرة والخاصة مع الحلاق")
    val writeMessage get() = t("Send secure encrypted message...", "أرسل رسالة فورية مشفرة...")
}
