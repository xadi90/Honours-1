package com.example.data.catalog

import com.example.data.model.NuDepartmentMeta
import com.example.data.model.PdfResource

object NuHonoursBookCatalog {

    val departmentMetaMap: Map<String, NuDepartmentMeta> = listOf(
        NuDepartmentMeta("social_work", "B.S.S.", "সমাজকর্ম বিভাগ", "Department of Social Work", 0xFF0284C7),
        NuDepartmentMeta("history", "B.A.", "ইতিহাস বিভাগ", "History Department", 0xFF0369A1),
        NuDepartmentMeta("political_science", "B.S.S.", "রাষ্ট্রবিজ্ঞান বিভাগ", "Political Science Department", 0xFF1D4ED8),
        NuDepartmentMeta("accounting", "B.B.A.", "হিসাববিজ্ঞান বিভাগ", "Accounting Department", 0xFF0F766E),
        NuDepartmentMeta("marketing", "B.B.A.", "মার্কেটিং বিভাগ", "Marketing Department", 0xFF0E7490),
        NuDepartmentMeta("management", "B.B.A.", "ব্যবস্থাপনা বিভাগ", "Management Department", 0xFF1E40AF),
        NuDepartmentMeta("finance_banking", "B.B.A.", "ফিন্যান্স ও ব্যাংকিং", "Finance & Banking Department", 0xFF0369A1),
        NuDepartmentMeta("bangla", "B.A.", "বাংলা বিভাগ", "Department of Bangla", 0xFF0F766E),
        NuDepartmentMeta("english", "B.A.", "ইংরেজি বিভাগ", "Department of English", 0xFF2563EB),
        NuDepartmentMeta("islamic_history", "B.A.", "ইসলামের ইতিহাস", "Islamic History & Culture", 0xFF047857),
        NuDepartmentMeta("philosophy", "B.A.", "দর্শন বিভাগ", "Department of Philosophy", 0xFF4338CA),
        NuDepartmentMeta("sociology", "B.S.S.", "সমাজবিজ্ঞান বিভাগ", "Department of Sociology", 0xFF0284C7),
        NuDepartmentMeta("economics", "B.S.S.", "অর্থনীতি বিভাগ", "Department of Economics", 0xFF0F766E),
        NuDepartmentMeta("psychology", "B.Sc.", "মনোবিজ্ঞান বিভাগ", "Department of Psychology", 0xFF0369A1),
        NuDepartmentMeta("geography", "B.Sc.", "ভূগোল ও পরিবেশ", "Geography & Environment", 0xFF047857),
        NuDepartmentMeta("mathematics", "B.Sc.", "গণিত বিভাগ", "Department of Mathematics", 0xFF1D4ED8),
        NuDepartmentMeta("physics", "B.Sc.", "পদার্থবিজ্ঞান বিভাগ", "Department of Physics", 0xFF1E40AF),
        NuDepartmentMeta("chemistry", "B.Sc.", "রসায়ন বিভাগ", "Department of Chemistry", 0xFF0E7490),
        NuDepartmentMeta("botany", "B.Sc.", "উদ্ভিদবিজ্ঞান বিভাগ", "Department of Botany", 0xFF047857),
        NuDepartmentMeta("zoology", "B.Sc.", "প্রাণিবিজ্ঞান বিভাগ", "Department of Zoology", 0xFF0F766E),
        NuDepartmentMeta("statistics", "B.Sc.", "পরিসংখ্যান বিভাগ", "Department of Statistics", 0xFF2563EB),
        NuDepartmentMeta("other_honours", "NU", "সকল আবশ্যিক ও কমন", "Compulsory & Common Courses", 0xFF334155)
    ).associateBy { it.departmentId }

    fun metaForDepartment(departmentId: String, fallbackBn: String, fallbackEn: String): NuDepartmentMeta {
        return departmentMetaMap[departmentId] ?: NuDepartmentMeta(
            departmentId = departmentId,
            degreeTag = "NU",
            badgeTitleBn = fallbackBn,
            englishHeaderTitle = fallbackEn,
            accentColorHex = 0xFF0284C7
        )
    }

    private data class BookSeedSpec(
        val deptId: String,
        val deptName: String,
        val year: Long,
        val code: String,
        val titleBn: String,
        val titleEn: String,
        val summary: String = ""
    )

    private fun b(
        deptId: String,
        deptName: String,
        year: Long,
        code: String,
        titleBn: String,
        titleEn: String,
        summary: String = ""
    ) = BookSeedSpec(deptId, deptName, year, code, titleBn, titleEn, summary)

    private fun BookSeedSpec.toPdfResource(): PdfResource {
        val cleanId = "book_${deptId}_${year}_${code}"
        val desc = summary.ifBlank {
            "$titleBn ($titleEn) — জাতীয় বিশ্ববিদ্যালয় অনার্স ${year}ম বর্ষের পূর্ণাঙ্গ পাঠ্যবই, অধ্যায়ভিত্তিক আলোচনা ও পরীক্ষার প্রশ্নোত্তর।"
        }
        return PdfResource(
            id = cleanId,
            departmentId = deptId,
            departmentName = deptName,
            yearNumber = year,
            subjectName = titleBn,
            courseCode = code,
            title = titleBn,
            category = "Book PDFs",
            description = "$titleEn • $desc",
            localFileName = "${cleanId}.pdf",
            pageCount = 12L,
            fileSizeBytes = 142_000L,
            uploadedBy = "NU Library",
            status = "published"
        )
    }

