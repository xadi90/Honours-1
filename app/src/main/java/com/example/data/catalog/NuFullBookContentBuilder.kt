package com.example.data.catalog

import com.example.data.model.FullBookChapter
import com.example.data.model.PdfResource

/**
 * Provides full multi-chapter book content for every book in the NU Honours library
 * and formats complete multi-page offline textbook PDFs.
 */
object NuFullBookContentBuilder {

    fun buildFullBookChapters(pdf: PdfResource): List<FullBookChapter> {
        val flagship = NuFlagshipBookChapters.findFlagshipChapters(
            courseCode = pdf.courseCode,
            departmentId = pdf.departmentId
        )
        if (!flagship.isNullOrEmpty()) {
            // Ensure flagship books always present at least 6 well-structured chapters
            if (flagship.size >= 6) return flagship
            return flagship + buildSupplementaryChapters(pdf, startNum = flagship.size + 1)
        }
        return buildStructuredBookForCourse(pdf)
    }

    fun getChapterCount(pdf: PdfResource): Int {
        if (pdf.chapterCount > 0L) return pdf.chapterCount.toInt()
        return NuFlagshipBookChapters.findFlagshipChapters(pdf.courseCode, pdf.departmentId)
            ?.takeIf { it.size >= 6 }
            ?.size
            ?: buildStructuredBookForCourse(pdf).size
    }

