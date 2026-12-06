package com.example.data.catalog

import com.example.data.model.BcsDailyGkItem
import com.example.data.model.CivicPortalInfo
import com.example.data.model.DistrictLocation
import com.example.data.model.EmergencyHelplineInfo
import com.example.data.model.JobCategoryFilter
import com.example.data.model.JobPortalInfo
import com.example.data.model.OfficialLetterTemplate
import com.example.data.model.VocabFlashcard

object SuperAppCatalog {

    val officialJobPortals: List<JobPortalInfo> = listOf(
        JobPortalInfo(
            id = "alljobs_teletalk",
            titleBn = "AllJobs টেলিটক (সকল সরকারি চাকুরি)",
            titleEn = "AllJobs Teletalk Official Portal",
            organization = "Teletalk Bangladesh Ltd.",
            category = JobCategoryFilter.GOVT,
            url = "https://alljobs.teletalk.com.bd/",
            badgeLabel = "GOVT HUB",
            descriptionBn = "সকল মন্ত্রণালয় ও অধিদপ্তরের চলমান সরকারি নিয়োগ বিজ্ঞপ্তি, আবেদন ও প্রবেশপত্র ডাউনলোড।"
        ),
        JobPortalInfo(
            id = "bpsc_main",
            titleBn = "বাংলাদেশ সরকারি কর্ম কমিশন (BPSC)",
            titleEn = "BCS & Non-Cadre Official Notice Board",
            organization = "Bangladesh Public Service Commission",
            category = JobCategoryFilter.GOVT,
            url = "https://bpsc.gov.bd/",
            badgeLabel = "BCS / PSC",
            descriptionBn = "বিসিএস ক্যাডার ও নন-ক্যাডার নিয়োগ বিজ্ঞপ্তি, সিলেবাস, সিট প্ল্যান ও চূড়ান্ত ফলাফল।"
        ),
        JobPortalInfo(
            id = "bpsc_teletalk",
            titleBn = "BPSC টেলিটক আবেদন ও অ্যাডমিট কার্ড",
            titleEn = "BPSC Online Application & Admit",
            organization = "BPSC Teletalk",
            category = JobCategoryFilter.GOVT,
            url = "https://bpsc.teletalk.com.bd/",
            badgeLabel = "APPLY NOW",
            descriptionBn = "বিসিএস ও নন-ক্যাডার অনলাইন আবেদন ফর্ম পূরণ ও প্রবেশপত্র ডাউনলোড।"
        ),
        JobPortalInfo(
            id = "bb_erecruitment",
            titleBn = "বাংলাদেশ ব্যাংক ও সমন্বিত সরকারি ব্যাংক",
            titleEn = "Bankers' Selection Committee e-Recruitment",
            organization = "Bangladesh Bank (BSC)",
            category = JobCategoryFilter.BANK,
            url = "https://erecruitment.bb.org.bd/",
            badgeLabel = "BANK GOVT",
            descriptionBn = "সোনালী, জনতা, অগ্রণী, রূপালীসহ সরকারি ব্যাংকগুলোর অফিসার ও সিনিয়র অফিসার নিয়োগ ও অ্যাডমিট।"
        ),
        JobPortalInfo(
            id = "dpe_primary",
            titleBn = "প্রাথমিক শিক্ষা অধিদপ্তর (প্রাথমিক শিক্ষক)",
            titleEn = "DPE Assistant Teacher Recruitment",
            organization = "Directorate of Primary Education",
            category = JobCategoryFilter.TEACHING,
            url = "https://dpe.teletalk.com.bd/",
            badgeLabel = "PRIMARY",
            descriptionBn = "সরকারি প্রাথমিক বিদ্যালয়ের সহকারী শিক্ষক নিয়োগ আবেদন, প্রবেশপত্র ও ফলাফল।"
        ),
        JobPortalInfo(
            id = "ntrca_portal",
            titleBn = "NTRCA বেসরকারি শিক্ষক নিবন্ধন",
            titleEn = "NTRCA School & College Teacher",
            organization = "NTRCA Bangladesh",
            category = JobCategoryFilter.TEACHING,
            url = "https://ntrca.teletalk.com.bd/",
            badgeLabel = "NTRCA",
            descriptionBn = "স্কুল, কলেজ ও মাদ্রাসায় শিক্ষক নিবন্ধন পরীক্ষা ও ই-রিকুইজিশন আবেদন পোর্টাল।"
        ),
        JobPortalInfo(
            id = "bdjobs_portal",
            titleBn = "Bdjobs.com (বেসরকারি, ব্যাংক ও কর্পোরেট)",
            titleEn = "Bangladesh's Largest Private Job Board",
            organization = "Bdjobs",
            category = JobCategoryFilter.PRIVATE,
            url = "https://www.bdjobs.com/",
            badgeLabel = "PRIVATE / IT",
            descriptionBn = "বেসরকারি ব্যাংক, মাল্টিন্যাশনাল কোম্পানি, আইটি, এনজিও ও পার্ট-টাইম চাকরির সার্কুলার।",
            isGovtOfficial = false
        ),
        JobPortalInfo(
            id = "army_join",
            titleBn = "বাংলাদেশ সেনাবাহিনী নিয়োগ পোর্টাল",
            titleEn = "Join Bangladesh Army Official",
            organization = "Bangladesh Army",
            category = JobCategoryFilter.GOVT,
            url = "https://joinbangladesharmy.army.mil.bd/",
            badgeLabel = "DEFENSE",
            descriptionBn = "সৈনিক, অফিসার ক্যাডেট ও সেনা শিক্ষা কোর (AEC) নিয়োগ বিজ্ঞপ্তি ও অনলাইন আবেদন।"
        ),
        JobPortalInfo(
            id = "brac_careers",
            titleBn = "BRAC ও উন্নয়ন সংস্থা (NGO) ক্যারিয়ার",
            titleEn = "BRAC Careers Portal",
            organization = "BRAC Bangladesh",
            category = JobCategoryFilter.BANK,
            url = "https://careers.brac.net/",
            badgeLabel = "NGO / DEV",
            descriptionBn = "ব্র্যাক ও আন্তর্জাতিক উন্নয়ন সংস্থায় স্নাতক শিক্ষার্থীদের ফিল্ড ও প্রোগ্রাম অফিসিয়াল চাকরি।",
            isGovtOfficial = false
        ),
        JobPortalInfo(
            id = "nu_career_notice",
            titleBn = "জাতীয় বিশ্ববিদ্যালয় (NU) নোটিশ ও নিয়োগ",
            titleEn = "National University Official Notice",
            organization = "National University",
            category = JobCategoryFilter.TEACHING,
            url = "https://www.nu.ac.bd/",
            badgeLabel = "NU OFFICIAL",
            descriptionBn = "জাতীয় বিশ্ববিদ্যালয়ের পরীক্ষা রুটিন, ফর্ম ফিলাপ, ভর্তি ও প্রশাসনিক নিয়োগ নোটিশ।"
        )
    )

