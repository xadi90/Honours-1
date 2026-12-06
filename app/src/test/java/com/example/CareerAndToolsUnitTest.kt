package com.example

import com.example.core.AppSecurityGuard
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.AttendanceCourse
import com.example.data.model.CvDraftInput
import com.example.data.model.JobCategoryFilter
import com.example.data.repository.SuperAppRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CareerAndToolsUnitTest {

    @Test
    fun `gov job age calculator computes exact years months days across leap year borrow`() {
        val result = SuperAppRepository.calculateGovJobAge("2000-02-29", "2026-03-01")
        assertTrue(result.isValid)
        assertEquals(26, result.years)
        assertEquals(0, result.months)
        assertEquals(0, result.days)
        assertTrue(result.standardGovtEligible)

        val twoDayResult = SuperAppRepository.calculateGovJobAge("2000-02-28", "2026-03-02")
        assertTrue(twoDayResult.isValid)
        assertEquals(26, twoDayResult.years)
        assertEquals(0, twoDayResult.months)
        assertEquals(2, twoDayResult.days)
    }

    @Test
    fun `gov job age calculator enforces 32 year standard cutoff boundary`() {
        val exact32 = SuperAppRepository.calculateGovJobAge("1994-12-05", "2026-12-05")
        assertTrue(exact32.isValid)
        assertEquals(32, exact32.years)
        assertEquals(0, exact32.months)
        assertEquals(0, exact32.days)
        assertTrue(exact32.standardGovtEligible)

        val over32 = SuperAppRepository.calculateGovJobAge("1994-12-04", "2026-12-05")
        assertTrue(over32.isValid)
        assertEquals(32, over32.years)
        assertEquals(1, over32.days)
        assertFalse(over32.standardGovtEligible)
    }

    @Test
    fun `gov job age calculator rejects invalid or inverted dates`() {
        assertFalse(SuperAppRepository.calculateGovJobAge("not-a-date", "2026-12-05").isValid)
        assertFalse(SuperAppRepository.calculateGovJobAge("2027-01-01", "2026-12-05").isValid)
    }

    @Test
    fun `prothom alo chakri json parser extracts stories builds media url and blocks http`() {
        val sampleJson = """
            {
              "items": [
                {
                  "story": {
                    "id": "story_1",
                    "headline": "বাংলাদেশ ব্যাংকে সিনিয়র অফিসার পদে নিয়োগ",
                    "url": "https://www.prothomalo.com/chakri/bank-job",
                    "hero-image-s3-key": "prothomalo-bangla/2026/sample.jpg",
                    "published-at": 1796438782038,
                    "seo": { "meta-keywords": ["ব্যাংক চাকরি"] }
                  }
                },
                {
                  "story": {
                    "id": "story_insecure",
                    "headline": "Insecure link should drop",
                    "url": "http://insecure.example.com/job",
                    "published-at": 1796438782038
                  }
                },
                {
                  "story": {
                    "id": "story_2",
                    "headline": "প্রাথমিক বিদ্যালয়ে সহকারী শিক্ষক নিয়োগ",
                    "url": "https://www.prothomalo.com/chakri/primary-teacher",
                    "published-at": 1796438782000
                  }
                }
              ]
            }
        """.trimIndent()

        val parsed = SuperAppRepository.parseProthomAloChakriJson(sampleJson)
        assertEquals(2, parsed.size)
        assertEquals("https://media.prothomalo.com/prothomalo-bangla/2026/sample.jpg", parsed[0].imageUrl)
        assertEquals(JobCategoryFilter.BANK, parsed[0].category)
        assertEquals(JobCategoryFilter.TEACHING, parsed[1].category)
    }

    @Test
    fun `rss parser parses cdata media thumbnail and drops insecure links`() {
        val rssXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <item>
                  <title><![CDATA[জাতীয় বিশ্ববিদ্যালয়ে পরীক্ষা সংক্রান্ত বিজ্ঞপ্তি]]></title>
                  <link>https://www.risingbd.com/campus/news/12345</link>
                  <description><![CDATA[<p>বিস্তারিত নোটিশ প্রকাশিত &amp; আপডেট।</p>]]></description>
                  <pubDate>Sat, 05 Dec 2026 18:35:37 +06:00</pubDate>
                  <media:thumbnail url="https://ichef.bbci.co.uk/test/thumb.jpg"/>
                </item>
                <item>
                  <title>Http blocked</title>
                  <link>http://example.com/bad</link>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val entries = SuperAppRepository.parseRssFeedXml(rssXml)
        assertEquals(1, entries.size)
        assertEquals("জাতীয় বিশ্ববিদ্যালয়ে পরীক্ষা সংক্রান্ত বিজ্ঞপ্তি", entries[0].title)
        assertEquals("বিস্তারিত নোটিশ প্রকাশিত & আপডেট।", entries[0].summary)
        assertEquals("https://ichef.bbci.co.uk/test/thumb.jpg", entries[0].imageUrl)
        assertTrue(entries[0].publishedEpochMs > 0L)
    }

    @Test
    fun `attendance course computes 75 percent deficit and safe skip budget`() {
        val lowCourse = AttendanceCourse("c1", "Political Thought", attended = 6, totalClasses = 10)
        assertEquals(60f, lowCourse.percentage, 0.1f)
        // (6 + x) / (10 + x) >= 0.75 => 6 + x >= 7.5 + 0.75x => 0.25x >= 1.5 => x >= 6
        assertEquals(6, lowCourse.classesNeededFor75())
        assertEquals(0, lowCourse.safeSkipsAvailable())

        val safeCourse = AttendanceCourse("c2", "Constitutional Law", attended = 16, totalClasses = 20)
        assertEquals(80f, safeCourse.percentage, 0.1f)
        assertEquals(0, safeCourse.classesNeededFor75())
        // 16 / (20 + s) >= 0.75 => 21.33 - 20 = 1 safe skip
        assertEquals(1, safeCourse.safeSkipsAvailable())
    }

    @Test
    fun `cv formatter and catalog urls pass security guard`() {
        val cv = SuperAppRepository.formatCvText(
            CvDraftInput(
                fullName = "Md. Rahim Uddin",
                department = "Political Science",
                cgpaOrResult = "3.68"
            )
        )
        assertTrue(cv.contains("Md. Rahim Uddin"))
        assertTrue(cv.contains("Political Science"))
        assertTrue(cv.contains("3.68"))

        SuperAppCatalog.officialJobPortals.forEach { portal ->
            assertNotNull("Unsafe job portal URL: ${portal.url}", AppSecurityGuard.sanitizeHttpsUrl(portal.url))
        }
        SuperAppCatalog.civicPortals.forEach { civic ->
            assertNotNull("Unsafe civic URL: ${civic.url}", AppSecurityGuard.sanitizeHttpsUrl(civic.url))
        }
        SuperAppCatalog.emergencyHelplines.forEach { help ->
            assertNotNull("Invalid tel URI: ${help.number}", AppSecurityGuard.sanitizeActionUri("tel:${help.number}"))
        }
    }

    @Test
    fun `finance and health calculators produce accurate metrics`() {
        val land = com.example.ui.screens.tools.FinanceAndHealthCalculator.convertLandArea(100.0, "decimal")
        assertEquals(43560.0, land.sqFeet, 0.01)
        assertEquals(1.0, land.acre, 0.001)
        assertEquals(60.5, land.katha, 0.01)

        val zeroInterestEmi = com.example.ui.screens.tools.FinanceAndHealthCalculator.calculateLoanEmi(12000.0, 0.0, 12)
        assertEquals(1000.0, zeroInterestEmi.monthlyEmi, 0.01)
        assertEquals(0.0, zeroInterestEmi.totalInterest, 0.01)

        val bankEmi = com.example.ui.screens.tools.FinanceAndHealthCalculator.calculateLoanEmi(100000.0, 12.0, 12)
        assertEquals(8884.88, bankEmi.monthlyEmi, 1.0)
        assertTrue(bankEmi.totalInterest > 6000.0)

        val bmi = com.example.ui.screens.tools.FinanceAndHealthCalculator.calculateBmi(65.0, 170.0)
        assertTrue(bmi.bmi in 22.0..23.0)
        assertTrue(bmi.categoryBn.contains("Normal"))
        assertTrue(bmi.dailyWaterLiters >= 2.0)
    }

    @Test
    fun `expanded super app catalog contains districts templates and bcs vocab`() {
        assertTrue(SuperAppCatalog.bangladeshDistricts.size >= 18)
        assertTrue(SuperAppCatalog.applicationTemplates.size >= 3)
        assertTrue(SuperAppCatalog.bcsVocabItems.size >= 8)
        assertTrue(SuperAppCatalog.civicPortals.size >= 10)
    }
}