    private fun buildStructuredBookForCourse(pdf: PdfResource): List<FullBookChapter> {
        val subjectBn = pdf.subjectName.ifBlank { pdf.title }
        val subjectEn = pdf.description.substringBefore("•").trim().ifBlank { subjectBn }
        val codeLabel = pdf.courseCode.ifBlank { "NU-${pdf.yearNumber}01" }
        val deptBn = pdf.departmentName.ifBlank { "অনার্স" }
        val yearBn = yearInBengali(pdf.yearNumber)

        val focusAreas = extractFocusAreas(pdf)
        val isMathOrScience = pdf.departmentId in setOf("mathematics", "physics", "chemistry", "statistics")
        val isCommerce = pdf.departmentId in setOf("accounting", "management", "marketing", "finance_banking", "economics")

        return listOf(
            FullBookChapter(
                chapterNumber = 1,
                titleBn = "প্রাথমিক ধারণা, সংজ্ঞা, পরিধি ও পাঠের গুরুত্ব",
                titleEn = "Foundations, Scope and Core Definitions ($subjectEn)",
                learningObjectives = listOf(
                    "$subjectBn ($codeLabel)-এর মৌলিক সংজ্ঞা ও বিষয়বস্তু অনুধাবন করা",
                    "$deptBn বিভাগের ${yearBn}র্ষে এই বিষয়ের তাত্ত্বিক ও ব্যবহারিক পরিধি বিশ্লেষণ করা",
                    "সমাজ, রাষ্ট্র ও একাডেমিক গবেষণায় এর প্রাসঙ্গিকতা মূল্যায়ন করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("জাতীয় বিশ্ববিদ্যালয়ের (National University) $deptBn অনার্স ${yearBn}র্ষের পাঠ্যক্রমে '$subjectBn' (বিষয় কোড: $codeLabel) একটি অত্যন্ত গুরুত্বপূর্ণ ও মৌলিক কোর্স।")
                    appendLine()
                    appendLine("১. মূল ধারণা ও প্রকৃতি: '$subjectBn' বিষয়টি ${focusAreas.joinToString(", ")} ইত্যাদি মৌলিক উপাদান নিয়ে গভীর ও পদ্ধতিগত আলোচনা করে। আধুনিক উচ্চশিক্ষায় তত্ত্বগত জ্ঞানের পাশাপাশি বিশ্লেষণধর্মী দক্ষতা অর্জনে এই অধ্যায়টি ভিত্তি হিসেবে কাজ করে।")
                    appendLine()
                    appendLine("২. পরিধি ও বিষয়বস্তু: এই বইয়ের প্রথম ধাপে সংজ্ঞা ও ক্রমবিকাশ, মধ্যবর্তী অধ্যায়গুলোতে মূল তত্ত্ব ও প্রাতিষ্ঠানিক কাঠামো এবং শেষ অধ্যায়গুলোতে সমসাময়িক সমস্যা, প্রয়োগ ও পরীক্ষার পূর্ণাঙ্গ প্রস্তুতি সন্নিবেশিত হয়েছে।")
                    appendLine()
                    appendLine("৩. অধ্যয়ন কৌশল: পরীক্ষায় ক-বিভাগের অতি সংক্ষিপ্ত (১০ নম্বর), খ-বিভাগের সংক্ষিপ্ত (২০ নম্বর) এবং গ-বিভাগের রচনামূলক (৫০ নম্বর) প্রশ্নে সর্বোচ্চ নম্বর পেতে প্রতিটি অধ্যায়ের মূল সংজ্ঞা, মনীষীদের/তাত্ত্বিকদের উক্তি এবং বাস্তব উদাহরণ আয়ত্ত করা আবশ্যক।")
                }.trim(),
                keyTerms = listOf(
                    "কোর্স কোড $codeLabel" to "$deptBn অনার্স ${yearBn}র্ষের নির্ধারিত কাগজ/বিষয় কোড।",
                    subjectBn to "$subjectEn সম্পর্কিত তাত্ত্বিক, ঐতিহাসিক ও প্রয়োগিক পাঠ্যক্ষেত্র।"
                ),
                briefQuestions = listOf(
                    "'$subjectBn' বিষয়টির কোর্স কোড ও শ্রেণি কী?" to "কোর্স কোড $codeLabel — জাতীয় বিশ্ববিদ্যালয় $deptBn অনার্স ${yearBn}র্ষ।",
                    "এই বিষয়ের প্রধান দুটি আলোচ্য ক্ষেত্র উল্লেখ করো।" to "${focusAreas.take(2).joinToString(" এবং ")}।"
                ),
                shortQuestions = listOf(
                    "'$subjectBn' পাঠের প্রয়োজনীয়তা ও পরিধি সংক্ষেপে আলোচনা করো।" to "$deptBn বিভাগের শিক্ষার্থীরা এই বিষয় পাঠের মাধ্যমে $subjectEn সম্পর্কিত মৌলিক তত্ত্ব, বিশ্লেষণ পদ্ধতি এবং বাংলাদেশ ও আন্তর্জাতিক প্রেক্ষাপটে তার বাস্তব প্রয়োগ সম্পর্কে স্বচ্ছ ধারণা লাভ করে।"
                ),
                broadQuestions = listOf(
                    "'$subjectBn'-এর সংজ্ঞা দাও এবং এর প্রকৃতি, বিষয়বস্তু ও গুরুত্ব বিস্তারিত আলোচনা করো।" to "ভূমিকা -> মূল সংজ্ঞা ও ব্যুৎপত্তি -> প্রকৃতি ও বৈশিষ্ট্য -> বিষয়বস্তুর প্রধান শাখাসমূহ -> আধুনিক বিশ্বে গুরুত্ব -> উপসংহার।"
                )
            ),
            FullBookChapter(
                chapterNumber = 2,
                titleBn = "ঐতিহাসিক পটভূমি, বিবর্তন ও তাত্ত্বিক ভিত্তি",
                titleEn = "Historical Evolution and Theoretical Framework",
                learningObjectives = listOf(
                    "$subjectBn-এর ঐতিহাসিক বিকাশের প্রধান ধাপসমূহ চিহ্নিত করা",
                    if (isMathOrScience) "মৌলিক সূত্র, উপপাদ্য ও বিজ্ঞানসম্মত মডেলসমূহ অনুধাবন করা"
                    else if (isCommerce) "ব্যবসায়িক নীতি, মডেল ও গাণিতিক/হিসাব কাঠামো বিশ্লেষণ করা"
                    else "ধ্রুপদী ও আধুনিক তাত্ত্বিকদের অবদান মূল্যায়ন করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("যেকোনো জ্ঞানশাস্ত্রকে গভীরভাবে বুঝতে হলে তার ঐতিহাসিক বিবর্তন ও তাত্ত্বিক ভিত্তি পর্যালোচনা করা জরুরি। '$subjectBn' আজকের আধুনিক রূপে পৌঁছানোর পেছনে কয়েকটি গুরুত্বপূর্ণ পর্যায় রয়েছে:")
                    appendLine()
                    appendLine("১. প্রারম্ভিক ও ধ্রুপদী পর্যায়: শুরুর দিকে বিষয়টি সাধারণ পর্যবেক্ষণ ও মৌলিক নীতির মধ্যে সীমাবদ্ধ ছিল। পরবর্তীতে গবেষক, দার্শনিক ও বিজ্ঞানীরা একে সুশৃঙ্খল তত্ত্ব ও প্রমাণের ওপর দাঁড় করান।")
                    appendLine()
                    if (isMathOrScience) {
                        appendLine("২. সূত্র, প্রমাণ ও গাণিতিক মডেল: এই পর্যায়ে স্বতঃসিদ্ধ (Axioms), সংজ্ঞা, প্রমাণ পদ্ধতি এবং প্রায়োগিক সমস্যা সমাধানের পদ্ধতিগত কাঠামো নির্মিত হয়। প্রতিটি সূত্রের শর্ত ও সীমাবদ্ধতা বোঝা অত্যন্ত গুরুত্বপূর্ণ।")
                    } else if (isCommerce) {
                        appendLine("২. প্রাতিষ্ঠানিক ও বাজার কাঠামো: শিল্প বিপ্লব ও আধুনিক বিশ্বায়নের ফলে ব্যবসায়, অর্থনীতি ও ব্যবস্থাপনায় আন্তর্জাতিক মানদণ্ড (যেমন—GAAP/IFRS, ব্যবস্থাপনা নীতি, বাজার বিশ্লেষণ) ও কৌশলগত মডেল প্রবর্তিত হয়েছে।")
                    } else {
                        appendLine("২. আধুনিক ও তুলনামূলক পর্যায়: বিংশ ও একবিংশ শতাব্দীতে আচরণবাদী, কাঠামোগত ও আন্তঃশাস্ত্রীয় গবেষণার ফলে '$subjectBn' আরও বিজ্ঞানসম্মত ও বাস্তবমুখী হয়ে উঠেছে।")
                    }
                    appendLine()
                    appendLine("৩. মূল তাত্ত্বিক বিতর্ক: সনাতন দৃষ্টিভঙ্গি এবং আধুনিক বিশ্লেষণী দৃষ্টিভঙ্গির তুলনামূলক পর্যালোচনা থেকে আমরা এই বিষয়ের প্রকৃত গভীরতা অনুধাবন করতে পারি।")
                }.trim(),
                keyTerms = listOf(
                    "ধ্রুপদী দৃষ্টিভঙ্গি" to "ঐতিহ্যবাহী ও মৌলিক নীতিমালানির্ভর বিশ্লেষণ ধারা।",
                    "আধুনিক বিশ্লেষণ পদ্ধতি" to "তথ্য-উপাত্ত, যুক্তি ও ব্যবহারিক প্রমাণের ভিত্তিতে সিদ্ধান্ত গ্রহণ।"
                ),
                briefQuestions = listOf(
                    "তাত্ত্বিক কাঠামো (Theoretical Framework) বলতে কী বোঝায়?" to "কোনো বিষয়ের মূল ধারণা, নীতি ও সূত্রগুলোর সুসংবদ্ধ ব্যাখ্যামূলক কাঠামো।"
                ),
                shortQuestions = listOf(
                    "$subjectBn-এর ক্রমবিকাশে সনাতন ও আধুনিক দৃষ্টিভঙ্গির মূল পার্থক্য লেখ।" to "সনাতন দৃষ্টিভঙ্গি মূলত বর্ণনামূলক ও নীতিগত ছিল; অন্যদিকে আধুনিক দৃষ্টিভঙ্গি তথ্য-উপাত্ত, বৈজ্ঞানিক পদ্ধতি ও কার্যকর সমাধানের ওপর জোর দেয়।"
                ),
                broadQuestions = listOf(
                    "$subjectBn-এর ঐতিহাসিক বিবর্তন ও প্রধান তাত্ত্বিক মতবাদসমূহ সমালোচনাসহ আলোচনা করো।" to "ভূমিকা -> প্রাচীন/প্রারম্ভিক উৎস -> আধুনিক যুগে রূপান্তর -> প্রধান তাত্ত্বিক অবদান -> সীমাবদ্ধতা -> উপসংহার।"
                )
            ),
            FullBookChapter(
                chapterNumber = 3,
                titleBn = "মূল উপাদান ও কাঠামোগত বিশ্লেষণ (${focusAreas.firstOrNull() ?: subjectBn})",
                titleEn = "Core Components & Analytical Structure",
                learningObjectives = listOf(
                    "${focusAreas.joinToString(", ")} বিষয়ের কার্যকরী কাঠামো ব্যাখ্যা করা",
                    "নীতিমালা ও পদ্ধতিগত কৌশল ধাপে ধাপে বিশ্লেষণ করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("জাতীয় বিশ্ববিদ্যালয়ের সিলেবাস অনুযায়ী '$subjectBn' বিষয়ের কেন্দ্রীয় অংশ গঠিত হয়েছে ${focusAreas.joinToString(", ")} নিয়ে।")
                    appendLine()
                    appendLine("১. মৌলিক স্তম্ভসমূহ:")
                    focusAreas.forEachIndexed { idx, topic ->
                        appendLine("(${idx + 1}) $topic: এটি কোর্সের অন্যতম প্রধান অংশ। এর আওতায় মৌলিক নীতি, কার্যপ্রণালী, নিয়ামকসমূহ এবং সংশ্লিষ্ট উদাহরণসমূহ বিস্তারিতভাবে আলোচিত হয়।")
                    }
                    appendLine()
                    appendLine("২. পারস্পরিক সম্পর্ক: উপরিউক্ত উপাদানগুলো বিচ্ছিন্ন নয়, বরং একে অপরের সাথে অঙ্গাঙ্গিভাবে জড়িত। একটি উপাদানে পরিবর্তন ঘটলে পুরো প্রক্রিয়ার ওপর তার প্রভাব পড়ে।")
                    appendLine()
                    appendLine("৩. পরীক্ষার প্রস্তুতি টিপস: খ ও গ বিভাগের উত্তরে চিত্র, ডায়াগ্রাম বা পয়েন্টভিত্তিক অনুচ্ছেদ ব্যবহার করলে উত্তরপত্র আরও আকর্ষণীয় ও নম্বরদায়ক হয়।")
                }.trim(),
                keyTerms = focusAreas.take(3).map { area ->
                    area to "$subjectBn ($codeLabel) পাঠ্যসূচির গুরুত্বপূর্ণ অধ্যায়/বিষয়বস্তু।"
                },
                briefQuestions = listOf(
                    "${focusAreas.firstOrNull() ?: subjectBn} বলতে কী বোঝায়?" to "$subjectBn বিষয়ের অন্তর্গত একটি মৌলিক তাত্ত্বিক ও প্রায়োগিক ক্ষেত্র।"
                ),
                shortQuestions = listOf(
                    "$subjectBn-এ ${focusAreas.firstOrNull() ?: "মূল উপাদান"}-এর ভূমিকা সংক্ষেপে ব্যাখ্যা করো।" to "এটি বিষয়টির মূল কাঠামোকে কার্যকর রাখে, সিদ্ধান্ত গ্রহণ সহজ করে এবং তত্ত্বকে বাস্তবের সাথে যুক্ত করে।"
                ),
                broadQuestions = listOf(
                    "${focusAreas.joinToString(" ও ")} সম্পর্কিত প্রধান দিকগুলো বিশদভাবে বিশ্লেষণ করো।" to "ভূমিকা -> মূল উপাদানসমূহের বিস্তারিত বিবরণ -> তুলনামূলক বিশ্লেষণ -> বাস্তব দৃষ্টান্ত -> উপসংহার।"
                )
            ),
            FullBookChapter(
                chapterNumber = 4,
                titleBn = "প্রয়োগ পদ্ধতি, কৌশল ও তুলনামূলক অধ্যয়ন",
                titleEn = "Methods, Practical Applications and Comparative Analysis",
                learningObjectives = listOf(
                    "$subjectBn-এর জ্ঞান বাস্তব সমস্যা সমাধানে প্রয়োগ করা",
                    "বৈশ্বিক ও আঞ্চলিক দৃষ্টান্তের তুলনামূলক পর্যালোচনা করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("তাত্ত্বিক জ্ঞানের সার্থকতা নিহিত থাকে তার বাস্তব প্রয়োগে। চতুর্থ অধ্যায়ে আমরা '$subjectBn'-এর ব্যবহারিক কৌশল ও তুলনামূলক দিকগুলো আলোচনা করছি।")
                    appendLine()
                    if (isMathOrScience) {
                        appendLine("• গাণিতিক ও পরীক্ষাগার প্রয়োগ: সংশ্লিষ্ট সূত্রগুলো ধাপে ধাপে প্রয়োগ করে জটিল সমস্যার সমাধান, গ্রাফ/ডাটা ব্যাখ্যা এবং সঠিক একক (Unit) যাচাই করা অত্যন্ত জরুরি।")
                    } else if (isCommerce) {
                        appendLine("• কেস স্টাডি ও আর্থিক/ব্যবসায়িক সিদ্ধান্ত: প্রতিষ্ঠান পরিচালনা, বাজেট নিয়ন্ত্রণ, ঝুঁকি বিশ্লেষণ ও নীতি নির্ধারণে এই বিষয়ের সূত্রাবলি সরাসরি ব্যবহৃত হয়।")
                    } else {
                        appendLine("• বাস্তব প্রয়োগ ও নীতিনির্ধারণ: সামাজিক, প্রশাসনিক ও জাতীয় নীতিনির্ধারণে '$subjectBn'-এর ধারণাগুলো দিকনির্দেশনা প্রদান করে।")
                    }
                    appendLine()
                    appendLine("• তুলনামূলক দৃষ্টিভঙ্গি: উন্নত বিশ্ব এবং উন্নয়নশীল দেশগুলোর অভিজ্ঞতা তুলনা করলে বোঝা যায় যে, স্থানীয় সংস্কৃতি, অর্থনীতি ও প্রাতিষ্ঠানিক সক্ষমতার ওপর প্রয়োগের সাফল্য নির্ভর করে।")
                }.trim(),
                keyTerms = listOf(
                    "তুলনামূলক পদ্ধতি" to "দুই বা ততোধিক ব্যবস্থা, তত্ত্ব বা দৃষ্টান্তের সাদৃশ্য ও বৈসাদৃশ্য বিশ্লেষণ কৌশল।"
                ),
                briefQuestions = listOf(
                    "তুলনামূলক বিশ্লেষণের মূল উদ্দেশ্য কী?" to "ভিন্ন প্রেক্ষাপটের অভিজ্ঞতা থেকে উত্তম অনুশীলন ও কারণ-ফলাফল নির্ণয় করা।"
                ),
                shortQuestions = listOf(
                    "উন্নয়নশীল দেশে $subjectBn-এর প্রয়োগে কী কী চ্যালেঞ্জ দেখা যায়?" to "দক্ষ জনবলের অভাব, অবকাঠামোগত সীমাবদ্ধতা, সম্পদের স্বল্পতা এবং যথাযথ গবেষণার ঘাটতি প্রধান চ্যালেঞ্জ।"
                ),
                broadQuestions = listOf(
                    "আধুনিক প্রেক্ষাপটে $subjectBn-এর ব্যবহারিক প্রয়োগ ও চ্যালেঞ্জসমূহ মূল্যায়ন করো।" to "ভূমিকা -> প্রয়োগের ক্ষেত্রসমূহ -> আন্তর্জাতিক অভিজ্ঞতা -> চ্যালেঞ্জ -> উত্তরণের উপায় -> উপসংহার।"
                )
            ),
            FullBookChapter(
                chapterNumber = 5,
                titleBn = "বাংলাদেশের প্রেক্ষাপট, বর্তমান অবস্থা ও সম্ভাবনা",
                titleEn = "Bangladesh Context, Current Landscape and Prospects",
                learningObjectives = listOf(
                    "বাংলাদেশের জাতীয় ও প্রাতিষ্ঠানিক পরিমণ্ডলে '$subjectBn'-এর গুরুত্ব অনুধাবন করা",
                    "সমসাময়িক সমস্যা চিহ্নিত করে কার্যকর সুপারিশ প্রদান করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("জাতীয় বিশ্ববিদ্যালয়ের অনার্স পরীক্ষায় বাংলাদেশের প্রেক্ষাপট ভিত্তিক প্রশ্ন প্রায় প্রতি বছরই আসে। '$subjectBn' বাংলাদেশের আর্থ-সামাজিক ও শিক্ষাক্ষেত্রে গুরুত্বপূর্ণ প্রভাব রাখে।")
                    appendLine()
                    appendLine("১. বর্তমান অবস্থান ও অগ্রগতি: স্বাধীনতা-পরবর্তী সময়ে বাংলাদেশে উচ্চশিক্ষা, প্রশাসন, অর্থনীতি ও প্রযুক্তি খাতে উল্লেখযোগ্য সম্প্রসারণ ঘটেছে। প্রাতিষ্ঠানিক সংস্কার ও ডিজিটাল রূপান্তরের ফলে কাজের গতি বৃদ্ধি পেয়েছে।")
                    appendLine()
                    appendLine("২. বিদ্যমান প্রতিবন্ধকতা: নীতিগত সমন্বয়হীনতা, দক্ষ প্রশিক্ষণের অভাব এবং দ্রুত পরিবর্তনশীল বৈশ্বিক পরিবেশের সাথে খাপ খাওয়ানোর চ্যালেঞ্জ এখনো বিদ্যমান।")
                    appendLine()
                    appendLine("৩. সুপারিশ ও ভবিষ্যৎ সম্ভাবনা: গবেষণা বিনিয়োগ বৃদ্ধি, স্বচ্ছতা ও জবাবদিহিতা নিশ্চিত করা এবং সময়োপযোগী পাঠ্যক্রম ও প্রযুক্তির সমন্বয়ের মাধ্যমে বাংলাদেশের উন্নয়নে '$subjectBn' আরও শক্তিশালী ভূমিকা রাখতে পারবে।")
                }.trim(),
                keyTerms = listOf(
                    "প্রাতিষ্ঠানিক সংস্কার" to "দক্ষতা ও জনকল্যাণ বৃদ্ধির জন্য বিদ্যমান কাঠামো ও নীতিমালার আধুনিকায়ন।"
                ),
                briefQuestions = listOf(
                    "বাংলাদেশে '$subjectBn' উন্নয়নের প্রধান অন্তরায় কী?" to "প্রাতিষ্ঠানিক সমন্বয়হীনতা ও গবেষণা-প্রশিক্ষণের সীমাবদ্ধতা।"
                ),
                shortQuestions = listOf(
                    "বাংলাদেশের উন্নয়নে '$subjectBn'-এর ৫টি অবদান উল্লেখ করো।" to "১) নীতি ও পরিকল্পনা প্রণয়ন, ২) দক্ষ মানবসম্পদ গঠন, ৩) প্রাতিষ্ঠানিক সক্ষমতা বৃদ্ধি, ৪) সমস্যা চিহ্নিতকরণ এবং ৫) টেকসই উন্নয়ন লক্ষ্যমাত্রা (SDG) অর্জন।"
                ),
                broadQuestions = listOf(
                    "বাংলাদেশের প্রেক্ষাপটে '$subjectBn'-এর বর্তমান অবস্থা, সমস্যা ও উত্তরণের উপায়সমূহ আলোচনা করো।" to "ভূমিকা -> ঐতিহাসিক ও বর্তমান প্রেক্ষাপট -> প্রধান প্রতিবন্ধকতা -> কার্যকর সুপারিশ -> উপসংহার।"
                )
            ),
            FullBookChapter(
                chapterNumber = 6,
                titleBn = "চূড়ান্ত পরীক্ষা প্রস্তুতি ব্যাংক (বিগত প্রশ্ন কাঠামো ও উত্তর নির্দেশিকা)",
                titleEn = "Final Exam Question Bank & NU Board Strategy ($codeLabel)",
                learningObjectives = listOf(
                    "জাতীয় বিশ্ববিদ্যালয়ের ৮০ নম্বরের চূড়ান্ত পরীক্ষার নম্বর বণ্টন ও সময় ব্যবস্থাপনা আয়ত্ত করা",
                    "ক, খ ও গ বিভাগের গুরুত্বপূর্ণ প্রশ্নের নমুনা উত্তর রিভিশন দেওয়া"
                ),
                coreDiscussionBn = buildString {
                    appendLine("জাতীয় বিশ্ববিদ্যালয়ের অনার্স ${yearBn}র্ষের চূড়ান্ত পরীক্ষায় (কোর্স কোড: $codeLabel) লিখিত ৮০ নম্বর ও ইন-কোর্স ২০ নম্বর মিলে মোট ১০০ নম্বরের মূল্যায়ন হয়।")
                    appendLine()
                    appendLine("লিখিত পরীক্ষার কাঠামো ও সময় বণ্টন:")
                    appendLine("• ক-বিভাগ (অতি সংক্ষিপ্ত প্রশ্ন): ১২টি থেকে ১০টি উত্তর করতে হয় (১০ × ১ = ১০ নম্বর)। সময়: ২৫ মিনিট।")
                    appendLine("• খ-বিভাগ (সংক্ষিপ্ত প্রশ্ন): ৮টি থেকে ৫টি উত্তর করতে হয় (৫ × ৪ = ২০ নম্বর)। প্রতি উত্তরে দেড় থেকে ২ পৃষ্ঠা পরিচ্ছন্ন পয়েন্টসহ লিখুন। সময়: ৬৫ মিনিট।")
                    appendLine("• গ-বিভাগ (রচনামূলক প্রশ্ন): ৮টি থেকে ৫টি উত্তর করতে হয় (৫ × ১০ = ৫০ নম্বর)। প্রতিটি উত্তরে ভূমিকা, মূল আলোচনা (পয়েন্ট ও তাত্ত্বিক প্রমাণসহ), সমালোচনা/প্রাসঙ্গিকতা এবং উপসংহার লিখুন। সময়: ১২০ মিনিট।")
                    appendLine()
                    appendLine("টিপস: প্রতিটি উত্তরে প্রাসঙ্গিক ইংরেজি পরিভাষা ব্র্যাকেটে দিলে পরীক্ষকের দৃষ্টি আকর্ষণ করা সহজ হয়। যেকোনো কঠিন প্রশ্ন বুঝতে সমস্যা হলে 'AI প্রশ্ন সমাধান' টুল ব্যবহার করে তাৎক্ষণিক সম্পূর্ণ উত্তর তৈরি করে নিন।")
                }.trim(),
                keyTerms = listOf(
                    "ইন-কোর্স (In-Course)" to "কলেজ পর্যায়ে ক্লাস টেস্ট, অ্যাসাইনমেন্ট ও উপস্থিতির ওপর ভিত্তি করে প্রদত্ত ২০ নম্বর।"
                ),
                briefQuestions = listOf(
                    "জাতীয় বিশ্ববিদ্যালয় অনার্স লিখিত পরীক্ষায় গ-বিভাগে মোট কত নম্বর থাকে?" to "৫০ নম্বর (৫টি প্রশ্ন × ১০ নম্বর)।"
                ),
                shortQuestions = listOf(
                    "ভালো ফলাফলের জন্য উত্তরপত্রে গ-বিভাগের উত্তর কীভাবে সাজানো উচিত?" to "সুস্পষ্ট ভূমিকা, প্রামাণিক সংজ্ঞা, পয়েন্টভিত্তিক মূল আলোচনা, প্রয়োজনে ছক বা ডায়াগ্রাম, নিরপেক্ষ মূল্যায়ন এবং দৃঢ় উপসংহার দিয়ে উত্তর সাজানো উচিত।"
                ),
                broadQuestions = listOf(
                    "চূড়ান্ত রিভিশন প্রশ্ন: '$subjectBn' ($codeLabel)-এর সার্বিক তাত্ত্বিক ও ব্যবহারিক গুরুত্ব এবং পরীক্ষার কৌশল মূল্যায়ন করো।" to "সব অধ্যায়ের সারসংক্ষেপ, মূল সংজ্ঞা, তাত্ত্বিকদের নাম এবং বাংলাদেশের প্রেক্ষাপট একত্রিত করে চূড়ান্ত রিভিশন সম্পন্ন করুন।"
                )
            ),
            FullBookChapter(
                chapterNumber = 7,
                titleBn = "গুরুত্বপূর্ণ কেস স্টাডি, প্রামাণিক উদ্ধৃতি ও গাণিতিক/ব্যবহারিক অনুশীলন",
                titleEn = "Case Studies, Critical Analysis & Applied Practice ($codeLabel)",
                learningObjectives = listOf(
                    "$subjectBn ($codeLabel) বিষয়ে প্রামাণিক তাত্ত্বিকদের উদ্ধৃতি ও ব্যবহারিক দৃষ্টান্ত আয়ত্ত করা",
                    if (isMathOrScience) "গুরুত্বপূর্ণ সমীকরণ, উপপাদ্য ও ল্যাব/গাণিতিক সমস্যা সমাধানের ধাপ অনুশীলন করা"
                    else if (isCommerce) "ব্যবসায়িক কেস স্টাডি, গাণিতিক সমস্যা ও আর্থিক সিদ্ধান্ত বিশ্লেষণ অনুশীলন করা"
                    else "জাতীয় ও আন্তর্জাতিক প্রাসঙ্গিক কেস স্টাডি বিশ্লেষণ করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("অনার্স পরীক্ষায় উচ্চ নম্বর বা ফার্স্ট ক্লাস পেতে তাত্ত্বিক বর্ণনার পাশাপাশি '$subjectBn'-এর বাস্তব কেস স্টাডি ও প্রাসঙ্গিক উদাহরণ উপস্থাপন করা অত্যন্ত কার্যকর।")
                    appendLine()
                    if (isMathOrScience) {
                        appendLine("১. গাণিতিক ও বৈজ্ঞানিক অনুশীলন নির্দেশিকা: সূত্রাবলি মুখস্থ না করে প্রতিপাদন (Derivation) ধাপগুলো অনুশীলন করুন। প্রতিটি ধাপে প্রদত্ত শর্ত ও একক স্পষ্টভাবে লিখুন।")
                    } else if (isCommerce) {
                        appendLine("১. ব্যবহারিক হিসাব ও সিদ্ধান্ত কেস স্টাডি: প্রতিটি নীতি বা সূত্র প্রদত্ত সমস্যায় প্রয়োগ করার আগে প্রদত্ত উপাত্ত (Given Data) গুছিয়ে লিখুন এবং মন্তব্য/সুপারিশ (Conclusion & Recommendation) যোগ করুন।")
                    } else {
                        appendLine("১. সমালোচনামূলক ও তুলনামূলক আলোচনা: প্রতিটি তত্ত্বের পক্ষে ও বিপক্ষে অন্তত ২টি যুক্তি এবং বাংলাদেশের বা বিশ্বের সাম্প্রতিক উদাহরণ যুক্ত করুন।")
                    }
                    appendLine()
                    appendLine("২. নির্ভুল তথ্যসূত্র: উত্তরে সংশ্লিষ্ট প্রখ্যাত গবেষক, চিন্তাবিদ, আইন বা সালের সঠিক উল্লেখ পরীক্ষকের চোখে উত্তরপত্রকে মানসম্মত করে তোলে।")
                }.trim(),
                keyTerms = listOf(
                    "বাস্তব দৃষ্টান্ত ও প্রমাণ" to "তাত্ত্বিক বক্তব্যকে সমর্থন করার জন্য প্রদত্ত ঐতিহাসিক বা বর্তমান কেস স্টাডি।"
                ),
                briefQuestions = listOf(
                    "$subjectBn পরীক্ষায় কেস বা উদাহরণ যুক্ত করার সুবিধা কী?" to "বক্তব্যের স্পষ্টতা বাড়ে এবং পরীক্ষকের নিকট বিশ্লেষণ দক্ষতা প্রমাণিত হয়।"
                ),
                shortQuestions = listOf(
                    "$subjectBn ($codeLabel)-এর কোনো তত্ত্ব সমালোচনার সময় কোন কোন মানদণ্ড বিবেচনা করা উচিত?" to "তত্ত্বটির যৌক্তিক সঙ্গতি, বাস্তব প্রয়োগযোগ্যতা, সময় ও স্থানিক সীমাবদ্ধতা এবং আধুনিক বিকল্প দৃষ্টিভঙ্গি।"
                ),
                broadQuestions = listOf(
                    "$subjectBn-এর মৌলিক ধারণাগুলো বাংলাদেশের বর্তমান প্রেক্ষাপটে কীভাবে প্রয়োগ করা যায় তা কেস স্টাডিসহ বিশ্লেষণ করো।" to "তাত্ত্বিক সারসংক্ষেপ -> বাস্তব দৃষ্টান্ত/গাণিতিক প্রয়োগ -> সীমাবদ্ধতা -> সুপারিশ।"
                )
            ),
            FullBookChapter(
                chapterNumber = 8,
                titleBn = "সমন্বিত মডেল টেস্ট, পূর্ববর্তী বোর্ড প্রশ্ন ও Viva-Voce প্রস্তুতি",
                titleEn = "Integrated Model Test & Previous NU Board Question Guide",
                learningObjectives = listOf(
                    "বিগত ৫ বছরের জাতীয় বিশ্ববিদ্যালয় প্রশ্নের পুনরাবৃত্তি ধারা (Trend Analysis) অনুধাবন করা",
                    "পূর্ণাঙ্গ ১০০ মিনিটের মডেল টেস্ট ও মৌখিক পরীক্ষার (Viva) আত্মবিশ্বাস তৈরি করা"
                ),
                coreDiscussionBn = buildString {
                    appendLine("জাতীয় বিশ্ববিদ্যালয়ের বিগত পরীক্ষার প্রশ্নপত্র বিশ্লেষণ করলে দেখা যায়, '$subjectBn' ($codeLabel) বিষয়ের মৌলিক অধ্যায়গুলো থেকে ৬০–৭৫% প্রশ্ন পুনরাবৃত্তি বা কাঠামোগতভাবে আসে।")
                    appendLine()
                    appendLine("১. চূড়ান্ত রিভিশন চেকলিস্ট:")
                    appendLine("• প্রতিটি অধ্যায়ের ক-বিভাগের সংক্ষিপ্ত প্রশ্ন ও পূর্ণরূপ (Acronyms) একবার দেখে নিন।")
                    appendLine("• খ-বিভাগে নির্দিষ্ট সময় (প্রতিটি প্রশ্ন ~১২ মিনিট) বজায় রেখে পয়েন্ট আকারে লিখুন।")
                    appendLine("• গ-বিভাগে সময়ের ভারসাম্য রক্ষা করুন এবং সর্বশেষ প্রশ্নের জন্য পর্যাপ্ত সময় রাখুন।")
                    appendLine()
                    appendLine("২. ৪র্থ বর্ষ ও চূড়ান্ত মূল্যায়ন: কোর্সের মূল পরিভাষাগুলো স্পষ্টভাবে বলতে পারলে মৌখিক পরীক্ষা (Viva-Voce)-তেও পূর্ণ সফলতা নিশ্চিত হয়।")
                }.trim(),
                keyTerms = listOf(
                    "Trend Analysis" to "বিগত কয়েক বছরের বোর্ড প্রশ্ন যাচাই করে গুরুত্বপূর্ণ অধ্যায় ও প্রশ্ন নির্বাচন করার পদ্ধতি।"
                ),
                briefQuestions = listOf(
                    "অনার্স চূড়ান্ত পরীক্ষায় ভালো ফলাফলের জন্য ক-বিভাগ কেন গুরুত্বপূর্ণ?" to "ক-বিভাগে সঠিক উত্তর লিখলে পুরো ১০ নম্বরের মধ্যে পূর্ণ নম্বর পাওয়া সহজ হয়।"
                ),
                shortQuestions = listOf(
                    "পরীক্ষার হলে সময় ব্যবস্থাপনার আদর্শ কৌশল সংক্ষেপে লিখ।" to "৪ ঘণ্টার লিখিত পরীক্ষায় ক-বিভাগ ২৫ মি., খ-বিভাগ ৬৫ মি. এবং গ-বিভাগের ৫টি বড় প্রশ্নের প্রতিটির জন্য প্রায় ২৮–৩০ মিনিট সময় বরাদ্দ রাখা।"
                ),
                broadQuestions = listOf(
                    "চূড়ান্ত বোর্ড মডেল টেস্ট প্রশ্ন: '$subjectBn' ($codeLabel) পাঠের মূল শিক্ষণীয় বিষয় ও তত্ত্বসমূহের সমন্বিত মূল্যায়ন করো।" to "পুরো বইয়ের ১ থেকে ৭ অধ্যায়ের মূল ধারণা একত্রিত করে একটি পূর্ণাঙ্গ আদর্শ উত্তর কাঠামো তৈরি করুন।"
                )
            )
        ).let { chapters ->
            val targetCount = when {
                (pdf.courseCode.toIntOrNull() ?: 0) % 2 == 1 -> 8
                else -> 7
            }
            chapters.take(targetCount)
        }
    }

