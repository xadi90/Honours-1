package com.example.data.catalog

enum class SuperToolCategory(
    val key: String,
    val titleBn: String,
    val shortTitleBn: String,
    val accentHex: Long
) {
    ACADEMIC("academic", "ছাত্র ও পড়াশোনা", "পড়াশোনা", 0xFF1D4ED8),
    MATH_DAILY("math_daily", "গণিত ও মেস হিসাব", "গণিত/মেস", 0xFF0F766E),
    FINANCE_BD("finance_bd", "অর্থ, ব্যাংক ও বিকাশ", "অর্থ/ব্যাংক", 0xFF047857),
    LAND_UNITS("land_units", "জমি মাপ ও একক", "জমি/একক", 0xFFB45309),
    HEALTH_FIT("health_fit", "স্বাস্থ্য ও ফিটনেস", "স্বাস্থ্য", 0xFFBE123C),
    CAREER_TEXT("career_text", "চাকরি, আবেদন ও বাংলা", "চাকরি/বাংলা", 0xFF6D28D9),
    ISLAMIC_LIFE("islamic_life", "ইসলামিক ও ক্যালেন্ডার", "ইসলামিক", 0xFF065F46),
    TECH_ICT("tech_ict", "টেক, লজিক ও টুলকিট", "টেক/ICT", 0xFF334155)
}

data class SuperToolSpec(
    val number: Int,
    val id: String,
    val category: SuperToolCategory,
    val titleBn: String,
    val subtitleBn: String,
    val keywords: String
)

data class ChemicalElementInfo(
    val atomicNumber: Int,
    val symbol: String,
    val nameEn: String,
    val nameBn: String,
    val atomicMass: Double,
    val categoryBn: String
)

data class BloodCompatibilityInfo(
    val bloodGroup: String,
    val canDonateTo: String,
    val canReceiveFrom: String
)

data class MasnunDuaItem(
    val id: String,
    val occasionBn: String,
    val arabicText: String,
    val pronunciationBn: String,
    val meaningBn: String
)

data class BanglaIdiomItem(
    val idiom: String,
    val meaning: String,
    val example: String
)

object HundredFeaturesCatalog {