    val bcsPrelimsMarks: List<Pair<String, String>> = listOf(
        "বাংলা ভাষা ও সাহিত্য" to "৩৫ নম্বর",
        "ইংরেজি ভাষা ও সাহিত্য" to "৩৫ নম্বর",
        "বাংলাদেশ বিষয়াবলি" to "৩০ নম্বর",
        "আন্তর্জাতিক বিষয়াবলি" to "২০ নম্বর",
        "ভূগোল, পরিবেশ ও দুর্যোগ ব্যবস্থাপনা" to "১০ নম্বর",
        "সাধারণ বিজ্ঞান" to "১৫ নম্বর",
        "কম্পিউটার ও তথ্যপ্রযুক্তি" to "১৫ নম্বর",
        "গাণিতিক যুক্তি" to "১৫ নম্বর",
        "মানসিক দক্ষতা" to "১৫ নম্বর",
        "নৈতিকতা, মূল্যবোধ ও সুশাসন" to "১০ নম্বর"
    )

    val bangladeshDistricts: List<DistrictLocation> = listOf(
        DistrictLocation("dhaka", "ঢাকা (Dhaka)", "Dhaka", 23.8103, 90.4125),
        DistrictLocation("jamalpur", "জামালপুর / সরিষাবাড়ী", "Jamalpur", 24.9375, 89.9378),
        DistrictLocation("gazipur", "গাজীপুর (Gazipur)", "Gazipur", 23.9999, 90.4203),
        DistrictLocation("narayanganj", "নারায়ণগঞ্জ (Narayanganj)", "Narayanganj", 23.6238, 90.5000),
        DistrictLocation("tangail", "টাঙ্গাইল (Tangail)", "Tangail", 24.2513, 89.9167),
        DistrictLocation("mymensingh", "ময়মনসিংহ (Mymensingh)", "Mymensingh", 24.7471, 90.4203),
        DistrictLocation("chattogram", "চট্টগ্রাম (Chattogram)", "Chattogram", 22.3569, 91.7832),
        DistrictLocation("coxsbazar", "কক্সবাজার (Cox's Bazar)", "Cox's Bazar", 21.4272, 92.0058),
        DistrictLocation("cumilla", "কুমিল্লা (Cumilla)", "Comilla", 23.4607, 91.1809),
        DistrictLocation("sylhet", "সিলেট (Sylhet)", "Sylhet", 24.8949, 91.8687),
        DistrictLocation("rajshahi", "রাজশাহী (Rajshahi)", "Rajshahi", 24.3745, 88.6042),
        DistrictLocation("bogura", "বগুড়া (Bogura)", "Bogra", 24.8465, 89.3773),
        DistrictLocation("pabna", "পাবনা (Pabna)", "Pabna", 24.0064, 89.2372),
        DistrictLocation("rangpur", "রংপুর (Rangpur)", "Rangpur", 25.7439, 89.2752),
        DistrictLocation("dinajpur", "দিনাজপুর (Dinajpur)", "Dinajpur", 25.6279, 88.6332),
        DistrictLocation("khulna", "খুলনা (Khulna)", "Khulna", 22.8456, 89.5403),
        DistrictLocation("jessore", "যশোর (Jashore)", "Jessore", 23.1664, 89.2081),
        DistrictLocation("barishal", "বরিশাল (Barishal)", "Barishal", 22.7010, 90.3535)
    )

