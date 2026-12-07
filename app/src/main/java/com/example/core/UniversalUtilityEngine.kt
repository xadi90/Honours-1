package com.example.core

import android.graphics.Bitmap
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class UnitCategory(val label: String) {
    LENGTH("Length"),
    WEIGHT("Weight"),
    TEMPERATURE("Temp"),
    AREA("Area"),
    VOLUME("Volume"),
    SPEED("Speed"),
    DIGITAL("Data")
}

object UniversalUtilityEngine {

    /**
     * Recursive descent parser supporting: +, -, *, /, ^, %, parentheses (),
     * constants (pi, e), and functions (sin, cos, tan, asin, acos, atan, log, ln, sqrt, abs, fact).
     */
    fun evaluateScientificMath(rawExpr: String): Result<Double> = runCatching {
        val cleaned = rawExpr.replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .trim()
        require(cleaned.isNotEmpty()) { "Enter a mathematical expression" }

        val parser = object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                pos++
                ch = if (pos < cleaned.length) cleaned[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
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
                if (pos < cleaned.length) {
                    throw IllegalArgumentException("Unexpected character: '${ch.toChar()}'")
                }
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm()
                        eat('-'.code) -> x -= parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor()
                        eat('/'.code) -> {
                            val d = parseFactor()
                            require(abs(d) > 1e-15) { "Cannot divide by zero" }
                            x /= d
                        }
                        eat('%'.code) -> {
                            val d = parseFactor()
                            require(abs(d) > 1e-15) { "Cannot modulo by zero" }
                            x %= d
                        }
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                var x = parseUnary()
                if (eat('^'.code)) {
                    x = x.pow(parseFactor())
                }
                return x
            }

            fun parseUnary(): Double {
                if (eat('+'.code)) return parseUnary()
                if (eat('-'.code)) return -parseUnary()

                val startPos = pos
                val x: Double
                if (eat('('.code)) {
                    x = parseExpression()
                    require(eat(')'.code)) { "Missing closing ')'" }
                } else if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    val numStr = cleaned.substring(startPos, pos)
                    x = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number: $numStr")
                } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                    while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                    val name = cleaned.substring(startPos, pos).lowercase()
                    x = when (name) {
                        "pi" -> PI
                        "e" -> kotlin.math.E
                        else -> {
                            val arg = parseUnary()
                            when (name) {
                                "sqrt" -> {
                                    require(arg >= 0.0) { "Square root requires non-negative value" }
                                    sqrt(arg)
                                }
                                "abs" -> abs(arg)
                                "sin" -> sin(Math.toRadians(arg))
                                "cos" -> cos(Math.toRadians(arg))
                                "tan" -> tan(Math.toRadians(arg))
                                "asin" -> Math.toDegrees(asin(arg.coerceIn(-1.0, 1.0)))
                                "acos" -> Math.toDegrees(acos(arg.coerceIn(-1.0, 1.0)))
                                "atan" -> Math.toDegrees(atan(arg))
                                "log" -> {
                                    require(arg > 0.0) { "log10 requires value > 0" }
                                    log10(arg)
                                }
                                "ln" -> {
                                    require(arg > 0.0) { "ln requires value > 0" }
                                    ln(arg)
                                }
                                "fact" -> {
                                    val n = arg.toInt()
                                    require(n in 0..20) { "Factorial supports 0..20" }
                                    var acc = 1.0
                                    for (k in 2..n) acc *= k
                                    acc
                                }
                                else -> throw IllegalArgumentException("Unknown function: $name")
                            }
                        }
                    }
                } else {
                    throw IllegalArgumentException("Unexpected token near '${cleaned.drop(startPos).take(8)}'")
                }
                return x
            }
        }
        val res = parser.parse()
        require(!res.isNaN() && !res.isInfinite()) { "Math domain error" }
        res
    }

    fun getUnitsForCategory(category: UnitCategory): List<String> = when (category) {
        UnitCategory.LENGTH -> listOf("Meter (m)", "Kilometer (km)", "Centimeter (cm)", "Millimeter (mm)", "Inch (in)", "Foot (ft)", "Yard (yd)", "Mile (mi)")
        UnitCategory.WEIGHT -> listOf("Kilogram (kg)", "Gram (g)", "Milligram (mg)", "Pound (lb)", "Ounce (oz)", "Metric Ton (t)")
        UnitCategory.TEMPERATURE -> listOf("Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)")
        UnitCategory.AREA -> listOf("Sq Meter (m²)", "Sq Foot (ft²)", "Decimal (Shotangsho)", "Katha", "Bigha", "Acre", "Hectare")
        UnitCategory.VOLUME -> listOf("Liter (L)", "Milliliter (mL)", "Cubic Meter (m³)", "US Gallon (gal)", "Cup (240mL)")
        UnitCategory.SPEED -> listOf("km/h", "m/s", "mph", "knots")
        UnitCategory.DIGITAL -> listOf("Byte (B)", "Kilobyte (KB)", "Megabyte (MB)", "Gigabyte (GB)", "Terabyte (TB)", "Bit (b)")
    }

    fun convertUniversalUnit(category: UnitCategory, fromUnit: String, toUnit: String, value: Double): Double {
        if (fromUnit == toUnit) return value
        if (category == UnitCategory.TEMPERATURE) {
            val celsius = when (fromUnit) {
                "Fahrenheit (°F)" -> (value - 32.0) * 5.0 / 9.0
                "Kelvin (K)" -> value - 273.15
                else -> value
            }
            return when (toUnit) {
                "Fahrenheit (°F)" -> celsius * 9.0 / 5.0 + 32.0
                "Kelvin (K)" -> celsius + 273.15
                else -> celsius
            }
        }
        val toBase: Map<String, Double> = when (category) {
            UnitCategory.LENGTH -> mapOf(
                "Meter (m)" to 1.0,
                "Kilometer (km)" to 1000.0,
                "Centimeter (cm)" to 0.01,
                "Millimeter (mm)" to 0.001,
                "Inch (in)" to 0.0254,
                "Foot (ft)" to 0.3048,
                "Yard (yd)" to 0.9144,
                "Mile (mi)" to 1609.344
            )
            UnitCategory.WEIGHT -> mapOf(
                "Kilogram (kg)" to 1.0,
                "Gram (g)" to 0.001,
                "Milligram (mg)" to 0.000001,
                "Pound (lb)" to 0.45359237,
                "Ounce (oz)" to 0.0283495,
                "Metric Ton (t)" to 1000.0
            )
            UnitCategory.AREA -> mapOf(
                "Sq Meter (m²)" to 1.0,
                "Sq Foot (ft²)" to 0.09290304,
                "Decimal (Shotangsho)" to 40.468564,
                "Katha" to 66.890188,
                "Bigha" to 1337.80377,
                "Acre" to 4046.85642,
                "Hectare" to 10000.0
            )
            UnitCategory.VOLUME -> mapOf(
                "Liter (L)" to 1.0,
                "Milliliter (mL)" to 0.001,
                "Cubic Meter (m³)" to 1000.0,
                "US Gallon (gal)" to 3.78541178,
                "Cup (240mL)" to 0.24
            )
            UnitCategory.SPEED -> mapOf(
                "km/h" to 1.0 / 3.6,
                "m/s" to 1.0,
                "mph" to 0.44704,
                "knots" to 0.514444
            )
            UnitCategory.DIGITAL -> mapOf(
                "Byte (B)" to 1.0,
                "Kilobyte (KB)" to 1024.0,
                "Megabyte (MB)" to 1024.0 * 1024.0,
                "Gigabyte (GB)" to 1024.0 * 1024.0 * 1024.0,
                "Terabyte (TB)" to 1024.0 * 1024.0 * 1024.0 * 1024.0,
                "Bit (b)" to 0.125
            )
            UnitCategory.TEMPERATURE -> emptyMap()
        }
        val f = toBase[fromUnit] ?: 1.0
        val t = toBase[toUnit] ?: 1.0
        return (value * f) / t
    }

    fun csvToJson(csvRaw: String): Result<String> = runCatching {
        val lines = csvRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
        require(lines.size >= 2) { "Provide header row and at least one data row" }
        val headers = parseCsvRow(lines.first())
        require(headers.isNotEmpty()) { "Empty CSV header" }
        val arr = JSONArray()
        for (i in 1 until lines.size) {
            val cols = parseCsvRow(lines[i])
            val obj = JSONObject()
            headers.forEachIndexed { idx, h ->
                val rawVal = cols.getOrElse(idx) { "" }
                val numVal = rawVal.toDoubleOrNull()
                if (numVal != null && !rawVal.startsWith("0")) {
                    obj.put(h, numVal)
                } else {
                    obj.put(h, rawVal)
                }
            }
            arr.put(obj)
        }
        arr.toString(2)
    }

    fun jsonToCsv(jsonRaw: String): Result<String> = runCatching {
        val arr = JSONArray(jsonRaw.trim())
        require(arr.length() > 0) { "JSON array is empty" }
        val keys = linkedSetOf<String>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val it = obj.keys()
            while (it.hasNext()) keys.add(it.next())
        }
        require(keys.isNotEmpty()) { "No object keys found in JSON array" }
        val sb = StringBuilder()
        val headerList = keys.toList()
        sb.appendLine(headerList.joinToString(",") { escapeCsvCell(it) })
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            sb.appendLine(headerList.joinToString(",") { k -> escapeCsvCell(obj.opt(k)?.toString() ?: "") })
        }
        sb.toString().trim()
    }

    private fun parseCsvRow(row: String): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < row.length) {
            val c = row[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < row.length && row[i + 1] == '"') {
                        cur.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result.add(cur.toString().trim())
                    cur.clear()
                }
                else -> cur.append(c)
            }
            i++
        }
        result.add(cur.toString().trim())
        return result
    }

    private fun escapeCsvCell(raw: String): String {
        return if (raw.contains(",") || raw.contains("\"") || raw.contains("\n")) {
            "\"" + raw.replace("\"", "\"\"") + "\""
        } else raw
    }

    fun calculateDecisionRanking(
        criteria: List<Pair<String, Double>>,
        options: List<Pair<String, List<Double>>>
    ): List<Pair<String, Double>> {
        val totalWeight = criteria.sumOf { it.second.coerceAtLeast(0.0) }.coerceAtLeast(1.0)
        return options.map { (name, scores) ->
            val weighted = criteria.mapIndexed { idx, (_, w) ->
                (scores.getOrElse(idx) { 5.0 }.coerceIn(0.0, 10.0)) * w.coerceAtLeast(0.0)
            }.sum() / totalWeight
            name to weighted
        }.sortedByDescending { it.second }
    }
}