    val allTools: List<SuperToolSpec> = listOf(
        // --- 1. ACADEMIC & STUDY (15 Tools: #01 - #15) ---
        SuperToolSpec(1, "nu_cgpa", SuperToolCategory.ACADEMIC, "NU অনার্স CGPA ক্যালকুলেটর", "বিষয় ও ক্রেডিট দিয়ে ৪ বছরের চূড়ান্ত CGPA", "cgpa gpa honors result grade"),
        SuperToolSpec(2, "ssc_hsc_gpa", SuperToolCategory.ACADEMIC, "SSC / HSC GPA ক্যালকুলেটর", "৪র্থ বিষয় বোনাসসহ সঠিক GPA নির্ণয়", "ssc hsc gpa 4th subject"),
        SuperToolSpec(3, "class_attendance", SuperToolCategory.ACADEMIC, "৭৫% ক্লাস হাজিরা ট্র্যাকার", "পরীক্ষায় বসতে আর কয়টি ক্লাস লাগবে", "attendance 75 percent class"),
        SuperToolSpec(4, "pomodoro_timer", SuperToolCategory.ACADEMIC, "পোমোডোরো ফোকাস ও রুটিন", "২৫/৪৫ মিনিট টাইমার ও পড়াশোনার লক্ষ্য", "pomodoro timer focus study routine"),
        SuperToolSpec(5, "exam_countdown", SuperToolCategory.ACADEMIC, "পরীক্ষার কাউন্টডাউন হিসাব", "পরীক্ষার তারিখের বাকি দিন ও সপ্তাহ", "exam countdown days left date"),
        SuperToolSpec(6, "grade_marks_chart", SuperToolCategory.ACADEMIC, "নম্বর -> গ্রেড ও পয়েন্ট চার্ট", "নম্বর লিখলেই NU ও বোর্ডের গ্রেড দেখুন", "marks grade point a+ chart"),
        SuperToolSpec(7, "study_hour_planner", SuperToolCategory.ACADEMIC, "সাপ্তাহিক পড়াশোনার লক্ষ্য", "প্রতিদিন ও সপ্তাহে মোট কত ঘণ্টা পড়বেন", "study hours weekly planner goal"),
        SuperToolSpec(8, "reading_speed_est", SuperToolCategory.ACADEMIC, "বই পড়া শেষ করার সময় হিসাব", "পৃষ্ঠা সংখ্যা ও গতি থেকে সময় নির্ণয়", "reading speed book pages time"),
        SuperToolSpec(9, "word_char_counter", SuperToolCategory.ACADEMIC, "অ্যাসাইনমেন্ট শব্দ ও অক্ষর গণনা", "শব্দ, অক্ষর, বাক্য ও পড়ার সময় হিসাব", "word character sentence counter"),
        SuperToolSpec(10, "citation_gen", SuperToolCategory.ACADEMIC, "থিসিস রেফারেন্স (APA / MLA)", "বই বা গবেষণাপত্রের সাইটেশন তৈরি", "citation reference apa mla thesis"),
        SuperToolSpec(11, "roman_numeral", SuperToolCategory.ACADEMIC, "রোমান সংখ্যা রূপান্তর", "অধ্যায় ও বর্ষকে রোমান অঙ্কে রূপান্তর", "roman numeral converter chapter"),
        SuperToolSpec(12, "marks_percentage", SuperToolCategory.ACADEMIC, "পরীক্ষার নম্বর ও % ক্যালকুলেটর", "মোট নম্বর থেকে শতকরা ও লক্ষ্য হিসাব", "percentage marks exam"),
        SuperToolSpec(13, "spaced_revision", SuperToolCategory.ACADEMIC, "১-৩-৭-২১ রিভিশন রিমাইন্ডার", "পড়া মনে রাখার বৈজ্ঞানিক রিভিশন তারিখ", "revision spaced repetition memory"),
        SuperToolSpec(14, "quick_flashcards", SuperToolCategory.ACADEMIC, "নিজস্ব ফ্ল্যাশকার্ড কুইজ", "নিজে প্রশ্ন-উত্তর বানিয়ে ঝালিয়ে নিন", "flashcard quiz study active recall"),
        SuperToolSpec(15, "periodic_table", SuperToolCategory.ACADEMIC, "পর্যায় সারণি ও পারমাণবিক ভর", "গুরুত্বপূর্ণ মৌলের প্রতীক ও ভর অনুসন্ধান", "periodic table chemistry atomic mass"),

        // --- 2. MATH & DAILY CALCULATORS (15 Tools: #16 - #30) ---
        SuperToolSpec(16, "scientific_expr", SuperToolCategory.MATH_DAILY, "দ্রুত গাণিতিক এক্সপ্রেশন সলভার", "যেকোনো বড় হিসাব (যেমন (250*12)+15%) একসাথে", "calculator expression bracket math"),
        SuperToolSpec(17, "discount_calc", SuperToolCategory.MATH_DAILY, "ডিসকাউন্ট ও ছাড়ের দাম", "শপিংয়ে % ছাড়ের পর আসল দাম হিসাব", "discount sale price shopping"),
        SuperToolSpec(18, "vat_tax_calc", SuperToolCategory.MATH_DAILY, "ভ্যাট (VAT) যোগ ও বিয়োগ", "৫%, ৭.৫% ও ১৫% ভ্যাট হিসাব", "vat tax inclusive exclusive"),
        SuperToolSpec(19, "mess_meal_rate", SuperToolCategory.MATH_DAILY, "মেস ও হোস্টেল মিল রেট হিসাব", "বাজার খরচ ও মিল থেকে জনপ্রতি দেনা-পাওনা", "mess meal rate hostel split bazar"),
        SuperToolSpec(20, "bill_tip_split", SuperToolCategory.MATH_DAILY, "রেস্তোরাঁ বিল ও টিপস ভাগ", "বন্ধুদের মাঝে সমানভাবে বিল ভাগ করা", "bill split tip restaurant"),
        SuperToolSpec(21, "percent_change", SuperToolCategory.MATH_DAILY, "শতকরা বৃদ্ধি বা হ্রাস (%)", "দাম বা নম্বর কত % বাড়লো বা কমলো", "percentage increase decrease change"),
        SuperToolSpec(22, "ratio_solver", SuperToolCategory.MATH_DAILY, "অনুপাত ও সমানুপাত (A:B=C:X)", "অজানা চতুর্থ সমানুপাতি দ্রুত নির্ণয়", "ratio proportion solve x"),
        SuperToolSpec(23, "stats_analyzer", SuperToolCategory.MATH_DAILY, "গড়, মধ্যমা ও পরিমিত ব্যবধান", "তালিকা থেকে গড়, মধ্যমা, সর্বোচ্চ ও সর্বনিম্ন", "mean median average std dev statistics"),
        SuperToolSpec(24, "gcd_lcm_prime", SuperToolCategory.MATH_DAILY, "গসাগু, লসাগু ও মৌলিক সংখ্যা", "দুই সংখ্যার GCD, LCM ও Prime যাচাই", "gcd lcm prime factor math"),
        SuperToolSpec(25, "quadratic_solver", SuperToolCategory.MATH_DAILY, "দ্বিঘাত সমীকরণ সলভার (ax²+bx+c)", "বাস্তব ও জটিল মূলের সম্পূর্ণ সমাধান", "quadratic equation algebra roots"),
        SuperToolSpec(26, "profit_loss", SuperToolCategory.MATH_DAILY, "ক্রয়-বিক্রয় ও লাভ-ক্ষতি (%)", "ব্যবসার লাভ, ক্ষতি ও মার্জিন হিসাব", "profit loss margin cost sell"),
        SuperToolSpec(27, "electricity_bill", SuperToolCategory.MATH_DAILY, "বাংলাদেশ বিদ্যুৎ বিল ক্যালকুলেটর", "ইউনিট (kWh) অনুযায়ী সম্ভাব্য মাসিক বিল", "electricity bill unit kwh desco pdb"),
        SuperToolSpec(28, "fuel_trip_cost", SuperToolCategory.MATH_DAILY, "ভ্রমণ ও তেলের খরচ হিসাব", "দূরত্ব ও মাইলেজ দিয়ে বাইক/গাড়ির খরচ", "fuel petrol octane mileage trip"),
        SuperToolSpec(29, "age_difference", SuperToolCategory.MATH_DAILY, "দুইজনের বয়সের পার্থক্য", "দুই তারিখের মাঝে বছর-মাস-দিনের তফাত", "age difference two dates"),
        SuperToolSpec(30, "date_duration", SuperToolCategory.MATH_DAILY, "দুই তারিখের মোট দিন গণনা", "প্রজেক্ট বা চাকরির মেয়াদ কত দিন", "date duration days weeks between"),

        // --- 3. FINANCE, BANK & MFS BD (14 Tools: #31 - #44) ---
        SuperToolSpec(31, "expense_ledger", SuperToolCategory.FINANCE_BD, "দৈনন্দিন আয়-ব্যয় হিসাব খাতা", "জমা, খরচ ও মাসিক ব্যালেন্স সংরক্ষণ", "expense income ledger mess khata"),
        SuperToolSpec(32, "loan_emi", SuperToolCategory.FINANCE_BD, "ব্যাংক লোন ও মাসিক কিস্তি (EMI)", "আসল, সুদ ও মেয়াদ দিয়ে কিস্তির হিসাব", "loan emi bank interest installment"),
        SuperToolSpec(33, "dps_calc", SuperToolCategory.FINANCE_BD, "মাসিক সঞ্চয় (DPS) হিসাব", "নির্দিষ্ট বছর পর সুদসহ কত টাকা পাবেন", "dps savings bank maturity"),
        SuperToolSpec(34, "fdr_calc", SuperToolCategory.FINANCE_BD, "স্থায়ী আমানত (FDR) মুনাফা", "ভ্যাট-ট্যাক্স বাদে নিট লাভের পরিমাণ", "fdr fixed deposit profit tax"),
        SuperToolSpec(35, "compound_interest", SuperToolCategory.FINANCE_BD, "সরল বনাম চক্রবৃদ্ধি সুদ", "বিনিয়োগ বৃদ্ধির তুলনামূলক হিসাব", "simple compound interest compare"),
        SuperToolSpec(36, "zakat_calc", SuperToolCategory.FINANCE_BD, "যাকাত ক্যালকুলেটর (২.৫%)", "নগদ, স্বর্ণ ও ব্যবসা থেকে ঋণ বাদে যাকাত", "zakat islamic charity gold silver"),
        SuperToolSpec(37, "mfs_cashout_fee", SuperToolCategory.FINANCE_BD, "বিকাশ/নগদ/রকেট ক্যাশ-আউট ফি", "কত টাকা তুলতে কত চার্জ ও ব্যালেন্স লাগবে", "bkash nagad rocket cash out fee charge"),
        SuperToolSpec(38, "bd_income_tax", SuperToolCategory.FINANCE_BD, "বাংলাদেশ আয়কর স্ল্যাব হিসাব", "বাৎসরিক আয় থেকে সম্ভাব্য কর নির্ণয়", "income tax bangladesh nbr salary"),
        SuperToolSpec(39, "freelancer_bdt", SuperToolCategory.FINANCE_BD, "ফ্রিল্যান্সার ডলার ও ২.৫% প্রণোদনা", "ডলার রেট ও সরকারি বোনাসসহ নিট টাকা", "freelancer usd remittance 2.5 incentive"),
        SuperToolSpec(40, "bd_gold_calc", SuperToolCategory.FINANCE_BD, "সোনার ওজন (ভরি-আনা-রতি-গ্রাম)", "ভরি, আনা, রতি থেকে গ্রাম ও মোট দাম", "gold vori ana rotti gram price"),
        SuperToolSpec(41, "roi_breakeven", SuperToolCategory.FINANCE_BD, "ব্যবসার ব্রেক-ইভেন ও ROI", "কত পণ্য বিক্রি করলে বিনিয়োগ উঠে আসবে", "roi break even business"),
        SuperToolSpec(42, "budget_50_30_20", SuperToolCategory.FINANCE_BD, "৫০-৩০-২০ স্মার্ট মাসিক বাজেট", "মাসিক আয়কে খরচ, শখ ও সঞ্চয়ে ভাগ", "budget 50 30 20 salary planner"),
        SuperToolSpec(43, "inflation_calc", SuperToolCategory.FINANCE_BD, "মূল্যস্ফীতি ও টাকার ভবিষ্যৎ মান", "বছর শেষে টাকার ক্রয়ক্ষমতা কত হবে", "inflation purchasing power money"),
        SuperToolSpec(44, "live_currency", SuperToolCategory.FINANCE_BD, "লাইভ বৈদেশিক মুদ্রা -> টাকা (BDT)", "USD, SAR, EUR, GBP, MYR লাইভ রেট", "currency converter dollar taka bdt"),

        // --- 4. LAND & UNIT CONVERTERS (14 Tools: #45 - #58) ---
        SuperToolSpec(45, "land_basic", SuperToolCategory.LAND_UNITS, "বাংলাদেশ জমি রূপান্তর (শতাংশ-কাঠা)", "শতাংশ, কাঠা, বিঘা, একর ও বর্গফুট", "land area decimal katha bigha acre"),
        SuperToolSpec(46, "land_irregular", SuperToolCategory.LAND_UNITS, "বাঁকা/৪ বাহু ও ত্রিভুজ জমির মাপ", "৪ দিকের বা ৩ দিকের ফুটের মাপে শতাংশ হিসাব", "land 4 side triangle irregular feet"),
        SuperToolSpec(47, "unit_length", SuperToolCategory.LAND_UNITS, "দৈর্ঘ্য ও দূরত্ব রূপান্তর", "মিটার, ফুট, ইঞ্চি, গজ, কিলোমিটার, মাইল", "length meter feet inch mile km"),
        SuperToolSpec(48, "unit_weight", SuperToolCategory.LAND_UNITS, "ওজন রূপান্তর (কেজি-মণ-সের-পাউন্ড)", "দেশি মণ/সের এবং আন্তর্জাতিক কেজি/পাউন্ড", "weight kg gram pound maund seer"),
        SuperToolSpec(49, "unit_temp", SuperToolCategory.LAND_UNITS, "তাপমাত্রা রূপান্তর (°C / °F / K)", "জ্বর বা আবহাওয়ার সেলসিয়াস-ফারেনহাইট", "temperature celsius fahrenheit kelvin"),
        SuperToolSpec(50, "unit_speed", SuperToolCategory.LAND_UNITS, "গতি রূপান্তর (km/h, m/s, mph)", "গাড়ি ও বাতাসের গতির একক পরিবর্তন", "speed kmh ms mph knots"),
        SuperToolSpec(51, "unit_volume", SuperToolCategory.LAND_UNITS, "তরল ও আয়তন (লিটার-গ্যালন-মিলি)", "রান্না, তেল ও পানির পরিমাপ রূপান্তর", "volume liter ml gallon cup"),
        SuperToolSpec(52, "unit_data", SuperToolCategory.LAND_UNITS, "ডিজিটাল ডেটা (KB, MB, GB, TB)", "মেমোরি ও ইন্টারনেট ডেটা ইউনিট হিসাব", "data storage kb mb gb tb bit byte"),
        SuperToolSpec(53, "download_time", SuperToolCategory.LAND_UNITS, "ইন্টারনেট ডাউনলোড সময় হিসাব", "ফাইল সাইজ ও Mbps গতিতে লাগা সময়", "download time internet speed mbps"),
        SuperToolSpec(54, "world_clock", SuperToolCategory.LAND_UNITS, "বিশ্ব সময় ও ঢাকা (GMT+6) তুলনা", "সৌদি, দুবাই, লন্ডন, নিউইয়র্ক, মালয়েশিয়া", "world clock timezone dhaka saudi uk us"),
        SuperToolSpec(55, "unit_pressure", SuperToolCategory.LAND_UNITS, "চাপ রূপান্তর (PSI, Bar, Pascal)", "গাড়ির টায়ার ও বিজ্ঞানের চাপের একক", "pressure psi bar pascal atm"),
        SuperToolSpec(56, "unit_energy", SuperToolCategory.LAND_UNITS, "শক্তি ও ক্ষমতা (kWh, Calorie, Watt)", "খাদ্যের ক্যালরি ও বিদ্যুতের জুল-ওয়াট", "energy power joule calorie watt hp"),
        SuperToolSpec(57, "unit_angle", SuperToolCategory.LAND_UNITS, "কোণ রূপান্তর (Degree / Radian)", "ত্রিকোণমিতি ও জ্যামিতির কোণ পরিমাপ", "angle degree radian gradian"),
        SuperToolSpec(58, "size_guide", SuperToolCategory.LAND_UNITS, "জুতা ও পোশাক সাইজ চার্ট (BD/UK/US)", "অনলাইন শপিংয়ের আন্তর্জাতিক সাইজ তালিকা", "shoe clothing size chart bd us uk eu"),

        // --- 5. HEALTH, FITNESS & LIFESTYLE (12 Tools: #59 - #70) ---
        SuperToolSpec(59, "bmi_calc", SuperToolCategory.HEALTH_FIT, "BMI ও আদর্শ ওজন নির্ণয়", "উচ্চতা ও ওজন অনুযায়ী স্বাস্থ্যকর সীমা", "bmi weight height ideal health"),
        SuperToolSpec(60, "bmr_tdee", SuperToolCategory.HEALTH_FIT, "দৈনিক ক্যালরি চাহিদা (BMR/TDEE)", "ওজন কমানো বা বাড়ানোর দৈনিক ক্যালরি লক্ষ্য", "bmr tdee calorie fitness diet"),
        SuperToolSpec(61, "water_tracker", SuperToolCategory.HEALTH_FIT, "দৈনিক পানি পানের লক্ষ্য ও গ্লাস", "ওজন অনুযায়ী পানির হিসাব ও গ্লাস কাউন্টার", "water intake hydration glasses"),
        SuperToolSpec(62, "sleep_cycle", SuperToolCategory.HEALTH_FIT, "ঘুম চক্র ও ওঠার সেরা সময়", "৯০ মিনিটের সাইকেল ধরে ফ্রেশ ঘুমের রুটিন", "sleep cycle wake up time"),
        SuperToolSpec(63, "breathing_478", SuperToolCategory.HEALTH_FIT, "৪-৭-৮ শ্বাস-প্রশ্বাস ও রিল্যাক্স টাইমার", "টেনশন ও পরীক্ষার চাপ কমানোর অ্যানিমেটেড টাইমার", "breathing 4-7-8 calm stress anxiety"),
        SuperToolSpec(64, "blood_donor", SuperToolCategory.HEALTH_FIT, "রক্তের গ্রুপ দান ও গ্রহণ চার্ট", "কোন গ্রুপ কাকে রক্ত দিতে ও নিতে পারবে", "blood group donor receiver a+ o-"),
        SuperToolSpec(65, "due_date_est", SuperToolCategory.HEALTH_FIT, "প্রেগন্যান্সি সপ্তাহ ও সম্ভাব্য তারিখ", "শেষ তারিখ থেকে আনুমানিক ডেলিভারি সপ্তাহ", "pregnancy due date week lmp"),
        SuperToolSpec(66, "step_calorie", SuperToolCategory.HEALTH_FIT, "হাঁটার ধাপ (Steps) থেকে ক্যালরি ও কিমি", "প্রতিদিনের হাঁটা থেকে দূরত্ব ও ক্যালরি বার্ন", "steps walking distance calorie"),
        SuperToolSpec(67, "body_fat", SuperToolCategory.HEALTH_FIT, "বডি ফ্যাট % (Navy ফর্মুলা)", "কোমর, ঘাড় ও উচ্চতায় আনুমানিক চর্বি %", "body fat waist navy formula"),
        SuperToolSpec(68, "heart_rate_zone", SuperToolCategory.HEALTH_FIT, "হার্ট রেট ও কার্ডিও জোন", "বয়স অনুযায়ী ফ্যাট বার্ন ও ব্যায়ামের পালস", "heart rate pulse cardio zone"),
        SuperToolSpec(69, "daily_habit_check", SuperToolCategory.HEALTH_FIT, "দৈনিক ওষুধ ও স্বাস্থ্য রুটিন চেক", "সকাল-দুপুর-রাত সুস্থ অভ্যাসের চেকলিস্ট", "habit medicine routine checklist"),
        SuperToolSpec(70, "first_aid_guide", SuperToolCategory.HEALTH_FIT, "জরুরি প্রাথমিক চিকিৎসা (First Aid)", "পুড়ে যাওয়া, রক্তপাত, সাপে কাটা ও শ্বাসরোধে করণীয়", "first aid cpr burn snake bite emergency"),

        // --- 6. CAREER, DOCUMENTS & BANGLA TEXT (12 Tools: #71 - #82) ---
        SuperToolSpec(71, "govt_job_age", SuperToolCategory.CAREER_TEXT, "সরকারি চাকরির বয়স যাচাই", "জন্মতারিখ ও আবেদনের শেষ তারিখে সঠিক বয়স", "govt job age calculator bcs"),
        SuperToolSpec(72, "official_letters", SuperToolCategory.CAREER_TEXT, "আবেদনপত্র ও কভার লেটার তৈরি", "প্রত্যয়ন, ছুটি, বৃত্তি ও ইংরেজি লেটার", "application letter testimonial leave cover"),
        SuperToolSpec(73, "smart_notepad", SuperToolCategory.CAREER_TEXT, "অফলাইন স্মার্ট নোটপ্যাড ও মেমো", "দ্রুত নোট, সূত্র ও তালিকা সংরক্ষণ", "notepad memo note offline save"),
        SuperToolSpec(74, "cv_biodata", SuperToolCategory.CAREER_TEXT, "স্মার্ট বায়োডাটা ও CV নির্মাতা", "সহজেই শেয়ারযোগ্য চাকরি বা ব্যক্তিগত CV", "cv resume biodata builder"),
        SuperToolSpec(75, "bcs_vocab", SuperToolCategory.CAREER_TEXT, "BCS ও ব্যাংক ভোকাবুলারি কার্ড", "অর্থ, সমার্থক, বিপরীতার্থক ও বাক্য", "vocabulary bcs bank english synonym"),
        SuperToolSpec(76, "num_bangla_words", SuperToolCategory.CAREER_TEXT, "সংখ্যা -> বাংলা কথায় (টাকা)", "চেক ও রসিদের জন্য সংখ্যাকে বাংলা কথায় রূপান্তর", "bangla number to words taka cheque"),
        SuperToolSpec(77, "num_english_words", SuperToolCategory.CAREER_TEXT, "সংখ্যা -> ইংরেজি কথায় (Amount)", "ব্যাংক চেক বা বিলের ইংরেজি বানান তৈরি", "english number to words amount"),
        SuperToolSpec(78, "text_cleaner", SuperToolCategory.CAREER_TEXT, "টেক্সট কেস ও ক্লিনার স্টুডিও", "বড়-ছোট অক্ষর, বাড়তি স্পেস ও ডুপ্লিকেট লাইন মোছা", "text case upper lower clean duplicate"),
        SuperToolSpec(79, "password_studio", SuperToolCategory.CAREER_TEXT, "পাসওয়ার্ড শক্তি যাচাই ও জেনারেটর", "শক্তিশালী পাসওয়ার্ড তৈরি ও নিরাপত্তা পরীক্ষা", "password generator strength security"),
        SuperToolSpec(80, "typing_wpm_test", SuperToolCategory.CAREER_TEXT, "লাইভ টাইপিং স্পিড টেস্ট (WPM)", "চাকরির কম্পিউটার পরীক্ষার জন্য গতি ও নির্ভুলতা", "typing speed wpm accuracy test"),
        SuperToolSpec(81, "viva_prep_guide", SuperToolCategory.CAREER_TEXT, "ভাইভা ও নিজের পরিচয় প্রস্তুতি", "সরকারি/বেসরকারি ভাইভার প্রশ্নের উত্তর ফরম্যাট", "viva interview introduction preparation"),
        SuperToolSpec(82, "email_sms_tpl", SuperToolCategory.CAREER_TEXT, "অফিসিয়াল ইমেইল ও ছুটির SMS", "শিক্ষক, বস ও সহকর্মীদের জন্য প্রফেশনাল মেসেজ", "email sms leave template office"),

        // --- 7. ISLAMIC, CULTURE & DAILY BD (10 Tools: #83 - #92) ---
        SuperToolSpec(83, "prayer_times_bd", SuperToolCategory.ISLAMIC_LIFE, "নামাজ ও সেহরি/ইফতার সময়সূচি", "বাংলাদেশের ১৮+ জেলার লাইভ ওয়াক্ত", "prayer namaj sehri iftar bangladesh"),
        SuperToolSpec(84, "digital_tasbih", SuperToolCategory.ISLAMIC_LIFE, "ডিজিটাল তসবীহ ও জিকির কাউন্টার", "৩৩/৯৯/কাস্টম টার্গেটসহ জিকির গণনা", "tasbih dhikr counter islamic"),
        SuperToolSpec(85, "qibla_angle", SuperToolCategory.ISLAMIC_LIFE, "কিবলা দিক ও কম্পাস কোণ", "আপনার জেলা থেকে কাবা শরীফের সঠিক ডিগ্রি", "qibla direction compass kaaba angle"),
        SuperToolSpec(86, "hijri_bangla_cal", SuperToolCategory.ISLAMIC_LIFE, "হিজরি, বাংলা মাস ও ঋতু তালিকা", "বাংলা ও আরবি ১২ মাসের নাম ও তথ্য", "hijri bangla month season calendar"),
        SuperToolSpec(87, "faraid_miras", SuperToolCategory.ISLAMIC_LIFE, "ইসলামিক উত্তরাধিকার (মীরাস/ফারায়েয)", "স্ত্রী, সন্তান ও পিতা-মাতার মৌলিক অংশ হিসাব", "faraid inheritance miras islam"),
        SuperToolSpec(88, "daily_amal_check", SuperToolCategory.ISLAMIC_LIFE, "দৈনিক নামাজ ও আমল ট্র্যাকার", "৫ ওয়াক্ত, তিলাওয়াত ও দরুদের দৈনিক চেক", "amal prayer tracker sunnah"),
        SuperToolSpec(89, "masnun_dua", SuperToolCategory.ISLAMIC_LIFE, "প্রতিদিনের প্রয়োজনীয় মাসনুন দোয়া", "পরীক্ষা, ভ্রমণ, ঘুম ও বিপদের দোয়া অর্থসহ", "dua masnun arabic bangla meaning"),
        SuperToolSpec(90, "bangla_idioms", SuperToolCategory.ISLAMIC_LIFE, "বাগধারা ও বাংলা প্রবাদ ভাণ্ডার", "বিসিএস, অনার্স ও চাকরির পরীক্ষার গুরুত্বপূর্ণ বাগধারা", "bagdhara proverb bangla grammar"),
        SuperToolSpec(91, "district_weather", SuperToolCategory.ISLAMIC_LIFE, "জেলাভিত্তিক লাইভ আবহাওয়া", "তাপমাত্রা, আর্দ্রতা ও বাতাসের গতি", "weather temperature district bangladesh"),
        SuperToolSpec(92, "weekday_finder", SuperToolCategory.ISLAMIC_LIFE, "জন্মবার ও অধিবর্ষ (Leap Year) খুঁজুন", "যেকোনো তারিখ কোন বার ছিল ও লিপ ইয়ার", "weekday birth day leap year date"),

        // --- 8. TECH, ICT, TIMERS & TOOLKIT (8 Tools: #93 - #100) ---
        SuperToolSpec(93, "base_converter", SuperToolCategory.TECH_ICT, "সংখ্যা পদ্ধতি (Binary/Octal/Hex)", "ICT পরীক্ষার বাইনারি-ডেসিমেল-হেক্সা রূপান্তর", "binary octal decimal hex ict"),
        SuperToolSpec(94, "base64_url_tool", SuperToolCategory.TECH_ICT, "Base64 ও URL এনকোডার / ডিকোডার", "ডেভেলপার ও টেক কাজের এনকোডিং টুল", "base64 url encode decode"),
        SuperToolSpec(95, "json_formatter", SuperToolCategory.TECH_ICT, "JSON ফরম্যাটার ও ভ্যালিডেটর", "অগোছালো JSON সুন্দর ও ত্রুটিমুক্ত করুন", "json format validate pretty"),
        SuperToolSpec(96, "color_inspector", SuperToolCategory.TECH_ICT, "Hex / RGB কালার পিকার ও প্রিভিউ", "স্লাইডার দিয়ে কালার বানিয়ে Hex কোড কপি", "color hex rgb picker palette"),
        SuperToolSpec(97, "lap_stopwatch", SuperToolCategory.TECH_ICT, "ল্যাপ স্টপওয়াচ (মাল্টি-স্লিপ)", "পড়া, দৌড় বা স্পিচ প্র্যাকটিসের নিখুঁত সময়", "stopwatch lap timer speed"),
        SuperToolSpec(98, "custom_countdown", SuperToolCategory.TECH_ICT, "কাস্টম মিনিট-সেকেন্ড কাউন্টডাউন", "যেকোনো কাজের বা মডেল টেস্টের অ্যালার্ম টাইমার", "countdown timer alarm minutes"),
        SuperToolSpec(99, "random_picker", SuperToolCategory.TECH_ICT, "র‍্যান্ডম লটারি, কয়েন ও ছক্কা", "নাম/অপশন থেকে নিরপেক্ষ নির্বাচন ও কয়েন টস", "random picker coin dice decision"),
        SuperToolSpec(100, "ict_logic_gates", SuperToolCategory.TECH_ICT, "ICT লজিক গেট সিমুলেটর", "AND, OR, NOT, NAND, NOR, XOR ইনপুট ও আউটপুট", "logic gate and or xor nand ict truth table")
    )