    private val rawSpecs: List<BookSeedSpec> by lazy {
        buildList {
            // ================= ৩. রাষ্ট্রবিজ্ঞান বিভাগ (Political Science) =================
            val pol = "রাষ্ট্রবিজ্ঞান"
            // 1st Year
            add(b("political_science", pol, 1, "211901", "রাজনৈতিক প্রতিষ্ঠান ও সংগঠন", "Political Institutions and Organizations"))
            add(b("political_science", pol, 1, "211903", "পাশ্চাত্যের রাষ্ট্রচিন্তা", "Western Political Thought"))
            add(b("political_science", pol, 1, "211905", "প্রধান প্রধান বৈদেশিক সরকারঃ যুক্তরাজ্য, মার্কিন যুক্তরাষ্ট্র ও ফ্রান্স", "Major Foreign Governments: UK, USA and France"))
            add(b("political_science", pol, 1, "211907", "লোক প্রশাসনের পরিচিতি", "Introduction to Public Administration"))
            add(b("political_science", pol, 1, "212109", "সমাজকর্ম পরিচিতি", "Introduction to Social Work"))
            add(b("political_science", pol, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("political_science", pol, 1, "212009", "সমাজবিজ্ঞান পরিচিতি", "Introducing Sociology"))
            add(b("political_science", pol, 1, "212209", "অর্থনীতির নীতিমালা", "Principles of Economics"))
            // 2nd Year
            add(b("political_science", pol, 2, "221901", "ব্রিটিশ ভারতের রাজনৈতিক ও সাংবিধানিক উন্নয়ন (১৭৫৭-১৯৪৭)", "Political and Constitutional Development in British India (1757-1947)"))
            add(b("political_science", pol, 2, "221903", "বাংলাদেশের রাজনৈতিক অর্থনীতি", "Political Economy of Bangladesh"))
            add(b("political_science", pol, 2, "221905", "রাজনীতি ও উন্নয়নে নারী", "Women in Politics and Development"))
            add(b("political_science", pol, 2, "221907", "প্রাচ্যের রাষ্ট্রচিন্তা", "Oriental Political Thought"))
            add(b("political_science", pol, 2, "222009", "বাংলাদেশের সমাজবিজ্ঞান", "Sociology of Bangladesh"))
            add(b("political_science", pol, 2, "222209", "বাংলাদেশের অর্থনীতি", "Bangladesh Economy"))
            add(b("political_science", pol, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            // 3rd Year
            add(b("political_science", pol, 3, "231901", "বাংলাদেশের রাজনৈতিক ও সাংবিধানিক উন্নয়ন (১৯৭১ থেকে বর্তমান)", "Political and Constitutional Development in Bangladesh (1971 to Date)"))
            add(b("political_science", pol, 3, "231903", "আন্তর্জাতিক রাজনীতির মূলনীতি", "Fundamentals of International Politics"))
            add(b("political_science", pol, 3, "231905", "দক্ষিণ এশিয়ার সরকার ও রাজনীতিঃ ভারত, পাকিস্তান, নেপাল ও শ্রীলঙ্কা", "Government and Politics in South Asia: India, Pakistan, Nepal & Sri Lanka"))
            add(b("political_science", pol, 3, "231907", "রাষ্ট্রবিজ্ঞান অধ্যয়নের দৃষ্টিভঙ্গি", "Approaches to the Study of Politics"))
            add(b("political_science", pol, 3, "231909", "শান্তি ও সংঘর্ষ অধ্যয়ন পরিচিতি", "Introduction to Peace and Conflict Studies"))
            add(b("political_science", pol, 3, "231911", "বাংলাদেশের লোক প্রশাসন", "Public Administration in Bangladesh"))
            add(b("political_science", pol, 3, "231913", "গবেষণা পদ্ধতি ও পরিসংখ্যান", "Research Methodology and Statistics"))
            add(b("political_science", pol, 3, "231915", "রাজনৈতিক সমাজবিজ্ঞান", "Political Sociology"))
            // 4th Year
            add(b("political_science", pol, 4, "241901", "রাজনৈতিক তত্ত্বঃ পরিবর্তন ও ধারাবাহিকতা", "Political Theories: Changes and Continuities"))
            add(b("political_science", pol, 4, "241903", "বাংলাদেশের স্থানীয় সরকার ও গ্রামীণ উন্নয়ন", "Local Government and Rural Development in Bangladesh"))
            add(b("political_science", pol, 4, "241905", "জননীতি পরিচিতি", "Introduction to Public Policy"))
            add(b("political_science", pol, 4, "241907", "পূর্ব এশিয়ার সরকার ও রাজনীতিঃ চীন, জাপান ও দক্ষিণ কোরিয়া", "Government and Politics in East Asia"))
            add(b("political_science", pol, 4, "241909", "পরিবেশ ও উন্নয়ন", "Environment and Development"))
            add(b("political_science", pol, 4, "241911", "বাংলাদেশের বৈদেশিক সম্পর্ক", "Foreign Relations of Bangladesh"))
            add(b("political_science", pol, 4, "241913", "বাংলাদেশের আইন প্রণয়ন প্রক্রিয়া", "Legislative Process in Bangladesh"))
            add(b("political_science", pol, 4, "241915", "বিশ্বায়ন, আঞ্চলিকতাবাদ ও আন্তর্জাতিক আর্থিক প্রতিষ্ঠান", "Globalization, Regionalism and International Financial Institutions"))
            add(b("political_science", pol, 4, "241917", "আধুনিক রাষ্ট্রচিন্তা", "Modern Political Thought"))

            // ================= ১. সমাজকর্ম বিভাগ (Social Work) =================
            val swk = "সমাজকর্ম"
            add(b("social_work", swk, 1, "212101", "সমাজকর্ম পরিচিতি", "Introduction to Social Work"))
            add(b("social_work", swk, 1, "212103", "বাংলাদেশ স্টাডিজঃ ইতিহাস, সংস্কৃতি ও ঐতিহ্য", "Bangladesh Studies: History, Culture and Heritage"))
            add(b("social_work", swk, 1, "212105", "সমাজকল্যাণের ইতিহাস ও দর্শন", "History and Philosophy of Social Work"))
            add(b("social_work", swk, 1, "212107", "মানবীয় মনোবিজ্ঞান ও সমাজকর্ম", "Human Psychology and Social Work"))
            add(b("social_work", swk, 1, "212109", "অর্থনীতি ও সামাজিক উন্নয়ন", "Economics and Social Development"))
            add(b("social_work", swk, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("social_work", swk, 2, "222101", "নৃবিজ্ঞান পরিচিতি", "Introduction to Anthropology"))
            add(b("social_work", swk, 2, "222103", "সমাজবিজ্ঞান পরিচিতি", "Introduction to Sociology"))
            add(b("social_work", swk, 2, "222105", "সামাজিক নীতি ও পরিকল্পনা", "Social Policy and Planning"))
            add(b("social_work", swk, 2, "222107", "সামাজিক সমস্যা বিশ্লেষণ", "Social Problem Analysis"))
            add(b("social_work", swk, 2, "222109", "মানবীয় জীববিজ্ঞান ও বিকাশ", "Human Biology and Development"))
            add(b("social_work", swk, 2, "222111", "কম্পিউটার ও তথ্যপ্রযুক্তি", "Computers and Information Technology"))
            add(b("social_work", swk, 2, "222113", "বাংলাদেশের অর্থনীতি", "Economy of Bangladesh"))
            add(b("social_work", swk, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            add(b("social_work", swk, 3, "232101", "অপরাধ ও সমাজ", "Crime and Society"))
            add(b("social_work", swk, 3, "232103", "দারিদ্র্য ও সমাজসেবা নীতি অনুশীলন", "Poverty and Social Service Policy Practice"))
            add(b("social_work", swk, 3, "232105", "প্রকল্প পরিকল্পনা ও ব্যবস্থাপনা", "Project Planning and Management"))
            add(b("social_work", swk, 3, "232107", "ব্যক্তি সমাজকর্ম ও দলীয় সমাজকর্ম", "Social Case Work and Group Work"))
            add(b("social_work", swk, 3, "232109", "বাংলাদেশে স্বেচ্ছাসেবা ও এনজিও", "Volunteering and NGOs in Bangladesh"))
            add(b("social_work", swk, 3, "232111", "সমাজকর্ম তত্ত্বসমূহ", "Theories in Social Work"))
            add(b("social_work", swk, 3, "232113", "সামাজিক পরিসংখ্যান", "Social Statistics"))
            add(b("social_work", swk, 3, "232115", "সমাজকর্ম ব্যবহারিক (ফিল্ড ওয়ার্ক)", "Social Work Practicum"))
            add(b("social_work", swk, 4, "242101", "সামাজিক গবেষণা ও পরিসংখ্যান", "Social Research and Statistics"))
            add(b("social_work", swk, 4, "242103", "সামাজিক আইন ও মানবাধিকার", "Social Legislation and Human Rights"))
            add(b("social_work", swk, 4, "242105", "গ্রামীণ ও শহর উন্নয়ন", "Rural and Urban Development"))
            add(b("social_work", swk, 4, "242107", "চিকিৎসা ও মনোরোগ সমাজকর্ম", "Medical and Psychiatric Social Work"))
            add(b("social_work", swk, 4, "242109", "দুর্দশাগ্রস্ত গোষ্ঠীর সাথে সমাজকর্ম", "Social Work with Vulnerable Groups"))
            add(b("social_work", swk, 4, "242111", "জনসংখ্যা ও পরিবার কল্যাণ", "Population and Family Welfare"))
            add(b("social_work", swk, 4, "242113", "পরিবেশ ও দুর্যোগ ব্যবস্থাপনা", "Environment and Disaster Management"))
            add(b("social_work", swk, 4, "242115", "সংশোধনমূলক সেবা ও সমাজকর্ম", "Correctional Services"))

            // ================= ২. ইতিহাস বিভাগ (History) =================
            val his = "ইতিহাস"
            add(b("history", his, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("history", his, 1, "211503", "ইতিহাস পরিচিতি", "Introduction to History"))
            add(b("history", his, 1, "211505", "প্রাচীন বাংলার ইতিহাস (আদি থেকে ১২০৪ খ্রি.)", "History of Ancient Bengal up to 1204 A.D."))
            add(b("history", his, 1, "211507", "প্রাচীন বিশ্বসভ্যতার ইতিহাস", "History of Ancient Civilizations"))
            add(b("history", his, 1, "211509", "ঐতিহ্যবাহী চীন ও জাপানের ইতিহাস", "History of Traditional China and Japan"))
            add(b("history", his, 1, "211909", "রাজনৈতিক তত্ত্ব পরিচিতি (নন-মেজর)", "Introduction to Political Theory"))
            add(b("history", his, 2, "221501", "বাংলায় মুসলিম শাসনের ইতিহাস (১২০৪-১৭৫৭)", "History of Muslim Rule in Bengal (1204-1757)"))
            add(b("history", his, 2, "221503", "ইউরোপের ইতিহাস (১৪৫৩-১৭৮৯)", "History of Europe (1453-1789)"))
            add(b("history", his, 2, "221505", "ইংল্যান্ডের ইতিহাস (১৪৮৫-১৮৩২)", "History of England (1485-1832)"))
            add(b("history", his, 2, "221507", "মার্কিন যুক্তরাষ্ট্রের ইতিহাস (১৬০৭-১৮৭৭)", "History of the USA (1607-1877)"))
            add(b("history", his, 2, "221509", "মধ্যপ্রাচ্যের ইতিহাস (৫৭০-১২৫৮ খ্রি.)", "History of the Middle East (570-1258 A.D.)"))
            add(b("history", his, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            add(b("history", his, 3, "231501", "বাংলার ইতিহাস (১৭৫৭-১৯৪৭ খ্রি.)", "History of Bengal (1757-1947 A.D.)"))
            add(b("history", his, 3, "231503", "ইউরোপের ইতিহাস (১৭৮৯-১৯১৪)", "History of Europe (1789-1914)"))
            add(b("history", his, 3, "231505", "ভারতে মুসলিম শাসনের ইতিহাস (১২০৬-১৫২৬)", "History of Muslim Rule in India (1206-1526)"))
            add(b("history", his, 3, "231507", "মুঘল ভারতের ইতিহাস (১৫২৬-১৭০৭)", "History of Mughal India (1526-1707)"))
            add(b("history", his, 3, "231509", "পূর্ব এশিয়ার ইতিহাস (১৯১৪-১৯৪৫)", "History of East Asia (1914-1945)"))
            add(b("history", his, 3, "231511", "রাশিয়া ও সোভিয়েত ইউনিয়নের ইতিহাস (১৯১৭-১৯৯১)", "History of Russia and Soviet Union"))
            add(b("history", his, 3, "231513", "ইতিহাসের দর্শন", "Philosophy of History"))
            add(b("history", his, 3, "231515", "মুসলিম ভারতের শিল্প ও স্থাপত্য", "Art and Architecture of Muslim India"))
            add(b("history", his, 4, "241501", "বাংলাদেশের ইতিহাস (১৯৪৭-১৯৭১)", "History of Bangladesh (1947-1971)"))
            add(b("history", his, 4, "241503", "ইউরোপের ইতিহাস (১৯১৪ থেকে বর্তমান)", "History of Europe (1914 to Present)"))
            add(b("history", his, 4, "241505", "আধুনিক ভারত ও পাকিস্তানের ইতিহাস (১৭০৭-১৯৪৭)", "History of Modern India & Pakistan"))
            add(b("history", his, 4, "241507", "আন্তর্জাতিক সম্পর্কের ইতিহাস (১৯৪৫-বর্তমান)", "History of International Relations"))
            add(b("history", his, 4, "241509", "মধ্যপ্রাচ্যের ইতিহাস (১২৫৮-বর্তমান)", "History of the Middle East (1258 to Present)"))
            add(b("history", his, 4, "241511", "অর্থনৈতিক চিন্তার ইতিহাস ও বাংলাদেশের অর্থনীতি", "History of Economic Thought"))
            add(b("history", his, 4, "241513", "বিজ্ঞান ও প্রযুক্তির ইতিহাস", "History of Science and Technology"))
            add(b("history", his, 4, "241515", "বাংলাদেশের প্রত্নতাত্ত্বিক ঐতিহ্য", "Archaeological Heritage of Bangladesh"))
            add(b("history", his, 4, "241517", "ঐতিহাসিক গবেষণা পদ্ধতি", "Historical Research Methodology"))

            // ================= ৪. হিসাববিজ্ঞান বিভাগ (Accounting BBA) =================
            val acc = "হিসাববিজ্ঞান"
            add(b("accounting", acc, 1, "212501", "হিসাববিজ্ঞানের নীতিমালা", "Principles of Accounting"))
            add(b("accounting", acc, 1, "212503", "অর্থায়নের নীতিমালা", "Principles of Finance"))
            add(b("accounting", acc, 1, "212505", "বিপণনের নীতিমালা", "Principles of Marketing"))
            add(b("accounting", acc, 1, "212507", "ব্যবস্থাপনার নীতিমালা", "Principles of Management"))
            add(b("accounting", acc, 1, "212509", "ব্যষ্টিক অর্থনীতি", "Micro Economics"))
            add(b("accounting", acc, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("accounting", acc, 2, "222501", "কম্পিউটার ও তথ্যপ্রযুক্তি (হিসাববিজ্ঞান)", "Computer & Information Technology"))
            add(b("accounting", acc, 2, "222503", "বাংলাদেশে কর ব্যবস্থা (Taxation)", "Taxation in Bangladesh"))
            add(b("accounting", acc, 2, "222505", "ইন্টারমিডিয়েট অ্যাকাউন্টিং", "Intermediate Accounting"))
            add(b("accounting", acc, 2, "222507", "ব্যবসায় গণিত", "Business Mathematics"))
            add(b("accounting", acc, 2, "222509", "ব্যবসায় পরিসংখ্যান", "Business Statistics"))
            add(b("accounting", acc, 2, "222511", "সামষ্টিক অর্থনীতি", "Macro Economics"))
            add(b("accounting", acc, 2, "222513", "ব্যবসায়িক যোগাযোগ ও প্রতিবেদন লিখন", "Business Communication & Report Writing"))
            add(b("accounting", acc, 3, "232501", "নিরীক্ষা ও নিশ্চয়তা (Audit & Assurance)", "Audit and Assurance"))
            add(b("accounting", acc, 3, "232503", "উচ্চতর হিসাববিজ্ঞান-১", "Advanced Accounting-I"))
            add(b("accounting", acc, 3, "232505", "উৎপাদন ব্যয় হিসাববিজ্ঞান (Cost Accounting)", "Cost Accounting"))
            add(b("accounting", acc, 3, "232507", "ব্যবস্থাপনা হিসাববিজ্ঞান", "Management Accounting"))
            add(b("accounting", acc, 3, "232509", "ব্যবসায় ও বাণিজ্যিক আইন", "Business and Commercial Laws"))
            add(b("accounting", acc, 3, "232511", "উদ্যোক্তা উন্নয়ন (Entrepreneurship)", "Entrepreneurship"))
            add(b("accounting", acc, 3, "232513", "আর্থিক ব্যবস্থাপনা (Financial Management)", "Financial Management"))
            add(b("accounting", acc, 3, "232515", "ব্যাংকিং ও বিমা", "Banking and Insurance"))
            add(b("accounting", acc, 4, "242501", "হিসাববিজ্ঞান তত্ত্ব (Accounting Theory)", "Accounting Theory"))
            add(b("accounting", acc, 4, "242503", "উচ্চতর নিরীক্ষা ও পেশাগত নৈতিকতা", "Advanced Auditing & Professional Ethics"))
            add(b("accounting", acc, 4, "242505", "অ্যাকাউন্টিং ইনফরমেশন সিস্টেমস (AIS)", "Accounting Information Systems"))
            add(b("accounting", acc, 4, "242507", "সাংগঠনিক আচরণ (Organizational Behavior)", "Organizational Behavior"))
            add(b("accounting", acc, 4, "242509", "কর্পোরেট আইন ও অনুশীলন", "Corporate Law and Practices"))
            add(b("accounting", acc, 4, "242511", "চলতি মূলধন ও আর্থিক বিবরণী বিশ্লেষণ", "Working Capital & Financial Statement Analysis"))
            add(b("accounting", acc, 4, "242513", "উচ্চতর হিসাববিজ্ঞান-২", "Advanced Accounting-II"))
            add(b("accounting", acc, 4, "242515", "বিনিয়োগ বিশ্লেষণ ও পোর্টফোলিও ব্যবস্থাপনা", "Investment Analysis & Portfolio Management"))

            // ================= ৫. ব্যবস্থাপনা বিভাগ (Management BBA) =================
            val mgt = "ব্যবস্থাপনা"
            add(b("management", mgt, 1, "212601", "ব্যবসায় পরিচিতি", "Introduction to Business"))
            add(b("management", mgt, 1, "212603", "ব্যবস্থাপনা নীতিমালা", "Principles of Management"))
            add(b("management", mgt, 1, "212605", "হিসাববিজ্ঞান নীতিমালা", "Principles of Accounting"))
            add(b("management", mgt, 1, "212607", "বাজারজাতকরণ নীতিমালা", "Principles of Marketing"))
            add(b("management", mgt, 1, "212609", "ব্যষ্টিক অর্থনীতি", "Micro-Economics"))
            add(b("management", mgt, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("management", mgt, 2, "222601", "ব্যবসায়ে কম্পিউটার ও তথ্যপ্রযুক্তি", "Computer & IT in Business"))
            add(b("management", mgt, 2, "222603", "ব্যবসায়িক যোগাযোগ", "Business Communication & Report Writing"))
            add(b("management", mgt, 2, "222605", "সামষ্টিক অর্থনীতি", "Macro Economics"))
            add(b("management", mgt, 2, "222607", "সাংগঠনিক আচরণ", "Organizational Behavior"))
            add(b("management", mgt, 2, "222609", "ব্যবসায় গণিত", "Business Mathematics"))
            add(b("management", mgt, 2, "222611", "ব্যবসায়িক পরিসংখ্যান", "Statistics for Business"))
            add(b("management", mgt, 2, "222613", "উৎপাদন ব্যয় হিসাববিজ্ঞান", "Cost Accounting"))
            add(b("management", mgt, 3, "232601", "ব্যবসায় আইন", "Business Law"))
            add(b("management", mgt, 3, "232603", "বিপণন ব্যবস্থাপনা", "Marketing Management"))
            add(b("management", mgt, 3, "232605", "আর্থিক ব্যবস্থাপনা", "Financial Management"))
            add(b("management", mgt, 3, "232607", "মানবসম্পদ ব্যবস্থাপনা (HRM)", "Human Resource Management"))
            add(b("management", mgt, 3, "232609", "উৎপাদন ও অপারেশনস ব্যবস্থাপনা", "Production Management"))
            add(b("management", mgt, 3, "232611", "কর আইন ও অনুশীলন", "Tax Law and Practice"))
            add(b("management", mgt, 3, "232613", "ব্যবস্থাপনা হিসাববিজ্ঞান", "Management Accounting"))
            add(b("management", mgt, 3, "232615", "বিমা ও ঝুঁকি ব্যবস্থাপনা", "Insurance and Risk Management"))
            add(b("management", mgt, 4, "242601", "আন্তর্জাতিক ব্যবসায়", "International Business"))
            add(b("management", mgt, 4, "242603", "কর্পোরেট সুশাসন (Corporate Governance)", "Corporate Governance"))
            add(b("management", mgt, 4, "242605", "অপারেশনস ম্যানেজমেন্ট", "Operations Management"))
            add(b("management", mgt, 4, "242607", "শিল্প সম্পর্ক (Industrial Relations)", "Industrial Relations"))
            add(b("management", mgt, 4, "242609", "উদ্যোক্তা উন্নয়ন", "Entrepreneurship Development"))
            add(b("management", mgt, 4, "242611", "প্রকল্প ব্যবস্থাপনা (Project Management)", "Project Management"))
            add(b("management", mgt, 4, "242613", "কৌশলগত ব্যবস্থাপনা (Strategic Management)", "Strategic Management"))
            add(b("management", mgt, 4, "242615", "বাংলাদেশের অর্থনীতি", "Bangladesh Economy"))

            // ================= ৬. মার্কেটিং বিভাগ (Marketing BBA) =================
            val mkt = "মার্কেটিং"
            add(b("marketing", mkt, 1, "212301", "বিপণনের নীতিমালা", "Principles of Marketing"))
            add(b("marketing", mkt, 1, "212303", "ব্যবস্থাপনার নীতিমালা", "Principles of Management"))
            add(b("marketing", mkt, 1, "212305", "হিসাববিজ্ঞানের নীতিমালা", "Principles of Accounting"))
            add(b("marketing", mkt, 1, "212307", "অর্থায়নের নীতিমালা", "Principles of Finance"))
            add(b("marketing", mkt, 1, "212309", "ব্যষ্টিক অর্থনীতি", "Microeconomics"))
            add(b("marketing", mkt, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("marketing", mkt, 2, "222301", "ব্যবসায়ে কম্পিউটার ও তথ্যপ্রযুক্তি", "Computer & IT in Business"))
            add(b("marketing", mkt, 2, "222303", "ব্যবসায়িক যোগাযোগ", "Business Communication"))
            add(b("marketing", mkt, 2, "222305", "সামষ্টিক অর্থনীতি", "Macroeconomics"))
            add(b("marketing", mkt, 2, "222307", "ভোক্তা আচরণ (Consumer Behavior)", "Consumer Behavior"))
            add(b("marketing", mkt, 2, "222309", "ব্যবসায় গণিত", "Business Mathematics"))
            add(b("marketing", mkt, 2, "222311", "ব্যবসায় পরিসংখ্যান", "Business Statistics"))
            add(b("marketing", mkt, 2, "222313", "ব্যয় ও ব্যবস্থাপনা হিসাববিজ্ঞান", "Cost and Management Accounting"))
            add(b("marketing", mkt, 3, "232301", "বিজ্ঞাপন ও প্রসার (Advertising)", "Advertising and Promotion"))
            add(b("marketing", mkt, 3, "232303", "পণ্য ও মূল্য নির্ধারণ ব্যবস্থাপনা", "Product and Pricing Management"))
            add(b("marketing", mkt, 3, "232305", "বিক্রয়কর্ম ও বিক্রয় ব্যবস্থাপনা", "Salesmanship and Sales Management"))
            add(b("marketing", mkt, 3, "232307", "সরবরাহ শৃঙ্খল ও বণ্টন ব্যবস্থাপনা", "Supply Chain & Distribution Management"))
            add(b("marketing", mkt, 3, "232309", "ব্র্যান্ড ব্যবস্থাপনা", "Brand Management"))
            add(b("marketing", mkt, 3, "232311", "ব্যবসায় আইন", "Business Law"))
            add(b("marketing", mkt, 3, "232313", "উদ্যোক্তা উন্নয়ন", "Entrepreneurship"))
            add(b("marketing", mkt, 3, "232315", "আর্থিক ব্যবস্থাপনা", "Financial Management"))
            add(b("marketing", mkt, 4, "242301", "আন্তর্জাতিক মার্কেটিং", "International Marketing"))
            add(b("marketing", mkt, 4, "242303", "মার্কেটিং রিসার্চ", "Marketing Research"))
            add(b("marketing", mkt, 4, "242305", "সেবা বিপণন (Services Marketing)", "Services Marketing"))
            add(b("marketing", mkt, 4, "242307", "খুচরা বিক্রয় ব্যবস্থাপনা (Retail)", "Retail Management"))
            add(b("marketing", mkt, 4, "242309", "কৌশলগত মার্কেটিং", "Strategic Marketing"))
            add(b("marketing", mkt, 4, "242311", "ই-কমার্স ও ডিজিটাল মার্কেটিং", "E-Commerce and Digital Marketing"))
            add(b("marketing", mkt, 4, "242313", "কর্পোরেট কালচার ও নৈতিকতা", "Corporate Culture and Ethics"))
            add(b("marketing", mkt, 4, "242315", "কৃষি ও গ্রামীণ বিপণন", "Agricultural and Rural Marketing"))

            // ================= ৭. ফিন্যান্স ও ব্যাংকিং (Finance & Banking) =================
            val fin = "ফিন্যান্স ও ব্যাংকিং"
            add(b("finance_banking", fin, 1, "212401", "অর্থায়নের নীতিমালা", "Principles of Finance"))
            add(b("finance_banking", fin, 1, "212403", "হিসাববিজ্ঞানের নীতিমালা", "Principles of Accounting"))
            add(b("finance_banking", fin, 1, "212405", "ব্যবস্থাপনার নীতিমালা", "Principles of Management"))
            add(b("finance_banking", fin, 1, "212407", "বিপণনের নীতিমালা", "Principles of Marketing"))
            add(b("finance_banking", fin, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("finance_banking", fin, 2, "222401", "বাণিজ্যিক ব্যাংক ব্যবস্থাপনা", "Commercial Bank Management"))
            add(b("finance_banking", fin, 2, "222403", "বিমা ও ঝুঁকি ব্যবস্থাপনা", "Insurance and Risk Management"))
            add(b("finance_banking", fin, 2, "222405", "আর্থিক প্রতিষ্ঠান ও বাজার", "Financial Institutions and Markets"))
            add(b("finance_banking", fin, 2, "222407", "ব্যবসায় গণিত ও পরিসংখ্যান", "Business Mathematics & Statistics"))
            add(b("finance_banking", fin, 3, "232401", "কর্পোরেট ফিন্যান্স ও মূলধন বাজেটিং", "Corporate Finance"))
            add(b("finance_banking", fin, 3, "232403", "আর্থিক বিশ্লেষণ ও নিয়ন্ত্রণ", "Financial Analysis and Control"))
            add(b("finance_banking", fin, 3, "232405", "বাংলাদেশের কেন্দ্রীয় ব্যাংকিং ও মুদ্রানীতি", "Central Banking & Monetary Policy"))
            add(b("finance_banking", fin, 3, "232407", "ব্যাংকিং আইন ও অনুশীলন", "Law and Practice of Banking"))
            add(b("finance_banking", fin, 4, "242401", "বিনিয়োগ বিশ্লেষণ ও পোর্টফোলিও", "Investment Analysis & Portfolio Management"))
            add(b("finance_banking", fin, 4, "242403", "আন্তর্জাতিক অর্থায়ন ও বৈদেশিক মুদ্রা", "International Finance & Foreign Exchange"))
            add(b("finance_banking", fin, 4, "242405", "ইসলামী ব্যাংকিং ও অর্থায়ন", "Islamic Banking and Finance"))
            add(b("finance_banking", fin, 4, "242407", "পুঁজিবাজার ও ডেরিভেটিভস", "Capital Market & Derivatives"))

            // ================= ৮. বাংলা বিভাগ (Bangla) =================
            val bng = "বাংলা"
            add(b("bangla", bng, 1, "211001", "বাংলা সাহিত্যের ইতিহাস-১ (প্রাচীন ও মধ্যযুগ)", "History of Bangla Literature-I"))
            add(b("bangla", bng, 1, "211003", "বাংলা কবিতা-১ (চর্যাপদ ও বৈষ্ণব পদাবলী)", "Bangla Poetry-I"))
            add(b("bangla", bng, 1, "211005", "বাংলা ছন্দ ও অলংকার", "Bangla Chhanda and Alankar"))
            add(b("bangla", bng, 1, "211007", "বাংলা ভাষার ইতিহাস ও ব্যবহারিক বাংলা", "History of Bangla Language"))
            add(b("bangla", bng, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("bangla", bng, 2, "221001", "বাংলা সাহিত্যের ইতিহাস-২ (১৮০০-১৯৪৭)", "History of Bangla Literature-II"))
            add(b("bangla", bng, 2, "221003", "বাংলা কাব্য-২ (মাইকেল, রবীন্দ্র ও নজরুল)", "Bangla Poetry-II"))
            add(b("bangla", bng, 2, "221005", "বাংলা প্রবন্ধ ও নাটক-১", "Bangla Essay and Drama-I"))
            add(b("bangla", bng, 2, "221007", "বাংলা উপন্যাস-১", "Bangla Novel-I"))
            add(b("bangla", bng, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            add(b("bangla", bng, 3, "231001", "বাংলা উপন্যাস-২", "Bangla Novel-II"))
            add(b("bangla", bng, 3, "231003", "বাংলা ছোটগল্প-১", "Bangla Short Stories-I"))
            add(b("bangla", bng, 3, "231005", "সাহিত্যের রূপ ও রীতি", "Forms and Styles of Literature"))
            add(b("bangla", bng, 3, "231007", "লোকসাহিত্য ও সংস্কৃতি", "Folklore and Culture"))
            add(b("bangla", bng, 4, "241001", "বাংলা সাহিত্যের ইতিহাস-৩ (১৯৪৭-২০০০)", "History of Bangla Literature-III"))
            add(b("bangla", bng, 4, "241003", "বাংলা উপন্যাস-৩", "Bangla Novel-III"))
            add(b("bangla", bng, 4, "241005", "পাশ্চাত্য সাহিত্যতত্ত্ব ও সমালোচনা পদ্ধতি", "Western Literary Theories & Criticism"))
            add(b("bangla", bng, 4, "241007", "বাংলা নাটক-২", "Bangla Drama-II"))
            add(b("bangla", bng, 4, "241009", "ধ্রুপদী সাহিত্য (অনুবাদ)", "Classical Literature (Translated)"))
            add(b("bangla", bng, 4, "241011", "বাংলা ছোটগল্প-২", "Bangla Short Stories-II"))
            add(b("bangla", bng, 4, "241013", "বাংলা কবিতা-৩", "Bangla Poetry-III"))
            add(b("bangla", bng, 4, "241015", "ধ্বনিতত্ত্ব ও ভাষাবিজ্ঞান", "Phonetics and Linguistics"))
            add(b("bangla", bng, 4, "241017", "বাংলাদেশের মুক্তিযুদ্ধের সাহিত্য", "Literature on Bangladesh Liberation War"))

            // ================= ৯. ইংরেজি বিভাগ (English) =================
            val eng = "ইংরেজি"
            add(b("english", eng, 1, "211101", "ইংরেজি পঠন ও লিখন দক্ষতা", "English Reading and Writing Skills"))
            add(b("english", eng, 1, "211103", "কবিতা পরিচিতি (Introduction to Poetry)", "Introduction to Poetry"))
            add(b("english", eng, 1, "211105", "গদ্য ও কথাসাহিত্য পরিচিতি", "Introduction to Prose & Fiction"))
            add(b("english", eng, 1, "211107", "নাটক পরিচিতি (Introduction to Drama)", "Introduction to Drama"))
            add(b("english", eng, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("english", eng, 2, "221101", "ইংরেজি সাহিত্যের ইতিহাস", "History of English Literature"))
            add(b("english", eng, 2, "221103", "রোমান্টিক কবিতা (Romantic Poetry)", "Romantic Poetry"))
            add(b("english", eng, 2, "221105", "উচ্চতর পঠন ও একাডেমিক লিখন", "Advanced Reading and Writing"))
            add(b("english", eng, 2, "221107", "সপ্তদশ ও অষ্টাদশ শতাব্দীর সাহিত্য", "17th & 18th Century Literature"))
            add(b("english", eng, 3, "231101", "এলিজাবেথান ও জ্যাকোবিয়ান নাটক", "Elizabethan and Jacobean Drama"))
            add(b("english", eng, 3, "231103", "ষোড়শ ও সপ্তদশ শতাব্দীর কবিতা", "16th & 17th Century Poetry"))
            add(b("english", eng, 3, "231105", "ভিক্টোরিয়ান কবিতা", "Victorian Poetry"))
            add(b("english", eng, 3, "231107", "সাহিত্য সমালোচনা পরিচিতি", "Introduction to Literary Criticism"))
            add(b("english", eng, 3, "231109", "ভাষাবিজ্ঞান পরিচিতি", "Introduction to Linguistics"))
            add(b("english", eng, 4, "241101", "ঊনবিংশ ও বিংশ শতাব্দীর উপন্যাস", "19th & 20th Century Novel"))
            add(b("english", eng, 4, "241103", "আধুনিক নাটক (Modern Drama)", "Modern Drama"))
            add(b("english", eng, 4, "241105", "বিংশ শতাব্দীর কবিতা", "Twentieth Century Poetry"))
            add(b("english", eng, 4, "241107", "আমেরিকান সাহিত্য", "American Literature"))
            add(b("english", eng, 4, "241109", "ধ্রুপদী অনুবাদ সাহিত্য (Classics in Translation)", "Classics in Translation"))
            add(b("english", eng, 4, "241111", "সাহিত্য তত্ত্ব ও সমালোচনা", "Literary Criticism & Theory"))

            // ================= ১০. ইসলামের ইতিহাস ও সংস্কৃতি =================
            val ihc = "ইসলামের ইতিহাস ও সংস্কৃতি"
            add(b("islamic_history", ihc, 1, "211601", "মুসলমানদের ইতিহাস (৫৭০-৭৫০ খ্রি.)", "History of the Muslims (570-750 AD)"))
            add(b("islamic_history", ihc, 1, "211603", "মুসলমানদের ইতিহাস (৭৫০-১২৫৮ খ্রি.)", "History of the Muslims (750-1258 AD)"))
            add(b("islamic_history", ihc, 1, "211605", "স্পেনে মুসলমানদের ইতিহাস (৭১০-১৪৯২ খ্রি.)", "History of the Muslims in Spain"))
            add(b("islamic_history", ihc, 1, "211607", "সিরিয়া, মিসর ও উত্তর আফ্রিকায় মুসলিম শাসন", "Muslim Rule in Syria, Egypt & North Africa"))
            add(b("islamic_history", ihc, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("islamic_history", ihc, 2, "221601", "ভারতে মুসলিম শাসন (সুলতানি আমল)", "Muslim Rule in India (Sultanate Period)"))
            add(b("islamic_history", ihc, 2, "221603", "ইসলামী শিল্প ও স্থাপত্যের ইতিহাস", "History of Art and Architecture in Islam"))
            add(b("islamic_history", ihc, 2, "221605", "বাংলায় ইসলামের অভ্যুদয় ও বিস্তার", "Rise and Spread of Islam in Bengal"))
            add(b("islamic_history", ihc, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            add(b("islamic_history", ihc, 3, "231601", "ভারতে মুঘল শাসন (১৫২৬-১৭০৭)", "Mughal Rule in India"))
            add(b("islamic_history", ihc, 3, "231603", "মুসলিম দর্শন ও চিন্তার ইতিহাস", "History of Muslim Thought"))
            add(b("islamic_history", ihc, 3, "231605", "আধুনিক পশ্চিম এশিয়া ও তুরস্ক", "Modern West Asia and Turkey"))
            add(b("islamic_history", ihc, 3, "231607", "ভারতে মুসলিম শাসনতান্ত্রিক ইতিহাস", "Constitutional History of Muslim Rule in India"))
            add(b("islamic_history", ihc, 4, "241601", "বিজ্ঞান ও সভ্যতায় মুসলমানদের অবদান", "Muslim Contribution to Science & Civilization"))
            add(b("islamic_history", ihc, 4, "241603", "আধুনিক মধ্যপ্রাচ্যের ইতিহাস", "History of Modern Middle East"))
            add(b("islamic_history", ihc, 4, "241605", "দক্ষিণ-পূর্ব এশিয়ার মুসলমানদের ইতিহাস", "History of South-East Asian Muslims"))
            add(b("islamic_history", ihc, 4, "241607", "সমকালীন মুসলিম বিশ্ব", "Contemporary Islamic World"))

            // ================= ১১. দর্শন বিভাগ (Philosophy) =================
            val phi = "দর্শন"
            add(b("philosophy", phi, 1, "211701", "সাধারণ দর্শন পরিচিতি", "Introduction to Philosophy"))
            add(b("philosophy", phi, 1, "211703", "পাশ্চাত্য দর্শনের ইতিহাস (প্রাচীন ও মধ্যযুগ)", "History of Western Philosophy (Ancient & Medieval)"))
            add(b("philosophy", phi, 1, "211705", "যুক্তিবিদ্যা (Logic)", "General Logic"))
            add(b("philosophy", phi, 1, "211707", "নীতিবিদ্যা (Ethics)", "Introduction to Ethics"))
            add(b("philosophy", phi, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("philosophy", phi, 2, "221701", "আধুনিক পাশ্চাত্য দর্শনের ইতিহাস", "History of Modern Western Philosophy"))
            add(b("philosophy", phi, 2, "221703", "প্রতীকী যুক্তিবিদ্যা (Symbolic Logic)", "Symbolic Logic"))
            add(b("philosophy", phi, 2, "221705", "মুসলিম দর্শন", "Muslim Philosophy"))
            add(b("philosophy", phi, 2, "221707", "ভারতীয় দর্শন", "Indian Philosophy"))
            add(b("philosophy", phi, 3, "231701", "জ্ঞানবিদ্যা ও অধিবিদ্যা", "Epistemology and Metaphysics"))
            add(b("philosophy", phi, 3, "231703", "সমকালীন পাশ্চাত্য দর্শন", "Contemporary Western Philosophy"))
            add(b("philosophy", phi, 3, "231705", "ধর্মদর্শন", "Philosophy of Religion"))
            add(b("philosophy", phi, 3, "231707", "সামাজিক ও রাজনৈতিক দর্শন", "Social and Political Philosophy"))
            add(b("philosophy", phi, 4, "241701", "বাঙালির দর্শন", "Philosophy of Bengal"))
            add(b("philosophy", phi, 4, "241703", "অস্তিত্ববাদ ও প্রপঞ্চবাদ", "Existentialism and Phenomenology"))
            add(b("philosophy", phi, 4, "241705", "নন্দনতত্ত্ব (Aesthetics)", "Aesthetics"))
            add(b("philosophy", phi, 4, "241707", "ব্যবহারিক নীতিবিদ্যা", "Applied Ethics"))

            // ================= ১২. সমাজবিজ্ঞান বিভাগ (Sociology) =================
            val soc = "সমাজবিজ্ঞান"
            add(b("sociology", soc, 1, "212001", "প্রারম্ভিক সমাজবিজ্ঞান", "Introductory Sociology"))
            add(b("sociology", soc, 1, "212003", "সামাজিক ইতিহাস ও বিশ্বসভ্যতা", "Social History and World Civilization"))
            add(b("sociology", soc, 1, "212005", "সামাজিক মনোবিজ্ঞান", "Social Psychology"))
            add(b("sociology", soc, 1, "212007", "বাংলাদেশের সমাজ ও সংস্কৃতি", "Society and Culture of Bangladesh"))
            add(b("sociology", soc, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("sociology", soc, 2, "222001", "ধ্রুপদী সমাজতাত্ত্বিক তত্ত্ব", "Classical Sociological Theories"))
            add(b("sociology", soc, 2, "222003", "গ্রামীণ ও নগর সমাজবিজ্ঞান", "Rural and Urban Sociology"))
            add(b("sociology", soc, 2, "222005", "বাংলাদেশের সামাজিক সমস্যা", "Social Problems in Bangladesh"))
            add(b("sociology", soc, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            add(b("sociology", soc, 3, "232001", "সমকালীন সমাজতাত্ত্বিক তত্ত্ব", "Contemporary Sociological Theories"))
            add(b("sociology", soc, 3, "232003", "সামাজিক গবেষণা পদ্ধতি", "Social Research Methods"))
            add(b("sociology", soc, 3, "232005", "সামাজিক পরিসংখ্যান", "Social Statistics"))
            add(b("sociology", soc, 3, "232007", "উন্নয়ন সমাজবিজ্ঞান ও জেন্ডার স্টাডিজ", "Sociology of Development & Gender"))
            add(b("sociology", soc, 4, "242001", "সামাজিক স্তরবিন্যাস ও অসমতা", "Social Stratification and Inequality"))
            add(b("sociology", soc, 4, "242003", "পরিবেশ সমাজবিজ্ঞান", "Environmental Sociology"))
            add(b("sociology", soc, 4, "242005", "অপরাধবিজ্ঞান (Criminology)", "Criminology"))
            add(b("sociology", soc, 4, "242007", "শিল্প ও স্বাস্থ্য সমাজবিজ্ঞান", "Industrial & Health Sociology"))

            // ================= ১৩. অর্থনীতি বিভাগ (Economics) =================
            val eco = "অর্থনীতি"
            add(b("economics", eco, 1, "212201", "ব্যষ্টিক অর্থনীতি (Microeconomics)", "Basic Microeconomics"))
            add(b("economics", eco, 1, "212203", "সামষ্টিক অর্থনীতি (Macroeconomics)", "Basic Macroeconomics"))
            add(b("economics", eco, 1, "212205", "অর্থনীতির মৌলিক গণিত", "Basic Mathematics for Economics"))
            add(b("economics", eco, 1, "212207", "অর্থনীতির মৌলিক পরিসংখ্যান", "Basic Statistics for Economics"))
            add(b("economics", eco, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
            add(b("economics", eco, 2, "222201", "মধ্যবর্তী ব্যষ্টিক অর্থনীতি", "Intermediate Microeconomics"))
            add(b("economics", eco, 2, "222203", "মধ্যবর্তী সামষ্টিক অর্থনীতি", "Intermediate Macroeconomics"))
            add(b("economics", eco, 2, "222205", "বাংলাদেশের অর্থনীতি", "Bangladesh Economy"))
            add(b("economics", eco, 2, "222207", "কম্পিউটার ও তথ্যপ্রযুক্তি", "Computer & Information Technology"))
            add(b("economics", eco, 3, "232201", "গাণিতিক অর্থনীতি", "Mathematical Economics"))
            add(b("economics", eco, 3, "232203", "আন্তর্জাতিক অর্থনীতি", "International Economics"))
            add(b("economics", eco, 3, "232205", "সরকারি অর্থায়ন (Public Finance)", "Public Finance"))
            add(b("economics", eco, 3, "232207", "উন্নয়ন অর্থনীতি", "Development Economics"))
            add(b("economics", eco, 4, "242201", "অর্থমিতি (Econometrics)", "Introductory Econometrics"))
            add(b("economics", eco, 4, "242203", "মুদ্রা ও ব্যাংকিং অর্থনীতি", "Monetary and Banking Economics"))
            add(b("economics", eco, 4, "242205", "বাংলাদেশের অর্থনৈতিক পরিকল্পনা ও বাজেট", "Economic Planning in Bangladesh"))
            add(b("economics", eco, 4, "242207", "পরিবেশ ও সম্পদ অর্থনীতি", "Environmental & Resource Economics"))

            // ================= ১৪–২১. বিজ্ঞান ও অন্যান্য বিভাগ =================
            val sciCatalog = listOf(
                Triple("psychology", "মনোবিজ্ঞান", listOf(
                    Triple(1L, "213401", "সাধারণ মনোবিজ্ঞান" to "General Psychology"),
                    Triple(1L, "213403", "পরীক্ষণ মনোবিজ্ঞান" to "Experimental Psychology"),
                    Triple(1L, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস" to "Emergence of Bangladesh"),
                    Triple(2L, "223401", "বিকাশ মনোবিজ্ঞান" to "Developmental Psychology"),
                    Triple(2L, "223403", "সামাজিক মনোবিজ্ঞান" to "Social Psychology"),
                    Triple(3L, "233401", "অস্বাভাবিক মনোবিজ্ঞান" to "Abnormal Psychology"),
                    Triple(3L, "233403", "মনস্তাত্ত্বিক পরিসংখ্যান ও পরিমাপ" to "Psychological Statistics"),
                    Triple(4L, "243401", "ক্লিনিক্যাল মনোবিজ্ঞান" to "Clinical Psychology"),
                    Triple(4L, "243403", "কাউন্সেলিং ও অর্গানাইজেশনাল সাইকোলজি" to "Counseling Psychology")
                )),
                Triple("geography", "ভূগোল ও পরিবেশ", listOf(
                    Triple(1L, "213201", "প্রাকৃতিক ভূগোল" to "Physical Geography"),
                    Triple(1L, "213203", "মানবীয় ভূগোল" to "Human Geography"),
                    Triple(1L, "213205", "মানচিত্রাঙ্কন ও জরিপ" to "Cartography & Surveying"),
                    Triple(2L, "223201", "জলবায়ুবিজ্ঞান ও সমুদ্রবিজ্ঞান" to "Climatology & Oceanography"),
                    Triple(2L, "223203", "অর্থনৈতিক ভূগোল" to "Economic Geography"),
                    Triple(3L, "233201", "বাংলাদেশের ভূগোল" to "Geography of Bangladesh"),
                    Triple(3L, "233203", "পরিবেশ ব্যবস্থাপনা ও ভূমি ব্যবহার" to "Environmental Management"),
                    Triple(4L, "243201", "জিআইএস (GIS) ও রিমোট সেন্সিং" to "GIS and Remote Sensing"),
                    Triple(4L, "243203", "দুর্যোগ ব্যবস্থাপনা" to "Disaster Management")
                )),
                Triple("mathematics", "গণিত", listOf(
                    Triple(1L, "213701", "মৌলিক গণিত (Fundamentals of Math)" to "Fundamentals of Mathematics"),
                    Triple(1L, "213703", "ক্যালকুলাস-১ (Calculus-I)" to "Differential & Integral Calculus-I"),
                    Triple(1L, "213705", "রৈখিক বীজগণিত (Linear Algebra)" to "Linear Algebra"),
                    Triple(1L, "213707", "বিশ্লেষণী ও ভেক্টর জ্যামিতি" to "Analytic & Vector Geometry"),
                    Triple(2L, "223701", "ক্যালকুলাস-২ (Calculus-II)" to "Multivariable Calculus-II"),
                    Triple(2L, "223703", "সাধারণ অন্তরক সমীকরণ (ODE)" to "Ordinary Differential Equations"),
                    Triple(2L, "223705", "ফরট্রান প্রোগ্রামিং ও ম্যাথল্যাব" to "Computer Programming (FORTRAN)"),
                    Triple(3L, "233701", "বিমূর্ত বীজগণিত (Abstract Algebra)" to "Abstract Algebra"),
                    Triple(3L, "233703", "বাস্তব বিশ্লেষণ (Real Analysis)" to "Real Analysis"),
                    Triple(3L, "233705", "জটিল বিশ্লেষণ (Complex Analysis)" to "Complex Analysis"),
                    Triple(3L, "233707", "সাংখ্যিক বিশ্লেষণ (Numerical Analysis)" to "Numerical Analysis"),
                    Triple(4L, "243701", "আংশিক অন্তরক সমীকরণ (PDE)" to "Partial Differential Equations"),
                    Triple(4L, "243703", "টপোলজি ও ফাংশনাল অ্যানালাইসিস" to "Topology & Functional Analysis"),
                    Triple(4L, "243705", "টেনসর বিশ্লেষণ ও ফ্লুইড ডাইনামিক্স" to "Tensor & Fluid Dynamics")
                )),
                Triple("physics", "পদার্থবিজ্ঞান", listOf(
                    Triple(1L, "212701", "বলবিদ্যা ও পদার্থের ধর্ম (Mechanics)" to "Mechanics & Properties of Matter"),
                    Triple(1L, "212703", "তাপ, তাপগতিবিদ্যা ও বিকিরণ" to "Heat & Thermodynamics"),
                    Triple(1L, "212705", "তরঙ্গ ও আলোকবিজ্ঞান পরিচিতি" to "Waves & Optics Basics"),
                    Triple(2L, "222701", "তড়িৎ ও চুম্বকত্ব (Electricity & Magnetism)" to "Electricity and Magnetism"),
                    Triple(2L, "222703", "জ্যামিতিক ও ভৌত আলোকবিজ্ঞান" to "Geometrical & Physical Optics"),
                    Triple(3L, "232701", "কোয়ান্টাম বলবিদ্যা-১" to "Quantum Mechanics-I"),
                    Triple(3L, "232703", "ইলেকট্রনিক্স ও সার্কিট তত্ত্ব" to "Electronics"),
                    Triple(3L, "232705", "পারমাণবিক ও আণবিক পদার্থবিজ্ঞান" to "Atomic & Molecular Physics"),
                    Triple(4L, "242701", "নিউক্লিয়ার পদার্থবিজ্ঞান" to "Nuclear Physics"),
                    Triple(4L, "242703", "সলিড স্টেট পদার্থবিজ্ঞান" to "Solid State Physics"),
                    Triple(4L, "242705", "আপেক্ষিকতা তত্ত্ব ও জ্যোতির্পদার্থবিজ্ঞান" to "Relativity & Astrophysics")
                )),
                Triple("chemistry", "রসায়ন", listOf(
                    Triple(1L, "212801", "অজৈব রসায়ন-১" to "Inorganic Chemistry-I"),
                    Triple(1L, "212803", "ভৌত রসায়ন-১" to "Physical Chemistry-I"),
                    Triple(1L, "212805", "জৈব রসায়ন পরিচিতি" to "Fundamentals of Organic Chemistry"),
                    Triple(2L, "222801", "জৈব রসায়ন-১" to "Organic Chemistry-I"),
                    Triple(2L, "222803", "বিশ্লেষণী রসায়ন" to "Analytical Chemistry"),
                    Triple(3L, "232801", "ভৌত রসায়ন-২ ও তড়িৎ রসায়ন" to "Physical Chemistry-II"),
                    Triple(3L, "232803", "কো-অর্ডিনেশন ও ট্রানজিশন মেটাল" to "Coordination Chemistry"),
                    Triple(4L, "242801", "স্পেকট্রোস্কোপি ও স্টেরিওকেমিস্ট্রি" to "Spectroscopy & Stereochemistry"),
                    Triple(4L, "242803", "শিল্প ও পরিবেশ রসায়ন" to "Industrial & Environmental Chemistry")
                )),
                Triple("botany", "উদ্ভিদবিজ্ঞান", listOf(
                    Triple(1L, "213001", "অণুজীববিজ্ঞান, ছত্রাক ও শৈবাল" to "Microbiology, Mycology & Phycology"),
                    Triple(1L, "213003", "উচ্চতর অপুষ্পক উদ্ভিদ" to "Higher Cryptogams"),
                    Triple(2L, "223001", "ব্রায়োফাইটা, টেরিডোফাইটা ও নগ্নবীজী" to "Bryophyta, Pteridophyta & Gymnosperms"),
                    Triple(2L, "223003", "সপুষ্পক উদ্ভিদের শ্রেণিবিন্যাস" to "Taxonomy of Angiosperms"),
                    Triple(3L, "233001", "উদ্ভিদ শরীরতত্ত্ব ও প্রাণরসায়ন" to "Plant Physiology & Biochemistry"),
                    Triple(3L, "233003", "কোষবিদ্যা ও জিনতত্ত্ব" to "Cytology & Genetics"),
                    Triple(4L, "243001", "উদ্ভিদ বাস্তুসংস্থান ও পরিবেশ" to "Plant Ecology"),
                    Triple(4L, "243003", "জৈবপ্রযুক্তি ও টিস্যু কালচার" to "Plant Biotechnology")
                )),
                Triple("zoology", "প্রাণিবিজ্ঞান", listOf(
                    Triple(1L, "213101", "অমেরুদণ্ডী প্রাণিবিজ্ঞান" to "Non-Chordata Zoology"),
                    Triple(1L, "213103", "কোষবিদ্যা ও প্রাণিকলা" to "Cell Biology & Histology"),
                    Triple(2L, "223101", "মেরুদণ্ডী প্রাণিবিজ্ঞান (Chordata)" to "Chordata Zoology"),
                    Triple(2L, "223103", "তুলনামূলক অঙ্গসংস্থান ও ভ্রূণতত্ত্ব" to "Comparative Anatomy & Embryology"),
                    Triple(3L, "233101", "জিনতত্ত্ব ও বিবর্তন" to "Genetics & Evolution"),
                    Triple(3L, "233103", "প্রাণীর শরীরতত্ত্ব" to "Animal Physiology"),
                    Triple(4L, "243101", "কীটতত্ত্ব (Entomology)" to "Entomology"),
                    Triple(4L, "243103", "মৎস্যবিজ্ঞান ও বন্যপ্রাণী সংরক্ষণ" to "Fisheries & Wildlife Conservation")
                )),
                Triple("statistics", "পরিসংখ্যান", listOf(
                    Triple(1L, "213601", "মৌলিক পরিসংখ্যান" to "Introductory Statistics"),
                    Triple(1L, "213603", "সম্ভাব্যতা তত্ত্ব পরিচিতি" to "Introductory Probability"),
                    Triple(2L, "223601", "সম্ভাব্যতা বিন্যাস তত্ত্ব" to "Probability Distributions"),
                    Triple(2L, "223603", "স্যাম্পলিং কৌশল" to "Sampling Techniques"),
                    Triple(3L, "233601", "পরিসংখ্যানিক অনুমিতি ও রিগ্রেশন" to "Statistical Inference & Regression"),
                    Triple(3L, "233603", "জনমিতি ও বায়োস্ট্যাটিস্টিক্স" to "Demography & Biostatistics"),
                    Triple(4L, "243601", "অর্থমিতি ও কালীন সারি" to "Econometrics & Time Series"),
                    Triple(4L, "243603", "মাল্টিভ্যারিয়েট ও এক্সপেরিমেন্টাল ডিজাইন" to "Multivariate & Design of Experiment")
                ))
            )

            for ((dId, dName, list) in sciCatalog) {
                for ((yr, code, titles) in list) {
                    add(b(dId, dName, yr, code, titles.first, titles.second))
                }
            }

            // ================= ২২. অন্যান্য আবশ্যিক ও সকল বিভাগের কমন কোড =================
            val oth = "অন্যান্য উপলব্ধ অনার্স বিভাগ"
            add(b("other_honours", oth, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস (সকল বিভাগ)", "History of the Emergence of Independent Bangladesh"))
            add(b("other_honours", oth, 1, "219903", "তথ্য ও যোগাযোগ প্রযুক্তি (ICT আবশ্যিক)", "Information and Communication Technology"))
            add(b("other_honours", oth, 2, "221109", "ইংরেজি (সকল অনার্স বিভাগ আবশ্যিক)", "Compulsory English (Honours 2nd Year)"))
            add(b("other_honours", oth, 3, "230001", "অনার্স ৩য় বর্ষ বোর্ড প্রশ্ন ও উত্তর কৌশল", "NU 3rd Year Board Exam Writing Guide"))
            add(b("other_honours", oth, 4, "240001", "অনার্স ৪র্থ বর্ষ মৌখিক (Viva-Voce) ও রিসার্চ গাইড", "4th Year Viva-Voce & Monograph Guide"))

            // Ensure compulsory NU course codes (211501 & 221109) exist cleanly under Humanities/Social/Business/Science departments
            val deptCommonCompulsory = listOf(
                "english" to eng,
                "history" to his,
                "philosophy" to phi,
                "sociology" to soc,
                "economics" to eco,
                "accounting" to acc,
                "management" to mgt,
                "marketing" to mkt,
                "finance_banking" to fin,
                "psychology" to "মনোবিজ্ঞান",
                "geography" to "ভূগোল ও পরিবেশ",
                "mathematics" to "গণিত",
                "physics" to "পদার্থবিজ্ঞান",
                "chemistry" to "রসায়ন",
                "botany" to "উদ্ভিদবিজ্ঞান",
                "zoology" to "প্রাণিবিজ্ঞান",
                "statistics" to "পরিসংখ্যান"
            )
            for ((dId, dName) in deptCommonCompulsory) {
                add(b(dId, dName, 1, "211501", "স্বাধীন বাংলাদেশের অভ্যুদয়ের ইতিহাস", "History of the Emergence of Independent Bangladesh"))
                add(b(dId, dName, 2, "221109", "ইংরেজি (আবশ্যিক)", "English (Compulsory)"))
            }
        }
    }

    fun normalizeDigits(input: String): String {
        if (input.isBlank()) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '০'..'৯' -> sb.append(('0'.code + (ch.code - '০'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun matchesBookQuery(pdf: PdfResource, rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        val normQ = normalizeDigits(q)
        return pdf.title.contains(q, ignoreCase = true) ||
            pdf.subjectName.contains(q, ignoreCase = true) ||
            pdf.departmentName.contains(q, ignoreCase = true) ||
            pdf.description.contains(q, ignoreCase = true) ||
            pdf.courseCode.contains(q, ignoreCase = true) ||
            pdf.courseCode.contains(normQ, ignoreCase = true)
    }

    fun sortByCourseCode(items: List<PdfResource>): List<PdfResource> {
        return items.sortedWith(
            compareBy<PdfResource>(
                { it.yearNumber },
                { normalizeDigits(it.courseCode).toIntOrNull() ?: Int.MAX_VALUE },
                { it.courseCode },
                { it.title }
            )
        )
    }

    val allHonoursBooks: List<PdfResource> by lazy {
        sortByCourseCode(
            rawSpecs
                .distinctBy { "${it.deptId}_${it.year}_${it.code}" }
                .map { it.toPdfResource() }
        )
    }
}