    val emergencyHelplines: List<EmergencyHelplineInfo> = listOf(
        EmergencyHelplineInfo(
            id = "999",
            number = "999",
            titleBn = "জাতীয় জরুরি সেবা (পুলিশ, ফায়ার, অ্যাম্বুলেন্স)",
            descriptionBn = "দিন-রাত ২৪ ঘণ্টা টোল-ফ্রি জরুরি পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স সহায়তা।",
            categoryBn = "জরুরি"
        ),
        EmergencyHelplineInfo(
            id = "333",
            number = "333",
            titleBn = "জাতীয় তথ্য বাতায়ন ও সরকারি সেবা",
            descriptionBn = "সরকারি অফিসের তথ্য, সামাজিক সমস্যা সমাধান ও জরুরি খাদ্য/নাগরিক সহায়তা।",
            categoryBn = "সরকারি তথ্য"
        ),
        EmergencyHelplineInfo(
            id = "109",
            number = "109",
            titleBn = "নারী ও শিশু নির্যাতন প্রতিরোধ হেল্পলাইন",
            descriptionBn = "যেকোনো সহিংসতা, হয়রানি বা বাল্যবিবাহ প্রতিরোধে তাৎক্ষণিক আইনি ও সামাজিক সহায়তা।",
            categoryBn = "সুরক্ষা"
        ),
        EmergencyHelplineInfo(
            id = "16263",
            number = "16263",
            titleBn = "স্বাস্থ্য বাতায়ন (২৪ ঘণ্টা চিকিৎসক পরামর্শ)",
            descriptionBn = "স্বাস্থ্য অধিদপ্তর পরিচালিত সরকারি ডাক্তার পরামর্শ ও হাসপাতাল তথ্য কেন্দ্র।",
            categoryBn = "স্বাস্থ্য"
        ),
        EmergencyHelplineInfo(
            id = "106",
            number = "106",
            titleBn = "দুর্নীতি দমন কমিশন (দুদক) হটলাইন",
            descriptionBn = "ঘুষ বা দুর্নীতি সংক্রান্ত অভিযোগ জানানোর সরকারি টোল-ফ্রি নম্বর।",
            categoryBn = "অভিযোগ"
        ),
        EmergencyHelplineInfo(
            id = "105",
            number = "105",
            titleBn = "জাতীয় পরিচয়পত্র (NID) হেল্পলাইন",
            descriptionBn = "স্মার্ট কার্ড, ভোটার তালিকা ও জাতীয় পরিচয়পত্র সংশোধন সংক্রান্ত তথ্য সেবা।",
            categoryBn = "NID"
        ),
        EmergencyHelplineInfo(
            id = "16163",
            number = "16163",
            titleBn = "ফায়ার সার্ভিস ও সিভিল ডিফেন্স",
            descriptionBn = "অগ্নিকাণ্ড বা বড় দুর্ঘটনায় সরাসরি ফায়ার স্টেশন কন্ট্রোল রুম।",
            categoryBn = "উদ্ধার"
        )
    )