    val periodicElements: List<ChemicalElementInfo> = listOf(
        ChemicalElementInfo(1, "H", "Hydrogen", "হাইড্রোজেন", 1.008, "অধাতু"),
        ChemicalElementInfo(2, "He", "Helium", "হিলিয়াম", 4.0026, "নিষ্ক্রিয় গ্যাস"),
        ChemicalElementInfo(3, "Li", "Lithium", "লিথিয়াম", 6.94, "ক্ষার ধাতু"),
        ChemicalElementInfo(6, "C", "Carbon", "কার্বন", 12.011, "অধাতু"),
        ChemicalElementInfo(7, "N", "Nitrogen", "নাইট্রোজেন", 14.007, "অধাতু"),
        ChemicalElementInfo(8, "O", "Oxygen", "অক্সিজেন", 15.999, "অধাতু"),
        ChemicalElementInfo(9, "F", "Fluorine", "ফ্লোরিন", 18.998, "হ্যালোজেন"),
        ChemicalElementInfo(10, "Ne", "Neon", "নিয়ন", 20.180, "নিষ্ক্রিয় গ্যাস"),
        ChemicalElementInfo(11, "Na", "Sodium", "সোডিয়াম", 22.990, "ক্ষার ধাতু"),
        ChemicalElementInfo(12, "Mg", "Magnesium", "ম্যাগনেসিয়াম", 24.305, "মৃৎক্ষার ধাতু"),
        ChemicalElementInfo(13, "Al", "Aluminium", "অ্যালুমিনিয়াম", 26.982, "ধাতু"),
        ChemicalElementInfo(14, "Si", "Silicon", "সিলিকন", 28.085, "অপধাতু"),
        ChemicalElementInfo(15, "P", "Phosphorus", "ফসফরাস", 30.974, "অধাতু"),
        ChemicalElementInfo(16, "S", "Sulfur", "সালফার", 32.06, "অধাতু"),
        ChemicalElementInfo(17, "Cl", "Chlorine", "ক্লোরিন", 35.45, "হ্যালোজেন"),
        ChemicalElementInfo(19, "K", "Potassium", "পটাশিয়াম", 39.098, "ক্ষার ধাতু"),
        ChemicalElementInfo(20, "Ca", "Calcium", "ক্যালসিয়াম", 40.078, "মৃৎক্ষার ধাতু"),
        ChemicalElementInfo(26, "Fe", "Iron", "লোহা (আয়রন)", 55.845, "অবস্থান্তর ধাতু"),
        ChemicalElementInfo(29, "Cu", "Copper", "তামা (কপার)", 63.546, "অবস্থান্তর ধাতু"),
        ChemicalElementInfo(30, "Zn", "Zinc", "দস্তা (জিংক)", 65.38, "অবস্থান্তর ধাতু"),
        ChemicalElementInfo(47, "Ag", "Silver", "রুপা (সিলভার)", 107.87, "অবস্থান্তর ধাতু"),
        ChemicalElementInfo(53, "I", "Iodine", "আয়োডিন", 126.90, "হ্যালোজেন"),
        ChemicalElementInfo(79, "Au", "Gold", "সোনা (গোল্ড)", 196.97, "অবস্থান্তর ধাতু"),
        ChemicalElementInfo(80, "Hg", "Mercury", "পারদ (মার্কারি)", 200.59, "তরল ধাতু"),
        ChemicalElementInfo(92, "U", "Uranium", "ইউরেনিয়াম", 238.03, "অ্যাক্টিনাইড")
    )

