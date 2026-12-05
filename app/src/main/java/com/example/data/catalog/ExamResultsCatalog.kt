package com.example.data.catalog

import com.example.data.model.ExamResultCategory
import com.example.data.model.ExamResultPortal

object ExamResultsCatalog {

    val portals: List<ExamResultPortal> = listOf(
        ExamResultPortal(
            id = "nu_results_main",
            titleBn = "জাতীয় বিশ্ববিদ্যালয় রেজাল্ট (মূল সার্ভার)",
            titleEn = "National University Official Results Archive",
            category = ExamResultCategory.NU,
            badgeLabel = "NU Honours / Degree / Masters",
            descriptionBn = "অনার্স ১ম–৪র্থ বর্ষ, কনসোলিডেটেড সিজিপিএ, ডিগ্রি পাস, মাস্টার্স ও প্রফেশনাল পরীক্ষার রেজাল্ট ও মার্কশিট দেখুন।",
            url = "https://results.nu.ac.bd/",
            secondaryUrl = "https://result.nu.ac.bd/"
        ),
        ExamResultPortal(
            id = "nu_results_mirror",
            titleBn = "জাতীয় বিশ্ববিদ্যালয় রেজাল্ট (সার্ভার-২)",
            titleEn = "NU Results Portal Server 2",
            category = ExamResultCategory.NU,
            badgeLabel = "Fast Mirror",
            descriptionBn = "ফলাফল প্রকাশের দিন মূল সার্ভার ব্যস্ত থাকলে এই বিকল্প সরকারি সার্ভারে রোল ও রেজিস্ট্রেশন নম্বর দিয়ে ফলাফল দেখুন।",
            url = "https://result.nu.ac.bd/",
            secondaryUrl = "https://results.nu.ac.bd/"
        ),
        ExamResultPortal(
            id = "nu_admission_result",
            titleBn = "জাতীয় বিশ্ববিদ্যালয় ভর্তি রেজাল্ট (NU Admission)",
            titleEn = "NU Honours & Masters Admission Portal",
            category = ExamResultCategory.ADMISSION,
            badgeLabel = "NU Admission",
            descriptionBn = "অনার্স, ডিগ্রি ও প্রফেশনাল ভর্তি পরীক্ষার মেধাতালিকা, রিলিজ স্লিপ ও কলেজ ফলাফল দেখুন।",
            url = "https://www.nu.ac.bd/admissions/",
            secondaryUrl = "https://www.nu.ac.bd/"
        ),
        ExamResultPortal(
            id = "eboard_results",
            titleBn = "এসএসসি, এইচএসসি, দাখিল ও আলিম রেজাল্ট (মার্কশিটসহ)",
            titleEn = "Web-Based Education Board Result System (eboardresults)",
            category = ExamResultCategory.BOARD,
            badgeLabel = "SSC / HSC / Dakhil / Alim",
            descriptionBn = "ঢাকা, রাজশাহী, কুমিল্লা, যশোর, চট্টগ্রাম, বরিশাল, সিলেট, দিনাজপুর, ময়মনসিংহ, মাদরাসা ও কারিগরি বোর্ডের নম্বরসহ পূর্ণাঙ্গ মার্কশিট।",
            url = "https://www.eboardresults.com/v2/home",
            secondaryUrl = "https://eboardresults.com/app/stud/"
        ),
        ExamResultPortal(
            id = "eboard_institution",
            titleBn = "শিক্ষা বোর্ড ফলাফল — দ্রুত ফর্ম (সার্ভার-২)",
            titleEn = "Education Board Student Result Lookup",
            category = ExamResultCategory.BOARD,
            badgeLabel = "Board Marksheet",
            descriptionBn = "যেকোনো সালের জেএসসি, এসএসসি, এইচএসসি, দাখিল ও আলিম পরীক্ষার বিস্তারিত বিষয়ভিত্তিক গ্রেড ও ফলাফল।",
            url = "https://eboardresults.com/app/stud/",
            secondaryUrl = "https://www.eboardresults.com/v2/home"
        ),
        ExamResultPortal(
            id = "bteb_results",
            titleBn = "বাংলাদেশ কারিগরি শিক্ষা বোর্ড (BTEB / পলিটেকনিক)",
            titleEn = "Bangladesh Technical Education Board Results",
            category = ExamResultCategory.TECHNICAL,
            badgeLabel = "Diploma / BTEB",
            descriptionBn = "ডিপ্লোমা-ইন-ইঞ্জিনিয়ারিং, এইচএসসি (বিএমটি), ভোকেশনাল ও পলিটেকনিক ইনস্টিটিউটের ফলাফল।",
            url = "https://result.bteb.gov.bd/"
        ),
        ExamResultPortal(
            id = "medical_admission_dghs",
            titleBn = "মেডিকেল ও ডেন্টাল ভর্তি রেজাল্ট (DGME / DGHS)",
            titleEn = "MBBS & BDS Admission Result Portal",
            category = ExamResultCategory.ADMISSION,
            badgeLabel = "Medical / MBBS",
            descriptionBn = "সরকারি-বেসরকারি মেডিকেল (MBBS) ও ডেন্টাল (BDS) ভর্তি পরীক্ষার মেরিট লিস্ট ও ফলাফল।",
            url = "https://result.dghs.gov.bd/",
            secondaryUrl = "https://dgme.teletalk.com.bd/"
        ),
        ExamResultPortal(
            id = "du_admission",
            titleBn = "ঢাকা বিশ্ববিদ্যালয় ভর্তি ফলাফল (DU)",
            titleEn = "University of Dhaka Admission Portal",
            category = ExamResultCategory.ADMISSION,
            badgeLabel = "Dhaka University",
            descriptionBn = "ঢাকা বিশ্ববিদ্যালয়ের সকল ইউনিটের ভর্তি পরীক্ষার ফলাফল, নোটিশ ও সাক্ষাৎকার তথ্য।",
            url = "https://admission.eis.du.ac.bd/"
        ),
        ExamResultPortal(
            id = "cu_ju_admission",
            titleBn = "চট্টগ্রাম ও জাহাঙ্গীরনগর বিশ্ববিদ্যালয় ভর্তি রেজাল্ট",
            titleEn = "CU & JU Admission Result Portals",
            category = ExamResultCategory.ADMISSION,
            badgeLabel = "CU / JU",
            descriptionBn = "চট্টগ্রাম বিশ্ববিদ্যালয় (CU) ও জাহাঙ্গীরনগর বিশ্ববিদ্যালয় (JU) ভর্তি ফলাফল ও মেধাতালিকা।",
            url = "https://admission.cu.ac.bd/",
            secondaryUrl = "https://juniv.edu/"
        )
    )