    val civicPortals: List<CivicPortalInfo> = listOf(
        CivicPortalInfo(
            id = "nid_service",
            titleBn = "জাতীয় পরিচয়পত্র (NID) সেবা পোর্টাল",
            subtitleEn = "services.nidw.gov.bd",
            url = "https://services.nidw.gov.bd/",
            descriptionBn = "অনলাইন NID ডাউনলোড, তথ্য সংশোধন ও স্মার্ট কার্ড স্ট্যাটাস চেক।",
            tagBn = "NID"
        ),
        CivicPortalInfo(
            id = "epassport",
            titleBn = "বাংলাদেশ ই-পাসপোর্ট পোর্টাল",
            subtitleEn = "www.epassport.gov.bd",
            url = "https://www.epassport.gov.bd/",
            descriptionBn = "নতুন ই-পাসপোর্ট আবেদন, ফি ক্যালকুলেটর ও পাসপোর্ট স্ট্যাটাস ট্র্যাকিং।",
            tagBn = "PASSPORT"
        ),
        CivicPortalInfo(
            id = "bdris_birth",
            titleBn = "জন্ম ও মৃত্যু নিবন্ধন (BDRIS)",
            subtitleEn = "bdris.gov.bd",
            url = "https://bdris.gov.bd/",
            descriptionBn = "অনলাইন জন্ম নিবন্ধন আবেদন, তথ্য যাচাই ও সংশোধন আবেদন।",
            tagBn = "BIRTH REG"
        ),
        CivicPortalInfo(
            id = "railway_eticket",
            titleBn = "বাংলাদেশ রেলওয়ে ই-টিকিট",
            subtitleEn = "eticket.railway.gov.bd",
            url = "https://eticket.railway.gov.bd/",
            descriptionBn = "ট্রেনের টিকিট বুকিং, আসন যাচাই ও ই-টিকিট ডাউনলোড।",
            tagBn = "TRAVEL"
        ),
        CivicPortalInfo(
            id = "national_portal",
            titleBn = "বাংলাদেশ জাতীয় তথ্য বাতায়ন",
            subtitleEn = "bangladesh.gov.bd",
            url = "https://bangladesh.gov.bd/",
            descriptionBn = "সব মন্ত্রণালয়, জেলা, উপজেলা ও সরকারি ফর্মের একক পোর্টাল।",
            tagBn = "GOV.BD"
        ),
        CivicPortalInfo(
            id = "etin_nbr",
            titleBn = "e-TIN ও আয়কর পোর্টাল (NBR)",
            subtitleEn = "secure.incometax.gov.bd",
            url = "https://secure.incometax.gov.bd/",
            descriptionBn = "অনলাইনে ফ্রি টিআইএন (TIN) সনদ তৈরি ও ই-রিটার্ন সেবা।",
            tagBn = "TAX / TIN"
        ),
        CivicPortalInfo(
            id = "land_gov",
            titleBn = "স্মার্ট ভূমি সেবা ও ই-নামজারি",
            subtitleEn = "land.gov.bd",
            url = "https://land.gov.bd/",
            descriptionBn = "খতিয়ান, মৌজা ম্যাপ, ই-নামজারি ও অনলাইন ভূমি উন্নয়ন কর পরিশোধ।",
            tagBn = "LAND"
        ),
        CivicPortalInfo(
            id = "police_clearance",
            titleBn = "অনলাইন পুলিশ ক্লিয়ারেন্স",
            subtitleEn = "pcc.police.gov.bd",
            url = "https://pcc.police.gov.bd/",
            descriptionBn = "বিদেশ গমন বা চাকরির জন্য অনলাইন পুলিশ ক্লিয়ারেন্স সার্টিফিকেট আবেদন।",
            tagBn = "POLICE PCC"
        ),
        CivicPortalInfo(
            id = "brta_bsp",
            titleBn = "BRTA ড্রাইভিং লাইসেন্স ও গাড়ি",
            subtitleEn = "bsp.brta.gov.bd",
            url = "https://bsp.brta.gov.bd/",
            descriptionBn = "ড্রাইভিং লাইসেন্স, লার্নার আবেদন, ট্যাক্স টোকেন ও ফিটনেস সেবা।",
            tagBn = "BRTA"
        ),
        CivicPortalInfo(
            id = "bmet_bd",
            titleBn = "প্রবাসী কর্মসংস্থান (BMET / আমি প্রবাসী)",
            subtitleEn = "www.bmet.gov.bd",
            url = "https://www.bmet.gov.bd/",
            descriptionBn = "বৈধ বিদেশ গমন, BMET রেজিস্ট্রেশন ও স্মার্ট কার্ড তথ্য।",
            tagBn = "BMET"
        ),
        CivicPortalInfo(
            id = "shed_stipend",
            titleBn = "শিক্ষা মন্ত্রণালয় ও বৃত্তি পোর্টাল (SHED)",
            subtitleEn = "shed.gov.bd",
            url = "https://shed.gov.bd/",
            descriptionBn = "উপবৃত্তি, মেধাবৃত্তি ও উচ্চশিক্ষা সংক্রান্ত সরকারি বিজ্ঞপ্তি।",
            tagBn = "SCHOLARSHIP"
        )
    )