    val bloodCompatibilityList: List<BloodCompatibilityInfo> = listOf(
        BloodCompatibilityInfo("A+", "A+, AB+", "A+, A-, O+, O-"),
        BloodCompatibilityInfo("A-", "A+, A-, AB+, AB-", "A-, O-"),
        BloodCompatibilityInfo("B+", "B+, AB+", "B+, B-, O+, O-"),
        BloodCompatibilityInfo("B-", "B+, B-, AB+, AB-", "B-, O-"),
        BloodCompatibilityInfo("AB+", "শুধুমাত্র AB+ (সার্বজনীন গ্রহীতা)", "সকল গ্রুপ (সবচেয়ে সহজ প্রাপক)"),
        BloodCompatibilityInfo("AB-", "AB+, AB-", "A-, B-, AB-, O-"),
        BloodCompatibilityInfo("O+", "O+, A+, B+, AB+", "O+, O-"),
        BloodCompatibilityInfo("O-", "সকল গ্রুপ (সার্বজনীন দাতা)", "শুধুমাত্র O-")
    )

    val masnunDuas: List<MasnunDuaItem> = listOf(
        MasnunDuaItem(
            "d_study",
            "জ্ঞান বৃদ্ধি ও পরীক্ষার জন্য দোয়া",
            "رَبِّ زِدْنِي عِلْمًا",
            "রাব্বি যিদনী ইলমা",
            "হে আমার প্রতিপালক! আমার জ্ঞান বৃদ্ধি করে দিন। (সূরা ত্বহা: ১১৪)"
        ),
        MasnunDuaItem(
            "d_exam_ease",
            "কঠিন কাজ ও পরীক্ষা সহজ হওয়ার দোয়া",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
            "রাব্বিশ রাহলী ছাদরী ওয়া ইয়াসসিরলী আমরী",
            "হে আমার রব! আমার বক্ষ প্রশস্ত করে দিন এবং আমার কাজ সহজ করে দিন।"
        ),
        MasnunDuaItem(
            "d_travel",
            "ভ্রমণ ও যানবাহনে ওঠার দোয়া",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ",
            "সুবহানাল্লাযী সাখখারা লানা হাযা ওয়ামা কুন্না লাহু মুকরিনীন",
            "মহাপবিত্র সেই সত্তা, যিনি এটিকে আমাদের বশীভূত করে দিয়েছেন।"
        ),
        MasnunDuaItem(
            "d_parents",
            "মাতা-পিতার জন্য দোয়া",
            "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            "রাব্বির হামহুমা কামা রাব্বায়ানী ছাগীরা",
            "হে আমার প্রতিপালক! তাদের প্রতি দয়া করুন, যেমন তারা শৈশবে আমাকে লালন-পালন করেছেন।"
        ),
        MasnunDuaItem(
            "d_sleep",
            "ঘুমাতে যাওয়ার দোয়া",
            "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا",
            "আল্লাহুম্মা বিসমিকা আমুতু ওয়া আহইয়া",
            "হে আল্লাহ! আপনার নামেই আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনার নামেই জীবিত হই।"
        ),
        MasnunDuaItem(
            "d_protection",
            "বিপদ-আপদ থেকে মুক্তির দোয়া (দোয়ায়ে ইউনুস)",
            "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            "লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নী কুনতু মিনায যালিমীন",
            "আপনি ছাড়া কোনো উপাস্য নেই, আপনি মহাপবিত্র, নিশ্চয়ই আমি সীমালঙ্ঘনকারীদের অন্তর্ভুক্ত।"
        )
    )

