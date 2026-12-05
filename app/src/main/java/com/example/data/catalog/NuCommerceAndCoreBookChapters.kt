package com.example.data.catalog

import com.example.data.model.FullBookChapter

/**
 * Full syllabus chapter sets for core BBA / Economics / Compulsory Honours textbooks,
 * including the 17-chapter Principles of Accounting, 6-chapter Introduction to Business,
 * 8-chapter Principles of Management, 7-chapter Principles of Marketing, and
 * 10-chapter Microeconomics syllabi of National University.
 */
object NuCommerceAndCoreBookChapters {

    val principlesOfAccountingBook: List<FullBookChapter> = listOf(
        FullBookChapter(
            chapterNumber = 1,
            chapterCode = "১",
            titleBn = "হিসাববিজ্ঞান পরিচিতি",
            titleEn = "Introduction to Accounting",
            learningObjectives = listOf(
                "হিসাববিজ্ঞানের সংজ্ঞা, প্রকৃতি ও ব্যবহারকারীদের (অভ্যন্তরীণ ও বাহ্যিক) শ্রেণিবিভাগ ব্যাখ্যা করা",
                "GAAP, IFRS ও হিসাববিজ্ঞানের মৌলিক নীতিমালা ও অনুমিতি অনুধাবন করা"
            ),
            coreDiscussionBn = """
                হিসাববিজ্ঞান (Accounting) হলো এমন একটি আর্থিক তথ্য ব্যবস্থা যা কোনো প্রতিষ্ঠানের অর্থনৈতিক ঘটনাগুলো শনাক্তকরণ (Identifying), লিপিবদ্ধকরণ (Recording) এবং সংশ্লিষ্ট ব্যবহারকারীদের নিকট প্রতিবেদন আকারে সরবরাহ (Communicating) করে। একে 'ব্যবসায়ের ভাষা' (Language of Business) বলা হয়।

                ১. হিসাববিজ্ঞানের প্রধান নীতিমালা (GAAP):
                • ব্যবসায়িক সত্তা নীতি (Business Entity Concept): মালিক ও ব্যবসায় প্রতিষ্ঠান দুটি পৃথক সত্তা।
                • চলমান প্রতিষ্ঠান অনুমিতি (Going Concern): ব্যবসায় অনির্দিষ্টকাল ধরে চলবে বলে ধরে নেওয়া হয়।
                • ঐতিহাসিক ব্যয় নীতি (Historical Cost Principle): সম্পদ ক্রয়মূল্যে লিপিবদ্ধ করা হয়।
                • বকেয়া ভিত্তিক নীতি (Accrual Basis) ও রাজস্ব-ব্যয় মিলকরণ নীতি (Matching Principle)।

                ২. হিসাব তথ্যের ব্যবহারকারী:
                • অভ্যন্তরীণ ব্যবহারকারী: ব্যবস্থাপক, পরিচালনা পর্ষদ, অর্থ কর্মকর্তা।
                • বাহ্যিক ব্যবহারকারী: বিনিয়োগকারী, পাওনাদার, ব্যাংক, কর কর্তৃপক্ষ (NBR), বিনিয়োগ বিশ্লেষক।
            """.trimIndent(),
            keyTerms = listOf(
                "GAAP" to "Generally Accepted Accounting Principles — সর্বজনস্বীকৃত হিসাববিজ্ঞান নীতিমালা।",
                "Matching Principle" to "একটি নির্দিষ্ট হিসাবকালের আয়ের সাথে সেই আয় অর্জনে ব্যয়িত খরচের সমন্বয় নীতি।"
            ),
            briefQuestions = listOf(
                "আধুনিক হিসাববিজ্ঞানের জনক কে?" to "লুকা প্যাসিওলি (Luca Pacioli, ১৪৯৪ সালে 'Summa de Arithmetica' গ্রন্থে দুতরফা দাখিলা পদ্ধতি প্রকাশ করেন)।",
                "GAAP-এর পূর্ণরূপ কী?" to "Generally Accepted Accounting Principles।"
            ),
            shortQuestions = listOf(
                "হিসাববিজ্ঞানের ৩টি মৌলিক নীতি সংক্ষেপে ব্যাখ্যা করো।" to "১) ব্যবসায়িক সত্তা নীতি: মালিকের ব্যক্তিগত লেনদেন প্রতিষ্ঠানের হিসাব থেকে আলাদা রাখা; ২) আর্থিক মূল্যের একক নীতি: শুধু অর্থের মাপকাঠিতে পরিমাপযোগ্য লেনদেন লিপিবদ্ধ করা; ৩) রক্ষণশীলতা নীতি: সম্ভাব্য ক্ষতি হিসাবভুক্ত করা কিন্তু অপ্রত্যাশিত লাভ বাদ দেওয়া।"
            ),
            broadQuestions = listOf(
                "হিসাব তথ্যের অভ্যন্তরীণ ও বাহ্যিক ব্যবহারকারীদের ভূমিকা ও নৈতিকতার গুরুত্ব আলোচনা করো।" to "ভূমিকা -> অভ্যন্তরীণ ও বাহ্যিক ব্যবহারকারীর তালিকা -> সিদ্ধান্ত গ্রহণে ভূমিকা -> হিসাববিজ্ঞানে নৈতিকতা ও স্বচ্ছতা -> উপসংহার।"
            )
        ),
        FullBookChapter(
            chapterNumber = 2,
            chapterCode = "২",
            titleBn = "আর্থিক হিসাববিজ্ঞান প্রক্রিয়া",
            titleEn = "Financial Accounting Process & Accounting Equation",
            learningObjectives = listOf(
                "মৌলিক ও বর্ধিত হিসাব সমীকরণ (A = L + OE) বিশ্লেষণ করা",
                "লেনদেনের দ্বৈত সত্তা ও হিসাব সমীকরণের ওপর প্রভাব (Tabular Summary) নির্ণয় করা"
            ),
            coreDiscussionBn = """
                আর্থিক হিসাববিজ্ঞান প্রক্রিয়া হলো লেনদেন শনাক্ত করা থেকে শুরু করে আর্থিক বিবরণী প্রস্তুত করা পর্যন্ত ধারাবাহিক ধাপসমূহ।

                ১. মৌলিক হিসাব সমীকরণ (Basic Accounting Equation):
                   Assets (সম্পদ) = Liabilities (দায়) + Owner's Equity (মালিকানাস্বত্ব)
                বর্ধিত হিসাব সমীকরণ:
                   Assets = Liabilities + Capital - Drawings + Revenues - Expenses

                ২. লেনদেন বিশ্লেষণ (Transaction Analysis):
                প্রতিটি আর্থিক লেনদেন হিসাব সমীকরণের অন্তত দুটি উপাদানকে প্রভাবিত করে এবং সমীকরণের উভয় দিক সর্বদা সমান থাকে।
                • মালিক নগদ মূলধন আনলে: নগদ (Asset) বৃদ্ধি ও Capital (OE) বৃদ্ধি।
                • ধারে যন্ত্রপাতি ক্রয়: যন্ত্রপাতি (Asset) বৃদ্ধি ও পাওনাদার/Notes Payable (Liability) বৃদ্ধি।
                • ভাড়া পরিশোধ: নগদ (Asset) হ্রাস ও Expense (OE হ্রাস)।
            """.trimIndent(),
            keyTerms = listOf(
                "হিসাব সমীকরণ" to "Assets = Liabilities + Owner's Equity; দুতরফা দাখিলা পদ্ধতির গাণিতিক ভিত্তি।"
            ),
            briefQuestions = listOf(
                "মৌলিক হিসাব সমীকরণটি লিখ।" to "Assets = Liabilities + Owner's Equity (A = L + OE)।"
            ),
            shortQuestions = listOf(
                "সকল ঘটনা লেনদেন নয়, কিন্তু সকল লেনদেনই ঘটনা — ব্যাখ্যা করো।" to "যে ঘটনা ব্যবসায়ের আর্থিক অবস্থার পরিবর্তন ঘটায় এবং অর্থের অঙ্কে পরিমাপযোগ্য কেবল সেটিই লেনদেন (Transaction)।"
            ),
            broadQuestions = listOf(
                "হিসাব সমীকরণের (Tabular Analysis) মাধ্যমে লেনদেনের প্রভাব কীভাবে দেখানো হয় তা উদাহরণসহ আলোচনা করো।" to "সমীকরণের উপাদান -> প্রতিটি লেনদেনের দ্বৈত প্রভাব -> উদাহরণ ছক -> আর্থিক বিবরণী তৈরি।"
            )
        ),
        FullBookChapter(
            chapterNumber = 3,
            chapterCode = "৩",
            titleBn = "হিসাববিজ্ঞান উপাত্ত প্রক্রিয়াকরণ",
            titleEn = "Processing Accounting Data (Debit-Credit & Journal)",
            learningObjectives = listOf(
                "আধুনিক ও সনাতন পদ্ধতিতে ডেবিট-ক্রেডিট নির্ণয়ের নিয়মাবলি প্রয়োগ করা",
                "সাধারণ জাবেদা (General Journal) ও বিশেষ জাবেদা (Special Journals) প্রস্তুত করা"
            ),
            coreDiscussionBn = """
                উপাত্ত প্রক্রিয়াকরণের মূল ভিত্তি হলো হিসাবের শ্রেণিবিভাগ ও ডেবিট-ক্রেডিট নিয়ম।
                • সম্পদ (Assets) ও খরচ (Expenses/Drawings): বৃদ্ধি পেলে Debit (+), হ্রাস পেলে Credit (-)।
                • দায় (Liabilities), মূলধন (Capital) ও আয় (Revenues): বৃদ্ধি পেলে Credit (+), হ্রাস পেলে Debit (-)।

                জাবেদা (Journal):
                লেনদেন সংঘটিত হওয়ার সাথে সাথে তারিখ অনুযায়ী প্রথম যে বইতে ডেবিট ও ক্রেডিট বিশ্লেষণ করে লিপিবদ্ধ করা হয় তাকে জাবেদা বা 'প্রাথমিক হিসাবের বই' (Book of Original Entry) বলে। বৃহৎ প্রতিষ্ঠানে কাজের সুবিধার্থে বিক্রয় জাবেদা, ক্রয় জাবেদা, নগদ প্রাপ্তি ও নগদ প্রদান জাবেদা (বিশেষ জাবেদা) রাখা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "সাধারণ জাবেদা" to "তারিখ, হিসাবের শিরোনাম, খতিয়ান পৃষ্ঠা, ডেবিট ও ক্রেডিট টাকার কলামবিশিষ্ট প্রাথমিক হিসাব বই।"
            ),
            briefQuestions = listOf(
                "হিসাবের প্রাথমিক বই কোনটি?" to "জাবেদা (Journal)।"
            ),
            shortQuestions = listOf(
                "বিশেষ জাবেদার ৪টি ধরন ও ব্যবহার লেখ।" to "১) ক্রয় জাবেদা (ধারে পণ্য ক্রয়), ২) বিক্রয় জাবেদা (ধারে পণ্য বিক্রয়), ৩) নগদ প্রাপ্তি জাবেদা, ৪) নগদ প্রদান জাবেদা।"
            ),
            broadQuestions = listOf(
                "আধুনিক পদ্ধতিতে (হিসাব সমীকরণ ভিত্তিক) ডেবিট-ক্রেডিট নির্ণয়ের নিয়মাবলি উদাহরণসহ বর্ণনা করো।" to "৫ প্রকার হিসাব (সম্পদ, দায়, মালিকানাস্বত্ব, আয়, ব্যয়) -> স্বাভাবিক জের (Normal Balance) -> জাবেদা উদাহরণ।"
            )
        ),
        FullBookChapter(
            chapterNumber = 4,
            chapterCode = "৪",
            titleBn = "খতিয়ান",
            titleEn = "The Ledger",
            learningObjectives = listOf(
                "সাধারণ খতিয়ান ও সহকারী খতিয়ানের (Control & Subsidiary Ledger) পার্থক্য বোঝা",
                "T-ছক ও চলমান জের ছকে পোস্টিং দিয়ে জের (Balance) নির্ণয় করা"
            ),
            coreDiscussionBn = """
                জাবেদায় লিখিত লেনদেনগুলোকে পৃথক পৃথক হিসাব শিরোনামের অধীনে স্থায়ীভাবে শ্রেণিবদ্ধ ও সংক্ষিপ্ত করে যে বইতে লিপিবদ্ধ করা হয় তাকে খতিয়ান (Ledger) বলে। এজন্য খতিয়ানকে 'সকল বইয়ের রাজা' (King of All Books) এবং চূড়ান্ত হিসাবের বই বলা হয়।

                ১. খতিয়ানের ছক: (ক) সনাতন 'T' ছক ও (খ) আধুনিক চলমান জের ছক (Running Balance / 3-Column Form)।
                ২. পোস্টিং (Posting): জাবেদা থেকে খতিয়ানে স্থানান্তর প্রক্রিয়াকে পোস্টিং বলে।
                ৩. নিয়ন্ত্রণ ও সহকারী খতিয়ান: Accounts Receivable (বিক্রয় খতিয়ান নিয়ন্ত্রণ হিসাব) সাধারণ খতিয়ানে থাকে এবং প্রতিটি দেনাদারের ব্যক্তিগত হিসাব সহকারী খতিয়ানে রাখা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "জেনা/ব্যালেন্সিং (Balancing)" to "নির্দিষ্ট সময় শেষে কোনো হিসাবের ডেবিট ও ক্রেডিট যোগফলের পার্থক্য নির্ণয় করা।"
            ),
            briefQuestions = listOf(
                "কোন বইকে 'সকল বইয়ের রাজা' বলা হয়?" to "খতিয়ান (Ledger)-কে।"
            ),
            shortQuestions = listOf(
                "জাবেদা ও খতিয়ানের ৫টি প্রধান পার্থক্য লিখ।" to "জাবেদা প্রাথমিক বই, খতিয়ান স্থায়ী/পাকা বই; জাবেদায় জের নির্ণয় হয় না, খতিয়ানে জের নির্ণয় হয়; জাবেদা লেনদেনের ব্যাখ্যাসহ, খতিয়ান নির্দিষ্ট হিসাবের সারসংক্ষেপ।"
            ),
            broadQuestions = listOf(
                "নিয়ন্ত্রণ হিসাব (Control Account) ও সহকারী খতিয়ানের (Subsidiary Ledger) প্রয়োজনীয়তা ও ব্যবহার উদাহরণসহ ব্যাখ্যা করো।" to "সংজ্ঞা -> দেনাদার ও পাওনাদার সহকারী খতিয়ান -> মিলকরণ -> অভ্যন্তরীণ নিয়ন্ত্রণে সুবিধা।"
            )
        ),
        FullBookChapter(
            chapterNumber = 5,
            chapterCode = "৫",
            titleBn = "রেওয়ামিল",
            titleEn = "The Trial Balance",
            learningObjectives = listOf(
                "খতিয়ানের গাণিতিক শুদ্ধতা যাচাইয়ের জন্য রেওয়ামিল প্রস্তুত করা",
                "রেওয়ামিলে ধরা পড়ে না এমন ভুলসমূহ এবং অনিশ্চিত হিসাব (Suspense Account) সম্পর্কে জানা"
            ),
            coreDiscussionBn = """
                খতিয়ানের হিসাবগুলোর গাণিতিক শুদ্ধতা যাচাইয়ের জন্য একটি নির্দিষ্ট তারিখে সকল হিসাবের ডেবিট ও ক্রেডিট জের নিয়ে যে তালিকা বা বিবরণী প্রস্তুত করা হয় তাকে রেওয়ামিল (Trial Balance) বলে। দুতরফা দাখিলা নীতি অনুযায়ী রেওয়ামিলের ডেবিট ও ক্রেডিট দিকের যোগফল সমান হতে হয়।

                • ডেবিট দিকে বসে: সকল সম্পদ, খরচ, উত্তোলন এবং প্রাপ্যসমূহ।
                • ক্রেডিট দিকে বসে: সকল দায়, মূলধন, আয় এবং সঞ্চিতিসমূহ।
                • যেসব ভুল রেওয়ামিলে ধরা পড়ে না: বাদ পড়ার ভুল (Error of Omission), লেখার ভুল (Error of Commission), নীতিগত ভুল (Error of Principle), এবং পরিপূরক ভুল (Compensating Errors)।
            """.trimIndent(),
            keyTerms = listOf(
                "নীতিগত ভুল" to "মূলধন জাতীয় লেনদেনকে মুনাফা জাতীয় বা মুনাফা জাতীয়কে মূলধন জাতীয় হিসেবে লিপিবদ্ধ করা।"
            ),
            briefQuestions = listOf(
                "রেওয়ামিল কী?" to "খতিয়ানের হিসাবগুলোর গাণিতিক শুদ্ধতা যাচাইয়ের জন্য ডেবিট ও ক্রেডিট উদ্বৃত্তের তালিকা।"
            ),
            shortQuestions = listOf(
                "অনিশ্চিত হিসাব (Suspense Account) কখন খোলা হয়?" to "সর্বাত্মক চেষ্টা সত্ত্বেও রেওয়ামিলের উভয় দিক না মিললে সাময়িকভাবে পার্থক্যের সমপরিমাণ টাকা দিয়ে যে হিসাব খোলা হয় তাকে অনিশ্চিত হিসাব বলে।"
            ),
            broadQuestions = listOf(
                "রেওয়ামিলে যেসব ভুল ধরা পড়ে ও যেসব ভুল ধরা পড়ে না তার বিস্তারিত শ্রেণিবিভাগ এবং সংশোধনী দাখিলা উদাহরণসহ লিখ।" to "ভুলের প্রকারভেদ -> ধরা না পড়া ৪ ধরনের ভুল -> সংশোধনী জাবেদার নিয়ম।"
            )
        ),
        FullBookChapter(
            chapterNumber = 6,
            chapterCode = "৬",
            titleBn = "হিসাব পদ্ধতি",
            titleEn = "Accounting Systems & Internal Control",
            learningObjectives = listOf(
                "উপযুক্ত হিসাব পদ্ধতি ডিজাইনের নীতিমালা ও অভ্যন্তরীণ নিয়ন্ত্রণ ব্যবস্থা বোঝা",
                "মজুদ পণ্যের নিয়মিত (Perpetual) ও কালান্তিক (Periodic) পদ্ধতি তুলনা করা"
            ),
            coreDiscussionBn = """
                প্রতিষ্ঠানের আকার, প্রকৃতি ও লেনদেনের সংখ্যার ওপর ভিত্তি করে দক্ষ হিসাব পদ্ধতি (Accounting System) গড়ে তোলা হয়।

                ১. মজুদ হিসাব পদ্ধতি:
                • কালান্তিক মজুদ পদ্ধতি (Periodic Inventory System): বছর শেষে গণনা করে সমাপনী মজুদ ও বিক্রিত পণ্যের ব্যয় (COGS) নির্ণয় করা হয়। ক্রয় হিসাব খোলা হয়।
                • অবিরত বা নিত্য মজুদ পদ্ধতি (Perpetual Inventory System): প্রতিটি ক্রয় ও বিক্রয়ের সাথে সাথে Merchandise Inventory ও Cost of Goods Sold হালনাগাদ করা হয়।

                ২. কম্পিউটারাইজড বনাম ম্যানুয়াল পদ্ধতি: আধুনিক ERP ও Tally/QuickBooks সফটওয়্যারে জাবেদা দিলে স্বয়ংক্রিয়ভাবে খতিয়ান, রেওয়ামিল ও আর্থিক বিবরণী তৈরি হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "Perpetual Inventory" to "প্রতিটি পণ্য ক্রয়-বিক্রয়ে তাৎক্ষণিকভাবে মজুদ ও বিক্রিত পণ্যের ব্যয় হিসাব রাখার পদ্ধতি।"
            ),
            briefQuestions = listOf(
                "বিক্রিত পণ্যের ব্যয় (COGS) নির্ণয়ের সূত্রটি লিখ।" to "প্রারম্ভিক মজুদ + নিট ক্রয় - সমাপনী মজুদ।"
            ),
            shortQuestions = listOf(
                "কালান্তিক ও অবিরত মজুদ পদ্ধতির ৪টি পার্থক্য লেখ।" to "হিসাব শিরোনাম (Purchases বনাম Merchandise Inventory), COGS নির্ণয়ের সময়, নিয়ন্ত্রণ সুবিধা এবং প্রয়োগ ক্ষেত্র।"
            ),
            broadQuestions = listOf(
                "ক্রয়-বিক্রয়কারী প্রতিষ্ঠানে বিশেষ জাবেদা ও নিত্য মজুদ পদ্ধতির প্রয়োগ উদাহরণসহ আলোচনা করো।" to "মালিকানাধীন প্রতিষ্ঠান -> Perpetual বনাম Periodic জাবেদার তুলনা ছক।"
            )
        ),
        FullBookChapter(
            chapterNumber = 7,
            chapterCode = "৭.১",
            titleBn = "চূড়ান্ত হিসাবঃ সমন্বয় ও সমাপনী জাবেদা",
            titleEn = "Adjusting Entries and Closing Entries",
            learningObjectives = listOf(
                "বকেয়া আয়, বকেয়া ব্যয়, অগ্রিম ব্যয়, অনুপার্জিত আয় এবং অবচয়ের সমন্বয় জাবেদা দেওয়া",
                "নামিক হিসাবসমূহ (আয়, ব্যয় ও উত্তোলন) বন্ধ করার জন্য সমাপনী দাখিলা ও বিপরীত দাখিলা দেওয়া"
            ),
            coreDiscussionBn = """
                আর্থিক বিবরণী প্রস্তুতের পূর্বে বকেয়া ভিত্তিক নীতি (Accrual Basis) ও মিলকরণ নীতি অনুসরণের জন্য যে জাবেদা দেওয়া হয় তাকে সমন্বয় দাখিলা (Adjusting Entries) বলে। প্রতিটি সমন্বয় দাখিলায় একটি আয় বিবরণী হিসাব ও একটি উদ্বৃত্তপত্র হিসাব অন্তর্ভুক্ত থাকে।

                ১. প্রধান সমন্বয় দাখিলা:
                • অগ্রিম খরচের মেয়াদোত্তীর্ণ অংশ: Expense Dr. / Prepaid Expense Cr.
                • অনুপার্জিত আয়ের অর্জিত অংশ: Unearned Revenue Dr. / Service Revenue Cr.
                • বকেয়া খরচ: Expense Dr. / Accrued Liability (Payable) Cr.
                • বকেয়া আয়: Accounts Receivable Dr. / Service Revenue Cr.
                • অবচয় (Depreciation): Depreciation Expense Dr. / Accumulated Depreciation Cr.

                ২. সমাপনী দাখিলা (Closing Entries):
                হিসাবকাল শেষে সকল অস্থায়ী (Temporary) হিসাব অর্থাৎ আয়, ব্যয়, Income Summary এবং Drawings বন্ধ করে স্থায়ী Capital হিসেবে স্থানান্তর করা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "বিপরীত দাখিলা (Reversing Entries)" to "পরবর্তী হিসাবকালের শুরুতে পূর্ববর্তী বকেয়া সমন্বয় দাখিলার ঠিক উল্টো জাবেদা।"
            ),
            briefQuestions = listOf(
                "কোন হিসাবগুলো সমাপনী দাখিলার মাধ্যমে বন্ধ করা হয়?" to "সকল অস্থায়ী বা নামিক হিসাব (আয়, ব্যয় ও উত্তোলন)।"
            ),
            shortQuestions = listOf(
                "সমন্বয় দাখিলা কেন দেওয়া হয়? এর মূল শ্রেণিগুলো উল্লেখ করো।" to "সঠিক নিট মুনাফা ও প্রকৃত সম্পদ-দায় নিরূপণের জন্য। শ্রেণি: Deferrals (অগ্রিম ব্যয় ও অনুপার্জিত আয়) এবং Accruals (বকেয়া ব্যয় ও বকেয়া আয়)।"
            ),
            broadQuestions = listOf(
                "সমন্বয় দাখিলা, সমাপনী দাখিলা ও সমাপনী-উত্তর রেওয়ামিলের (Post-Closing Trial Balance) সম্পর্ক উদাহরণসহ ব্যাখ্যা করো।" to "সমন্বয় -> অস্থায়ী হিসাব বন্ধ -> স্থায়ী জের নির্ণয়।"
            )
        ),
        FullBookChapter(
            chapterNumber = 8,
            chapterCode = "৭.২",
            titleBn = "চূড়ান্ত হিসাবঃ কার্যপত্র প্রস্তুতকরণ",
            titleEn = "Preparation of Work Sheet",
            learningObjectives = listOf(
                "১০-কলাম বিশিষ্ট কার্যপত্রের (Work Sheet) কাঠামো ও প্রতিটি কলামের ব্যবহার শেখা",
                "সমন্বয় ও সমাপনী জাবেদার পূর্বপ্রস্তুতি হিসেবে কার্যপত্রে নিট মুনাফা/ক্ষতি নির্ণয় করা"
            ),
            coreDiscussionBn = """
                কার্যপত্র (Work Sheet) হলো হিসাবরক্ষকের ব্যবহৃত একটি বহু-কলাম বিশিষ্ট খসড়া বিবরণী যা আর্থিক বিবরণী প্রস্তুতকে সহজ ও ত্রুটিমুক্ত করে।

                ১০-কলাম কার্যপত্রের অংশসমূহ:
                ১. রেওয়ামিল (Trial Balance — Debit & Credit)
                ২. সমন্বয়সমূহ (Adjustments — Debit & Credit)
                ৩. সমন্বিত রেওয়ামিল (Adjusted Trial Balance — Debit & Credit)
                ৪. বিশদ আয় বিবরণী (Income Statement — Debit/Expense & Credit/Revenue)
                ৫. আর্থিক অবস্থার বিবরণী (Balance Sheet — Debit/Asset & Credit/Liability+OE)

                আয় বিবরণীর ক্রেডিট যোগফল ডেবিট অপেক্ষা বেশি হলে নিট মুনাফা (Net Income) হয়, যা Balance Sheet-এর Credit কলামে যোগ হয়ে উভয় দিক মিলে যায়।
            """.trimIndent(),
            keyTerms = listOf(
                "সমন্বিত রেওয়ামিল" to "মূল রেওয়ামিলের সাথে সমন্বয় দাখিলার যোগ-বিয়োগ করে পাওয়া হালনাগাদ জেরের তালিকা।"
            ),
            briefQuestions = listOf(
                "কার্যপত্র কি বাধ্যতামূলক আনুষ্ঠানিক হিসাব বিবরণী?" to "না, এটি হিসাবরক্ষকের অভ্যন্তরীণ খসড়া সহায়ক বিবরণী।"
            ),
            shortQuestions = listOf(
                "১০-কলাম কার্যপত্রে নিট মুনাফা বা নিট ক্ষতি কীভাবে প্রদর্শিত হয়?" to "নিট মুনাফা Income Statement-এর Debit কলামে এবং Balance Sheet-এর Credit কলামে লিপিবদ্ধ করে কলাম সমান করা হয়।"
            ),
            broadQuestions = listOf(
                "একটি পূর্ণাঙ্গ ১০-কলাম বিশিষ্ট কার্যপত্রের ছক অঙ্কন করে প্রস্তুতি প্রণালী ধাপে ধাপে বর্ণনা করো।" to "হিসাব শিরোনাম -> রেওয়ামিল -> সমন্বয় কলাম -> সমন্বিত রেওয়ামিল -> Income Statement ও Balance Sheet-এ স্থানান্তর।"
            )
        ),
        FullBookChapter(
            chapterNumber = 9,
            chapterCode = "৭.৩",
            titleBn = "চূড়ান্ত হিসাবঃ আয় বিবরণী ও উদ্বৃত্তপত্র",
            titleEn = "Financial Statements: Income Statement & Balance Sheet",
            learningObjectives = listOf(
                "Single-Step ও Multi-Step আয় বিবরণী প্রস্তুত করা",
                "শ্রেণিবদ্ধ আর্থিক অবস্থার বিবরণী (Classified Balance Sheet) ও আর্থিক অনুপাত বিশ্লেষণ করা"
            ),
            coreDiscussionBn = """
                চূড়ান্ত হিসাব বা আর্থিক বিবরণী একটি প্রতিষ্ঠানের নির্দিষ্ট সময়ের আর্থিক ফলাফল ও আর্থিক অবস্থা প্রকাশ করে।

                ১. বহু-ধাপ বিশিষ্ট আয় বিবরণী (Multi-Step Income Statement — পণ্য বিক্রয়কারী প্রতিষ্ঠান):
                • Net Sales = Sales - Sales Returns & Allowances - Sales Discounts
                • Gross Profit (মোট লাভ) = Net Sales - Cost of Goods Sold (COGS)
                • Income from Operations = Gross Profit - Operating Expenses (Selling + Administrative)
                • Net Income = Income from Operations + Other Revenues - Other Expenses

                ২. শ্রেণিবদ্ধ উদ্বৃত্তপত্র (Classified Balance Sheet):
                • Assets: Current Assets (নগদ, প্রাপ্য, সমাপনী মজুদ, অগ্রিম খরচ), Long-term Investments, Property Plant & Equipment (যন্ত্রপাতি - পুঞ্জীভূত অবচয়), Intangible Assets।
                • Liabilities & OE: Current Liabilities (প্রদেয় হিসাব, বকেয়া খরচ, অনুপার্জিত আয়), Long-term Liabilities ও Owner's Equity।
            """.trimIndent(),
            keyTerms = listOf(
                "চলতি অনুপাত (Current Ratio)" to "Current Assets ÷ Current Liabilities — প্রতিষ্ঠানের স্বল্পমেয়াদী ঋণ পরিশোধ ক্ষমতার মাপকাঠি।"
            ),
            briefQuestions = listOf(
                "মোট মুনাফা (Gross Profit) নির্ণয়ের সূত্র কী?" to "Net Sales - Cost of Goods Sold।"
            ),
            shortQuestions = listOf(
                "কার্যকরী ব্যয়কে প্রধানত কোন দুই ভাগে ভাগ করা হয়?" to "১) বিক্রয় ও বণ্টন খরচ (Selling Expenses) এবং ২) প্রশাসনিক ও সাধারণ খরচ (Administrative Expenses)।"
            ),
            broadQuestions = listOf(
                "শ্রেণিবদ্ধ আর্থিক অবস্থার বিবরণীর (Classified Balance Sheet) পূর্ণাঙ্গ ছক ও গুরুত্বপূর্ণ উপাদানসমূহ ব্যাখ্যা করো।" to "চলতি সম্পদ -> স্থায়ী ও অস্পর্শনীয় সম্পদ -> চলতি ও দীর্ঘমেয়াদী দায় -> মালিকানাস্বত্ব।"
            )
        ),
        FullBookChapter(
            chapterNumber = 10,
            chapterCode = "৮.১",
            titleBn = "সম্পত্তির হিসাবঃ নগদের হিসাব",
            titleEn = "Accounting for Cash & Bank Reconciliation",
            learningObjectives = listOf(
                "নগদ নিয়ন্ত্রণ, খুচরা নগদান বই (Petty Cash) ও ইমপ্রেস্ট সিস্টেম শেখা",
                "ব্যাংক সমন্বয় বিবরণী (Bank Reconciliation Statement) প্রস্তুত করা ও সমন্বয় জাবেদা দেওয়া"
            ),
            coreDiscussionBn = """
                নগদ অর্থ প্রতিষ্ঠানের সবচেয়ে তরল (Liquid) ও অপব্যবহারের ঝুঁকিপূর্ণ সম্পদ, তাই এর কঠোর অভ্যন্তরীণ নিয়ন্ত্রণ জরুরি।

                ব্যাংক সমন্বয় বিবরণী (Bank Reconciliation Statement):
                নগদান বইয়ের ব্যাংক জের এবং ব্যাংকের পাস বইয়ের (Bank Statement) জেরের মধ্যে যে গরমিল দেখা দেয় তার কারণ উদ্ঘাটন করে যে বিবরণী তৈরি করা হয় তাকে ব্যাংক সমন্বয় বিবরণী বলে।
                • ব্যাংক ব্যালেন্সের সাথে যোগ (+): ট্রানজিটে জমা (Deposits in Transit)।
                • ব্যাংক ব্যালেন্স থেকে বিয়োগ (-): বকেয়া চেক (Outstanding Checks)।
                • নগদান বইয়ের জেরের সাথে যোগ (+): ব্যাংক কর্তৃক সরাসরি প্রাপ্য নোট আদায় ও ব্যাংক সুদ।
                • নগদান বইয়ের জের থেকে বিয়োগ (-): NSF (অপর্যাপ্ত তহবিল) চেক, ব্যাংক চার্জ।
                মনে রাখবেন: শুধুমাত্র নগদান বইয়ের দিকের (Depositor's side) সমন্বয়গুলোর জন্যই জাবেদা দাখিলা দিতে হয়!
            """.trimIndent(),
            keyTerms = listOf(
                "NSF Check" to "Non-Sufficient Funds Check — ক্রেতার ব্যাংক হিসেবে পর্যাপ্ত টাকা না থাকায় প্রত্যাখ্যাত চেক।"
            ),
            briefQuestions = listOf(
                "খুচরা নগদান বইয়ে অগ্রদত্ত (Imprest) পদ্ধতি কী?" to "নির্দিষ্ট সময় পর পর ব্যয়কৃত অর্থ পুনরায় পূরণ করে খুচরা তহবিলের স্থির জের বজায় রাখা।"
            ),
            shortQuestions = listOf(
                "ব্যাংক সমন্বয় বিবরণীর কোন দফাগুলোর জন্য সমন্বয় জাবেদা দিতে হয়?" to "নগদান বইয়ের জের সংশোধনকারী দফাগুলোর (যেমন: ব্যাংক চার্জ, NSF চেক, ব্যাংক সুদ ও ব্যাংক কর্তৃক আদায়) জন্য।"
            ),
            broadQuestions = listOf(
                "ব্যাংক বিবরণী ও নগদান বইয়ের জেরের গরমিলের কারণগুলো শ্রেণিবদ্ধ করে ব্যাংক সমন্বয় বিবরণী প্রস্তুতের নিয়ম লিখ।" to "সময়গত ব্যবধান (Deposits in transit, Outstanding checks) -> ব্যাংক মেমোরেন্ডাম -> ত্রুটি -> উভয় জের সংশোধন পদ্ধতি।"
            )
        ),
        FullBookChapter(
            chapterNumber = 11,
            chapterCode = "৮.২",
            titleBn = "সম্পত্তির হিসাবঃ প্রাপ্যসমূহের হিসাবরক্ষণ",
            titleEn = "Accounting for Receivables & Uncollectibles",
            learningObjectives = listOf(
                "প্রাপ্য হিসাব (Accounts Receivable) ও প্রাপ্য নোট (Notes Receivable)-এর সুদ ও মেয়াদ গণনা করা",
                "অনায়াদযোগ্য পাওনা বা কুঋণ (Bad Debts) ভাতা পদ্ধতিতে হিসাবভুক্ত করা"
            ),
            coreDiscussionBn = """
                ধারে পণ্য বিক্রয় বা সেবা প্রদানের ফলে ক্রেতার নিকট থেকে ভবিষ্যতে যে অর্থ পাওয়ার দাবি সৃষ্টি হয় তাকে প্রাপ্যসমূহ (Receivables) বলে।

                ১. অনাদায়ী পাওনা (Bad Debts) হিসাবরক্ষণ পদ্ধতি:
                (ক) প্রত্যক্ষ অবলোপন পদ্ধতি (Direct Write-off Method): প্রকৃতপক্ষে পাওনা আদায় অসম্ভব হলে Bad Debts Expense Dr. / Accounts Receivable Cr.।
                (খ) ভাতা পদ্ধতি (Allowance Method — GAAP সমর্থিত): বছর শেষে প্রাক্কলিত অনাদায়ী পাওনার জন্য Bad Debts Expense Dr. / Allowance for Doubtful Accounts Cr. দেওয়া হয়। ভাতা নির্ণয়ের দুইটি ভিত্তি আছে: (১) Percentage of Net Credit Sales ও (২) Percentage of Receivables / Aging Schedule।

                ২. প্রাপ্য নোটের সুদ সূত্র: Interest = Principal × Annual Rate × (Time / 12 বা 360)।
            """.trimIndent(),
            keyTerms = listOf(
                "Net Realizable Value" to "Accounts Receivable থেকে Allowance for Doubtful Accounts বাদ দেওয়ার পর নিট আদায়যোগ্য প্রাপ্য মূল্য।"
            ),
            briefQuestions = listOf(
                "কোন পদ্ধতি GAAP অনুযায়ী অনাদায়ী পাওনা হিসাবরক্ষণে অগ্রাধিকার পায়?" to "ভাতা পদ্ধতি (Allowance Method), কারণ এটি মিলকরণ নীতির সাথে সামঞ্জস্যপূর্ণ।"
            ),
            shortQuestions = listOf(
                "ভাতা পদ্ধতিতে পূর্বের অবলোপনকৃত দেনা পুনরায় আদায় হলে দুটি জাবেদা কী হবে?" to "১) Accounts Receivable Dr. / Allowance for Doubtful Accounts Cr. এবং ২) Cash Dr. / Accounts Receivable Cr.।"
            ),
            broadQuestions = listOf(
                "অনাদায়ী পাওনা ও সন্দেহজনক পাওনা সঞ্চিতি নির্ণয়ের পদ্ধতিসমূহ উদাহরণসহ আলোচনা করো।" to "ভাতা পদ্ধতি -> বিক্রয় ভিত্তিক বনাম প্রাপ্য ভিত্তিক শতকরা হার -> Aging of Accounts Receivable ছক।"
            )
        ),
        FullBookChapter(
            chapterNumber = 12,
            chapterCode = "৮.৩",
            titleBn = "সম্পত্তির হিসাবঃ স্থায়ী সম্পত্তির হিসাবরক্ষণ",
            titleEn = "Accounting for Plant Assets, Depreciation & Intangibles",
            learningObjectives = listOf(
                "স্থায়ী সম্পত্তির অর্জন ব্যয় নির্ণয় এবং সরলরৈখিক, ক্রমহ্রাসমান জের ও উৎপাদন একক পদ্ধতিতে অবচয় গণনা করা",
                "স্থায়ী সম্পত্তি বিক্রয়/বিনিময় ও অস্পর্শনীয় সম্পত্তির (Goodwill, Patent) অবলোপন জানা"
            ),
            coreDiscussionBn = """
                স্থায়ী সম্পত্তি (Plant Assets / PPE) দীর্ঘকাল ব্যবসায় পরিচালনার কাজে ব্যবহৃত হয়। সম্পত্তিটি ব্যবহারের উপযোগী করা পর্যন্ত সকল প্রয়োজনীয় খরচ (ক্রয়মূল্য + পরিবহন + শুল্ক + সংস্থাপন ব্যয়) এর মূল্যে (Cost) যুক্ত হয়।

                অবচয় নির্ণয়ের প্রধান পদ্ধতিসমূহ:
                ১. সরলরৈখিক পদ্ধতি (Straight-Line Method):
                   Annual Depreciation = (Cost - Salvage Value) ÷ Useful Life
                ২. ক্রমহ্রাসমান জের পদ্ধতি (Double-Declining Balance Method):
                   Rate = (100% ÷ Useful Life) × 2; Annual Dep = Book Value at Beginning × Rate (ভগ্নাংশ মূল্য বাদ না দিয়ে)।
                ৩. উৎপাদন একক পদ্ধতি (Units-of-Activity Method):
                   Dep per unit = (Cost - Salvage Value) ÷ Total Estimated Units

                স্থায়ী সম্পত্তি বিক্রয়: বিক্রয়মূল্য পুস্তক মূল্যের (Book Value = Cost - Accumulated Dep) চেয়ে বেশি হলে Gain on Disposal, কম হলে Loss on Disposal হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "Book Value (পুস্তক মূল্য)" to "স্থায়ী সম্পত্তির ক্রয়মূল্য থেকে পুঞ্জীভূত অবচয় (Accumulated Depreciation) বাদ দিয়ে প্রাপ্ত মূল্য।"
            ),
            briefQuestions = listOf(
                "কোন স্থায়ী সম্পত্তির ওপর সাধারণত অবচয় ধরা হয় না?" to "জমি বা ভূমি (Land), কারণ এর উপযোগিতা সীমাবদ্ধ নয়।"
            ),
            shortQuestions = listOf(
                "সুনাম (Goodwill) ও পেটেন্ট (Patent)-এর হিসাবরক্ষণগত পার্থক্য লেখ।" to "পেটেন্ট নির্দিষ্ট আইনগত মেয়াদে Amortize হয়; অন্যদিকে Goodwill-এর নির্দিষ্ট মেয়াদ না থাকায় প্রতি বছর Impairment পরীক্ষা করা হয়।"
            ),
            broadQuestions = listOf(
                "অবচয় ধার্যের সরলরৈখিক ও ক্রমহ্রাসমান জের পদ্ধতির তুলনামূলক গাণিতিক উদাহরণসহ ব্যাখ্যা করো।" to "অবচয়ের সংজ্ঞা -> কারণ -> দুই পদ্ধতির সূত্র -> ৫ বছরের অবচয় তালিকা তুলনা।"
            )
        ),
        FullBookChapter(
            chapterNumber = 13,
            chapterCode = "৯.১",
            titleBn = "স্বল্পমেয়াদী দায়ের হিসাবরক্ষণ",
            titleEn = "Accounting for Current Liabilities & Payroll",
            learningObjectives = listOf(
                "এক বছরের মধ্যে পরিশোধযোগ্য চলতি দায়সমূহ শনাক্ত ও লিপিবদ্ধ করা",
                "প্রদেয় নোট (Notes Payable), ভ্যাট/বিক্রয় কর, বকেয়া মজুরি ও অনুপার্জিত আয়ের হিসাব শেখা"
            ),
            coreDiscussionBn = """
                যে দায়গুলো আগামী এক বছর বা একটি স্বাভাবিক ব্যবসায়িক চক্রের (Operating Cycle) মধ্যে চলতি সম্পদ ব্যবহার করে পরিশোধ করতে হয় তাকে স্বল্পমেয়াদী বা চলতি দায় (Current Liabilities) বলে।

                প্রধান চলতি দায়সমূহ:
                • প্রদেয় হিসাব (Accounts Payable): ধারে পণ্য বা সেবা ক্রয়ের ফলে সৃষ্ট।
                • প্রদেয় নোট (Notes Payable): লিখিত অঙ্গীকারপত্রের মাধ্যমে গৃহীত ঋণ (যেমন নগদ ঋণ হলে Cash Dr. / Notes Payable Cr.; পরবর্তীতে Interest Expense Dr. / Interest Payable Cr.)।
                • বিক্রয় কর/ভ্যাট (Sales Tax / VAT Payable): ক্রেতার কাছ থেকে আদায়কৃত কর সরকারের পক্ষে দায় হিসেবে থাকে।
                • অনুপার্জিত আয় (Unearned Revenue) ও দীর্ঘমেয়াদী ঋণের চলতি কিস্তি (Current Maturities of Long-Term Debt)।
                • প্রদেয় বেতন ও মজুরি (Payroll Liabilities)।
            """.trimIndent(),
            keyTerms = listOf(
                "Working Capital (কার্যকরী মূলধন)" to "মোট চলতি সম্পদ বিয়োগ মোট চলতি দায় (Current Assets - Current Liabilities)।"
            ),
            briefQuestions = listOf(
                "সম্ভাব্য দায় (Contingent Liability) বলতে কী বোঝায়?" to "ভবিষ্যতে কোনো অনিশ্চিত ঘটনার ওপর নির্ভরশীল সম্ভাব্য দায়, যেমন চলমান মামলা।"
            ),
            shortQuestions = listOf(
                "বিক্রয় ভ্যাট (VAT) সমন্বয় কীভাবে হিসাবভুক্ত করা হয়?" to "মোট নগদ প্রাপ্তি থেকে বিক্রয় মূল্য আলাদা করে Cash Dr. / Sales Revenue Cr. / Sales Tax Payable Cr. লেখা হয়।"
            ),
            broadQuestions = listOf(
                "চলতি দায়ের প্রকারভেদ, হিসাবরক্ষণ পদ্ধতি এবং আর্থিক বিবরণীতে প্রদর্শনের নিয়ম আলোচনা করো।" to "সংজ্ঞা -> প্রদেয় নোট ও সুদ -> কর ও বেতন দায় -> অনুপার্জিত আয় -> উদ্বৃত্তপত্রে উপস্থাপন।"
            )
        ),
        FullBookChapter(
            chapterNumber = 14,
            chapterCode = "৯.২",
            titleBn = "দীর্ঘমেয়াদী দায়ের হিসাবরক্ষণ",
            titleEn = "Accounting for Long-Term Liabilities (Bonds & Mortgages)",
            learningObjectives = listOf(
                "বন্ড বা ঋণপত্র ইস্যু (সমমূল্যে, অধিহারে এবং অবহারে) সংক্রান্ত জাবেদা প্রদান করা",
                "সরলরৈখিক ও কার্যকর সুদ পদ্ধতিতে বন্ড ডিসকাউন্ট/প্রিমিয়াম অবলোপন এবং মর্টগেজ ঋণের কিস্তি বোঝা"
            ),
            coreDiscussionBn = """
                এক বছর বা একটি পরিচালন চক্রের চেয়ে বেশি সময় পর পরিশোধযোগ্য ঋণকে দীর্ঘমেয়াদী দায় (Long-Term Liabilities) বলে; যেমন—বন্ড (Bonds Payable), ডিবেঞ্চার ও বন্ধকী ঋণ (Mortgage Notes Payable)।

                ১. বন্ড ইস্যু মূল্য:
                • সমমূল্যে ইস্যু (At Par): বাজার সুদের হার = বন্ডের কুপন হার (Cash Dr. / Bonds Payable Cr.)।
                • অবহারে ইস্যু (At a Discount): বাজার হার > কুপন হার; পার্থক্য Discount on Bonds Payable ডেবিট হয়।
                • অধিহারে ইস্যু (At a Premium): বাজার হার < কুপন হার; পার্থক্য Premium on Bonds Payable ক্রেডিট হয়।

                ২. বন্ডের সুদ ও অবলোপন: Effective-Interest Method IFRS/GAAP-এর আদর্শ পদ্ধতি, যেখানে Carrying Value-এর ওপর বাজার সুদের হারে Interest Expense হিসাব করা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "Carrying Value of Bonds" to "বন্ডের অভিহিত মূল্য বিয়োগ অবলোপনযোগ্য Discount (অথবা যোগ Unamortized Premium)।"
            ),
            briefQuestions = listOf(
                "বাজার সুদের হার বন্ডের লিখিত সুদের হারের বেশি হলে বন্ড কীভাবে বিক্রয় হয়?" to "অবহারে বা বাট্টায় (At a Discount)।"
            ),
            shortQuestions = listOf(
                "বন্ধকী ঋণ (Mortgage Note) পরিশোধের প্রতিটি কিস্তিতে কোন দুটি অংশ থাকে?" to "১) অপরিশোধিত আসলের ওপর সুদ ব্যয় (Interest Expense) এবং ২) মূল ঋণের অংশ হ্রাস (Reduction of Principal)।"
            ),
            broadQuestions = listOf(
                "অবহার ও অধিহারে বন্ড ইস্যু এবং কার্যকর সুদ পদ্ধতিতে (Effective-Interest Method) অবলোপন হিসাবরক্ষণ ব্যাখ্যা করো।" to "বন্ডের ধরন -> ইস্যু জাবেদা -> Effective Interest তালিকা -> মেয়াদপূর্তিতে পরিশোধ।"
            )
        ),
        FullBookChapter(
            chapterNumber = 15,
            chapterCode = "৯.৩",
            titleBn = "মালিকানা সত্ত্বের হিসাব",
            titleEn = "Accounting for Owners' Equity (Corporations & Capital)",
            learningObjectives = listOf(
                "একক মালিকানা ও যৌথমূলধনী কোম্পানির মালিকানা সত্ত্বের কাঠামোর পার্থক্য বোঝা",
                "সাধারণ শেয়ার, অগ্রাধিকার শেয়ার, ট্রেজারি স্টক, লভ্যাংশ ও সংরক্ষিত আয়ের হিসাব শেখা"
            ),
            coreDiscussionBn = """
                ব্যবসায়ের মোট সম্পদের ওপর পাওনাদারদের দাবি বাদ দিলে মালিকদের যে নিট দাবি থাকে তাই মালিকানাস্বত্ব (Owners' / Stockholders' Equity)।

                কর্পোরেশন বা যৌথমূলধনী কোম্পানির মালিকানাস্বত্বের প্রধান দুটি উৎস:
                ১. পরিশোধিত মূলধন (Paid-in Capital):
                   • সাধারণ শেয়ার (Common Stock) ও অগ্রাধিকার শেয়ার (Preferred Stock) অভিহিত মূল্যে বা অধিহারে (Paid-in Capital in Excess of Par) ইস্যু।
                   • ট্রেজারি স্টক (Treasury Stock): কোম্পানি কর্তৃক নিজস্ব শেয়ার পুনঃক্রয় (Contra-Equity হিসাব)।
                ২. সংরক্ষিত আয় (Retained Earnings):
                   • বছর শেষে নিট মুনাফা সংরক্ষিত আয়ে যোগ হয় এবং ঘোষিত নগদ বা স্টক লভ্যাংশ (Dividends) বাদ যায়।
            """.trimIndent(),
            keyTerms = listOf(
                "Retained Earnings" to "কোম্পানির অর্জিত নিট মুনাফার যে অংশ লভ্যাংশ হিসেবে বণ্টন না করে ব্যবসায় পুনর্বিনিয়োগের জন্য রাখা হয়।"
            ),
            briefQuestions = listOf(
                "ট্রেজারি স্টক কোন ধরনের হিসাব?" to "এটি একটি বিপরীত মালিকানাস্বত্ব (Contra-Stockholders' Equity) হিসাব, যার স্বাভাবিক জের ডেবিট।"
            ),
            shortQuestions = listOf(
                "নগদ লভ্যাংশ ঘোষণার গুরুত্বপূর্ণ ৩টি তারিখ কী কী?" to "১) ঘোষণা তারিখ (Declaration Date — দায় সৃষ্টি হয়), ২) রেকর্ড তারিখ (Date of Record — কোনো জাবেদা নেই), ৩) পরিশোধ তারিখ (Payment Date)।"
            ),
            broadQuestions = listOf(
                "যৌথমূলধনী কোম্পানির মালিকানা সত্ত্বের বিবরণী ও শেয়ার ইস্যু-লভ্যাংশ সংক্রান্ত হিসাবরক্ষণ উদাহরণসহ ব্যাখ্যা করো।" to "শেয়ার ইস্যু জাবেদা -> ট্রেজারি স্টক -> লভ্যাংশ -> Stockholders' Equity Section ছক।"
            )
        ),
        FullBookChapter(
            chapterNumber = 16,
            chapterCode = "১০.১",
            titleBn = "অংশীদারিত্বের হিসাবঃ সাধারণ নীতি",
            titleEn = "Partnership Accounting: General Principles & Profit Sharing",
            learningObjectives = listOf(
                "অংশীদারি ব্যবসায়ের বৈশিষ্ট্য ও অংশীদারি চুক্তিপত্রের (Partnership Deed) মূল ধারা জানা",
                "মূলধন স্থিতিশীল ও পরিবর্তনশীল পদ্ধতিতে লাভ-ক্ষতি বণ্টন হিসাব প্রস্তুত করা"
            ),
            coreDiscussionBn = """
                ১৯৩২ সালের অংশীদারি আইন অনুযায়ী, দুই বা ততোধিক ব্যক্তি চুক্তিবদ্ধ হয়ে মুনাফা অর্জনের উদ্দেশ্যে যে ব্যবসায় পরিচালনা করে তাকে অংশীদারি ব্যবসায় বলে।

                ১. চুক্তিপত্রের অবর্তমানে প্রযোজ্য নিয়মাবলি:
                • লাভ-ক্ষতি সমান অনুপাতে (Equally) বণ্টিত হবে।
                • মূলধন ও উত্তোলনের ওপর কোনো সুদ প্রদেয় বা আদায়যোগ্য হবে না।
                • কোনো অংশীদার কারবারে ঋণ দিলে বার্ষিক ৬% হারে সুদ পাবে।
                • কোনো অংশীদার অতিরিক্ত কাজের জন্য বেতন বা কমিশন পাবে না।

                ২. মূলধন হিসাব সংরক্ষণের পদ্ধতি:
                • স্থির মূলধন পদ্ধতি (Fixed Capital): Partners' Capital Account ও Partners' Current Account খোলা হয়।
                • পরিবর্তনশীল মূলধন পদ্ধতি (Fluctuating Capital): মূলধন, লাভ, সুদ ও উত্তোলন একটিমাত্র মূলধন হিসাবেই সমন্বয় করা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "লাভ-ক্ষতি বণ্টন হিসাব" to "নিট মুনাফার সাথে উত্তোলনের সুদ যোগ করে মূলধনের সুদ ও বেতন বাদ দিয়ে অবশিষ্ট মুনাফা অংশীদারদের মধ্যে ভাগ করার হিসাব।"
            ),
            briefQuestions = listOf(
                "চুক্তির অবর্তমানে অংশীদারের প্রদত্ত ঋণের ওপর শতকরা কত হারে সুদ দিতে হয়?" to "বার্ষিক ৬% হারে।"
            ),
            shortQuestions = listOf(
                "স্থির ও পরিবর্তনশীল মূলধন পদ্ধতির মূল পার্থক্য লেখ।" to "স্থির পদ্ধতিতে চলতি হিসাব খোলায় মূলধন জের অপরিবর্তিত থাকে; পরিবর্তনশীল পদ্ধতিতে সব সমন্বয় মূলধন হিসেবেই হওয়ায় প্রতি বছর জের পরিবর্তিত হয়।"
            ),
            broadQuestions = listOf(
                "অংশীদারি চুক্তিপত্রের বিষয়বস্তু এবং লাভ-ক্ষতি বণ্টন বিবরণী প্রস্তুতের নিয়ম উদাহরণসহ আলোচনা করো।" to "১৯৩২ সালের আইন -> চুক্তির অভাবজনিত নিয়ম -> মূলধনের ও উত্তোলনের সুদ নির্ণয় -> Profit & Loss Appropriation ছক।"
            )
        ),
        FullBookChapter(
            chapterNumber = 17,
            chapterCode = "১০.২",
            titleBn = "অংশীদারিত্বের হিসাবঃ পুনর্গঠন ও অবসায়ন",
            titleEn = "Partnership Admission, Retirement & Liquidation",
            learningObjectives = listOf(
                "নতুন অংশীদারের আগমন ও বিদায়ে সুনাম (Goodwill) ও বোনাস পদ্ধতির হিসাব করা",
                "অংশীদারি কারবারের অবসায়ন (Liquidation) বিবরণী ও নগদ বণ্টন প্রস্তুত করা"
            ),
            coreDiscussionBn = """
                নতুন অংশীদার গ্রহণ, বর্তমান অংশীদারের অবসর বা মৃত্যু হলে অংশীদারি চুক্তির পুনর্গঠন হয় এবং পুনর্মূল্যায়ন (Revaluation) ও ত্যাগ/লাভ অনুপাত (Sacrificing / Gaining Ratio) নির্ণয় করতে হয়।

                ১. নতুন অংশীদারের আগমন (Admission):
                • বোনাস পদ্ধতি: নতুন অংশীদারের প্রদত্ত অতিরিক্ত অর্থ পুরাতন অংশীদারদের মূলধনে পুরাতন অনুপাতে যোগ হয় (Bonus to Old Partners)।
                • ত্যাগ অনুপাত (Sacrificing Ratio) = Old Ratio - New Ratio।

                ২. কারবারের অবসায়ন (Liquidation):
                সকল অ-নগদ সম্পদ বিক্রয় করে (Realization Gain/Loss মূলধনে স্থানান্তর) প্রথমে বাইরের পাওনাদারদের ঋণ পরিশোধ, পরে অংশীদারের ঋণ এবং শেষে অংশীদারদের চূড়ান্ত মূলধন প্রাপ্য পরিশোধ করা হয়। কোনো অংশীদারের মূলধন ঘাটতি (Capital Deficiency) হলে গার্নার বনাম মারে (Garner vs. Murray) বা চুক্তি অনুযায়ী সমন্বয় করা হয়।
            """.trimIndent(),
            keyTerms = listOf(
                "Sacrificing Ratio" to "নতুন অংশীদারকে লাভের অংশ ছেড়ে দেওয়ার কারণে পুরাতন অংশীদারদের লাভের অংশ যে অনুপাতে হ্রাস পায়।"
            ),
            briefQuestions = listOf(
                "অংশীদারি কারবার অবসায়নে প্রথমে কাদের দাবি পরিশোধ করা হয়?" to "বহির্দায় বা পাওনাদারদের (Outside Creditors) দাবি।"
            ),
            shortQuestions = listOf(
                "অংশীদারি কারবার অবসায়নে পুঁজি ঘাটতি কীভাবে সমন্বয় করা হয়?" to "অসমর্থ বা দেউলিয়া অংশীদারের মূলধন ঘাটতি বাকি সচ্ছল অংশীদারদের মধ্যে তাদের বর্তমান লাভ-ক্ষতি অনুপাত বা মূলধন অনুপাতে বণ্টন করা হয়।"
            ),
            broadQuestions = listOf(
                "নতুন অংশীদারের আগমন ও কারবার অবসায়নের ধাপসমূহ জাবেদাসহ ব্যাখ্যা করো।" to "পুনর্মূল্যায়ন হিসাব -> বোনাস/সুনাম সমন্বয় -> সম্পদ বিক্রি -> দায় ও চূড়ান্ত মূলধন পরিশোধ তালিকা।"
            )
        )
    )

    val introductionToBusinessBook: List<FullBookChapter> = listOf(
        FullBookChapter(
            chapterNumber = 1, chapterCode = "১",
            titleBn = "ব্যবসায়ের মৌলিক ধারণা ও পরিবেশ",
            titleEn = "Fundamentals of Business & Business Environment",
            learningObjectives = listOf("ব্যবসায়, শিল্প, বাণিজ্য ও প্রত্যক্ষ সেবার সংজ্ঞা ও শাখা ব্যাখ্যা করা", "অভ্যন্তরীণ ও বাহ্যিক ব্যবসায়িক পরিবেশের উপাদান বিশ্লেষণ করা"),
            coreDiscussionBn = """
                মুনাফা অর্জনের উদ্দেশ্যে বৈধ সকল অর্থনৈতিক কর্মকাণ্ডকে ব্যবসায় (Business) বলে। ব্যবসায় = শিল্প (উৎপাদন) + বাণিজ্য (বণ্টন ও সহায়ক সেবা) + প্রত্যক্ষ সেবা।
                ব্যবসায়িক পরিবেশের মধ্যে অর্থনৈতিক, রাজনৈতিক, আইনগত, সামাজিক-সাংস্কৃতিক ও প্রযুক্তিগত উপাদান অন্তর্ভুক্ত, যা ব্যবসায়ের সাফল্য ও কৌশল নির্ধারণ করে।
            """.trimIndent(),
            keyTerms = listOf("বাণিজ্য (Commerce)" to "পণ্য ও সেবা উৎপাদকের কাছ থেকে ভোক্তার হাতে পৌঁছানোর বণ্টন ও সহায়ক কার্যাবলি।"),
            briefQuestions = listOf("ব্যবসায়ের প্রধান উদ্দেশ্য কী?" to "বৈধ উপায়ে মুনাফা অর্জন ও জনকল্যাণ।"),
            shortQuestions = listOf("শিল্প ও বাণিজ্যের ৪টি পার্থক্য লেখ।" to "রূপগত উপযোগ বনাম স্থানগত/সময়গত উপযোগ সৃষ্টি; স্থান, পুঁজি ও ঝুঁকির মাত্রা।"),
            broadQuestions = listOf("বাংলাদেশের ব্যবসায়িক পরিবেশের প্রধান উপাদানসমূহ আলোচনা করো।" to "অর্থনৈতিক, রাজনৈতিক, আইনগত, প্রযুক্তিগত ও অবকাঠামোগত দিক বিশ্লেষণ।")
        ),
        FullBookChapter(
            chapterNumber = 2, chapterCode = "২",
            titleBn = "একমালিকানা ও অংশীদারি ব্যবসায়",
            titleEn = "Sole Proprietorship & Partnership Business",
            learningObjectives = listOf("একমালিকানা ব্যবসায়ের গঠন, সুবিধা ও অসীম দায় বোঝা", "১৯৩২ সালের আইনে অংশীদারি ব্যবসায়ের নিবন্ধন ও প্রকারভেদ জানা"),
            coreDiscussionBn = """
                একমালিকানা ব্যবসায় বিশ্বের প্রাচীনতম ও সহজতম সংগঠন, যেখানে একজন ব্যক্তি নিজ পুঁজি ও ঝুঁকিতে প্রতিষ্ঠান পরিচালনা করে সম্পূর্ণ লাভ-ক্ষতি ভোগ করেন।
                অংশীদারি ব্যবসায় (Partnership Act, 1932) সাধারণ ক্ষেত্রে ২-২০ জন (ব্যাংকিংয়ে সর্বোচ্চ ১০ জন) সদস্য চুক্তিবদ্ধ হয়ে পরিচালনা করেন। অংশীদারি চুক্তিপত্র নিবন্ধন বাধ্যতামূলক না হলেও আইনগত নিরাপত্তার জন্য নিবন্ধন অত্যন্ত উপকারী।
            """.trimIndent(),
            keyTerms = listOf("অসীম দায় (Unlimited Liability)" to "কারবারের সম্পদ দিয়ে দায় মেটানো না গেলে মালিকের ব্যক্তিগত সম্পদ থেকে দায় পরিশোধের বাধ্যবাধকতা।"),
            briefQuestions = listOf("সাধারণ অংশীদারি ব্যবসায়ে সর্বোচ্চ সদস্য সংখ্যা কত?" to "২০ জন (ব্যাংকিং ব্যবসায় ১০ জন)।"),
            shortQuestions = listOf("অংশীদারি ব্যবসায়ের অনিবন্ধনের ফলাফল কী?" to "অনিবন্ধিত ফার্ম তৃতীয় পক্ষ বা অংশীদারদের বিরুদ্ধে আদালতে ১০০ টাকার বেশি দাবি নিয়ে মামলা করতে পারে না।"),
            broadQuestions = listOf("বৃহদায়তন ব্যবসায়ের যুগেও একমালিকানা ব্যবসায় কেন টিকে আছে তা আলোচনা করো।" to "সহজ গঠন, দ্রুত সিদ্ধান্ত, গোপনীয়তা, ব্যক্তিগত তত্ত্বাবধান ও স্থানীয় চাহিদা।")
        ),
        FullBookChapter(
            chapterNumber = 3, chapterCode = "৩",
            titleBn = "যৌথমূলধনী কোম্পানি সংগঠন",
            titleEn = "Joint Stock Company",
            learningObjectives = listOf("প্রাইভেট ও পাবলিক লিমিটেড কোম্পানির পার্থক্য নির্ণয় করা", "স্মারকলিপি ও পরিমেল নিয়মাবলির বিষয়বস্তু ব্যাখ্যা করা"),
            coreDiscussionBn = """
                ১৯৯৪ সালের কোম্পানি আইন অনুযায়ী গঠিত কৃত্রিম ব্যক্তিসত্তাবিশিষ্ট (Artificial Legal Person), চিরন্তন অস্তিত্ব ও সীমিত দায়সম্পন্ন ব্যবসায় সংগঠনই যৌথমূলধনী কোম্পানি।
                • প্রাইভেট লিমিটেড: সদস্য ২-৫০ জন; শেয়ার হস্তান্তর সীমাবদ্ধ; সর্বসাধারণের কাছে শেয়ার বিক্রি নিষিদ্ধ।
                • পাবলিক লিমিটেড: ন্যূনতম ৭ জন থেকে সর্বোচ্চ শেয়ার সংখ্যা দ্বারা সীমাবদ্ধ; শেয়ার বাজারে তালিকাভুক্ত হয়ে মূলধন সংগ্রহ করতে পারে।
                কোম্পানির দুটি মৌলিক দলিল: স্মারকলিপি (Memorandum — মূল সনদ) এবং পরিমেল নিয়মাবলি (Articles — অভ্যন্তরীণ পরিচালনা বিধি)।
            """.trimIndent(),
            keyTerms = listOf("কৃত্রিম ব্যক্তিসত্তা" to "আইনের চোখে কোম্পানি মালিকদের থেকে স্বতন্ত্র সত্তা হিসেবে নিজ নামে চুক্তি ও মামলা করতে পারে।"),
            briefQuestions = listOf("কোম্পানির মূল সনদ বা সংবিধান কোনটি?" to "স্মারকলিপি বা সংঘস্মারক (Memorandum of Association)।"),
            shortQuestions = listOf("প্রাইভেট ও পাবলিক লিমিটেড কোম্পানির ৫টি পার্থক্য লেখ।" to "সদস্য সংখ্যা, পরিচালক সংখ্যা, শেয়ার হস্তান্তর, বিবরণপত্র ও কার্যারম্ভের অনুমতিপত্র।"),
            broadQuestions = listOf("পাবলিক লিমিটেড কোম্পানির গঠন প্রক্রিয়ার ধাপসমূহ বর্ণনা করো।" to "উদ্যোগ গ্রহণ -> দলিলপত্র প্রস্তুত -> নিবন্ধনপত্র সংগ্রহ -> মূলধন সংগ্রহ ও বিবরণপত্র -> কার্যারম্ভের অনুমতিপত্র।")
        ),
        FullBookChapter(
            chapterNumber = 4, chapterCode = "৪",
            titleBn = "সমবায় সমিতি ও রাষ্ট্রীয় ব্যবসায়",
            titleEn = "Co-operative Societies & State Enterprises",
            learningObjectives = listOf("সমবায়ের নীতিমালা ('সকলের তরে সকলে আমরা') ও সমবায় আইন ২০০১ জানা", "বাংলাদেশের রাষ্ট্রীয় সংস্থা (WASA, PDB, Biman, BRTC)-এর গুরুত্ব ব্যাখ্যা করা"),
            coreDiscussionBn = """
                সমাজ ও অর্থনীতির নিম্ন ও মধ্যবিত্ত শ্রেণির মানুষ নিজেদের অর্থনৈতিক কল্যাণের লক্ষ্যে স্বেচ্ছায় মিলিত হয়ে গণতান্ত্রিক উপায়ে ('এক ব্যক্তি এক ভোট') সমবায় সমিতি গড়ে তোলে। ন্যূনতম ২০ জন সদস্য নিয়ে গঠিত হয়।
                অন্যদিকে জনকল্যাণ, মৌলিক অবকাঠামো, একচেটিয়া নিয়ন্ত্রণ এবং জাতীয় নিরাপত্তার স্বার্থে রাষ্ট্রের মালিকানা ও পরিচালনায় গড়ে ওঠে রাষ্ট্রীয় ব্যবসায় (State Enterprises)।
            """.trimIndent(),
            keyTerms = listOf("স্বেচ্ছামূলক ও গণতান্ত্রিক সংগঠন" to "শেয়ার যতই থাকুক না কেন, প্রতিটি সদস্যের সমান ভোটাধিকার ('One Member, One Vote')।"),
            briefQuestions = listOf("সমবায় সমিতির মূলনীতি কী?" to "'একতাই বল' বা 'সকলের তরে সকলে আমরা'।"),
            shortQuestions = listOf("বাংলাদেশের অর্থনীতিতে রাষ্ট্রীয় ব্যবসায়ের গুরুত্ব লিখ।" to "জনসেবা নিশ্চিত করা, ভারী শিল্প গঠন, কর্মসংস্থান সৃষ্টি ও সুষম উন্নয়ন।"),
            broadQuestions = listOf("বাংলাদেশে সমবায় সমিতির সমস্যা ও সাফল্যের উপায়সমূহ বিশ্লেষণ করো।" to "পুঁজির অভাব, দক্ষ ব্যবস্থাপনার অভাব, সরকারি সহায়তা ও সদস্য প্রশিক্ষণ।")
        ),
        FullBookChapter(
            chapterNumber = 5, chapterCode = "৫",
            titleBn = "ব্যবসায় সহায়ক প্রতিষ্ঠানসমূহ",
            titleEn = "Business Support Institutions (FBCCI, EPZ, SME, BIDA)",
            learningObjectives = listOf("BIDA, BEPZA, BSCIC, SME Foundation ও FBCCI-এর কার্যাবলি জানা", "বাংলাদেশের বৈদেশিক বাণিজ্য ও রপ্তানি প্রক্রিয়াকরণ অঞ্চলের ভূমিকা বোঝা"),
            coreDiscussionBn = """
                আধুনিক ব্যবসায়ের প্রসারে সরকারি ও বেসরকারি সহায়ক প্রতিষ্ঠান অত্যন্ত গুরুত্বপূর্ণ ভূমিকা পালন করে। বিডা (BIDA) দেশি-বিদেশি বিনিয়োগ নিবন্ধন ও অনুমোদন সহজতর করে; বিসিক (BSCIC) ক্ষুদ্র ও কুটির শিল্পের উন্নয়নে প্লট ও ঋণ সহায়তা দেয়; বেপজা (BEPZA) রপ্তানি বাড়াতে ইপিজেড পরিচালনা করে এবং এফবিসিসিআই (FBCCI) ব্যবসায়ীদের শীর্ষ সংগঠন হিসেবে নীতিনির্ধারণে পরামর্শ দেয়।
            """.trimIndent(),
            keyTerms = listOf("BEPZA" to "Bangladesh Export Processing Zones Authority — দেশের রপ্তানি প্রক্রিয়াকরণ অঞ্চল নিয়ন্ত্রণকারী সংস্থা।"),
            briefQuestions = listOf("বাংলাদেশের ব্যবসায়ী ও শিল্পপতিদের শীর্ষ সংগঠনের নাম কী?" to "FBCCI (Federation of Bangladesh Chambers of Commerce and Industry)।"),
            shortQuestions = listOf("ক্ষুদ্র ব্যবসায় উন্নয়নে বিসিক (BSCIC)-এর অবদান উল্লেখ করো।" to "শিল্পনগরী স্থাপন, ঋণ সহায়তা, কারিগরি প্রশিক্ষণ ও বিপণন সহায়তা প্রদান।"),
            broadQuestions = listOf("বাংলাদেশের শিল্প ও বাণিজ্য বিকাশে সহায়ক প্রতিষ্ঠানগুলোর ভূমিকা মূল্যায়ন করো।" to "তথ্য সহায়তা, পুঁজি, অবকাঠামো (EPZ/Economic Zones), ও রপ্তানি উৎসাহ প্রদান।")
        ),
        FullBookChapter(
            chapterNumber = 6, chapterCode = "৬",
            titleBn = "ভোক্তা অধিকার, প্রমিতকরণ ও CSR",
            titleEn = "Consumer Protection, Standardization (BSTI) & CSR",
            learningObjectives = listOf("ভোক্তা অধিকার সংরক্ষণ আইন ২০০৯ এবং বিএসটিআই-এর ভূমিকা জানা", "কর্পোরেট সামাজিক দায়বদ্ধতা (CSR) ও ব্যবসায়িক নৈতিকতা অনুধাবন করা"),
            coreDiscussionBn = """
                ভেজাল রোধ, সঠিক ওজন নিশ্চিতকরণ এবং মানসম্মত পণ্য সরবরাহে বিএসটিআই (BSTI) পণ্যের মান নির্ধারণ (Standardization) ও সনদ প্রদান করে। ভোক্তা অধিকার সংরক্ষণ অধিদপ্তর পণ্যের মূল্য তালিকা প্রদর্শন ও প্রতারণার বিরুদ্ধে আইনি ব্যবস্থা নেয়। পাশাপাশি আধুনিক প্রতিষ্ঠানগুলো মুনাফার পাশাপাশি পরিবেশ রক্ষা ও সমাজকল্যাণে কর্পোরেট সামাজিক দায়বদ্ধতা (CSR) পালন করে।
            """.trimIndent(),
            keyTerms = listOf("CSR" to "Corporate Social Responsibility — সমাজ, কর্মী, ভোক্তা ও পরিবেশের প্রতি প্রতিষ্ঠানের নৈতিক ও স্বেচ্ছামূলক দায়িত্ব।"),
            briefQuestions = listOf("BSTI-এর পূর্ণরূপ কী?" to "Bangladesh Standards and Testing Institution।"),
            shortQuestions = listOf("ব্যবসায়িক নৈতিকতা কেন গুরুত্বপূর্ণ?" to "ক্রেতা-বিক্রেতার আস্থা সৃষ্টি, দীর্ঘমেয়াদী সুনাম রক্ষা ও আইনি জটিলতা এড়ানোর জন্য।"),
            broadQuestions = listOf("ব্যবসায়ের সামাজিক দায়বদ্ধতা (CSR) বলতে কী বোঝো? বিভিন্ন পক্ষের প্রতি ব্যবসায়ের দায়িত্ব আলোচনা করো।" to "ক্রেতা, কর্মচারী, বিনিয়োগকারী, সরকার ও পরিবেশের প্রতি দায়িত্ব।")
        )
    )

    val principlesOfManagementBook: List<FullBookChapter> = listOf(
        FullBookChapter(
            chapterNumber = 1, chapterCode = "১",
            titleBn = "ব্যবস্থাপনা পরিচিতি ও নীতিমালা",
            titleEn = "Introduction to Management & Principles",
            learningObjectives = listOf("ব্যবস্থাপনার সংজ্ঞা, কার্যবলি ও দক্ষ ব্যবস্থাপকের গুণাবলি জানা", "ব্যবস্থাপনার স্তর ও হেনরি ফেয়লের ভূমিকা অনুধাবন করা"),
            coreDiscussionBn = """
                উদ্দেশ্য অর্জনের লক্ষ্যে প্রতিষ্ঠানের মানবীয় ও বস্তুগত সম্পদ (6M: Men, Machine, Material, Money, Method, Market) পরিকল্পনা, সংগঠন, কর্মীসংস্থান, নির্দেশনা, প্রেষণা ও নিয়ন্ত্রণের ধারাবাহিক প্রক্রিয়াই ব্যবস্থাপনা। এর ৩টি স্তর রয়েছে—শীর্ষ, মধ্য ও নিম্নস্তরীয় ব্যবস্থাপনা।
            """.trimIndent(),
            keyTerms = listOf("6M" to "ব্যবস্থাপনার ছয়টি মৌলিক উপাদান: মানবসম্পদ, যন্ত্রপাতি, কাঁচামাল, অর্থ, পদ্ধতি ও বাজার।"),
            briefQuestions = listOf("আধুনিক ব্যবস্থাপনার জনক কে?" to "হেনরি ফেয়ল (Henri Fayol)।"),
            shortQuestions = listOf("ব্যবস্থাপনা কি বিজ্ঞান নাকি কলা?" to "ব্যবস্থাপনা একাধারে বিজ্ঞান ও কলা; কারণ এতে সর্বজনীন নীতি যেমন আছে, তেমনি বাস্তব প্রয়োগের ব্যক্তিগত দক্ষতাও লাগে।"),
            broadQuestions = listOf("ব্যবস্থাপনার কার্যাবলি বা প্রক্রিয়ার ধারাবাহিক ধাপসমূহ আলোচনা করো।" to "পরিকল্পনা -> সংগঠন -> কর্মীসংস্থান -> নির্দেশনা -> প্রেষণা -> সমন্বয় -> নিয়ন্ত্রণ।")
        ),
        FullBookChapter(
            chapterNumber = 2, chapterCode = "২",
            titleBn = "ব্যবস্থাপনা চিন্তার ক্রমবিকাশ",
            titleEn = "Evolution of Management Thought",
            learningObjectives = listOf("এফ. ডব্লিউ. টেলরের বৈজ্ঞানিক ব্যবস্থাপনা ও হেনরি ফেয়লের ১৪টি নীতি বোঝা", "এলটন মেয়োর হথর্ন পরীক্ষা ও আধুনিক সিস্টেম ও কন্টিনজেন্সি দৃষ্টিভঙ্গি ব্যাখ্যা করা"),
            coreDiscussionBn = """
                বৈজ্ঞানিক ব্যবস্থাপনার জনক এফ. ডব্লিউ. টেলর সময় ও গতি নিরীক্ষার (Time & Motion Study) মাধ্যমে উৎপাদনশীলতা বৃদ্ধির তত্ত্ব দেন। হেনরি ফেয়ল ব্যবস্থাপনার ১৪টি সর্বজনীন নীতি (শ্রমবিভাগ, আদেশের ঐক্য, নির্দেশনার ঐক্য, শৃঙ্খলা, ন্যায়পরায়ণতা ইত্যাদি) প্রবর্তন করেন। পরবর্তীতে এলটন মেয়ো মানবিক সম্পর্ক তত্ত্ব ও ম্যাক্স ওয়েবার আমলাতান্ত্রিক ব্যবস্থাপনার উন্নয়ন ঘটান।
            """.trimIndent(),
            keyTerms = listOf("আদেশের ঐক্য (Unity of Command)" to "একজন কর্মী কেবল একজন ঊর্ধ্বতন কর্মকর্তার নিকট থেকেই আদেশ পাবে।"),
            briefQuestions = listOf("হেনরি ফেয়ল প্রদত্ত ব্যবস্থাপনার নীতি কয়টি?" to "১৪টি নীতি।"),
            shortQuestions = listOf("আদেশের ঐক্য ও নির্দেশনার ঐক্যের মধ্যে পার্থক্য কী?" to "আদেশের ঐক্য ব্যক্তি কর্মীর জবাবদিহিতা নিশ্চিত করে; নির্দেশনার ঐক্য অভিন্ন উদ্দেশ্যের জন্য একটি পরিকল্পনা ও একজন প্রধান বোঝায়।"),
            broadQuestions = listOf("বৈজ্ঞানিক ব্যবস্থাপনা ও প্রশাসনিক ব্যবস্থাপনা তত্ত্বের তুলনামূলক আলোচনা করো।" to "টেলর (কর্মী পর্যায়) বনাম ফেয়ল (শীর্ষ প্রশাসন) -> মূলনীতি -> আধুনিক প্রয়োগ।")
        ),
        FullBookChapter(
            chapterNumber = 3, chapterCode = "৩",
            titleBn = "পরিকল্পনা ও সিদ্ধান্ত গ্রহণ",
            titleEn = "Planning & Decision Making",
            learningObjectives = listOf("ভবিষ্যৎ কর্মপন্থা নির্ধারণ হিসেবে পরিকল্পনার ধাপ ও MBO ব্যাখ্যা করা", "সিদ্ধান্ত গ্রহণের যৌক্তিক প্রক্রিয়া ও প্রতিবন্ধকতা বিশ্লেষণ করা"),
            coreDiscussionBn = """
                'ভবিষ্যতে কী করতে হবে, কখন, কীভাবে এবং কার দ্বারা করা হবে তার অগ্রিম নির্ধারণই পরিকল্পনা।' (Planning)। উত্তম পরিকল্পনার ভিত্তি হলো লক্ষ্য, কৌশল, নীতি, প্রক্রিয়া ও বাজেট। পিটার এফ. ড্রাকারের MBO (Management by Objectives) হলো ঊর্ধ্বতন ও অধস্তনের যৌথ লক্ষ্য নির্ধারণ প্রক্রিয়া। সিদ্ধান্ত গ্রহণ হলো একাধিক বিকল্পের মধ্য থেকে সর্বোত্তম বিকল্প বেছে নেওয়া।
            """.trimIndent(),
            keyTerms = listOf("MBO" to "Management by Objectives — লক্ষ্য ভিত্তিক ব্যবস্থাপনা।"),
            briefQuestions = listOf("ব্যবস্থাপনার প্রথম ও প্রাথমিক কাজ কী?" to "পরিকল্পনা প্রণয়ন।"),
            shortQuestions = listOf("পরিকল্পনা ও পূর্বাভাসের মধ্যে পার্থক্য লেখ।" to "পূর্বাভাস ভবিষ্যতের অনুমান, আর পরিকল্পনা হলো সেই অনুমানের ভিত্তিতে গৃহীত সুনির্দিষ্ট কর্মপন্থা।"),
            broadQuestions = listOf("উত্তম পরিকল্পনার বৈশিষ্ট্য ও পরিকল্পনা প্রণয়নের ধাপসমূহ আলোচনা করো।" to "লক্ষ্য নির্ধারণ -> তথ্য সংগ্রহ -> বিকল্প উদ্ভাবন ও মূল্যায়ন -> শ্রেষ্ঠ বিকল্প নির্বাচন -> অনুগামী পরিকল্পনা।")
        ),
        FullBookChapter(
            chapterNumber = 4, chapterCode = "৪",
            titleBn = "সংগঠন ও কর্তৃত্ব অর্পণ",
            titleEn = "Organizing, Departmentation & Delegation",
            learningObjectives = listOf("সংগঠন কাঠামো (সরলরৈখিক, কার্যভিত্তিক, ম্যাট্রিক্স) ও বিভাগীকরণ বোঝা", "কর্তৃত্ব অর্পণ (Delegation), কেন্দ্রীকরণ ও বিকেন্দ্রীকরণ বিশ্লেষণ করা"),
            coreDiscussionBn = """
                কাজের বিভাজন, দায়িত্ব ও ক্ষমতা বণ্টন এবং বিভিন্ন বিভাগের মধ্যে সমন্বয় স্থাপনের প্রক্রিয়াই সংগঠন (Organizing)।
                • কর্তৃত্ব অর্পণ: ঊর্ধ্বতন কর্তৃক অধস্তনকে দায়িত্ব ও সিদ্ধান্ত গ্রহণের ক্ষমতা হস্তান্তর। মনে রাখতে হবে: কর্তৃত্ব হস্তান্তরযোগ্য হলেও চূড়ান্ত জবাবদিহিতা (Accountability) হস্তান্তরযোগ্য নয়।
                • নিয়ন্ত্রণের পরিধি (Span of Control): একজন ব্যবস্থাপক দক্ষতার সাথে কতজন কর্মীকে তত্ত্বাবধান করতে পারেন তা নির্ভর করে কাজের জটিলতা ও কর্মীর দক্ষতার ওপর।
            """.trimIndent(),
            keyTerms = listOf("জবাবদিহিতা (Accountability)" to "অর্পিত দায়িত্ব সম্পাদনের বিষয়ে ঊর্ধ্বতনের কাছে উত্তরদায়িতা, যা কখনোই এড়ানো যায় না।"),
            briefQuestions = listOf("ব্যবস্থাপনার যে বিষয়টি কখনো হস্তান্তর করা যায় না তা কী?" to "জবাবদিহিতা (Accountability)।"),
            shortQuestions = listOf("বিকেন্দ্রীকরণের সুবিধা কী কী?" to "দ্রুত সিদ্ধান্ত, শীর্ষ নির্বাহীর কাজের চাপ হ্রাস, মধ্যম নির্বাহীর দক্ষতা বৃদ্ধি ও কর্মী সন্তুষ্টি।"),
            broadQuestions = listOf("সংগঠন কাঠামোর প্রকারভেদ এবং কর্তৃত্ব অর্পণের নীতিমালা আলোচনা করো।" to "Line, Functional, Line & Staff, Matrix -> কর্তৃত্ব ও দায়িত্বের সমতা।")
        ),
        FullBookChapter(
            chapterNumber = 5, chapterCode = "৫",
            titleBn = "কর্মীসংস্থান ও মানবসম্পদ উন্নয়ন",
            titleEn = "Staffing & Human Resource Development",
            learningObjectives = listOf("কর্মী সংগ্রহ (Recruitment) ও কর্মী নির্বাচন (Selection) প্রক্রিয়ার পার্থক্য শেখা", "কর্মী প্রশিক্ষণ পদ্ধতি ও কর্মদক্ষতা মূল্যায়ন বোঝা"),
            coreDiscussionBn = """
                সঠিক পদে সঠিক যোগ্যতাসম্পন্ন কর্মী নিয়োগ, উন্নয়ন ও সংরক্ষণ করাই কর্মীসংস্থান (Staffing)।
                • কর্মী সংগ্রহ (ইতিবাচক প্রক্রিয়া): সম্ভাব্য প্রার্থীদের আবেদনে উৎসাহিত করা (অভ্যন্তরীণ ও বাহ্যিক উৎস)।
                • কর্মী নির্বাচন (নেতিবাচক প্রক্রিয়া): আবেদনকারীদের মধ্য থেকে পরীক্ষা ও সাক্ষাৎকারের মাধ্যমে যোগ্য প্রার্থী বাছাই করে অযোগ্যদের বাদ দেওয়া।
                • প্রশিক্ষণ: কাজের ভেতর দিয়ে (On-the-job) ও কাজের বাইরে (Off-the-job) কর্মীর দক্ষতা বৃদ্ধি।
            """.trimIndent(),
            keyTerms = listOf("Orientation (পরিচিতিকরণ)" to "নবনিযুক্ত কর্মীকে প্রতিষ্ঠানের সংস্কৃতি, নিয়ম ও সহকর্মীদের সাথে আনুষ্ঠানিকভাবে পরিচয় করিয়ে দেওয়া।"),
            briefQuestions = listOf("কর্মী সংগ্রহ ও নির্বাচনের মধ্যে কোনটি ইতিবাচক প্রক্রিয়া?" to "কর্মী সংগ্রহ (Recruitment)।"),
            shortQuestions = listOf("বাহ্যিক উৎস থেকে কর্মী সংগ্রহের সুবিধা ও অসুবিধা লেখ।" to "নতুন মেধা ও সৃজনশীলতা আসে, কিন্তু খরচ ও প্রশিক্ষণের সময় বেশি লাগে।"),
            broadQuestions = listOf("কর্মী নির্বাচনের ধাপসমূহ ও আধুনিক প্রশিক্ষণ পদ্ধতির গুরুত্ব ব্যাখ্যা করো।" to "আবেদন যাচাই -> লিখিত পরীক্ষা -> মৌখিক পরীক্ষা -> স্বাস্থ্য পরীক্ষা -> নিয়োগপত্র।")
        ),
        FullBookChapter(
            chapterNumber = 6, chapterCode = "৬",
            titleBn = "নির্দেশনা ও প্রেষণা",
            titleEn = "Directing & Motivation Theories",
            learningObjectives = listOf("আব্রাহাম মাসলোর চাহিদা সোপান তত্ত্ব ও হার্জবার্গের দ্বি-উপাদান তত্ত্ব বিশ্লেষণ করা", "ম্যাকগ্রেগরের X এবং Y তত্ত্ব ও প্রেষণার কৌশল ব্যাখ্যা করা"),
            coreDiscussionBn = """
                প্রতিষ্ঠানের কর্মীদের স্বেচ্ছায় ও উৎসাহের সাথে সর্বোচ্চ শ্রম দেওয়ার জন্য অনুপ্রাণিত করার প্রক্রিয়াই প্রেষণা (Motivation)।
                • মাসলোর চাহিদা সোপান তত্ত্ব: শারীরিক চাহিদা -> নিরাপত্তা -> সামাজিক -> আত্মতৃপ্তি/সম্মান -> আত্ম-বিকাশ (Self-Actualization)।
                • হার্জবার্গের দ্বি-উপাদান তত্ত্ব: স্বাস্থ্যগত উপাদান (Hygiene Factors) অসন্তুষ্টি দূর করে, আর প্রেষণামূলক উপাদান (Motivators — স্বীকৃতি, পদোন্নতি) প্রকৃত সন্তুষ্টি জোগায়।
                • ম্যাকগ্রেগর: X তত্ত্ব কর্মীদের অলস ধরে নেয়, আর Y তত্ত্ব কর্মীদের দায়িত্বশীল ও সৃজনশীল মনে করে।
            """.trimIndent(),
            keyTerms = listOf("আর্থিক বনাম অনার্থিক প্রেষণা" to "বেতন-বোনাস আর্থিক এবং প্রশংসা, সম্মানজনক আচরণ ও চাকরির নিরাপত্তা অনার্থিক প্রেষণা।"),
            briefQuestions = listOf("মাসলোর চাহিদা সোপানের সর্বোচ্চ স্তর কোনটি?" to "আত্ম-বিকাশের চাহিদা (Self-Actualization Needs)।"),
            shortQuestions = listOf("X তত্ত্ব এবং Y তত্ত্বের মূল অনুমানের পার্থক্য কী?" to "X তত্ত্বে কর্মী কাজ এড়িয়ে চলতে চায় ও নিয়ন্ত্রণ চায়; Y তত্ত্বে কর্মী স্বতঃস্ফূর্ত ও সৃজনশীল।"),
            broadQuestions = listOf("মাসলোর চাহিদা সোপান তত্ত্ব ও হার্জবার্গের দ্বি-উপাদান তত্ত্বের তুলনামূলক পর্যালোচনা করো।" to "৫ স্তরের পিরামিড বনাম দুই উপাদান -> বাংলাদেশের কর্মক্ষেত্রে প্রাসঙ্গিকতা।")
        ),
        FullBookChapter(
            chapterNumber = 7, chapterCode = "৭",
            titleBn = "নেতৃত্ব ও যোগাযোগ",
            titleEn = "Leadership & Organizational Communication",
            learningObjectives = listOf("স্বৈরতান্ত্রিক, গণতান্ত্রিক ও লাগামহীন নেতৃত্বের ধরন তুলনা করা", "সাংগঠনিক যোগাযোগের মাধ্যম ও প্রতিবন্ধকতা দূর করার উপায় জানা"),
            coreDiscussionBn = """
                নেতৃত্ব হলো অনুসারীদের আচরণকে প্রভাবিত করে স্বেচ্ছায় লক্ষ্য অর্জনে পরিচালিত করার কৌশল। নেতৃত্বের প্রধান ৩টি ধরন: স্বৈরতান্ত্রিক (Autocratic), গণতান্ত্রিক (Democratic — সবচেয়ে কার্যকর) ও লাগামহীন (Laissez-Faire)।
                যোগাযোগ প্রক্রিয়ার উপাদান: প্রেরক -> সংকেতায়ন -> মাধ্যম -> প্রাপক -> অর্থোদ্ধার -> ফলাবর্তন (Feedback)। ফলাবর্তন ছাড়া যোগাযোগ সম্পূর্ণ হয় না।
            """.trimIndent(),
            keyTerms = listOf("Grapevine" to "প্রতিষ্ঠানে আনুষ্ঠানিক কাঠামোর বাইরে গড়ে ওঠা দ্রুতগামী অনানুষ্ঠানিক বা গুঞ্জন যোগাযোগ।"),
            briefQuestions = listOf("কোন ধরনের নেতৃত্বে অধস্তনদের মতামতকে সর্বোচ্চ গুরুত্ব দেওয়া হয়?" to "গণতান্ত্রিক নেতৃত্ব (Democratic Leadership)।"),
            shortQuestions = listOf("যোগাযোগ প্রক্রিয়ায় 'ফলাবর্তন' (Feedback)-এর গুরুত্ব কী?" to "প্রেরিত বার্তা প্রাপক সঠিকভাবে বুঝেছেন কিনা তা ফলাবর্তনের মাধ্যমেই নিশ্চিত হওয়া যায়।"),
            broadQuestions = listOf("কার্যকর সাংগঠনিক যোগাযোগের প্রতিবন্ধকতাসমূহ ও তা দূরীকরণের উপায় আলোচনা করো।" to "ভাষাগত, মনস্তাত্ত্বিক, সাংগঠনিক বাধা ও সমাধান।")
        ),
        FullBookChapter(
            chapterNumber = 8, chapterCode = "৮",
            titleBn = "সমন্বয় ও নিয়ন্ত্রণ",
            titleEn = "Coordinating & Controlling Techniques",
            learningObjectives = listOf("নিয়ন্ত্রণের পদক্ষেপসমূহ (মান নির্ধারণ, বিচ্যুতি পরিমাপ ও সংশোধন) ব্যাখ্যা করা", "বাজেটীয় ও অবাজেটীয় নিয়ন্ত্রণ কৌশল (PERT, CPM, Break-Even) বোঝা"),
            coreDiscussionBn = """
                পরিকল্পনা অনুযায়ী কাজ হচ্ছে কিনা তা পরিমাপ, বিচ্যুতি নির্ণয় এবং সংশোধনমূলক ব্যবস্থা নেওয়াকে নিয়ন্ত্রণ (Controlling) বলে। এটি ব্যবস্থাপনার চূড়ান্ত ধাপ যা পুনরায় পরিকল্পনার সাথে যুক্ত ('Planning is looking ahead, controlling is looking back')।
                নিয়ন্ত্রণের ধাপসমূহ: ১) আদর্শ মান প্রতিষ্ঠা -> ২) প্রকৃত কার্যফল পরিমাপ -> ৩) তুলনা ও বিচ্যুতি নির্ণয় -> ৪) সংশোধনমূলক ব্যবস্থা গ্রহণ।
            """.trimIndent(),
            keyTerms = listOf("Break-Even Point" to "যে উৎপাদন বা বিক্রয় মাত্রায় প্রতিষ্ঠানের মোট আয় ও মোট ব্যয় সমান হয় (লাভ-ক্ষতি শূন্য)।"),
            briefQuestions = listOf("ব্যবস্থাপনা প্রক্রিয়ার সর্বশেষ ধাপ কোনটি?" to "নিয়ন্ত্রণ (Controlling)।"),
            shortQuestions = listOf("পরিকল্পনা ও নিয়ন্ত্রণকে কেন যমজ বলা হয়?" to "পরিকল্পনা ছাড়া নিয়ন্ত্রণের কোনো মানদণ্ড থাকে না, আর নিয়ন্ত্রণ ছাড়া পরিকল্পনা ব্যর্থ হয়।"),
            broadQuestions = listOf("কার্যকর নিয়ন্ত্রণ ব্যবস্থার আবশ্যকীয় শর্ত ও আধুনিক নিয়ন্ত্রণ কৌশলসমূহ (PERT, CPM, বাজেট) আলোচনা করো।" to "নিয়ন্ত্রণের প্রক্রিয়া -> বাজেটীয় ও ক্রিটিক্যাল পাথ কৌশল।")
        )
    )

    val principlesOfMarketingBook: List<FullBookChapter> = listOf(
        FullBookChapter(
            chapterNumber = 1, chapterCode = "১",
            titleBn = "বাজারজাতকরণ পরিচিতি ও মৌলিক ধারণা",
            titleEn = "Core Marketing Concepts & Orientations",
            learningObjectives = listOf("প্রয়োজন, অভাব, চাহিদা, পণ্য, মূল্য ও সন্তুষ্টির সম্পর্ক জানা", "উৎপাদন, পণ্য, বিক্রয়, বাজারজাতকরণ ও সামাজিক বাজারজাতকরণ মতবাদের পার্থক্য বোঝা"),
            coreDiscussionBn = """
                ফিলিপ কটলারের মতে, 'বাজারজাতকরণ হলো এমন একটি সামাজিক ও ব্যবস্থাপকীয় প্রক্রিয়া যার মাধ্যমে ব্যক্তি ও দল পণ্য বা মূল্য সৃষ্টি ও বিনিময়ের দ্বারা তাদের প্রয়োজন ও অভাব পূরণ করে।'
                মৌলিক ধারণাসমূহ: Needs (মৌলিক অভাব), Wants (সংস্কৃতি দ্বারা প্রভাবিত অভাব), Demands (ক্রয়ক্ষমতা সমর্থিত চাহিদা), Exchange, Relationship Marketing ও Customer Value।
                আধুনিক বিপণনের মূল দর্শন হলো—ভোক্তা সন্তুষ্টি অর্জনের মাধ্যমে দীর্ঘমেয়াদী মুনাফা (Holistic & Societal Marketing)।
            """.trimIndent(),
            keyTerms = listOf("Marketing Myopia" to "ভোক্তার মূল চাহিদার দিকে নজর না দিয়ে কেবল নিজের বর্তমান পণ্যের ওপর অতিরিক্ত মনোযোগ দেওয়ার অদূরদর্শী প্রবণতা।"),
            briefQuestions = listOf("আধুনিক বাজারজাতকরণের জনক কাকে বলা হয়?" to "ফিলিপ কটলার (Philip Kotler)।"),
            shortQuestions = listOf("বিক্রয় মতবাদ ও বাজারজাতকরণ মতবাদের পার্থক্য লেখ।" to "বিক্রয় মতবাদ কারখানা-কেন্দ্রিক (বিদ্যমান পণ্য বিক্রয়ের চেষ্টা); বাজারজাতকরণ মতবাদ বাজার-কেন্দ্রিক (ভোক্তার প্রয়োজন জেনে পণ্য তৈরি)।"),
            broadQuestions = listOf("বাজারজাতকরণ ব্যবস্থাপনা দর্শনগুলোর ক্রমবিকাশ ও সামাজিক বাজারজাতকরণ মতবাদের গুরুত্ব আলোচনা করো।" to "৫টি মতবাদ -> ভোক্তা সন্তুষ্টি ও সমাজকল্যাণ।")
        ),
        FullBookChapter(
            chapterNumber = 2, chapterCode = "২",
            titleBn = "বিপণন পরিবেশ ও বিপণন মিশ্রণ (4P)",
            titleEn = "Marketing Environment & The Marketing Mix",
            learningObjectives = listOf("ব্যষ্টিক পরিবেশ (সরবরাহকারী, মধ্যস্থকারী, প্রতিযোগী) ও সামষ্টিক পরিবেশ (PESTEL) বোঝা", "৪পি (Product, Price, Place, Promotion) এবং সেবা বিপণনের ৭পি বিশ্লেষণ করা"),
            coreDiscussionBn = """
                যেসব নিয়ন্ত্রণযোগ্য কৌশল ব্যবহার করে প্রতিষ্ঠান লক্ষ্য বাজারে সাড়া সৃষ্টি করে তাকে বিপণন মিশ্রণ বা 4Ps বলে: পণ্য (Product), মূল্য (Price), স্থান/বণ্টন (Place) এবং প্রসার (Promotion)। সেবার ক্ষেত্রে এর সাথে যোগ হয় People, Process ও Physical Evidence (7Ps)। পরিবেশের ব্যষ্টিক ও সামষ্টিক (জনসংখ্যাগত, অর্থনৈতিক, প্রাকৃতিক, প্রযুক্তিগত, রাজনৈতিক, সাংস্কৃতিক) উপাদান বিপণন সিদ্ধান্তকে গভীরভাবে প্রভাবিত করে।
            """.trimIndent(),
            keyTerms = listOf("4Ps (Marketing Mix)" to "Product, Price, Place এবং Promotion-এর সমন্বিত কৌশল।"),
            briefQuestions = listOf("ম্যাককার্থি প্রদত্ত 4P-এর উপাদানগুলো কী কী?" to "Product, Price, Place, Promotion।"),
            shortQuestions = listOf("বিপণনের ব্যষ্টিক ও সামষ্টিক পরিবেশের উদাহরণ দাও।" to "ব্যষ্টিক: সরবরাহকারী, ক্রেতা, প্রতিযোগী। সামষ্টিক: জনসংখ্যা, অর্থনীতি, প্রযুক্তি, আইন ও সংস্কৃতি।"),
            broadQuestions = listOf("বাংলাদেশের বিপণন পরিবেশের প্রধান উপাদানসমূহ ও কৌশলগত বিপণন পরিকল্পনা বিশ্লেষণ করো।" to "SWOT বিশ্লেষণ -> ব্যষ্টিক ও সামষ্টিক পরিবেশ -> বিপণন মিশ্রণ বাস্তবায়ন।")
        ),
        FullBookChapter(
            chapterNumber = 3, chapterCode = "৩",
            titleBn = "ভোক্তা ও সাংগঠনিক ক্রয় আচরণ",
            titleEn = "Consumer & Business Buying Behavior",
            learningObjectives = listOf("ভোক্তার ক্রয় সিদ্ধান্ত গ্রহণের ৫টি ধাপ বোঝা", "সাংস্কৃতিক, সামাজিক, ব্যক্তিগত ও মনস্তাত্ত্বিক উপাদানের প্রভাব ব্যাখ্যা করা"),
            coreDiscussionBn = """
                চূড়ান্ত ভোক্তারা কীভাবে পণ্য নির্বাচন, ক্রয়, ব্যবহার ও মূল্যায়ন করেন তার অধ্যয়নই ভোক্তা আচরণ।
                ক্রয় সিদ্ধান্তের ৫টি ধাপ: ১) সমস্যা বা অভাব শনাক্তকরণ -> ২) তথ্য অনুসন্ধান -> ৩) বিকল্প মূল্যায়ন -> ৪) ক্রয় সিদ্ধান্ত -> ৫) ক্রয়োত্তর আচরণ (Post-purchase behavior ও Cognitive Dissonance)। অন্যদিকে শিল্প/সাংগঠনিক ক্রেতাদের (B2B) চাহিদা উদ্ভূত (Derived Demand) ও কম ক্রেতা-কেন্দ্রিক।
            """.trimIndent(),
            keyTerms = listOf("Cognitive Dissonance" to "বড় মূল্যমানের পণ্য কেনার পর অন্য বিকল্প না কেনার জন্য ক্রেতার মনে যে সাময়িক সংশয় বা অস্বস্তি তৈরি হয়।"),
            briefQuestions = listOf("ভোক্তার ক্রয় সিদ্ধান্ত প্রক্রিয়ার প্রথম ধাপ কী?" to "প্রয়োজন বা সমস্যা শনাক্তকরণ (Need Recognition)।"),
            shortQuestions = listOf("ভোক্তা বাজার ও ব্যবসায় বাজারের (B2B) ৩টি পার্থক্য লেখ।" to "ক্রেতার সংখ্যা কম কিন্তু বড় অর্ডার, উদ্ভূত চাহিদা এবং পেশাদার ক্রয় প্রক্রিয়া।"),
            broadQuestions = listOf("ভোক্তার ক্রয় আচরণ প্রভাবিতকারী উপাদান এবং ক্রয় সিদ্ধান্তের ধাপসমূহ আলোচনা করো।" to "সাংস্কৃতিক, সামাজিক, ব্যক্তিগত ও মনস্তাত্ত্বিক প্রভাব -> ৫ ধাপ প্রক্রিয়া।")
        ),
        FullBookChapter(
            chapterNumber = 4, chapterCode = "৪",
            titleBn = "বাজার বিভক্তিকরণ, লক্ষ্যনির্ধারণ ও অবস্থান (STP)",
            titleEn = "Market Segmentation, Targeting & Positioning",
            learningObjectives = listOf("ভৌগোলিক, জনসংখ্যাগত, মনস্তাত্ত্বিক ও আচরণগত বাজার বিভক্তিকরণ করা", "অভিন্ন, পৃথকীকৃত ও কেন্দ্রীভূত লক্ষ্যনির্ধারণ কৌশল এবং পজিশনিং ব্যাখ্যা করা"),
            coreDiscussionBn = """
                আধুনিক বিপণন STP (Segmentation, Targeting, Positioning) মডেলের ওপর প্রতিষ্ঠিত। পুরো বিষম বাজারকে সমজাতীয় ক্রেতা গোষ্ঠীতে ভাগ করাই বিভক্তিকরণ। অতঃপর প্রতিষ্ঠান এক বা একাধিক আকর্ষণীয় খণ্ড বেছে নেয় (Targeting) এবং প্রতিযোগীদের চেয়ে ক্রেতার মনে পণ্যের একটি স্বতন্ত্র, স্পষ্ট অবস্থান (Positioning) তৈরি করে।
            """.trimIndent(),
            keyTerms = listOf("Market Positioning" to "লক্ষ্য ক্রেতাদের মনে প্রতিযোগী পণ্যের তুলনায় নিজ পণ্যকে স্বতন্ত্র ও মূল্যবান রূপে প্রতিষ্ঠা করা।"),
            briefQuestions = listOf("STP-এর পূর্ণরূপ কী?" to "Segmentation, Targeting, Positioning।"),
            shortQuestions = listOf("কার্যকর বাজার বিভক্তিকরণের ভিত্তিগুলো কী কী?" to "পরিমাপযোগ্য, প্রবেশযোগ্য, পর্যাপ্ত লাভজনক, পৃথকযোগ্য ও কার্যকর হওয়া।"),
            broadQuestions = listOf("ভোক্তা বাজার বিভক্তিকরণের চলকসমূহ এবং বাজার লক্ষ্যনির্ধারণের কৌশলগুলো উদাহরণসহ বর্ণনা করো।" to "Geographic, Demographic, Psychographic, Behavioral -> Undifferentiated, Differentiated, Niche।")
        ),
        FullBookChapter(
            chapterNumber = 5, chapterCode = "৫",
            titleBn = "পণ্য, ব্র্যান্ডিং ও মূল্য নির্ধারণ কৌশল",
            titleEn = "Product Lifecycle, Branding & Pricing Strategies",
            learningObjectives = listOf("পণ্যের জীবনচক্রের (PLC) ৪টি স্তর ও বিপণন কৌশল ব্যাখ্যা করা", "মূল্য নির্ধারণের পদ্ধতিসমূহ (Cost-plus, Skimming, Penetration Pricing) জানা"),
            coreDiscussionBn = """
                একটি পণ্যের সূচনা (Introduction), প্রবৃদ্ধি (Growth), পূর্ণতা (Maturity) ও পতন (Decline)—এই ৪টি স্তরকে পণ্যের জীবনচক্র (PLC) বলে।
                মূল্য নির্ধারণের কৌশল: নতুন উদ্ভাবনী পণ্যে প্রাথমিকভাবে উচ্চ মূল্য রাখলে Market Skimming এবং দ্রুত বড় বাজার দখলের জন্য কম মূল্য রাখলে Market Penetration Pricing বলে। বিপণন মিশ্রণের একমাত্র উপাদান 'মূল্য' সরাসরি প্রতিষ্ঠানের জন্য আয় সৃষ্টি করে।
            """.trimIndent(),
            keyTerms = listOf("Brand Equity" to "একটি সুপরিচিত ব্র্যান্ডের নাম ও প্রতীকের প্রতি ক্রেতাদের আস্থা ও অতিরিক্ত মূল্য দেওয়ার প্রবণতা।"),
            briefQuestions = listOf("বিপণন মিশ্রণের কোন উপাদানটি সরাসরি আয় সৃষ্টি করে?" to "মূল্য (Price)।"),
            shortQuestions = listOf("Market Skimming ও Market Penetration মূল্যের পার্থক্য লিখ।" to "Skimming-এ শুরুতে চড়া দাম দিয়ে ক্রমান্বয়ে কমানো হয়; Penetration-এ শুরুতে কম দামে প্রচুর ক্রেতা আকর্ষণ করা হয়।"),
            broadQuestions = listOf("পণ্যের জীবনচক্রের বিভিন্ন স্তরে গৃহীত বিপণন কৌশলসমূহ বিস্তারিত আলোচনা করো।" to "সূচনা -> প্রবৃদ্ধি -> পূর্ণতা -> পতন (চিত্র ও কৌশলসহ)।")
        ),
        FullBookChapter(
            chapterNumber = 6, chapterCode = "৬",
            titleBn = "বণ্টন প্রণালি ও সরবরাহ শৃঙ্খল",
            titleEn = "Distribution Channels & Supply Chain Management",
            learningObjectives = listOf("উৎপাদক থেকে ভোক্তা পর্যন্ত বণ্টন প্রণালির স্তর (শূন্য থেকে ৩ স্তর) জানা", "পাইকার ও খুচরা বিক্রেতার কার্যাবলি ও বণ্টন লজিস্টিকস ব্যাখ্যা করা"),
            coreDiscussionBn = """
                পণ্য উৎপাদকের কাছ থেকে চূড়ান্ত ভোক্তার নিকট পৌঁছে দিতে যে মধ্যস্থতাকারী সংস্থা ও ব্যক্তিদের নেটওয়ার্ক কাজ করে তাকে বণ্টন প্রণালি (Marketing Channel) বলে। এর মধ্যে রয়েছে সরাসরি বিক্রয় (০-স্তর) এবং খুচরা বিক্রেতা, পাইকার, এজেন্ট সমন্বিত ১, ২ বা ৩-স্তরের পরোক্ষ বণ্টন।
            """.trimIndent(),
            keyTerms = listOf("Retailer (খুচরা বিক্রেতা)" to "চূড়ান্ত ভোক্তার নিকট ব্যক্তিগত ব্যবহারের জন্য সরাসরি পণ্য বিক্রয়কারী প্রতিষ্ঠান।"),
            briefQuestions = listOf("বণ্টন প্রণালি ক্রেতার কোন ধরনের উপযোগ সৃষ্টি করে?" to "স্থানগত, সময়গত ও স্বত্বগত উপযোগ।"),
            shortQuestions = listOf("পাইকার ও খুচরা বিক্রেতার ৩টি পার্থক্য লেখ।" to "ক্রেতার ধরন, ক্রয়-বিক্রয়ের পরিমাণ, মূলধন ও অবস্থান।"),
            broadQuestions = listOf("বণ্টন প্রণালি নির্বাচনের ক্ষেত্রে প্রভাব বিস্তারকারী উপাদানসমূহ আলোচনা করো।" to "পণ্য, বাজার, কোম্পানি, মধ্যস্থতাকারী ও প্রতিযোগী সম্পর্কিত উপাদান।")
        ),
        FullBookChapter(
            chapterNumber = 7, chapterCode = "৭",
            titleBn = "বাজারজাতকরণ প্রসার ও ডিজিটাল মার্কেটিং",
            titleEn = "Integrated Marketing Communications & Digital Promotion",
            learningObjectives = listOf("প্রসার মিশ্রণের ৫টি উপাদান (বিজ্ঞাপন, বিক্রয় প্রসার, ব্যক্তিক বিক্রয়, জনসংযোগ, সরাসরি বিপণন) বোঝা", "আধুনিক সোশ্যাল মিডিয়া ও ডিজিটাল মার্কেটিংয়ের কৌশল ব্যাখ্যা করা"),
            coreDiscussionBn = """
                ক্রেতাদের কাছে পণ্যের গুণাগুণ তুলে ধরে ক্রয়ে প্ররোচিত করতে যে সমন্বিত যোগাযোগ (IMC) ব্যবহার করা হয় তার প্রধান হাতিয়ারগুলো হলো: বিজ্ঞাপন (নৈর্ব্যক্তিক অর্থপ্রদত্ত উপস্থাপনা), বিক্রয় প্রসার (স্বল্পমেয়াদী ছাড়, কুপন), ব্যক্তিক বিক্রয় (মুখোমুখি), জনসংযোগ (PR) এবং ডিজিটাল/ই-কমার্স মার্কেটিং।
            """.trimIndent(),
            keyTerms = listOf("IMC" to "Integrated Marketing Communications — বিজ্ঞাপন, PR ও ডিজিটাল মাধ্যমকে এক সুরে সমন্বয় করা।"),
            briefQuestions = listOf("স্বল্পমেয়াদী বিক্রয় বৃদ্ধির জন্য কোন প্রসার কৌশল বেশি ব্যবহৃত হয়?" to "বিক্রয় প্রসার (Sales Promotion যেমন—ডিসকাউন্ট, ফ্রি স্যাম্পল)।"),
            shortQuestions = listOf("বিজ্ঞাপন ও প্রচারণার (Publicity) পার্থক্য লেখ।" to "বিজ্ঞাপন অর্থের বিনিময়ে চিহ্নিত উদ্যোক্তা কর্তৃক নিয়ন্ত্রিত; প্রচারণা সংবাদমাধ্যমের মাধ্যমে বিনা অর্থে প্রকাশিত হয়।"),
            broadQuestions = listOf("প্রসার মিশ্রণের উপাদানসমূহ ও ডিজিটাল যুগে সামাজিক যোগাযোগ মাধ্যম বিপণনের ভূমিকা আলোচনা করো।" to "Advertising, Sales Promotion, Personal Selling, PR, Digital & Content Marketing।")
        )
    )

    val microEconomicsBook: List<FullBookChapter> = listOf(
        FullBookChapter(
            chapterNumber = 1, chapterCode = "১",
            titleBn = "মৌলিক অর্থনৈতিক সমস্যা ও ব্যষ্টিক অর্থনীতি",
            titleEn = "Fundamental Economic Problems & Scope of Microeconomics",
            learningObjectives = listOf("অসীম অভাব ও দুষ্প্রাপ্যতার ভিত্তিতে অর্থনৈতিক সমস্যা ও উৎপাদন সম্ভাবনা রেখা (PPF) বোঝা", "ব্যষ্টিক ও সামষ্টিক অর্থনীতির পার্থক্য বিশ্লেষণ করা"),
            coreDiscussionBn = """
                সীমিত সম্পদ দিয়ে অসীম অভাব পূরণের নির্বাচন (Choice) জনিত সমস্যা থেকেই অর্থনীতির জন্ম। ব্যষ্টিক অর্থনীতি (Microeconomics) ব্যক্তিগত ভোক্তা, একক ফার্ম ও পৃথক বাজারের আচরণ বিশ্লেষণ করে। উৎপাদন সম্ভাবনা রেখা (PPF) অর্থনীতির দুষ্প্রাপ্যতা, সুযোগ ব্যয় (Opportunity Cost) এবং পূর্ণ কর্মসংস্থান প্রদর্শন করে।
            """.trimIndent(),
            keyTerms = listOf("সুযোগ ব্যয় (Opportunity Cost)" to "একটি দ্রব্যের অতিরিক্ত এক একক উৎপাদনের জন্য অপর যে শ্রেষ্ঠ বিকল্প দ্রব্য ত্যাগ করতে হয়।"),
            briefQuestions = listOf("'Micro' শব্দটি কোন গ্রিক শব্দ থেকে এসেছে?" to "'Mikros' (ক্ষুদ্র) থেকে।"),
            shortQuestions = listOf("অর্থনীতির ৩টি মৌলিক সমস্যা কী কী?" to "কী উৎপাদন করা হবে, কীভাবে উৎপাদন করা হবে এবং কার জন্য উৎপাদন করা হবে।"),
            broadQuestions = listOf("উৎপাদন সম্ভাবনা রেখা (PPF)-এর সাহায্যে দুষ্প্রাপ্যতা, নির্বাচন ও সুযোগ ব্যয় ব্যাখ্যা করো।" to "সংজ্ঞা -> তালিকা ও চিত্র -> রেখার ওপর, ভেতরে ও বাইরের বিন্দুর তাৎপর্য।")
        ),
        FullBookChapter(
            chapterNumber = 2, chapterCode = "২",
            titleBn = "চাহিদা, যোগান ও বাজার ভারসাম্য",
            titleEn = "Demand, Supply & Market Equilibrium",
            learningObjectives = listOf("চাহিদা বিধি (ডানদিকে নিম্নগামী) ও যোগান বিধি (উর্ধ্বগামী) চিত্রসহ ব্যাখ্যা করা", "বাজার ভারসাম্য দাম ও পরিমাণ নির্ধারণ এবং সরকারি হস্তক্ষেপ (Price Ceiling/Floor) বিশ্লেষণ করা"),
            coreDiscussionBn = """
                অন্যান্য অবস্থা অপরিবর্তিত থাকলে (Ceteris Paribus) পণ্যের দাম বাড়লে চাহিদা কমে ও দাম কমলে চাহিদা বাড়ে—এটিই চাহিদা বিধি। অন্যদিকে দাম বাড়লে যোগান বাড়ে—এটি যোগান বিধি। যে দামে বাজার চাহিদা ও বাজার যোগান পরস্পর সমান হয় (Qd = Qs) তাকে ভারসাম্য দাম বলে।
            """.trimIndent(),
            keyTerms = listOf("Giffen Good (গিফেন দ্রব্য)" to "নিকৃষ্ট দ্রব্যের বিশেষ ধরন, যার দাম বাড়লে চাহিদাও বাড়ে (চাহিদা বিধির ব্যতিক্রম)।"),
            briefQuestions = listOf("চাহিদা রেখার ঢাল সাধারণত কেমন হয়?" to "ঋণাত্মক (বাঁ থেকে ডানে নিম্নগামী)।"),
            shortQuestions = listOf("চাহিদার পরিমাণ পরিবর্তন ও চাহিদার পরিবর্তনের (Shift) পার্থক্য লেখ।" to "নিজস্ব দামের কারণে পরিবর্তন রেখা বরাবর নড়াচড়া, আর আয় বা রুচির কারণে পুরো চাহিদা রেখার স্থানান্তর ঘটে।"),
            broadQuestions = listOf("চাহিদা ও যোগানের পারস্পরিক ক্রিয়ায় কীভাবে বাজার ভারসাম্য অর্জিত হয় ও পরিবর্তিত হয় তা আলোচনা করো।" to "ভারসাম্য সমীকরণ Qd=Qs -> উদ্বৃত্ত ও ঘাটতির চাপ -> চিত্রসহ বিশ্লেষণ।")
        ),
        FullBookChapter(
            chapterNumber = 3, chapterCode = "৩",
            titleBn = "চাহিদা ও যোগানের স্থিতিস্থাপকতা",
            titleEn = "Elasticity of Demand and Supply",
            learningObjectives = listOf("দাম, আয় ও আড়াআড়ি স্থিতিস্থাপকতা নির্ণয়ের সূত্র ও ৫টি মাত্রা জানা", "ফার্মের মোট আয় ও ব্যবসায়িক সিদ্ধান্তে স্থিতিস্থাপকতার প্রয়োগ বোঝা"),
            coreDiscussionBn = """
                দামের শতকরা পরিবর্তনের ফলে চাহিদার পরিমাণের শতকরা পরিবর্তনকে চাহিদার দাম স্থিতিস্থাপকতা (Ed = %ΔQ ÷ %ΔP) বলে। এর মানের ওপর ভিত্তি করে ৫টি অবস্থা দেখা যায়: অসীম, একক অপেক্ষা বেশি (স্থিতিস্থাপক), একক (Unitary), একক অপেক্ষা কম (অস্থিতিস্থাপক) এবং শূন্য স্থিতিস্থাপক।
            """.trimIndent(),
            keyTerms = listOf("আড়াআড়ি স্থিতিস্থাপকতা" to "এক পণ্যের দামের পরিবর্তনে সম্পর্কিত (পরিবর্তক বা পরিপূরক) অন্য পণ্যের চাহিদার সাড়া প্রদানের মাত্রা।"),
            briefQuestions = listOf("নিত্যপ্রয়োজনীয় পণ্যের (যেমন লবণ বা চাল) চাহিদার স্থিতিস্থাপকতা কেমন?" to "অস্থিতিস্থাপক (Ed < 1)।"),
            shortQuestions = listOf("পরিবর্তক ও পরিপূরক দ্রব্যের ক্ষেত্রে আড়াআড়ি স্থিতিস্থাপকতার চিহ্ন কী হয়?" to "পরিবর্তক দ্রব্যে (চা-কফি) ধনাত্মক (+); পরিপূরক দ্রব্যে (গাড়ি-পেট্রল) ঋণাত্মক (-) হয়।"),
            broadQuestions = listOf("মোট ব্যয় (Total Expenditure) ও বিন্দু স্থিতিস্থাপকতা পদ্ধতিতে চাহিদার দাম স্থিতিস্থাপকতা পরিমাপ ব্যাখ্যা করো।" to "সূত্র -> ৫ ধরনের চিত্র -> বিক্রেতার মোট আয়ের ওপর প্রভাব।")
        ),
        FullBookChapter(
            chapterNumber = 4, chapterCode = "৪",
            titleBn = "উপযোগ ও ভোক্তার ভারসাম্য বিশ্লেষণ",
            titleEn = "Utility & Consumer Equilibrium (Indifference Curve)",
            learningObjectives = listOf("ক্রমহ্রাসমান প্রান্তিক উপযোগ বিধি ও সমপ্রান্তিক উপযোগ বিধি জানা", "নিরপেক্ষ রেখা (IC) ও বাজেট রেখার স্পর্শবিন্দুতে ভোক্তার ভারসাম্য ব্যাখ্যা করা"),
            coreDiscussionBn = """
                কোনো দ্রব্যের একক ভোগ ক্রমাগত বাড়াতে থাকলে প্রতিটি অতিরিক্ত একক থেকে প্রাপ্ত প্রান্তিক উপযোগ (MU) হ্রাস পায়—এটিই ক্রমহ্রাসমান প্রান্তিক উপযোগ বিধি।
                আধুনিক পর্যায়গত দৃষ্টিভঙ্গিতে নিরপেক্ষ রেখা (Indifference Curve — মূলবিন্দুর দিকে উত্তল) এবং বাজেট রেখার স্পর্শবিন্দুতে (MRSxy = Px/Py) ভোক্তার সর্বোচ্চ তৃপ্তি ও ভারসাম্য অর্জিত হয়।
            """.trimIndent(),
            keyTerms = listOf("MRS (প্রান্তিক বিকল্পনের হার)" to "সমান তৃপ্তি বজায় রেখে একটি পণ্যের অতিরিক্ত একক পেতে অন্য পণ্যের যে পরিমাণ ত্যাগ করতে হয়।"),
            briefQuestions = listOf("মোট উপযোগ (TU) সর্বোচ্চ হলে প্রান্তিক উপযোগ (MU) কত হয়?" to "শূন্য (০) হয়।"),
            shortQuestions = listOf("দুটি নিরপেক্ষ রেখা কখনোই পরস্পরকে ছেদ করে না কেন?" to "ছেদ করলে তৃপ্তির পরিমাপে অসঙ্গতি ও রূপান্তরযোগ্যতা বিধি (Transitivity) লঙ্ঘিত হয়।"),
            broadQuestions = listOf("নিরপেক্ষ রেখা ও বাজেট রেখার সাহায্যে ভোক্তার ভারসাম্য এবং দাম-ভোগ রেখা (PCC) বিশ্লেষণ করো।" to "নিরপেক্ষ রেখার বৈশিষ্ট্য -> ভারসাম্য শর্তসমূহ -> আয় প্রভাব ও পরিবর্তক প্রভাব।")
        ),
        FullBookChapter(
            chapterNumber = 5, chapterCode = "৫",
            titleBn = "উৎপাদন ও উৎপাদন ব্যয় তত্ত্ব",
            titleEn = "Theory of Production & Cost",
            learningObjectives = listOf("স্বল্পকালীন ক্রমহ্রাসমান প্রান্তিক উৎপাদন বিধি ও দীর্ঘকালীন মাত্রাগত উৎপাদন বিধি বোঝা", "স্বল্পকালীন ও দীর্ঘকালীন ব্যয় রেখা (AFC, AVC, ATC, MC) বিশ্লেষণ করা"),
            coreDiscussionBn = """
                উপকরণ (ভূমি, শ্রম, মূলধন, সংগঠন) ব্যবহার করে রূপগত উপযোগ সৃষ্টি করাই উৎপাদন (Q = f(L, K))। স্বল্পকালে অন্য উপকরণ স্থির রেখে শ্রম বাড়ালে ক্রমহ্রাসমান প্রান্তিক উৎপাদন বিধি কার্যকর হয়। ব্যয় রেখাগুলোর মধ্যে MC রেখা সর্বদা AVC এবং ATC-কে তাদের সর্বনিম্ন বিন্দুতে নিচ থেকে ছেদ করে।
            """.trimIndent(),
            keyTerms = listOf("Envelope Curve" to "দীর্ঘকালীন গড় ব্যয় (LAC) রেখা যা অসংখ্য স্বল্পকালীন গড় ব্যয় (SAC) রেখাকে বেষ্টন করে থাকে।"),
            briefQuestions = listOf("স্বল্পকালে উৎপাদনের পরিমাণ শূন্য হলেও কোন ব্যয় শূন্য হয় না?" to "মোট স্থির ব্যয় (Total Fixed Cost — TFC)।"),
            shortQuestions = listOf("AC ও MC রেখার মধ্যকার গাণিতিক ও জ্যামিতিক সম্পর্ক লেখ।" to "MC < AC হলে AC কমে; MC = AC হলে AC সর্বনিম্ন; MC > AC হলে AC বাড়ে।"),
            broadQuestions = listOf("সম-উৎপাদন রেখা ও সম-ব্যয় রেখার সাহায্যে উৎপাদকের ভারসাম্য ও মাত্রাগত উৎপাদন ব্যাখ্যা করো।" to "Isoquant বৈশিষ্ট্য -> MRTSlk = w/r -> ক্রমবর্ধমান, স্থির ও ক্রমহ্রাসমান মাত্রা।")
        ),
        FullBookChapter(
            chapterNumber = 6, chapterCode = "৬",
            titleBn = "পূর্ণ প্রতিযোগিতামূলক বাজার",
            titleEn = "Perfect Competition Market",
            learningObjectives = listOf("পূর্ণ প্রতিযোগিতার বৈশিষ্ট্য ও ফার্ম কীভাবে 'Price Taker' হয় তা জানা", "স্বল্পকালে অস্বাভাবিক মুনাফা, স্বাভাবিক মুনাফা ও ক্ষতি সহ উৎপাদন বিন্দু (Shutdown) ব্যাখ্যা করা"),
            coreDiscussionBn = """
                অসংখ্য ক্রেতা-বিক্রেতা, সমজাতীয় পণ্য, বাজারে অবাধ প্রবেশ-প্রস্থান এবং বাজার সম্পর্কে পূর্ণ জ্ঞান থাকলে তাকে পূর্ণ প্রতিযোগিতামূলক বাজার বলে। এখানে ফার্মের ভারসাম্যের শর্ত: (১) MR = MC এবং (২) MC রেখা MR রেখাকে নিচ থেকে ছেদ করবে। যেহেতু AR = MR = Price, তাই দীর্ঘকালে সকল ফার্ম কেবল স্বাভাবিক মুনাফা (Normal Profit) অর্জন করে।
            """.trimIndent(),
            keyTerms = listOf("Shutdown Point" to "যে দামে P = AVC (সর্বনিম্ন), এর নিচে দাম নেমে গেলে ফার্ম স্বল্পকালে উৎপাদন বন্ধ করে দেয়।"),
            briefQuestions = listOf("পূর্ণ প্রতিযোগিতার বাজারে ফার্মের গড় আয় (AR) ও প্রান্তিক আয় (MR) রেখা কেমন?" to "ভূমি অক্ষের সমান্তরাল সরলরেখা (AR = MR = P)।"),
            shortQuestions = listOf("পূর্ণ প্রতিযোগিতার বাজারে দীর্ঘকালে ফার্মগুলো কেবল স্বাভাবিক মুনাফা পায় কেন?" to "নতুন ফার্মের অবাধ প্রবেশ ও প্রস্থানের সুযোগ থাকায় অস্বাভাবিক মুনাফা বা ক্ষতি দীর্ঘমেয়াদে টিকে থাকে না।"),
            broadQuestions = listOf("পূর্ণ প্রতিযোগিতামূলক বাজারে ফার্মের স্বল্পকালীন ও দীর্ঘকালীন ভারসাম্য চিত্রসহ আলোচনা করো।" to "ভারসাম্যের ২ শর্ত -> অস্বাভাবিক মুনাফা, স্বাভাবিক মুনাফা ও ক্ষতি সহ উৎপাদন চিত্র।")
        ),
        FullBookChapter(
            chapterNumber = 7, chapterCode = "৭",
            titleBn = "একচেটিয়া ও একচেটিয়ামূলক প্রতিযোগিতা",
            titleEn = "Monopoly & Monopolistic Competition",
            learningObjectives = listOf("একচেটিয়া বাজারে AR ও MR রেখার ঢাল এবং মূল্য-উৎপাদন ভারসাম্য নির্ণয় করা", "মূল্য বৈষম্য (Price Discrimination) ও একচেটিয়ামূলক প্রতিযোগিতার বিক্রয় ব্যয় ব্যাখ্যা করা"),
            coreDiscussionBn = """
                যে বাজারে একটি পণ্যের কেবল একজন বিক্রেতা থাকে এবং কোনো নিকট পরিবর্তক দ্রব্য থাকে না তাকে একচেটিয়া বাজার (Monopoly) বলে। একচেটিয়া কারবারি দাম নির্ধারক (Price Maker); এখানে AR ও MR উভয়ই নিম্নগামী এবং MR রেখা AR রেখার নিচে অবস্থিত। অন্যদিকে একচেটিয়ামূলক প্রতিযোগিতায় বহু ফার্ম সামান্য পৃথকীকৃত (Differentiated) পণ্য উৎপাদন করে ও বিজ্ঞাপন ব্যয় করে।
            """.trimIndent(),
            keyTerms = listOf("Price Discrimination" to "একই উৎপাদিত পণ্য উৎপাদন খরচ এক থাকা সত্ত্বেও ভিন্ন ভিন্ন ক্রেতার নিকট ভিন্ন দামে বিক্রয় করা।"),
            briefQuestions = listOf("একচেটিয়া বাজারে কি কোনো সুনির্দিষ্ট যোগান রেখা (Supply Curve) থাকে?" to "না, কারণ দাম ও উৎপাদনের মধ্যে একক (One-to-one) সম্পর্ক নেই।"),
            shortQuestions = listOf("মূল্য বৈষম্যের (Price Discrimination) জন্য তিনটি শর্ত কী কী?" to "১) বিক্রেতার একচেটিয়া ক্ষমতা, ২) বিভিন্ন বাজারে স্থিতিস্থাপকতার পার্থক্য, ৩) বাজারগুলো বিচ্ছিন্ন রাখা (পুনঃবিক্রয় রোধ)।"),
            broadQuestions = listOf("পূর্ণ প্রতিযোগিতা ও একচেটিয়া বাজারের তুলনামূলক দক্ষতা ও ভারসাম্য চিত্রসহ ব্যাখ্যা করো।" to "বৈশিষ্ট্য -> দাম ও উৎপাদনের পরিমাণ -> অতিরিক্ত ক্ষমতা (Excess Capacity) ও সামাজিক ক্ষতি।")
        ),
        FullBookChapter(
            chapterNumber = 8, chapterCode = "৮",
            titleBn = "অলিগোপলি ও ডুয়োপলি বাজার",
            titleEn = "Oligopoly & Duopoly Market Structure",
            learningObjectives = listOf("অলিগোপলি বাজারের পারস্পরিক নির্ভরতা ও সুইজির কুণ্ঠিত চাহিদা রেখা (Kinked Demand Curve) বোঝা", "কার্টেল ও গেম থিওরির প্রাথমিক ধারণা ব্যাখ্যা করা"),
            coreDiscussionBn = """
                কতিপয় বৃহৎ ফার্মের হাতে পুরো বাজারের নিয়ন্ত্রণ থাকলে তাকে অলিগোপলি এবং দুইটি ফার্ম থাকলে তাকে ডুয়োপলি বলে। পল সুইজির Kinked Demand Curve মডেল ব্যাখ্যা করে কেন অলিগোপলি বাজারে দাম দীর্ঘদিন অনমনীয় (Price Rigidity) থাকে: একটি ফার্ম দাম কমালে অন্যরাও কমায়, কিন্তু দাম বাড়ালে অন্যরা বাড়ায় না।
            """.trimIndent(),
            keyTerms = listOf("Cartel (কার্টেল)" to "দাম ও উৎপাদন কোটা নিয়ন্ত্রণের লক্ষ্যে অলিগোপলি ফার্মগুলোর আনুষ্ঠানিক জোট (যেমন: OPEC)।"),
            briefQuestions = listOf("Kinked Demand Curve মডেলের প্রবক্তা কে?" to "পল এম. সুইজি (Paul M. Sweezy)।"),
            shortQuestions = listOf("কেন অলিগোপলি বাজারে দামের স্থিরতা বা অনমনীয়তা দেখা যায়?" to "ভাঙন বিন্দুতে MR রেখায় একটি বিচ্ছিন্নতা (Discontinuity Gap) থাকায় প্রান্তিক খরচ পরিবর্তিত হলেও দাম স্থির থাকে।"),
            broadQuestions = listOf("অলিগোপলি বাজারের বৈশিষ্ট্য ও সুইজির কুণ্ঠিত চাহিদা রেখা তত্ত্বটি সমালোচনাসহ ব্যাখ্যা করো।" to "পারস্পরিক নির্ভরতা -> কুণ্ঠিত রেখা ও বিচ্ছিন্ন MR চিত্র -> সমালোচনা।")
        ),
        FullBookChapter(
            chapterNumber = 9, chapterCode = "৯",
            titleBn = "উপাদানের দাম নির্ধারণ ও বণ্টন তত্ত্ব",
            titleEn = "Factor Pricing & Marginal Productivity Theory",
            learningObjectives = listOf("প্রান্তিক উৎপাদনশীলতা তত্ত্ব (VMP = MRP = MFC) ব্যাখ্যা করা", "খাজনা, মজুরি, সুদ ও মুনাফা নির্ধারণের মৌলিক তত্ত্ব জানা"),
            coreDiscussionBn = """
                উৎপাদনের চার উপাদান—ভূমি (খাজনা), শ্রম (মজুরি), মূলধন (সুদ) ও সংগঠন (মুনাফা)—কীভাবে জাতীয় আয় থেকে তাদের পারিশ্রমিক পায় তা বণ্টন তত্ত্বে আলোচিত হয়।
                • প্রান্তিক উৎপাদনশীলতা তত্ত্ব অনুযায়ী পূর্ণ প্রতিযোগিতায় প্রতিটি উপাদান তার প্রান্তিক উৎপাদন মূল্যের (VMP = MPP × P) সমান পারিশ্রমিক পায়।
                • রিকার্ডোর খাজনা তত্ত্ব অনুযায়ী জমির উর্বরতা ও অবস্থানের পার্থক্যের কারণে প্রকৃত খাজনা উদ্ভব হয়; আধুনিক মতে খাজনা = প্রকৃত আয় - স্থানান্তর আয় (Transfer Earnings)।
            """.trimIndent(),
            keyTerms = listOf("আধুনিক খাজনা" to "কোনো উপাদানের বর্তমান অর্জিত আয় থেকে তার সুযোগ ব্যয় বা স্থানান্তর আয় বাদ দিয়ে পাওয়া উদ্বৃত্ত।"),
            briefQuestions = listOf("আধুনিক অর্থনীতিতে খাজনা নির্ণয়ের সূত্র কী?" to "Economic Rent = Actual Earnings - Transfer Earnings।"),
            shortQuestions = listOf("শ্রম বাজারের যোগান রেখা কেন কখনো কখনো পেছন দিকে বেঁকে যায়?" to "উচ্চ মজুরি স্তরে আয় প্রভাব প্রতিস্থাপন প্রভাবের চেয়ে শক্তিশালী হলে শ্রমিক কাজের চেয়ে বিশ্রাম (Leisure) বেশি পছন্দ করে।"),
            broadQuestions = listOf("বণ্টনের প্রান্তিক উৎপাদনশীলতা তত্ত্ব এবং রিকার্ডোর ও আধুনিক খাজনা তত্ত্ব সমালোচনাসহ আলোচনা করো।" to "VMP ও MPP -> রিকার্ডো বনাম আধুনিক তত্ত্ব -> আধা-খাজনা (Quasi-Rent)।")
        ),
        FullBookChapter(
            chapterNumber = 10, chapterCode = "১০",
            titleBn = "কল্যাণ অর্থনীতি ও সাধারণ ভারসাম্য",
            titleEn = "Welfare Economics & General Equilibrium",
            learningObjectives = listOf("আংশিক বনাম সাধারণ ভারসাম্য এবং ভোক্তা ও উৎপাদকের উদ্বৃত্ত পরিমাপ করা", "প্যারেটো কাম্যতা (Pareto Optimality)-এর প্রান্তিক শর্তাবলি বিশ্লেষণ করা"),
            coreDiscussionBn = """
                আংশিক ভারসাম্য (মার্শাল) কেবল একটি বাজার বিশ্লেষণ করে; সাধারণ ভারসাম্য (ওয়ালরাস) অর্থনীতির সকল বাজারের যুগপৎ ভারসাম্য ব্যাখ্যা করে।
                প্যারেটো কাম্যতা (Pareto Optimality) হলো এমন এক সম্পদ বণ্টন অবস্থা যেখানে কারও কল্যাণ বৃদ্ধি করতে গেলে অন্য কারও কল্যাণ অবশ্যই হ্রাস পায়। এর জন্য বিনিময়ে দক্ষতা, উৎপাদনে দক্ষতা ও পণ্য-মিশ্রণে দক্ষতা (MRSxy = MRTxy) পূরণ হতে হয়।
            """.trimIndent(),
            keyTerms = listOf("Pareto Optimality" to "সমাজকল্যাণের চূড়ান্ত দক্ষ স্তর যেখানে অন্যের ক্ষতি না করে আর কারও উন্নতি সম্ভব নয়।"),
            briefQuestions = listOf("সাধারণ ভারসাম্য তত্ত্বের প্রবক্তা কে?" to "ফরাসি অর্থনীতিবিদ লিও ওয়ালরাস (Léon Walras)।"),
            shortQuestions = listOf("ভোক্তার উদ্বৃত্ত ও উৎপাদকের উদ্বৃত্ত বলতে কী বোঝো?" to "ভোক্তা দিতে প্রস্তুত দাম বিয়োগ প্রকৃত বাজার দাম হলো ভোক্তার উদ্বৃত্ত; বাজার দাম বিয়োগ উৎপাদকের ন্যূনতম গ্রহণযোগ্য দাম হলো উৎপাদকের উদ্বৃত্ত।"),
            broadQuestions = listOf("প্যারেটো কাম্যতার মূল শর্তাবলি এবং সাধারণ ভারসাম্য বিশ্লেষণের গুরুত্ব আলোচনা করো।" to "Edgeworth Box ডায়াগ্রাম -> বিনিময়, উৎপাদন ও সাধারণ দক্ষতার ৩টি শর্ত।")
        )
    )
}
