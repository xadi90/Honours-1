package com.example

import com.example.core.AppSecurityGuard
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.ExamResultsCatalog
import com.example.data.catalog.NuFullBookContentBuilder
import com.example.data.catalog.NuHonoursBookCatalog
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.library.toBanglaDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NuLibraryAndResultsUnitTest {

    @Test
    fun allHonoursDepartments_haveBooksAcrossAllFourYears() {
        val books = NuHonoursBookCatalog.allHonoursBooks
        assertTrue("Expected at least 150 NU Honours books, found ${books.size}", books.size >= 150)

        AcademicSeedCatalog.defaultDepartments.forEach { dept ->
            val deptBooks = books.filter { it.departmentId == dept.id }
            assertTrue("Missing books for ${dept.id}", deptBooks.isNotEmpty())
            val yearsCovered = deptBooks.map { it.yearNumber }.toSet()
            assertEquals("Department ${dept.id} should cover years 1..4", setOf(1L, 2L, 3L, 4L), yearsCovered)
        }
    }

    @Test
    fun starterPdfs_hasUniqueIdsAndHigherSeedVersion() {
        val all = AcademicSeedCatalog.starterPdfs
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(AcademicSeedCatalog.PDF_SEED_VERSION >= 3L)
        assertTrue(all.any { it.courseCode == "211901" && it.departmentId == "political_science" })
        assertTrue(all.any { it.courseCode == "211501" && it.title.contains("স্বাধীন বাংলাদেশের") })
    }

    @Test
    fun fullBookContentBuilder_returnsMultiChapterBookAndPdfTextForEveryBook() {
        NuHonoursBookCatalog.allHonoursBooks.take(30).forEach { book ->
            val chapters = NuFullBookContentBuilder.buildFullBookChapters(book)
            assertTrue("Book ${book.id} should have >= 6 chapters", chapters.size >= 6)
            chapters.forEach { ch ->
                assertTrue(ch.titleBn.isNotBlank())
                assertTrue(ch.coreDiscussionBn.length > 80)
                assertTrue(ch.briefQuestions.isNotEmpty())
                assertTrue(ch.shortQuestions.isNotEmpty())
                assertTrue(ch.broadQuestions.isNotEmpty())
            }
            val pdfString = NuFullBookContentBuilder.toFullTextbookPdfString(book, chapters)
            assertTrue("Generated full book PDF string too short for ${book.id}", pdfString.length > 2500)
        }
    }

    @Test
    fun examResultsCatalog_hasVerifiedHttpsPortalsAndHelpers() {
        assertTrue(ExamResultsCatalog.portals.size >= 8)
        ExamResultsCatalog.portals.forEach { portal ->
            assertNotNull("Primary URL must be safe HTTPS: ${portal.url}", AppSecurityGuard.sanitizeHttpsUrl(portal.url))
            if (portal.secondaryUrl.isNotBlank()) {
                assertNotNull("Secondary URL must be safe HTTPS: ${portal.secondaryUrl}", AppSecurityGuard.sanitizeHttpsUrl(portal.secondaryUrl))
            }
        }
        assertEquals("HSC DHA 104522 2026", ExamResultsCatalog.buildBoardSmsText("hsc", "dha", "104522", "2026"))
        assertTrue(ExamResultsCatalog.nuLetterGradeForCgpa(3.80).startsWith("A "))
        assertTrue(ExamResultsCatalog.nuLetterGradeForCgpa(4.00).startsWith("A+"))
    }

    @Test
    fun nuFormattingAndRoutes_produceExpectedOutputs() {
        assertEquals("২১১৯০১", toBanglaDigits("211901"))
        assertEquals("department_pdfs/political_science?year=2", AppRoutes.departmentPdfs("political_science", 2))
        assertEquals("full_book_reader/book_political_science_1_211901", AppRoutes.fullBookReader("book_political_science_1_211901"))
    }

    @Test
    fun nuCourseCodeHelpers_normalizeBengaliDigitsMatchAndSortByCode() {
        assertEquals("211901", NuHonoursBookCatalog.normalizeDigits("২১১৯০১"))
        assertEquals("211501", NuHonoursBookCatalog.normalizeDigits("২১১৫০১"))

        val books = NuHonoursBookCatalog.allHonoursBooks
        val firstYearPol = books.filter { it.departmentId == "political_science" && it.yearNumber == 1L }
        assertTrue(firstYearPol.isNotEmpty())
        val codes = firstYearPol.mapNotNull { it.courseCode.toIntOrNull() }
        assertEquals(codes.sorted(), codes)

        val targetBook = books.first { it.courseCode == "211901" }
        assertTrue(NuHonoursBookCatalog.matchesBookQuery(targetBook, "২১১৯০১"))
        assertTrue(NuHonoursBookCatalog.matchesBookQuery(targetBook, "211901"))

        assertTrue(books.any { it.departmentId == "english" && it.courseCode == "211501" })
        assertTrue(books.any { it.departmentId == "economics" && it.courseCode == "221109" })
        assertTrue(AcademicSeedCatalog.starterSubjects.all { it.courseCode.all(Char::isDigit) && it.courseCode.length == 6 })
    }

    @Test
    fun commerceAndHistoryFlagshipBooks_haveAccurateNuChapterCountsAndSubChapters() {
        val books = NuHonoursBookCatalog.allHonoursBooks
        val mgmtBooks = books.filter { it.departmentId == "management" && it.yearNumber == 1L }
        assertTrue("Expected Management 1st year books", mgmtBooks.size >= 6)

        val expectedCounts = mapOf(
            "212601" to 6,
            "212603" to 8,
            "212605" to 17,
            "212607" to 7,
            "212609" to 10,
            "211501" to 11
        )
        expectedCounts.forEach { (code, count) ->
            val book = mgmtBooks.first { it.courseCode == code }
            val chapters = NuFullBookContentBuilder.buildFullBookChapters(book)
            assertEquals("Unexpected chapter count for $code (${book.title})", count, chapters.size)
            assertEquals(count, NuFullBookContentBuilder.getChapterCount(book))
        }

        val accBook = mgmtBooks.first { it.courseCode == "212605" }
        val accChapters = NuFullBookContentBuilder.buildFullBookChapters(accBook)
        assertTrue(accChapters.any { it.displayCodeBn() == "৭.১" })
        assertTrue(accChapters.any { it.displayCodeBn() == "১০.২" })
        val accPdfText = NuFullBookContentBuilder.toFullTextbookPdfString(accBook, accChapters)
        assertTrue(accPdfText.contains("অধ্যায়-৭.১"))

        // Check accounting department 212501 also gets the 17-chapter accounting syllabus
        val accDeptBook = books.first { it.departmentId == "accounting" && it.courseCode == "212501" }
        assertEquals(17, NuFullBookContentBuilder.buildFullBookChapters(accDeptBook).size)
    }

    @Test
    fun adminPdfMetadataAndBrandingDefaults_workAsExpected() {
        assertTrue(AcademicSeedCatalog.pdfCategories.contains("Question & Answer PDF"))

        val customPdf = com.example.data.model.PdfResource(
            id = "admin_pdf_001",
            departmentId = "political_science",
            departmentName = "রাষ্ট্রবিজ্ঞান",
            yearNumber = 2L,
            subjectName = "Constitutional Law",
            courseCode = "221901",
            title = "সাংবিধানিক আইন",
            titleEn = "Constitutional Law of Bangladesh",
            category = "Question & Answer PDF",
            pdfUrl = "https://firebasestorage.googleapis.com/v0/b/demo/o/books%2Fadmin_pdf_001%2Fbook.pdf",
            storagePath = "books/admin_pdf_001/book.pdf",
            coverImageUrl = "https://firebasestorage.googleapis.com/v0/b/demo/o/book_covers%2Fadmin_pdf_001%2Fcover.jpg",
            chapterCount = 14L
        )
        assertEquals(14, NuFullBookContentBuilder.getChapterCount(customPdf))
        assertEquals("Constitutional Law of Bangladesh", customPdf.titleEn)
        assertEquals("books/admin_pdf_001/book.pdf", customPdf.storagePath)

        val defaultBranding = com.example.data.model.AppBrandingConfig()
        assertEquals("Solución", defaultBranding.appName)
        assertEquals("One App. Unlimited Intelligence.", defaultBranding.appTagline)
    }
}