    private fun buildSupplementaryChapters(pdf: PdfResource, startNum: Int): List<FullBookChapter> {
        val full = buildStructuredBookForCourse(pdf)
        return full.drop(startNum - 1).mapIndexed { index, ch ->
            ch.copy(chapterNumber = startNum + index)
        }
    }

    private fun extractFocusAreas(pdf: PdfResource): List<String> {
        val rawDesc = pdf.description.substringAfter("•", pdf.description)
        val splitParts = rawDesc
            .split(",", "ও", "এবং", "&", ";")
            .map { it.trim() }
            .filter { it.length in 3..45 && !it.contains("অনার্স") && !it.contains("পাঠ্যবই") }
            .distinct()
        return if (splitParts.size >= 3) {
            splitParts.take(4)
        } else {
            listOf(
                pdf.subjectName.ifBlank { pdf.title },
                "তাত্ত্বিক ভিত্তি ও সংজ্ঞা",
                "প্রাতিষ্ঠানিক কাঠামো",
                "প্রায়োগিক বিশ্লেষণ"
            )
        }
    }

    private fun yearInBengali(year: Long): String = when (year) {
        1L -> "১ম ব"
        2L -> "২য় ব"
        3L -> "৩য় ব"
        4L -> "৪র্থ ব"
        else -> "${year} ব"
    }

