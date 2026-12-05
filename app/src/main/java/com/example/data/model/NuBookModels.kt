package com.example.data.model

data class FullBookChapter(
    val chapterNumber: Int,
    val titleBn: String,
    val titleEn: String,
    val learningObjectives: List<String>,
    val coreDiscussionBn: String,
    val keyTerms: List<Pair<String, String>>,
    val briefQuestions: List<Pair<String, String>>, // Part A (ক-বিভাগ)
    val shortQuestions: List<Pair<String, String>>, // Part B (খ-বিভাগ)
    val broadQuestions: List<Pair<String, String>>, // Part C (গ-বিভাগ)
    val chapterCode: String = ""
) {
    fun displayCodeBn(): String {
        if (chapterCode.isNotBlank()) return chapterCode
        val digits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        return chapterNumber.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }
}

data class NuDepartmentMeta(
    val departmentId: String,
    val degreeTag: String,
    val badgeTitleBn: String,
    val englishHeaderTitle: String,
    val accentColorHex: Long
)

enum class ExamResultCategory(val labelBn: String) {
    ALL("সকল পরীক্ষা"),
    NU("জাতীয় বিশ্ববিদ্যালয় (NU)"),
    BOARD("SSC / HSC / দাখিল"),
    TECHNICAL("কারিগরি (BTEB)"),
    ADMISSION("ভর্তি ও মেডিকেল")
}

data class ExamResultPortal(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val category: ExamResultCategory,
    val badgeLabel: String,
    val descriptionBn: String,
    val url: String,
    val secondaryUrl: String = ""
)