    val dailyGkFlashcards: List<BcsDailyGkItem> = listOf(
        BcsDailyGkItem(
            id = "gk_1",
            categoryBn = "বাংলাদেশ বিষয়াবলি",
            questionBn = "বাংলাদেশের সংবিধানের কোন অনুচ্ছেদে রাষ্ট্রের মূলনীতি হিসেবে 'আইনের শাসন' ও মৌলিক অধিকারের নিশ্চয়তা রয়েছে?",
            options = listOf("অনুচ্ছেদ ২৭", "অনুচ্ছেদ ৭০", "অনুচ্ছেদ ৭৭", "অনুচ্ছেদ ১১৬"),
            correctIndex = 0,
            explanationBn = "সংবিধানের ২৭ নং অনুচ্ছেদ অনুযায়ী সকল নাগরিক আইনের দৃষ্টিতে সমান এবং আইনের সমান আশ্রয় লাভের অধিকারী।"
        ),
        BcsDailyGkItem(
            id = "gk_2",
            categoryBn = "জাতীয় বিশ্ববিদ্যালয় ও শিক্ষা",
            questionBn = "জাতীয় বিশ্ববিদ্যালয় (National University) কত সালে প্রতিষ্ঠিত হয়?",
            options = listOf("১৯৮৮ সালে", "১৯৯২ সালে", "১৯৯৬ সালে", "২০০১ সালে"),
            correctIndex = 1,
            explanationBn = "১৯৯২ সালের ২১ অক্টোবর সংসদীয় আইনের মাধ্যমে গাজীপুরে জাতীয় বিশ্ববিদ্যালয় প্রতিষ্ঠিত হয়।"
        ),
        BcsDailyGkItem(
            id = "gk_3",
            categoryBn = "বাংলাদেশ ভূগোল",
            questionBn = "পদ্মা ও যমুনা নদী বাংলাদেশের কোন স্থানে মিলিত হয়েছে?",
            options = listOf("চাঁদপুর", "গোয়ালন্দ (রাজবাড়ী)", "ভৈরব বাজার", "সিরাজগঞ্জ"),
            correctIndex = 1,
            explanationBn = "যমুনা নদী রাজবাড়ীর গোয়ালন্দের কাছে পদ্মার সাথে মিলিত হয়েছে এবং চাঁদপুরে মেঘনার সাথে মিশেছে।"
        ),
        BcsDailyGkItem(
            id = "gk_4",
            categoryBn = "আন্তর্জাতিক ও সংস্থা",
            questionBn = "জাতিসংঘের (UN) সদর দপ্তর কোথায় অবস্থিত?",
            options = listOf("জেনেভা", "ভিয়েনা", "নিউইয়র্ক", "প্যারিস"),
            correctIndex = 2,
            explanationBn = "জাতিসংঘের মূল সদর দপ্তর যুক্তরাষ্ট্রের নিউইয়র্ক শহরে অবস্থিত; জেনেভায় ইউরোপীয় দপ্তর রয়েছে।"
        ),
        BcsDailyGkItem(
            id = "gk_5",
            categoryBn = "মুক্তিযুদ্ধ ও ইতিহাস",
            questionBn = "মুক্তিযুদ্ধকালীন বাংলাদেশের অস্থায়ী সরকার (মুজিবনগর সরকার) কবে শপথ গ্রহণ করে?",
            options = listOf("১০ এপ্রিল ১৯৭১", "১৭ এপ্রিল ১৯৭১", "২৬ মার্চ ১৯৭১", "১৬ ডিসেম্বর ১৯৭১"),
            correctIndex = 1,
            explanationBn = "১০ এপ্রিল ১৯৭১ সরকার গঠিত হয় এবং ১৭ এপ্রিল ১৯৭১ মেহেরপুরের বৈদ্যনাথতলায় (মুজিবনগর) শপথ গ্রহণ করে।"
        ),
        BcsDailyGkItem(
            id = "gk_6",
            categoryBn = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionBn = "HTTPS প্রোটোকলে 'S' অক্ষরটি কী নির্দেশ করে?",
            options = listOf("Server", "Speed", "Secure", "System"),
            correctIndex = 2,
            explanationBn = "HTTPS মানে HyperText Transfer Protocol Secure, যা TLS/SSL এনক্রিপশনের মাধ্যমে নিরাপদ ডেটা আদান-প্রদান নিশ্চিত করে।"
        ),
        BcsDailyGkItem(
            id = "gk_7",
            categoryBn = "বাংলা ভাষা ও সাহিত্য",
            questionBn = "বাংলা সাহিত্যের প্রাচীনতম নিদর্শন 'চর্যাপদ' কত সালে নেপাল থেকে আবিষ্কৃত হয়?",
            options = listOf("১৯০৫ সালে", "১৯০৭ সালে", "১৯১৬ সালে", "১৯২০ সালে"),
            correctIndex = 1,
            explanationBn = "হরপ্রসাদ শাস্ত্রী ১৯০৭ সালে নেপালের রাজদরবার গ্রন্থাগার থেকে চর্যাপদ আবিষ্কার করেন এবং ১৯১৬ সালে প্রকাশিত হয়।"
        ),
        BcsDailyGkItem(
            id = "gk_8",
            categoryBn = "অর্থনীতি ও ব্যাংক",
            questionBn = "বাংলাদেশের কেন্দ্রীয় ব্যাংক 'বাংলাদেশ ব্যাংক' কোন তারিখে প্রতিষ্ঠিত হয়?",
            options = listOf("১৬ ডিসেম্বর ১৯৭১", "২৬ মার্চ ১৯৭২", "১ জানুয়ারি ১৯৭২", "৪ নভেম্বর ১৯৭২"),
            correctIndex = 0,
            explanationBn = "১৯৭২ সালের বাংলাদেশ ব্যাংক অর্ডার অনুযায়ী ১৬ ডিসেম্বর ১৯৭১ থেকে কার্যকরভাবে বাংলাদেশ ব্যাংক প্রতিষ্ঠিত হয়।"
        )
    )

