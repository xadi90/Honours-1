package com.example.core

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class NuCgpaCourseInput(
    val title: String,
    val credits: Double,
    val gradePoint: Double
)

data class NuCgpaResult(
    val totalCredits: Double,
    val cgpa: Double,
    val letterGrade: String,
    val divisionBn: String
)

data class MessMemberExpense(
    val name: String,
    val depositBdt: Double,
    val meals: Double
)

data class MessSettlement(
    val name: String,
    val mealCostBdt: Double,
    val netBalanceBdt: Double // + means will receive, - means owes
)

data class MessSummaryResult(
    val totalDepositBdt: Double,
    val totalMeals: Double,
    val mealRateBdt: Double,
    val settlements: List<MessSettlement>
)

data class StatsSummary(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val min: Double,
    val max: Double,
    val stdDev: Double
)

data class QuadraticSolution(
    val discriminant: Double,
    val summaryBn: String
)

data class IrregularLandResult(
    val sqFeet: Double,
    val sqMeters: Double,
    val decimalShotangsho: Double,
    val katha: Double,
    val bigha: Double
)

data class MfsFeeResult(
    val providerLabel: String,
    val amount: Double,
    val fee: Double,
    val totalNeeded: Double,
    val netReceivedIfDeducted: Double
)

data class BdGoldResult(
    val grams: Double,
    val vori: Double,
    val ana: Double,
    val totalPriceBdt: Double
)

data class FaraidShareResult(
    val wifeShareBdt: Double,
    val husbandShareBdt: Double,
    val perSonShareBdt: Double,
    val perDaughterShareBdt: Double,
    val fatherShareBdt: Double,
    val motherShareBdt: Double,
    val summaryNotes: String
)

object SuperToolsEngine {

    // 1. NU Honors CGPA & Grading
    fun calculateNuCgpa(courses: List<NuCgpaCourseInput>): NuCgpaResult {
        val valid = courses.filter { it.credits > 0.0 }
        if (valid.isEmpty()) return NuCgpaResult(0.0, 0.0, "F", "তথ্য দিন")
        val totalCredits = valid.sumOf { it.credits }
        val weightedSum = valid.sumOf { it.credits * it.gradePoint.coerceIn(0.0, 4.0) }
        val cgpa = (weightedSum / totalCredits).coerceIn(0.0, 4.0)
        val letter = gradePointToLetter(cgpa)
        val division = when {
            cgpa >= 3.00 -> "প্রথম শ্রেণি (First Class Equivalent)"
            cgpa >= 2.25 -> "দ্বিতীয় শ্রেণি (Second Class Equivalent)"
            cgpa >= 2.00 -> "তৃতীয় শ্রেণি (Pass Class)"
            else -> "অকৃতকার্য / পুনঃপরীক্ষা (Retake Required)"
        }
        return NuCgpaResult(totalCredits, cgpa, letter, division)
    }

    fun gradePointToLetter(gp: Double): String = when {
        gp >= 4.00 -> "A+"
        gp >= 3.75 -> "A"
        gp >= 3.50 -> "A-"
        gp >= 3.25 -> "B+"
        gp >= 3.00 -> "B"
        gp >= 2.75 -> "B-"
        gp >= 2.50 -> "C+"
        gp >= 2.25 -> "C"
        gp >= 2.00 -> "D"
        else -> "F"
    }

    fun marksToNuGrade(marks: Double): Pair<String, Double> {
        val m = marks.coerceIn(0.0, 100.0)
        return when {
            m >= 80.0 -> "A+" to 4.00
            m >= 75.0 -> "A" to 3.75
            m >= 70.0 -> "A-" to 3.50
            m >= 65.0 -> "B+" to 3.25
            m >= 60.0 -> "B" to 3.00
            m >= 55.0 -> "B-" to 2.75
            m >= 50.0 -> "C+" to 2.50
            m >= 45.0 -> "C" to 2.25
            m >= 40.0 -> "D" to 2.00
            else -> "F" to 0.00
        }
    }

