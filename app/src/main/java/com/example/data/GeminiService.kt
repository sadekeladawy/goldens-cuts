package com.example.data

import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// --- Simple Moshi-compatible data classes to avoid kotlin-serialization dependency issues ---

data class Part(val text: String? = null)
data class Content(val parts: List<Part>)

data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

data class Candidate(val content: Content?)
data class GenerateContentResponse(val candidates: List<Candidate>?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object HaircutAIRecommender {
    suspend fun getRecommendation(
        faceShape: String,
        hairType: String,
        preference: String,
        historySummary: String,
        language: String // "en" or "ar"
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return if (language == "ar") {
                "⚠️ لم يتم تكوين مفتاح Gemini API في لوحة الأسرار. يرجى إضافته إلى لوحة الأسرار كـ GEMINI_API_KEY لتفعيل التوصيات الذكية للقصات الفاخرة!"
            } else {
                "⚠️ Gemini API Key is not configured in the Secrets Panel. Please add GEMINI_API_KEY to enable AI-powered luxury haircut recommendations!"
            }
        }

        val prompt = if (language == "ar") {
            """
            أنت خبير حلاقة وتصفيف شعر رجالي فاخر عالمي في منصة "Golden Cuts".
            قم بتحليل ملف العميل التالي بدقة واقترح عليه قصة شعر مخصصة مثالية له:
            - شكل الوجه: $faceShape
            - نوع الشعر: $hairType
            - الأسلوب المفضل للعميل: $preference
            - تفاصيل الحجوزات السابقة للعميل: $historySummary

            يرجى صياغة الاستجابة باللغة العربية بأسلوب راقٍ وفاخر (Luxury Black & Gold Style) وتنسيقها بشكل جميل باستخدام نقاط واضحة تحتوي على الآتي:
            1. **اسم قصة الشعر المقترحة**: (بخط عريض معبر وجذاب)
            2. **سبب الاختيار الفني**: (ربط شكل الوجه ونوع الشعر بنقاط القوة والجمال في الوجه لتسوية التناسق)
            3. **تعليمات مخصصة للحلاق الخاص بك**: (على شكل قائمة تنقيبية واضحة للخطوات التقنية، مثل: "اطلب قفل تدرج بمستوى 2 على الجانبين، واترك 3 بوصات في الأعلى")
            4. **المنتج الفاخر الموصى به للتصفيف**: (شمع أو كريم أو بودرة مع طريقة الاستخدام للحفاظ على المظهر مثالي)

            تجنب كلام الحشو واجعل التوصية موجزة، لاهوتية ومفعمة بالرقي والفخامة!
            """.trimIndent()
        } else {
            """
            You are an elite, world-class luxury barber grooming consultant for the "Golden Cuts" platform.
            Analyze the customer's profile below and recommend the absolute perfect tailored haircut for them:
            - Face Shape: $faceShape
            - Hair Type: $hairType
            - Style Preference: $preference
            - Previous booking footprint: $historySummary

            Provide your recommendation in English in a premium, elegant, and concierge tone. Format perfectly with clear markdown sections containing:
            1. **RECOMMENDED MASTERPIECE STYLE**: (Bold, inspiring style name)
            2. **THE DESIGN PHILOSOPHY**: (Artistic reasoning tying the haircut architecture to their specific face shape and hair profile for mathematical facial balance)
            3. **CONCIERGE BARBER DIRECTIVES**: (Clear bullet points of tech specs they should read to their barber: e.g. "Request a high mid-drop skin fade, leaving heavy texture on crown...")
            4. **SIGNATURE CROWNING PRODUCT**: (The exact pomade, clay, or texture dust they should purchase and how to apply it at home)

            Keep the tone clean, professional, and radiating luxury service.
            """.trimIndent()
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are a master luxury grooming assistant. Advise the user beautifully.")))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: (if (language == "ar") "عذراً لم يستطع الذكاء الاصطناعي معالجة الطلب حالياً." else "Unable to generate recommendation at this moment.")
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
}