    val banglaIdioms: List<BanglaIdiomItem> = listOf(
        BanglaIdiomItem("অমাবস্যার চাঁদ", "দুর্লভ বস্তু বা বহুদিন অদৃশ্য ব্যক্তি", "চাকরি পাওয়ার পর থেকে তুমি তো অমাবস্যার চাঁদ হয়ে গেছ।"),
        BanglaIdiomItem("আকাশ কুসুম কল্পনা", "অসম্ভব বা অবাস্তব কল্পনা", "পড়াশোনা ছাড়া প্রথম হওয়া আকাশ কুসুম কল্পনা মাত্র।"),
        BanglaIdiomItem("উত্তম মধ্যম", "প্রহার / মারধর", "চোরটাকে এলাকাবাসী উত্তম মধ্যম দিয়ে পুলিশের হাতে তুলে দিল।"),
        BanglaIdiomItem("কূপমণ্ডূক", "সীমাবদ্ধ জ্ঞানের অধিকারী / ঘরকুনো", "বিশ্বকে না জানলে মানুষ কূপমণ্ডূক হয়ে থাকে।"),
        BanglaIdiomItem("গৌরচন্দ্রিকা", "ভূমিকা বা সূচনা বক্তব্য", "অহেতুক গৌরচন্দ্রিকা বাদ দিয়ে মূল বিষয়ে আসুন।"),
        BanglaIdiomItem("ডুমুরের ফুল", "অদৃশ্য বা দুর্লভ", "আজকাল গ্রামগঞ্জেও নির্ভেজাল মানুষ ডুমুরের ফুল।"),
        BanglaIdiomItem("তাসের ঘর", "ক্ষণস্থায়ী বস্তু বা ব্যবস্থা", "মিথ্যার ওপর গড়া সাম্রাজ্য তাসের ঘরের মতো ভেঙে পড়ে।"),
        BanglaIdiomItem("বকধার্মিক", "ভণ্ড সাধু", "সমাজে বকধার্মিক মানুষের অভাব নেই।"),
        BanglaIdiomItem("শাঁখের করাত", "উভয় সংকট", "চাকরি আর পরীক্ষার তারিখ একসাথে পড়ায় শাঁখের করাতে পড়েছি।"),
        BanglaIdiomItem("হাতেখড়ি", "কোনো কাজের সূচনা বা আরম্ভ", "বিশ্ববিদ্যালয়ে এসেই তার লেখালেখিতে হাতেখড়ি হয়।")
    )