/**
 * Pure Kotlin QR Code Matrix Encoder (ISO/IEC 18004, Byte Mode, EC Level M, Versions 1–6).
 * Zero external library dependency, deterministic, and scannable on standard phone cameras.
 */
object QrCodeMatrixEncoder {

    private val expTable = IntArray(512)
    private val logTable = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            expTable[i] = x
            logTable[x] = i
            x = x shl 1
            if (x >= 256) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            expTable[i] = expTable[i - 255]
        }
    }

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val totalDataBytes: Int,
        val ecPerBlock: Int,
        val blocksGroup1: Int,
        val dataBytesGroup1: Int,
        val blocksGroup2: Int,
        val dataBytesGroup2: Int,
        val alignmentCenters: IntArray
    )

    // EC Level M specifications for Versions 1 to 6
    private val specs = listOf(
        VersionSpec(1, 21, 16, 10, 1, 16, 0, 0, intArrayOf()),
        VersionSpec(2, 25, 28, 16, 1, 28, 0, 0, intArrayOf(6, 18)),
        VersionSpec(3, 29, 44, 26, 1, 44, 0, 0, intArrayOf(6, 22)),
        VersionSpec(4, 33, 64, 18, 2, 32, 0, 0, intArrayOf(6, 26)),
        VersionSpec(5, 37, 86, 24, 2, 43, 0, 0, intArrayOf(6, 30)),
        VersionSpec(6, 41, 108, 16, 4, 27, 0, 0, intArrayOf(6, 34))
    )

    fun encode(content: String): Array<BooleanArray> {
        val bytes = content.toByteArray(Charsets.UTF_8).let {
            if (it.size > 106) it.copyOf(106) else it
        }
        val spec = specs.firstOrNull { bytes.size + 2 <= it.totalDataBytes } ?: specs.last()
        val dataBits = ArrayList<Boolean>(spec.totalDataBytes * 8)

        fun pushBits(value: Int, count: Int) {
            for (i in (count - 1) downTo 0) {
                dataBits.add(((value shr i) and 1) == 1)
            }
        }

        // Byte mode indicator 0100 + 8-bit length
        pushBits(0b0100, 4)
        pushBits(bytes.size, 8)
        for (b in bytes) pushBits(b.toInt() and 0xFF, 8)
        // Terminator up to 4 zeros
        val maxBits = spec.totalDataBytes * 8
        repeat(minOf(4, maxBits - dataBits.size)) { dataBits.add(false) }
        while (dataBits.size % 8 != 0) dataBits.add(false)

        val codewords = MutableList(dataBits.size / 8) { idx ->
            var v = 0
            for (bit in 0 until 8) {
                if (dataBits[idx * 8 + bit]) v = v or (1 shl (7 - bit))
            }
            v
        }
        val pads = intArrayOf(0xEC, 0x11)
        var pIdx = 0
        while (codewords.size < spec.totalDataBytes) {
            codewords.add(pads[pIdx % 2])
            pIdx++
        }

        // Split into EC blocks and interleave
        val dataBlocks = mutableListOf<IntArray>()
        val ecBlocks = mutableListOf<IntArray>()
        var offset = 0
        val totalBlocks = spec.blocksGroup1 + spec.blocksGroup2
        for (b in 0 until totalBlocks) {
            val len = if (b < spec.blocksGroup1) spec.dataBytesGroup1 else spec.dataBytesGroup2
            val block = IntArray(len) { codewords[offset + it] }
            offset += len
            dataBlocks.add(block)
            ecBlocks.add(computeRsEc(block, spec.ecPerBlock))
        }

        val finalBits = ArrayList<Boolean>()
        val maxDataBlockLen = dataBlocks.maxOf { it.size }
        for (i in 0 until maxDataBlockLen) {
            for (b in dataBlocks) if (i < b.size) pushIntToBitList(b[i], finalBits)
        }
        for (i in 0 until spec.ecPerBlock) {
            for (ec in ecBlocks) if (i < ec.size) pushIntToBitList(ec[i], finalBits)
        }
        // Remainder bits for versions 2-6 = 7 bits
        if (spec.version in 2..6) repeat(7) { finalBits.add(false) }

        val n = spec.size
        val matrix = Array(n) { BooleanArray(n) }
        val reserved = Array(n) { BooleanArray(n) }

        placeFinderAndSeparator(matrix, reserved, 0, 0)
        placeFinderAndSeparator(matrix, reserved, n - 7, 0)
        placeFinderAndSeparator(matrix, reserved, 0, n - 7)

        for (c in spec.alignmentCenters) {
            for (r in spec.alignmentCenters) {
                if (!reserved[r][c]) placeAlignment(matrix, reserved, r, c)
            }
        }
        // Timing patterns
        for (i in 8 until n - 8) {
            val dark = (i % 2 == 0)
            if (!reserved[6][i]) {
                matrix[6][i] = dark
                reserved[6][i] = true
            }
            if (!reserved[i][6]) {
                matrix[i][6] = dark
                reserved[i][6] = true
            }
        }
        // Dark module
        matrix[n - 8][8] = true
        reserved[n - 8][8] = true

        // Reserve format areas
        for (i in 0..8) {
            if (i != 6) {
                reserved[8][i] = true
                reserved[i][8] = true
            }
        }
        for (i in n - 8 until n) {
            reserved[8][i] = true
            reserved[i][8] = true
        }

        // Place data bits zig-zag upward/downward
        var bitIdx = 0
        var upward = true
        var col = n - 1
        while (col > 0) {
            if (col == 6) col--
            val rows = if (upward) (n - 1 downTo 0) else (0 until n)
            for (row in rows) {
                for (dc in 0..1) {
                    val c = col - dc
                    if (!reserved[row][c]) {
                        val b = if (bitIdx < finalBits.size) finalBits[bitIdx++] else false
                        matrix[row][c] = b
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // Mask 0 ((row + col) % 2 == 0) + Mask 2 comparison — pick lowest penalty
        var bestMatrix = matrix
        var bestScore = Int.MAX_VALUE
        for (maskId in 0..3) {
            val candidate = Array(n) { r -> matrix[r].clone() }
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (!reserved[r][c]) {
                        val flip = when (maskId) {
                            0 -> (r + c) % 2 == 0
                            1 -> r % 2 == 0
                            2 -> c % 3 == 0
                            else -> (r + c) % 3 == 0
                        }
                        if (flip) candidate[r][c] = !candidate[r][c]
                    }
                }
            }
            applyFormatInfo(candidate, maskId) // EC Level M = 00
            val p = penaltyScore(candidate)
            if (p < bestScore) {
                bestScore = p
                bestMatrix = candidate
            }
        }
        return bestMatrix
    }

    fun renderBitmap(
        content: String,
        sizePx: Int = 640,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = encode(content.ifBlank { "https://solucion.app" })
        val n = matrix.size
        val quiet = 4
        val totalModules = n + quiet * 2
        val modulePx = maxOf(4, sizePx / totalModules)
        val outSize = totalModules * modulePx
        val bitmap = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(backgroundColor)
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (matrix[r][c]) {
                    val x0 = (c + quiet) * modulePx
                    val y0 = (r + quiet) * modulePx
                    for (py in y0 until y0 + modulePx) {
                        for (px in x0 until x0 + modulePx) {
                            bitmap.setPixel(px, py, foregroundColor)
                        }
                    }
                }
            }
        }
        return bitmap
    }

    private fun pushIntToBitList(v: Int, list: MutableList<Boolean>) {
        for (i in 7 downTo 0) list.add(((v shr i) and 1) == 1)
    }

    private fun computeRsEc(data: IntArray, ecCount: Int): IntArray {
        var gen = intArrayOf(1)
        for (i in 0 until ecCount) {
            gen = polyMultiply(gen, intArrayOf(1, expTable[i]))
        }
        val msg = IntArray(data.size + ecCount)
        data.copyInto(msg)
        for (i in data.indices) {
            val factor = msg[i]
            if (factor != 0) {
                for (j in gen.indices) {
                    msg[i + j] = msg[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return msg.copyOfRange(data.size, msg.size)
    }

    private fun polyMultiply(a: IntArray, b: IntArray): IntArray {
        val res = IntArray(a.size + b.size - 1)
        for (i in a.indices) {
            for (j in b.indices) {
                res[i + j] = res[i + j] xor gfMul(a[i], b[j])
            }
        }
        return res
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return expTable[logTable[a] + logTable[b]]
    }

    private fun placeFinderAndSeparator(m: Array<BooleanArray>, res: Array<BooleanArray>, top: Int, left: Int) {
        val n = m.size
        for (r in -1..7) {
            for (c in -1..7) {
                val rr = top + r
                val cc = left + c
                if (rr in 0 until n && cc in 0 until n) {
                    val dark = (r in 0..6 && c in 0..6) && (
                        r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
                        )
                    m[rr][cc] = dark
                    res[rr][cc] = true
                }
            }
        }
    }

    private fun placeAlignment(m: Array<BooleanArray>, res: Array<BooleanArray>, cr: Int, cc: Int) {
        for (r in -2..2) {
            for (c in -2..2) {
                val rr = cr + r
                val cc2 = cc + c
                val dark = abs(r) == 2 || abs(c) == 2 || (r == 0 && c == 0)
                m[rr][cc2] = dark
                res[rr][cc2] = true
            }
        }
    }

    private fun applyFormatInfo(m: Array<BooleanArray>, maskId: Int) {
        // Level M = 00 -> data 5 bits = (00 shl 3) or maskId
        val data = maskId and 0x07
        var d = data shl 10
        val poly = 0b10100110111
        for (i in 4 downTo 0) {
            if ((d and (1 shl (i + 10))) != 0) {
                d = d xor (poly shl i)
            }
        }
        val format = ((data shl 10) or d) xor 0b101010000010010
        val n = m.size
        for (i in 0..14) {
            val dark = ((format shr i) and 1) == 1
            // Vertical & horizontal copies
            when {
                i < 6 -> m[i][8] = dark
                i < 8 -> m[i + 1][8] = dark
                else -> m[n - 15 + i][8] = dark
            }
            when {
                i < 8 -> m[8][n - 1 - i] = dark
                i == 8 -> m[8][7] = dark
                else -> m[8][14 - i] = dark
            }
        }
    }

    private fun penaltyScore(m: Array<BooleanArray>): Int {
        val n = m.size
        var score = 0
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (m[r][c] == m[r][c - 1]) run++ else {
                    if (run >= 5) score += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) score += 3 + (run - 5)
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (m[r][c] == m[r - 1][c]) run++ else {
                    if (run >= 5) score += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) score += 3 + (run - 5)
        }
        return score
    }
}
