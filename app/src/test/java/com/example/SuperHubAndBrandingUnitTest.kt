package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.core.AppBrandingCache
import com.example.core.MessMemberExpense
import com.example.core.NuCgpaCourseInput
import com.example.core.SuperToolsEngine
import com.example.data.catalog.HundredFeaturesCatalog
import com.example.data.catalog.SuperBrainCategory
import com.example.data.catalog.SuperToolCategory
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.data.model.AppBrandingConfig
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
class SuperHubAndBrandingUnitTest {

    @Test
    fun catalog_contains_exactly_100_unique_numbered_tools_across_all_8_categories() {
        val all = HundredFeaturesCatalog.allTools
        assertEquals(100, all.size)
        assertEquals((1..100).toList(), all.map { it.number })
        assertEquals(100, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.titleBn.isNotBlank() && it.subtitleBn.isNotBlank() && it.keywords.isNotBlank() })

        SuperToolCategory.entries.forEach { category ->
            val count = all.count { it.category == category }
            assertTrue("Category ${category.key} should have tools", count > 0)
        }
    }

    @Test
    fun universalSuperBrainCatalog_contains_220_unique_features_across_all_12_categories() {
        val all = UniversalSuperBrainCatalog.allFeatures
        assertEquals(220, all.size)
        assertEquals((1..220).toList(), all.map { it.number })
        assertEquals(220, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.title.isNotBlank() && it.description.isNotBlank() && it.targetKey.isNotBlank() })

        assertEquals(12, SuperBrainCategory.entries.size)
        SuperBrainCategory.entries.forEach { cat ->
            val count = all.count { it.category == cat }
            assertTrue("Category ${cat.key} should have 10..20 features, got $count", count in 10..20)
        }
        assertTrue(UniversalSuperBrainCatalog.searchFeatures("invoice").any { it.id == "invoice_generator" })
        assertTrue(UniversalSuperBrainCatalog.searchFeatures("keyboard").any { it.id == "pc_keyboard_simulator" })
    }

    @Test
    fun superToolsEngine_calculates_nu_cgpa_and_ssc_gpa_accurately() {
        val cgpaResult = SuperToolsEngine.calculateNuCgpa(
            listOf(
                NuCgpaCourseInput("PS-101", 4.0, 4.00),
                NuCgpaCourseInput("PS-102", 4.0, 3.50)
            )
        )
        assertEquals(8.0, cgpaResult.totalCredits, 0.001)
        assertEquals(3.75, cgpaResult.cgpa, 0.001)
        assertEquals("A", cgpaResult.letterGrade)
        assertTrue(cgpaResult.divisionBn.contains("প্রথম শ্রেণি"))

        assertEquals("A+" to 4.0, SuperToolsEngine.marksToNuGrade(82.0))
        assertEquals("C" to 2.25, SuperToolsEngine.marksToNuGrade(47.0))

        // BD Board 4th subject bonus: (4 + 4 + 4 + (3.5 - 2)) / 3 = 13.5 / 3 = 4.50
        val sscGpa = SuperToolsEngine.calculateSscHscGpa(listOf(4.0, 4.0, 4.0), 3.5)
        assertEquals(4.50, sscGpa, 0.001)
    }

    @Test
    fun superToolsEngine_calculates_mess_meal_rate_and_settlements() {
        val summary = SuperToolsEngine.calculateMessMealRate(
            listOf(
                MessMemberExpense("রহিম", 3000.0, 40.0),
                MessMemberExpense("করিম", 2000.0, 60.0)
            )
        )
        // Total deposit = 5000, Total meals = 100 => Rate = 50 BDT/meal
        assertEquals(5000.0, summary.totalDepositBdt, 0.01)
        assertEquals(100.0, summary.totalMeals, 0.01)
        assertEquals(50.0, summary.mealRateBdt, 0.01)
        assertEquals(1000.0, summary.settlements[0].netBalanceBdt, 0.01)  // Rahim receives 1000
        assertEquals(-1000.0, summary.settlements[1].netBalanceBdt, 0.01) // Karim owes 1000
    }

    @Test
    fun superToolsEngine_calculates_bd_finance_land_and_gold() {
        // 4-side irregular land: avgLength=100, avgWidth=43.56 => 4356 sqFt => 10.0 decimal
        val land = SuperToolsEngine.calculateIrregularFourSideLand(100.0, 100.0, 43.56, 43.56)
        assertEquals(4356.0, land.sqFeet, 0.1)
        assertEquals(10.0, land.decimalShotangsho, 0.01)

        // Triangle land: 30, 40, 50 right triangle => area 600 sqFt
        val tri = SuperToolsEngine.calculateTriangleLand(30.0, 40.0, 50.0)
        assertNotNull(tri)
        assertEquals(600.0, tri!!.sqFeet, 0.1)

        // bKash App Cash-out 10,000 => 185 BDT fee
        val mfs = SuperToolsEngine.calculateMfsCashOutFee(10_000.0, "bkash_app")
        assertEquals(185.0, mfs.fee, 0.01)
        assertEquals(10_185.0, mfs.totalNeeded, 0.01)

        // Gold: 1 Vori = 11.6638g
        val gold = SuperToolsEngine.convertBdGoldWeight(1.0, 8.0, 0.0, 140_000.0)
        assertEquals(1.5, gold.vori, 0.001)
        assertEquals(17.4957, gold.grams, 0.01)
        assertEquals(210_000.0, gold.totalPriceBdt, 0.1)

        // Zakat 2.5% above nisab
        val zakat = SuperToolsEngine.calculateZakat(200_000.0, 0.0, 0.0, 0.0)
        assertEquals(5_000.0, zakat.second, 0.01)

        // BD Electricity slab bill for 100 units
        val bill = SuperToolsEngine.estimateBdElectricityBill(100.0)
        assertTrue(bill.third > 600.0)
    }

    @Test
    fun superToolsEngine_handles_math_bangla_words_qibla_faraid_and_ict() {
        val exprVal = SuperToolsEngine.evaluateSimpleExpression("(250 * 4) + 150 / 3").getOrThrow()
        assertEquals(1050.0, exprVal, 0.001)

        val quad = SuperToolsEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertEquals(1.0, quad.discriminant, 0.001)
        assertTrue(quad.summaryBn.contains("3.0000") && quad.summaryBn.contains("2.0000"))

        val bnWords = SuperToolsEngine.numberToBanglaWords(12550L)
        assertEquals("বারো হাজার পাঁচ শত পঞ্চাশ", bnWords)
        assertEquals("Twelve Thousand Five Hundred Fifty", SuperToolsEngine.numberToEnglishWords(12550L))

        // Dhaka (23.8103, 90.4125) Qibla bearing is ~277.5 deg
        val qibla = SuperToolsEngine.calculateQiblaAngleDegrees(23.8103, 90.4125)
        assertTrue(qibla in 275.0..280.0)

        // Faraid basic check: 800,000 BDT with wife + 1 son + 1 daughter -> wife gets 100,000; remaining 700,000 split 2:1
        val faraid = SuperToolsEngine.calculateFaraidInheritance(
            estateBdt = 800_000.0,
            sons = 1,
            daughters = 1,
            hasWife = true,
            hasHusband = false,
            hasFather = false,
            hasMother = false
        )
        assertEquals(100_000.0, faraid.wifeShareBdt, 0.01)
        assertEquals(700_000.0 * (2.0 / 3.0), faraid.perSonShareBdt, 1.0)
        assertEquals(700_000.0 * (1.0 / 3.0), faraid.perDaughterShareBdt, 1.0)

        assertTrue(SuperToolsEngine.evaluateLogicGate("XOR", true, false))
        assertFalse(SuperToolsEngine.evaluateLogicGate("XOR", true, true))

        val formattedJson = SuperToolsEngine.formatAndValidateJson("""{"app":"Solucion","count":100}""")
        assertTrue(formattedJson.isSuccess)
    }

    @Test
    fun appBrandingCache_persists_and_loads_custom_name_and_logo() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val custom = AppBrandingConfig(
            appName = "Solución",
            appTagline = "Digital NU Super App",
            appLogoUrl = "https://example.com/logo.png"
        )
        AppBrandingCache.save(context, custom)
        val loaded = AppBrandingCache.load(context)
        assertEquals("Solución", loaded.appName)
        assertEquals("Digital NU Super App", loaded.appTagline)
        assertEquals("https://example.com/logo.png", loaded.appLogoUrl)

        AppBrandingCache.save(context, AppBrandingConfig(appName = "", appTagline = "", appLogoUrl = ""))
        val fallback = AppBrandingCache.load(context)
        assertEquals("Solución", fallback.appName)
        assertEquals("One App. Unlimited Intelligence.", fallback.appTagline)
        assertNotNull(context.resources.getDrawable(R.drawable.ic_solucion_logo, null))
    }
}