    val hijriMonthsBn = listOf(
        "১. মহররম", "২. সফর", "৩. রবিউল আউয়াল", "৪. রবিউস সানি",
        "৫. জমাদিউল আউয়াল", "৬. জমাদিউস সানি", "৭. রজব", "৮. শাবান",
        "৯. রমজান (সিয়াম)", "১০. শাওয়াল (ঈদুল ফিতর)", "১১. জিলকদ", "১২. জিলহজ (হজ ও ঈদুল আযহা)"
    )

    val banglaMonthsBn = listOf(
        "বৈশাখ (গ্রীষ্ম)", "জ্যৈষ্ঠ (গ্রীষ্ম)", "আষাঢ় (বর্ষা)", "শ্রাবণ (বর্ষা)",
        "ভাদ্র (শরৎ)", "আশ্বিন (শরৎ)", "কার্তিক (হেমন্ত)", "অগ্রহায়ণ (হেমন্ত)",
        "পৌষ (শীত)", "মাঘ (শীত)", "ফাল্গুন (বসন্ত)", "চৈত্র (বসন্ত)"
    )

    val firstAidTipsBn: List<Pair<String, String>> = listOf(
        "আগুনে পুড়ে গেলে" to "সাথে সাথে ১৫–২০ মিনিট স্বাভাবিক ঠান্ডা প্রবাহিত পানি ঢালুন। বরফ, টুথপেস্ট বা ডিম দেবেন না। বড় ফোস্কা গলাবেন না; পরিষ্কার গজ দিয়ে ঢেকে দ্রুত হাসপাতালে নিন।",
        "অতিরিক্ত রক্তপাত হলে" to "পরিষ্কার কাপড় বা গজ দিয়ে ক্ষতস্থানে ১০–১৫ মিনিট দৃঢ়ভাবে চাপ দিয়ে ধরে রাখুন এবং সম্ভব হলে অঙ্গটি হৃদপিণ্ডের চেয়ে উঁচুতে রাখুন।",
        "সাপে কাটলে করণীয়" to "রোগীকে শান্ত রাখুন ও আক্রান্ত অঙ্গ নড়াচড়া করতে দেবেন না। কোনো ওঝা/ঝাড়ফুঁক বা শক্ত বাঁধন/কাটাছেঁড়া করবেন না; অবিলম্বে নিকটস্থ সরকারি হাসপাতালে নিয়ে অ্যান্টিভেনম দিন।",
        "অজ্ঞান বা হিটস্ট্রোক হলে" to "রোগীকে ছায়াযুক্ত ও খোলামেলা স্থানে চিত করে শোয়ান, গায়ের টাইট কাপড় ঢিলা করুন, বাতাস করুন এবং শ্বাস-প্রশ্বাস ও পালস পরীক্ষা করুন। অজ্ঞান অবস্থায় মুখে পানি দেবেন না।",
        "বিদ্যুৎস্পৃষ্ট হলে" to "আগে মেইন সুইচ বন্ধ করুন অথবা শুকনো কাঠ/প্লাস্টিকের মাধ্যমে বিদ্যুৎ সংযোগ বিচ্ছিন্ন করুন—কখনোই খালি হাতে স্পর্শ করবেন না। জরুরি সেবায় ৯৯৯ কল করুন।"
    )
}