    fun toFullTextbookPdfString(pdf: PdfResource, chapters: List<FullBookChapter> = buildFullBookChapters(pdf)): String {
        return buildString {
            appendLine("জাতীয় বিশ্ববিদ্যালয় (National University, Bangladesh)")
            appendLine("বিভাগ: ${pdf.departmentName.ifBlank { pdf.departmentId }} | বর্ষ: Year ${pdf.yearNumber}")
            appendLine("বই: ${pdf.title} (${pdf.courseCode})")
            appendLine("প্রকাশনা: Honours Solution Digital Textbook Library")
            appendLine("============================================================")
            appendLine()
            appendLine("সূচিপত্র (Table of Contents):")
            chapters.forEach { ch ->
                appendLine("অধ্যায়-${ch.displayCodeBn()}: ${ch.titleBn} (${ch.titleEn})")
            }
            appendLine()
            chapters.forEach { ch ->
                appendLine("------------------------------------------------------------")
                appendLine("অধ্যায়-${ch.displayCodeBn()}: ${ch.titleBn}")
                appendLine("Chapter Title: ${ch.titleEn}")
                appendLine()
                if (ch.learningObjectives.isNotEmpty()) {
                    appendLine("শিখনফল (Learning Objectives):")
                    ch.learningObjectives.forEach { obj -> appendLine("• $obj") }
                    appendLine()
                }
                appendLine("মূল আলোচনা:")
                appendLine(ch.coreDiscussionBn)
                appendLine()
                if (ch.keyTerms.isNotEmpty()) {
                    appendLine("গুরুত্বপূর্ণ পরিভাষা (Key Terms):")
                    ch.keyTerms.forEach { (k, v) -> appendLine("- $k: $v") }
                    appendLine()
                }
                if (ch.briefQuestions.isNotEmpty()) {
                    appendLine("ক-বিভাগ (অতি সংক্ষিপ্ত প্রশ্নোত্তর):")
                    ch.briefQuestions.forEachIndexed { i, (q, a) ->
                        appendLine("${i + 1}. প্রশ্ন: $q")
                        appendLine("   উত্তর: $a")
                    }
                    appendLine()
                }
                if (ch.shortQuestions.isNotEmpty()) {
                    appendLine("খ-বিভাগ (সংক্ষিপ্ত প্রশ্নোত্তর):")
                    ch.shortQuestions.forEachIndexed { i, (q, a) ->
                        appendLine("${i + 1}. প্রশ্ন: $q")
                        appendLine("   উত্তর: $a")
                    }
                    appendLine()
                }
                if (ch.broadQuestions.isNotEmpty()) {
                    appendLine("গ-বিভাগ (রচনামূলক প্রশ্ন ও রূপরেখা):")
                    ch.broadQuestions.forEachIndexed { i, (q, a) ->
                        appendLine("${i + 1}. প্রশ্ন: $q")
                        appendLine("   উত্তর সংকেত: $a")
                    }
                    appendLine()
                }
            }
        }
    }
}