    fun calculateSscHscGpa(mainGradePoints: List<Double>, optionalFourthSubjectGp: Double?): Double {
        if (mainGradePoints.isEmpty()) return 0.0
        if (mainGradePoints.any { it <= 0.0 }) return 0.0
        val baseSum = mainGradePoints.sum()
        val bonus = if (optionalFourthSubjectGp != null && optionalFourthSubjectGp > 2.0) {
            optionalFourthSubjectGp - 2.0
        } else 0.0
        return ((baseSum + bonus) / mainGradePoints.size).coerceAtMost(5.0)
    }

    // 2. Text Stats, Citation, Roman Numerals, Revision Dates
    fun analyzeTextStats(text: String): Triple<Int, Int, Int> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Triple(0, 0, 0)
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val charsNoSpaces = text.count { !it.isWhitespace() }
        val sentences = trimmed.split(Regex("[।.!?]+")).filter { it.isNotBlank() }.size.coerceAtLeast(1)
        return Triple(words, charsNoSpaces, sentences)
    }

    fun buildCitation(author: String, year: String, title: String, publisher: String, isApa: Boolean): String {
        val a = author.trim().ifBlank { "Author" }
        val y = year.trim().ifBlank { "2026" }
        val t = title.trim().ifBlank { "Academic Book Title" }
        val p = publisher.trim().ifBlank { "Dhaka: National University Press" }
        return if (isApa) {
            "$a ($y). $t. $p."
        } else {
            "$a. $t. $p, $y."
        }
    }

    fun toRomanNumeral(num: Int): String {
        if (num !in 1..3999) return "১ থেকে ৩৯৯৯ এর মধ্যে সংখ্যা দিন"
        val values = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
        val symbols = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
        var n = num
        val sb = StringBuilder()
        for (i in values.indices) {
            while (n >= values[i]) {
                n -= values[i]
                sb.append(symbols[i])
            }
        }
        return sb.toString()
    }

    fun nextSpacedRevisionDates(startCalendar: Calendar = Calendar.getInstance()): List<Pair<String, String>> {
        val fmt = SimpleDateFormat("dd MMM yyyy (EEE)", Locale.getDefault())
        val offsets = listOf(1 to "১ম রিভিশন (২৪ ঘণ্টা)", 3 to "২য় রিভিশন (৩য় দিন)", 7 to "৩য় রিভিশন (৭ম দিন)", 21 to "চূড়ান্ত রিভিশন (২১তম দিন)")
        return offsets.map { (days, label) ->
            val c = (startCalendar.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, days) }
            label to fmt.format(c.time)
        }
    }

    // 3. Math & Mess Calculators
    fun evaluateSimpleExpression(expr: String): Result<Double> = runCatching {
        val cleaned = expr.replace("×", "*").replace("÷", "/").replace(" ", "")
        require(cleaned.isNotEmpty()) { "সংখ্যা ও চিহ্ন দিন" }
        ExpressionParser(cleaned).parse()
    }

    private class ExpressionParser(private val s: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < s.length) s[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            require(pos >= s.length) { "অবৈধ চিহ্ন: ${ch.toChar()}" }
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> {
                        val d = parseFactor()
                        require(d != 0.0) { "শূন্য দিয়ে ভাগ করা যায় না" }
                        x / d
                    }
                    eat('%'.code) -> {
                        val d = parseFactor()
                        require(d != 0.0) { "শূন্য দিয়ে ভাগ করা যায় না" }
                        x % d
                    }
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            val startPos = pos
            var x: Double
            if (eat('('.code)) {
                x = parseExpression()
                require(eat(')'.code)) { "বন্ধনী ')' পাওয়া যায়নি" }
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = s.substring(startPos, pos).toDoubleOrNull() ?: error("অবৈধ সংখ্যা")
            } else {
                error("হিসাবে ভুল ফরম্যাট")
            }
            if (eat('^'.code)) x = x.pow(parseFactor())
            return x
        }
    }

    fun calculateMessMealRate(members: List<MessMemberExpense>): MessSummaryResult {
        val totalDeposit = members.sumOf { it.depositBdt.coerceAtLeast(0.0) }
        val totalMeals = members.sumOf { it.meals.coerceAtLeast(0.0) }
        val mealRate = if (totalMeals > 0.0) totalDeposit / totalMeals else 0.0
        val settlements = members.map { m ->
            val cost = m.meals.coerceAtLeast(0.0) * mealRate
            val net = m.depositBdt.coerceAtLeast(0.0) - cost
            MessSettlement(m.name.ifBlank { "সদস্য" }, cost, net)
        }
        return MessSummaryResult(totalDeposit, totalMeals, mealRate, settlements)
    }

    fun calculateStats(numbers: List<Double>): StatsSummary? {
        if (numbers.isEmpty()) return null
        val sorted = numbers.sorted()
        val count = sorted.size
        val sum = sorted.sum()
        val mean = sum / count
        val median = if (count % 2 == 0) {
            (sorted[count / 2 - 1] + sorted[count / 2]) / 2.0
        } else {
            sorted[count / 2]
        }
        val variance = sorted.sumOf { (it - mean).pow(2) } / count
        return StatsSummary(
            count = count,
            sum = sum,
            mean = mean,
            median = median,
            min = sorted.first(),
            max = sorted.last(),
            stdDev = sqrt(variance)
        )
    }

    fun gcd(a: Long, b: Long): Long {
        var x = abs(a)
        var y = abs(b)
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0L) 1L else x
    }

    fun lcm(a: Long, b: Long): Long {
        if (a == 0L || b == 0L) return 0L
        return abs(a / gcd(a, b) * b)
    }

    fun isPrime(n: Long): Boolean {
        if (n < 2L) return false
        if (n == 2L || n == 3L) return true
        if (n % 2L == 0L || n % 3L == 0L) return false
        var i = 5L
        while (i * i <= n) {
            if (n % i == 0L || n % (i + 2L) == 0L) return false
            i += 6L
        }
        return true
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): QuadraticSolution {
        if (abs(a) < 1e-9) {
            return if (abs(b) < 1e-9) {
                QuadraticSolution(0.0, "a এবং b শূন্য হতে পারবে না।")
            } else {
                QuadraticSolution(0.0, String.format(Locale.US, "সরল সমীকরণ: x = %.4f", -c / b))
            }
        }
        val d = b * b - 4.0 * a * c
        val msg = when {
            d > 0 -> {
                val x1 = (-b + sqrt(d)) / (2.0 * a)
                val x2 = (-b - sqrt(d)) / (2.0 * a)
                String.format(Locale.US, "দুইটি বাস্তব মূল:\nx₁ = %.4f\nx₂ = %.4f", x1, x2)
            }
            d == 0.0 -> {
                val x = -b / (2.0 * a)
                String.format(Locale.US, "একটি সমান বাস্তব মূল:\nx = %.4f", x)
            }
            else -> {
                val real = -b / (2.0 * a)
                val imag = sqrt(-d) / (2.0 * a)
                String.format(Locale.US, "জটিল মূল:\nx₁ = %.3f + %.3fi\nx₂ = %.3f - %.3fi", real, imag, real, imag)
            }
        }
        return QuadraticSolution(d, msg)
    }

    fun estimateBdElectricityBill(unitsKwh: Double): Triple<Double, Double, Double> {
        // Approximate Bangladesh DESCO/PDB/REB residential slab rates + VAT (5%) + demand charge
        var u = unitsKwh.coerceAtLeast(0.0)
        var energyCost = 0.0
        val slabs = listOf(
            75.0 to 5.26,
            125.0 to 7.20,
            100.0 to 7.59,
            100.0 to 8.02,
            200.0 to 12.67
        )
        for ((limit, rate) in slabs) {
            if (u <= 0.0) break
            val slice = minOf(u, limit)
            energyCost += slice * rate
            u -= slice
        }
        if (u > 0.0) energyCost += u * 14.61
        val demandAndMeter = if (unitsKwh > 0.0) 84.0 else 0.0
        val subTotal = energyCost + demandAndMeter
        val vat = subTotal * 0.05
        return Triple(energyCost, vat, subTotal + vat)
    }

    // 4. Bangladesh Finance, Zakat, Bkash/Nagad, Gold & Tax
    fun calculateDpsMaturity(monthlyDeposit: Double, annualRatePercent: Double, months: Int): Triple<Double, Double, Double> {
        val m = monthlyDeposit.coerceAtLeast(0.0)
        val n = months.coerceAtLeast(1)
        val r = (annualRatePercent.coerceAtLeast(0.0) / 100.0) / 12.0
        val totalDeposited = m * n
        val maturity = if (r == 0.0) totalDeposited else {
            m * (((1.0 + r).pow(n.toDouble()) - 1.0) / r) * (1.0 + r)
        }
        return Triple(totalDeposited, maturity - totalDeposited, maturity)
    }

    fun calculateFdrReturn(principal: Double, annualRatePercent: Double, months: Int, taxPercent: Double = 10.0): Triple<Double, Double, Double> {
        val p = principal.coerceAtLeast(0.0)
        val years = months.coerceAtLeast(1) / 12.0
        val grossInterest = p * (annualRatePercent.coerceAtLeast(0.0) / 100.0) * years
        val tax = grossInterest * (taxPercent.coerceIn(0.0, 30.0) / 100.0)
        val netInterest = (grossInterest - tax).coerceAtLeast(0.0)
        return Triple(grossInterest, tax, p + netInterest)
    }

    fun calculateZakat(
        cashAndBank: Double,
        goldSilverValue: Double,
        businessStock: Double,
        debtsPayable: Double,
        nisabThresholdBdt: Double = 95_000.0
    ): Pair<Double, Double> {
        val netWealth = (cashAndBank + goldSilverValue + businessStock - debtsPayable).coerceAtLeast(0.0)
        val zakatDue = if (netWealth >= nisabThresholdBdt) netWealth * 0.025 else 0.0
        return netWealth to zakatDue
    }

    fun calculateMfsCashOutFee(amountBdt: Double, providerCode: String): MfsFeeResult {
        val amt = amountBdt.coerceAtLeast(0.0)
        val (label, rate) = when (providerCode) {
            "bkash_app" -> "bKash অ্যাপ/প্রিয় এজেন্ট (১.৮৫%)" to 0.0185
            "bkash_priyo" -> "bKash প্রিয় এজেন্ট (১.৪৯%)" to 0.0149
            "nagad_app" -> "Nagad অ্যাপ (১.১৪৯%)" to 0.01149
            "nagad_ussd" -> "Nagad *167# (১.৪৯%)" to 0.0149
            "rocket_agent" -> "Rocket এজেন্ট (১.৮০%)" to 0.0180
            "rocket_dbbl" -> "Rocket DBBL ATM (০.৯০%)" to 0.0090
            else -> "সাধারণ এজেন্ট (১.৮৫%)" to 0.0185
        }
        val fee = amt * rate
        return MfsFeeResult(
            providerLabel = label,
            amount = amt,
            fee = fee,
            totalNeeded = amt + fee,
            netReceivedIfDeducted = (amt - fee).coerceAtLeast(0.0)
        )
    }

    fun convertBdGoldWeight(vori: Double, ana: Double, rotti: Double, pricePerVoriBdt: Double): BdGoldResult {
        // 1 Vori = 16 Ana = 96 Rotti = 11.6638 grams
        val totalVori = vori.coerceAtLeast(0.0) +
            (ana.coerceAtLeast(0.0) / 16.0) +
            (rotti.coerceAtLeast(0.0) / 96.0)
        val grams = totalVori * 11.6638
        val totalPrice = totalVori * pricePerVoriBdt.coerceAtLeast(0.0)
        return BdGoldResult(grams = grams, vori = totalVori, ana = totalVori * 16.0, totalPriceBdt = totalPrice)
    }

    fun estimateBdAnnualTax(annualIncomeBdt: Double, isFemaleOrSenior: Boolean = false): Triple<Double, Double, Double> {
        val threshold = if (isFemaleOrSenior) 400_000.0 else 350_000.0
        var rem = (annualIncomeBdt - threshold).coerceAtLeast(0.0)
        if (rem <= 0.0) return Triple(annualIncomeBdt, 0.0, 0.0)
        var tax = 0.0
        val slabs = listOf(100_000.0 to 0.05, 400_000.0 to 0.10, 500_000.0 to 0.15, 500_000.0 to 0.20)
        for ((limit, rate) in slabs) {
            if (rem <= 0.0) break
            val part = minOf(rem, limit)
            tax += part * rate
            rem -= part
        }
        if (rem > 0.0) tax += rem * 0.25
        return Triple(annualIncomeBdt - threshold, tax, tax / 12.0)
    }

    // 5. Irregular Land (4 sides / 3 sides Heron's formula) & Unit Converters
    fun calculateIrregularFourSideLand(northFt: Double, southFt: Double, eastFt: Double, westFt: Double): IrregularLandResult {
        val avgLength = (northFt.coerceAtLeast(0.0) + southFt.coerceAtLeast(0.0)) / 2.0
        val avgWidth = (eastFt.coerceAtLeast(0.0) + westFt.coerceAtLeast(0.0)) / 2.0
        val sqFt = avgLength * avgWidth
        return sqFeetToLandUnits(sqFt)
    }

    fun calculateTriangleLand(aFt: Double, bFt: Double, cFt: Double): IrregularLandResult? {
        val a = aFt.coerceAtLeast(0.0)
        val b = bFt.coerceAtLeast(0.0)
        val c = cFt.coerceAtLeast(0.0)
        if (a + b <= c || a + c <= b || b + c <= a) return null
        val s = (a + b + c) / 2.0
        val sqFt = sqrt((s * (s - a) * (s - b) * (s - c)).coerceAtLeast(0.0))
        return sqFeetToLandUnits(sqFt)
    }

    private fun sqFeetToLandUnits(sqFt: Double): IrregularLandResult = IrregularLandResult(
        sqFeet = sqFt,
        sqMeters = sqFt * 0.092903,
        decimalShotangsho = sqFt / 435.6,
        katha = sqFt / 720.0,
        bigha = sqFt / 14400.0
    )

    fun convertGenericUnit(value: Double, fromFactorToBase: Double, toFactorToBase: Double): Double {
        if (toFactorToBase == 0.0) return 0.0
        return (value * fromFactorToBase) / toFactorToBase
    }

    fun convertTemperature(value: Double, fromUnit: String, toUnit: String): Double {
        val celsius = when (fromUnit) {
            "F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }
        return when (toUnit) {
            "F" -> (celsius * 9.0 / 5.0) + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }

    // 6. Health & Lifestyle Calculations
    fun calculateBmrTdee(weightKg: Double, heightCm: Double, ageYears: Int, isMale: Boolean, activityMultiplier: Double): Pair<Double, Double> {
        val base = 10.0 * weightKg.coerceIn(20.0, 250.0) +
            6.25 * heightCm.coerceIn(90.0, 240.0) -
            5.0 * ageYears.coerceIn(10, 100) +
            if (isMale) 5.0 else -161.0
        val bmr = base.coerceAtLeast(800.0)
        val tdee = bmr * activityMultiplier.coerceIn(1.2, 2.0)
        return bmr to tdee
    }

    fun calculateSleepCyclesFromBedtime(bedHour24: Int, bedMin: Int): List<String> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, bedHour24.coerceIn(0, 23))
            set(Calendar.MINUTE, bedMin.coerceIn(0, 59))
            add(Calendar.MINUTE, 15) // ~15 mins to fall asleep
        }
        val fmt = SimpleDateFormat("hh:mm a", Locale.US)
        return (3..6).map { cycles ->
            val target = (cal.clone() as Calendar).apply { add(Calendar.MINUTE, cycles * 90) }
            "${cycles}টি চক্র (${String.format(Locale.US, "%.1f", cycles * 1.5)} ঘণ্টা): ${fmt.format(target.time)}"
        }
    }

    fun calculateBodyFatNavy(isMale: Boolean, heightCm: Double, waistCm: Double, neckCm: Double, hipCm: Double = 90.0): Double {
        val h = heightCm.coerceIn(100.0, 240.0)
        val n = neckCm.coerceIn(20.0, 70.0)
        return if (isMale) {
            val diff = (waistCm - n).coerceAtLeast(10.0)
            (495.0 / (1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(h)) - 450.0).coerceIn(3.0, 60.0)
        } else {
            val diff = (waistCm + hipCm - n).coerceAtLeast(20.0)
            (495.0 / (1.29579 - 0.35004 * log10(diff) + 0.22100 * log10(h)) - 450.0).coerceIn(8.0, 65.0)
        }
    }

    // 7. Bangla & English Number to Words + Password Generator
    fun numberToEnglishWords(n: Long): String {
        if (n == 0L) return "Zero"
        if (n < 0L) return "Minus ${numberToEnglishWords(-n)}"
        val units = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")

        fun underThousand(num: Long): String = buildString {
            val h = num / 100
            val rem = num % 100
            if (h > 0) append("${units[h.toInt()]} Hundred ")
            if (rem in 1..19) append(units[rem.toInt()])
            else if (rem >= 20) {
                append(tens[(rem / 10).toInt()])
                if (rem % 10 > 0) append(" ${units[(rem % 10).toInt()]}")
            }
        }.trim()

        val parts = mutableListOf<String>()
        var rem = n
        val crore = rem / 10_000_000L
        if (crore > 0) {
            parts += "${underThousand(crore)} Crore"
            rem %= 10_000_000L
        }
        val lakh = rem / 100_000L
        if (lakh > 0) {
            parts += "${underThousand(lakh)} Lakh"
            rem %= 100_000L
        }
        val thousand = rem / 1000L
        if (thousand > 0) {
            parts += "${underThousand(thousand)} Thousand"
            rem %= 1000L
        }
        if (rem > 0) parts += underThousand(rem)
        return parts.joinToString(" ").trim()
    }

    fun numberToBanglaWords(n: Long): String {
        if (n == 0L) return "শূন্য"
        if (n < 0L) return "ঋণাত্মক ${numberToBanglaWords(-n)}"
        val words0to99 = arrayOf(
            "", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়",
            "দশ", "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "উনিশ",
            "বিশ", "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আটাশ", "ঊনত্রিশ",
            "ত্রিশ", "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ",
            "চল্লিশ", "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ",
            "পঞ্চাশ", "একান্ন", "বায়ান্ন", "তেপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট",
            "ষাট", "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর",
            "সত্তর", "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি",
            "আশি", "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই",
            "নব্বই", "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
        )

        fun underThousandBn(num: Long): String = buildString {
            val h = num / 100
            val rem = (num % 100).toInt()
            if (h > 0) append("${words0to99[h.toInt()]} শত ")
            if (rem > 0) append(words0to99[rem])
        }.trim()

        val parts = mutableListOf<String>()
        var rem = n
        val koti = rem / 10_000_000L
        if (koti > 0) {
            parts += "${underThousandBn(koti.coerceAtMost(999L))} কোটি"
            rem %= 10_000_000L
        }
        val lakh = rem / 100_000L
        if (lakh > 0) {
            parts += "${words0to99[lakh.toInt()]} লক্ষ"
            rem %= 100_000L
        }
        val hajar = rem / 1000L
        if (hajar > 0) {
            parts += "${words0to99[hajar.toInt()]} হাজার"
            rem %= 1000L
        }
        if (rem > 0) parts += underThousandBn(rem)
        return parts.joinToString(" ").trim()
    }

    fun generateSecurePassword(length: Int = 14, includeSymbols: Boolean = true): String {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "@#$%&*!?"
        val pool = upper + lower + digits + if (includeSymbols) symbols else ""
        val rnd = SecureRandom()
        return buildString {
            repeat(length.coerceIn(6, 36)) {
                append(pool[rnd.nextInt(pool.length)])
            }
        }
    }

    fun evaluatePasswordStrength(pwd: String): Pair<Int, String> {
        var score = 0
        if (pwd.length >= 8) score += 25
        if (pwd.length >= 12) score += 15
        if (pwd.any { it.isUpperCase() }) score += 15
        if (pwd.any { it.isLowerCase() }) score += 15
        if (pwd.any { it.isDigit() }) score += 15
        if (pwd.any { !it.isLetterOrDigit() }) score += 15
        val label = when {
            score >= 85 -> "অত্যন্ত শক্তিশালী (Very Strong)"
            score >= 60 -> "ভালো (Strong)"
            score >= 40 -> "মাঝারি (Medium)"
            else -> "দুর্বল (Weak)"
        }
        return score.coerceAtMost(100) to label
    }

    // 8. Islamic (Qibla Bearing & Faraid Basic Distribution) & Tech Tools
    fun calculateQiblaAngleDegrees(latDeg: Double, lonDeg: Double): Double {
        val kaabaLat = 21.4225 * PI / 180.0
        val kaabaLon = 39.8262 * PI / 180.0
        val phi1 = latDeg * PI / 180.0
        val dLon = kaabaLon - (lonDeg * PI / 180.0)
        val y = sin(dLon) * cos(kaabaLat)
        val x = cos(phi1) * sin(kaabaLat) - sin(phi1) * cos(kaabaLat) * cos(dLon)
        val bearing = (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
        return (bearing * 10.0).roundToInt() / 10.0
    }

    fun calculateFaraidInheritance(
        estateBdt: Double,
        sons: Int,
        daughters: Int,
        hasWife: Boolean,
        hasHusband: Boolean,
        hasFather: Boolean,
        hasMother: Boolean
    ): FaraidShareResult {
        val total = estateBdt.coerceAtLeast(0.0)
        val hasChildren = sons > 0 || daughters > 0
        var remaining = total

        val wifeShare = if (hasWife && !hasHusband) {
            val frac = if (hasChildren) 1.0 / 8.0 else 1.0 / 4.0
            total * frac
        } else 0.0
        val husbandShare = if (hasHusband && !hasWife) {
            val frac = if (hasChildren) 1.0 / 4.0 else 1.0 / 2.0
            total * frac
        } else 0.0
        remaining -= (wifeShare + husbandShare)

        val motherShare = if (hasMother) {
            val frac = if (hasChildren || (!hasFather)) 1.0 / 6.0 else 1.0 / 3.0
            total * frac
        } else 0.0
        remaining -= motherShare

        var fatherFixed = 0.0
        if (hasFather && hasChildren) {
            fatherFixed = total * (1.0 / 6.0)
            remaining -= fatherFixed
        }

        val residuary = remaining.coerceAtLeast(0.0)
        val childUnits = sons * 2 + daughters
        val (perSon, perDaughter, fatherTotal) = if (childUnits > 0) {
            val unitVal = residuary / childUnits.toDouble()
            Triple(unitVal * 2.0, unitVal, fatherFixed)
        } else if (hasFather) {
            Triple(0.0, 0.0, fatherFixed + residuary)
        } else {
            Triple(0.0, 0.0, fatherFixed)
        }

        val notes = "কুরআন ও ফারায়েযের মূল হিসাব অনুযায়ী: প্রতি পুত্র কন্যার দ্বিগুণ অংশ পান; সন্তান থাকলে স্ত্রী ১/৮ ও মাতা-পিতা ১/৬ অংশ করে পান। জটিল ওয়ারিশ বণ্টনে বিজ্ঞ মুফতির পরামর্শ নিন।"
        return FaraidShareResult(
            wifeShareBdt = wifeShare,
            husbandShareBdt = husbandShare,
            perSonShareBdt = perSon,
            perDaughterShareBdt = perDaughter,
            fatherShareBdt = fatherTotal,
            motherShareBdt = motherShare,
            summaryNotes = notes
        )
    }

    fun formatAndValidateJson(rawJson: String): Result<String> = runCatching {
        val trimmed = rawJson.trim()
        require(trimmed.isNotEmpty()) { "JSON টেক্সট দিন" }
        when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
            trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
            else -> error("বৈধ JSON অবজেক্ট ({...}) বা অ্যারে ([...]) দিন")
        }
    }

    fun encodeUrlSafe(raw: String): String = URLEncoder.encode(raw, "UTF-8")
    fun decodeUrlSafe(raw: String): Result<String> = runCatching { URLDecoder.decode(raw, "UTF-8") }

    fun evaluateLogicGate(gateName: String, inputA: Boolean, inputB: Boolean): Boolean = when (gateName.uppercase()) {
        "AND" -> inputA && inputB
        "OR" -> inputA || inputB
        "NOT" -> !inputA
        "NAND" -> !(inputA && inputB)
        "NOR" -> !(inputA || inputB)
        "XOR" -> inputA xor inputB
        "XNOR" -> !(inputA xor inputB)
        else -> false
    }
}