    val applicationTemplates: List<OfficialLetterTemplate> = listOf(
        OfficialLetterTemplate(
            id = "testimonial_req",
            titleBn = "প্রত্যয়নপত্র / প্রশংসাপত্রের আবেদন (অধ্যক্ষ বরাবর)",
            categoryBn = "কলেজ প্রশাসন",
            subjectLine = "প্রত্যয়নপত্র / চারিত্রিক সনদপত্র প্রদানের জন্য আবেদন।",
            bodyTemplate = """তারিখ: {DATE}
বরাবর,
অধ্যক্ষ
{COLLEGE}

বিষয়: প্রত্যয়নপত্র / চারিত্রিক সনদপত্র প্রদানের জন্য আবেদন।

মহোদয়,
বিনীত নিবেদন এই যে, আমি আপনার কলেজের {DEPARTMENT} বিভাগের অনার্স ({YEAR}) একজন নিয়মিত শিক্ষার্থী। আমার শ্রেণি রোল {ROLL}। জরুরি দাপ্তরিক / চাকরির / বৃত্তির আবেদনের জন্য আমার একটি প্রত্যয়নপত্র ও চারিত্রিক সনদপত্র একান্ত প্রয়োজন।

অতএব, মহোদয়ের নিকট বিনীত প্রার্থনা, আমাকে উক্ত প্রত্যয়নপত্র প্রদান করে বাধিত করবেন।

বিনীত নিবেদক,
নাম: {NAME}
বিভাগ: {DEPARTMENT}
রোল / রেজিস্ট্রেশন নং: {ROLL}"""
        ),
        OfficialLetterTemplate(
            id = "leave_req",
            titleBn = "অসুস্থতা / পারিবারিক কারণে ছুটির আবেদন",
            categoryBn = "ছুটি",
            subjectLine = "অসুস্থতা / জরুরি কারণে ছুটির জন্য আবেদন।",
            bodyTemplate = """তারিখ: {DATE}
বরাবর,
বিভাগীয় প্রধান
{DEPARTMENT} বিভাগ
{COLLEGE}

বিষয়: জরুরি কারণে ৩ (তিন) দিনের ছুটির জন্য আবেদন।

মহোদয়,
সবিনয় নিবেদন এই যে, আমি আপনার বিভাগের অনার্স ({YEAR}) একজন নিয়মিত শিক্ষার্থী। হঠাৎ অসুস্থতা / অনিবার্য পারিবারিক কারণে আগামী ৩ দিন শ্রেণিকক্ষে উপস্থিত থাকা আমার পক্ষে সম্ভব নয়।

অতএব, মহোদয়ের নিকট আকুল আবেদন, আমাকে অনুগ্রহপূর্বক ৩ দিনের ছুটি মঞ্জুর করে বাধিত করবেন।

বিনীত,
নাম: {NAME}
রোল: {ROLL}"""
        ),
        OfficialLetterTemplate(
            id = "stipend_req",
            titleBn = "বৃত্তি / টিউশন ফি মওকুফের আবেদন",
            categoryBn = "আর্থিক সহায়তা",
            subjectLine = "দরিদ্র তহবিল / বৃত্তি ও বেতন মওকুফের জন্য আবেদন।",
            bodyTemplate = """তারিখ: {DATE}
বরাবর,
অধ্যক্ষ
{COLLEGE}

বিষয়: বৃত্তি / টিউশন ফি মওকুফের জন্য আবেদন।

মহোদয়,
যথাযথ সম্মান পূর্বক নিবেদন এই যে, আমি {DEPARTMENT} বিভাগের ({YEAR}) একজন শিক্ষার্থী। আমার পরিবারের বর্তমান আর্থিক অবস্থা অত্যন্ত সীমিত হওয়ায় পড়াশোনার খরচ বহন করা কষ্টসাধ্য হয়ে পড়েছে। আমি নিয়মিত ক্লাস করি এবং ভালো ফলাফল অর্জনে সচেষ্ট আছি।

অতএব, আমাকে দরিদ্র তহবিল থেকে আর্থিক সহায়তা / বেতন মওকুফের সুযোগ দিয়ে শিক্ষাজীবন অব্যাহত রাখতে সহায়তা করবেন।

বিনীত,
নাম: {NAME}
বিভাগ: {DEPARTMENT}, রোল: {ROLL}"""
        ),
        OfficialLetterTemplate(
            id = "english_cover",
            titleBn = "English Cover Letter (Job / Internship)",
            categoryBn = "চাকরি ও ক্যারিয়ার",
            subjectLine = "Application for Entry-Level Officer / Trainee Position.",
            bodyTemplate = """Date: {DATE}
To,
The Head of Human Resources

Subject: Application for Entry-Level Position

Dear Sir/Madam,
I am writing to express my keen interest in joining your esteemed organization. I am completing my Honours degree in {DEPARTMENT} at {COLLEGE} (National University). Alongside strong academic performance, I possess solid communication, analytical, and MS Office skills.

I would be grateful for an opportunity to attend an interview and contribute with dedication and integrity.

Sincerely,
{NAME}
{DEPARTMENT}, {COLLEGE}
ID/Roll: {ROLL}"""
        )
    )

