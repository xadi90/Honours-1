package com.example.data.model

enum class JobCategoryFilter(val labelBn: String) {
    ALL("সব সার্কুলার"),
    GOVT("সরকারি ও বিসিএস"),
    BANK("ব্যাংক ও এনজিও"),
    TEACHING("শিক্ষক ও বিশ্ববিদ্যালয়"),
    PRIVATE("প্রাইভেট ও আইটি")
}

data class JobCircularItem(
    val id: String,
    val title: String,
    val sourceName: String,
    val category: JobCategoryFilter,
    val url: String,
    val summary: String = "",
    val imageUrl: String = "",
    val publishedLabel: String = "",
    val publishedEpochMs: Long = 0L
)

data class JobPortalInfo(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val organization: String,
    val category: JobCategoryFilter,
    val url: String,
    val badgeLabel: String,
    val descriptionBn: String,
    val isGovtOfficial: Boolean = true
)

data class AgeCalculationResult(
    val isValid: Boolean,
    val years: Int = 0,
    val months: Int = 0,
    val days: Int = 0,
    val errorMessage: String = "",
    val standardGovtEligible: Boolean = false,
    val freedomFighterQuotaEligible: Boolean = false
)

data class CvDraftInput(
    val fullName: String = "",
    val headline: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val dateOfBirth: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val degreeTitle: String = "B.S.S. (Honours)",
    val department: String = "Political Science",
    val institution: String = "National University, Bangladesh",
    val cgpaOrResult: String = "",
    val passingYear: String = "",
    val skills: String = "MS Office, Bangla & English Typing, Data Analysis, Communication",
    val objective: String = "জাতীয় বিশ্ববিদ্যালয় থেকে অর্জিত জ্ঞান ও দক্ষতা কাজে লাগিয়ে প্রতিষ্ঠানের উন্নয়ন ও জনসেবায় আন্তরিকভাবে অবদান রাখতে চাই।"
)

enum class NewsCategoryFilter(val labelBn: String) {
    ALL("সব সংবাদ"),
    EDUCATION("শিক্ষা ও ক্যাম্পাস"),
    BANGLADESH("বাংলাদেশ"),
    WORLD("আন্তর্জাতিক"),
    TECH("বিজ্ঞান ও প্রযুক্তি")
}

data class NewsArticleItem(
    val id: String,
    val title: String,
    val sourceName: String,
    val category: NewsCategoryFilter,
    val url: String,
    val summary: String = "",
    val imageUrl: String = "",
    val publishedLabel: String = "",
    val publishedEpochMs: Long = 0L
)

data class OnThisDayEventItem(
    val year: Int,
    val text: String,
    val pageTitle: String = "",
    val articleUrl: String = ""
)

data class BcsDailyGkItem(
    val id: String,
    val categoryBn: String,
    val questionBn: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationBn: String
)

data class DistrictLocation(
    val id: String,
    val nameBn: String,
    val cityEn: String,
    val latitude: Double,
    val longitude: Double
)

data class WeatherForecastData(
    val districtNameBn: String,
    val temperatureC: Double,
    val maxTempC: Double,
    val minTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionBn: String,
    val updatedAtLabel: String
)

data class PrayerTimingsData(
    val districtNameBn: String,
    val readableDate: String,
    val hijriDate: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val imsak: String
)

data class CurrencyRatesData(
    val baseCode: String,
    val updatedUtc: String,
    val ratesToBdt: Map<String, Double>
)

data class StudyPlannerTask(
    val id: String,
    val title: String,
    val subject: String = "",
    val isCompleted: Boolean = false
)

data class AttendanceCourse(
    val id: String,
    val courseName: String,
    val attended: Int = 0,
    val totalClasses: Int = 0
) {
    val percentage: Float
        get() = if (totalClasses <= 0) 0f else (attended.toFloat() / totalClasses.toFloat()) * 100f

    fun classesNeededFor75(): Int {
        if (totalClasses <= 0) return 1
        val needed = ((0.75 * totalClasses - attended) / 0.25)
        return if (needed <= 0.0) 0 else kotlin.math.ceil(needed).toInt()
    }

    fun safeSkipsAvailable(): Int {
        if (totalClasses <= 0 || percentage < 75f) return 0
        return kotlin.math.floor((attended / 0.75) - totalClasses).toInt().coerceAtLeast(0)
    }
}

data class EmergencyHelplineInfo(
    val id: String,
    val number: String,
    val titleBn: String,
    val descriptionBn: String,
    val categoryBn: String
)

data class CivicPortalInfo(
    val id: String,
    val titleBn: String,
    val subtitleEn: String,
    val url: String,
    val descriptionBn: String,
    val tagBn: String
)

enum class ExpenseType(val labelBn: String) {
    EXPENSE("খরচ"),
    INCOME("আয় / জমা")
}

data class ExpenseEntry(
    val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val type: ExpenseType,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class QuickNoteItem(
    val id: String,
    val title: String,
    val body: String,
    val tag: String = "সাধারণ",
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class OfficialLetterTemplate(
    val id: String,
    val titleBn: String,
    val categoryBn: String,
    val subjectLine: String,
    val bodyTemplate: String
)

data class VocabFlashcard(
    val id: String,
    val word: String,
    val partOfSpeech: String,
    val meaningBn: String,
    val synonym: String,
    val antonym: String,
    val exampleEn: String
)

data class LandConversionResult(
    val sqFeet: Double,
    val decimalShotangsho: Double,
    val katha: Double,
    val bigha: Double,
    val acre: Double
)

data class EmiCalculationResult(
    val monthlyEmi: Double,
    val totalPayment: Double,
    val totalInterest: Double
)

data class BmiResult(
    val bmi: Double,
    val categoryBn: String,
    val idealMinKg: Double,
    val idealMaxKg: Double,
    val dailyWaterLiters: Double
)