    val boardSmsCodes: List<Pair<String, String>> = listOf(
        "DHA" to "ঢাকা (Dhaka)",
        "RAJ" to "রাজশাহী (Rajshahi)",
        "COM" to "কুমিল্লা (Cumilla)",
        "JES" to "যশোর (Jashore)",
        "CHI" to "চট্টগ্রাম (Chattogram)",
        "BAR" to "বরিশাল (Barishal)",
        "SYL" to "সিলেট (Sylhet)",
        "DIN" to "দিনাজপুর (Dinajpur)",
        "MYM" to "ময়মনসিংহ (Mymensingh)",
        "MAD" to "মাদরাসা (Madrasah)",
        "TEC" to "কারিগরি (Technical)"
    )

    fun buildBoardSmsText(examType: String, boardCode: String, roll: String, year: String): String {
        val cleanExam = examType.trim().uppercase().ifBlank { "HSC" }
        val cleanBoard = boardCode.trim().uppercase().ifBlank { "DHA" }
        val cleanRoll = roll.trim().ifBlank { "123456" }
        val cleanYear = year.trim().ifBlank { "2026" }
        return "$cleanExam $cleanBoard $cleanRoll $cleanYear"
    }

    fun nuLetterGradeForCgpa(cgpa: Double): String = when {
        cgpa >= 4.00 -> "A+ (অসাধারণ)"
        cgpa >= 3.75 -> "A (উৎকৃষ্ট)"
        cgpa >= 3.50 -> "A- (খুব ভালো)"
        cgpa >= 3.25 -> "B+ (ভালো)"
        cgpa >= 3.00 -> "B (সন্তোষজনক)"
        cgpa >= 2.75 -> "B- (গড়ের উপরে)"
        cgpa >= 2.50 -> "C+ (গড়)"
        cgpa >= 2.25 -> "C (ন্যূনতম পাস)"
        cgpa >= 2.00 -> "D (পাস)"
        else -> "F (অকৃতকার্য)"
    }
}