    val bcsVocabItems: List<VocabFlashcard> = listOf(
        VocabFlashcard(
            id = "v_1",
            word = "Benevolent",
            partOfSpeech = "Adjective",
            meaningBn = "দয়ালু, পরোপকারী, কল্যাণকামী",
            synonym = "Kind, Generous, Altruistic",
            antonym = "Malevolent, Cruel",
            exampleEn = "A benevolent leader always listens to citizens."
        ),
        VocabFlashcard(
            id = "v_2",
            word = "Pragmatic",
            partOfSpeech = "Adjective",
            meaningBn = "বাস্তববাদী, ব্যবহারিক বুদ্ধিসম্পন্ন",
            synonym = "Practical, Realistic, Sensible",
            antonym = "Idealistic, Impractical",
            exampleEn = "We need a pragmatic solution for the campus library."
        ),
        VocabFlashcard(
            id = "v_3",
            word = "Ephemeral",
            partOfSpeech = "Adjective",
            meaningBn = "ক্ষণস্থায়ী, স্বল্পকালস্থায়ী",
            synonym = "Transient, Fleeting, Short-lived",
            antonym = "Permanent, Eternal, Enduring",
            exampleEn = "Social media fame can be ephemeral."
        ),
        VocabFlashcard(
            id = "v_4",
            word = "Ubiquitous",
            partOfSpeech = "Adjective",
            meaningBn = "সর্বব্যাপী, সর্বত্র বিরাজমান",
            synonym = "Omnipresent, Universal, Pervasive",
            antonym = "Rare, Scarce",
            exampleEn = "Smartphones have become ubiquitous among students."
        ),
        VocabFlashcard(
            id = "v_5",
            word = "Mitigate",
            partOfSpeech = "Verb",
            meaningBn = "উপশম করা, তীব্রতা কমানো, লাঘব করা",
            synonym = "Alleviate, Reduce, Ease",
            antonym = "Aggravate, Worsen, Intensify",
            exampleEn = "Proper planning helps mitigate exam stress."
        ),
        VocabFlashcard(
            id = "v_6",
            word = "Diligent",
            partOfSpeech = "Adjective",
            meaningBn = "পরিশ্রমী, অধ্যবসায়ী, যত্নবান",
            synonym = "Industrious, Assiduous, Hardworking",
            antonym = "Lazy, Negligent, Idle",
            exampleEn = "Diligent preparation leads to BCS success."
        ),
        VocabFlashcard(
            id = "v_7",
            word = "Ambiguous",
            partOfSpeech = "Adjective",
            meaningBn = "অস্পষ্ট, দ্ব্যর্থবোধক",
            synonym = "Vague, Obscure, Uncertain",
            antonym = "Clear, Explicit, Unambiguous",
            exampleEn = "Avoid ambiguous statements in formal essays."
        ),
        VocabFlashcard(
            id = "v_8",
            word = "Resilient",
            partOfSpeech = "Adjective",
            meaningBn = "স্থিতিস্থাপক, বিপর্যয় কাটিয়ে উঠতে সক্ষম",
            synonym = "Tough, Adaptable, Hardy",
            antonym = "Fragile, Vulnerable",
            exampleEn = "Bangladeshi youth are remarkably resilient."
        )
    )
}

