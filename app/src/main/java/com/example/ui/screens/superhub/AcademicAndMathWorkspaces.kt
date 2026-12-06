package com.example.ui.screens.superhub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.MessMemberExpense
import com.example.core.NuCgpaCourseInput
import com.example.core.SuperToolsEngine
import com.example.data.catalog.HundredFeaturesCatalog
import com.example.ui.screens.tools.FinanceLandAndHealthTabContent
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AcademicToolWorkspace(toolId: String) {
    val context = LocalContext.current
    when (toolId) {
        "nu_cgpa" -> {
            val gradeMap = listOf("A+ (4.00)" to 4.00, "A (3.75)" to 3.75, "A- (3.50)" to 3.50, "B+ (3.25)" to 3.25, "B (3.00)" to 3.00, "B- (2.75)" to 2.75, "C+ (2.50)" to 2.50, "C (2.25)" to 2.25, "D (2.00)" to 2.00)
            val courses = remember {
                mutableStateListOf(
                    NuCgpaCourseInput("কোর্স ১", 4.0, 3.50),
                    NuCgpaCourseInput("কোর্স ২", 4.0, 3.75),
                    NuCgpaCourseInput("কোর্স ৩", 4.0, 3.25)
                )
            }
            var creditText by remember { mutableStateOf("4") }
            var selectedGp by remember { mutableStateOf(3.50) }
            val result = SuperToolsEngine.calculateNuCgpa(courses)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "CGPA: %.2f (%s)", result.cgpa, result.letterGrade),
                    subtitle = "মোট ক্রেডিট: ${result.totalCredits} • ${result.divisionBn}"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(gradeMap) { (label, gp) ->
                        FilterChip(selected = selectedGp == gp, onClick = { selectedGp = gp }, label = { Text(label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = creditText,
                        onValueChange = { creditText = it },
                        label = { Text("ক্রেডিট (যেমন ৪)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        val cr = creditText.toDoubleOrNull() ?: 4.0
                        if (cr > 0.0) courses.add(NuCgpaCourseInput("কোর্স ${courses.size + 1}", cr, selectedGp))
                    }) { Text("+ কোর্স") }
                    if (courses.isNotEmpty()) {
                        OutlinedButton(onClick = { courses.removeAt(courses.lastIndex) }) { Text("মুছুন") }
                    }
                }
                courses.forEachIndexed { idx, c ->
                    Text("${idx + 1}. ${c.title} — ${c.credits} ক্রেডিট • GP ${c.gradePoint}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        "ssc_hsc_gpa" -> {
            val grades = listOf("A+ (5.0)" to 5.0, "A (4.0)" to 4.0, "A- (3.5)" to 3.5, "B (3.0)" to 3.0, "C (2.0)" to 2.0, "D (1.0)" to 1.0)
            val mainGps = remember { mutableStateListOf(5.0, 5.0, 4.0, 5.0, 4.0, 5.0) }
            var fourthGp by remember { mutableStateOf(5.0) }
            val gpa = SuperToolsEngine.calculateSscHscGpa(mainGps, fourthGp)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মোট GPA: %.2f / 5.00", gpa),
                    subtitle = "মোট ${mainGps.size}টি মূল বিষয় + ১টি ৪র্থ বিষয়"
                )
                Text("৪র্থ বিষয়ের গ্রেড পয়েন্ট:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(grades) { (lbl, gp) ->
                        FilterChip(selected = fourthGp == gp, onClick = { fourthGp = gp }, label = { Text(lbl) })
                    }
                }
                Text("মূল বিষয় যোগ বা পরিবর্তন করুন:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(grades) { (lbl, gp) ->
                        OutlinedButton(onClick = { mainGps.add(gp) }) { Text("+ $lbl") }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { if (mainGps.isNotEmpty()) mainGps.removeAt(mainGps.lastIndex) }) { Text("শেষ বিষয় বাদ") }
                    OutlinedButton(onClick = { mainGps.clear() }) { Text("রিসেট") }
                }
                Text("যুক্ত বিষয় (${mainGps.size}): ${mainGps.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
            }
        }

        "exam_countdown" -> {
            var daysAhead by remember { mutableStateOf("45") }
            var examTitle by remember { mutableStateOf("অনার্স ফাইনাল পরীক্ষা") }
            val d = (daysAhead.toIntOrNull() ?: 30).coerceIn(0, 1500)
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, d) }
            val dateStr = SimpleDateFormat("dd MMM yyyy (EEEE)", Locale.getDefault()).format(cal.time)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "$d দিন বাকি (${d / 7} সপ্তাহ ${d % 7} দিন)",
                    subtitle = "$examTitle • সম্ভাব্য তারিখ: $dateStr"
                )
                OutlinedTextField(value = examTitle, onValueChange = { examTitle = it }, label = { Text("পরীক্ষার নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = daysAhead, onValueChange = { daysAhead = it }, label = { Text("কত দিন পর পরীক্ষা?") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "grade_marks_chart" -> {
            var marksStr by remember { mutableStateOf("76") }
            val marks = marksStr.toDoubleOrNull() ?: 0.0
            val (letter, gp) = SuperToolsEngine.marksToNuGrade(marks)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "$letter (গ্রেড পয়েন্ট: ${String.format(Locale.US, "%.2f", gp)})",
                    subtitle = "১০০ নম্বরের মধ্যে প্রাপ্ত নম্বর: ${marks.toInt()}"
                )
                OutlinedTextField(value = marksStr, onValueChange = { marksStr = it }, label = { Text("প্রাপ্ত নম্বর (০–১০০)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                listOf("80-100 = A+ (4.00)", "75-79 = A (3.75)", "70-74 = A- (3.50)", "65-69 = B+ (3.25)", "60-64 = B (3.00)", "55-59 = B- (2.75)", "50-54 = C+ (2.50)", "45-49 = C (2.25)", "40-44 = D (2.00)").forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        "study_hour_planner" -> {
            var dailyHours by remember { mutableStateOf("5") }
            var subjectsCount by remember { mutableStateOf("5") }
            val h = (dailyHours.toDoubleOrNull() ?: 4.0).coerceIn(0.5, 18.0)
            val s = (subjectsCount.toIntOrNull() ?: 5).coerceIn(1, 20)
            val weekly = h * 7
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "সপ্তাহে %.1f ঘণ্টা • মাসে %.0f ঘণ্টা", weekly, h * 30),
                    subtitle = String.format(Locale.US, "প্রতি বিষয়ে সপ্তাহে গড়ে %.1f ঘণ্টা সময় পাবেন", weekly / s)
                )
                OutlinedTextField(value = dailyHours, onValueChange = { dailyHours = it }, label = { Text("দৈনিক পড়াশোনার ঘণ্টা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subjectsCount, onValueChange = { subjectsCount = it }, label = { Text("মোট বিষয় সংখ্যা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "reading_speed_est" -> {
            var pagesStr by remember { mutableStateOf("320") }
            var minsPerPageStr by remember { mutableStateOf("4") }
            var dailyPagesStr by remember { mutableStateOf("20") }
            val totalPages = (pagesStr.toIntOrNull() ?: 0).coerceAtLeast(1)
            val minsPerPage = (minsPerPageStr.toDoubleOrNull() ?: 3.0).coerceAtLeast(0.5)
            val dailyPages = (dailyPagesStr.toIntOrNull() ?: 15).coerceAtLeast(1)
            val totalHours = (totalPages * minsPerPage) / 60.0
            val daysNeeded = kotlin.math.ceil(totalPages.toDouble() / dailyPages).toInt()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "$daysNeeded দিনে বই শেষ হবে",
                    subtitle = String.format(Locale.US, "মোট প্রয়োজনীয় সময়: %.1f ঘণ্টা (পৃষ্ঠা প্রতি %.1f মি.)", totalHours, minsPerPage)
                )
                OutlinedTextField(value = pagesStr, onValueChange = { pagesStr = it }, label = { Text("বইয়ের মোট পৃষ্ঠা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minsPerPageStr, onValueChange = { minsPerPageStr = it }, label = { Text("পৃষ্ঠা প্রতি মিনিট") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dailyPagesStr, onValueChange = { dailyPagesStr = it }, label = { Text("দৈনিক পড়া (পৃষ্ঠা)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "word_char_counter" -> {
            var inputText by remember { mutableStateOf("") }
            val (words, charsNoSpace, sentences) = SuperToolsEngine.analyzeTextStats(inputText)
            val readMins = kotlin.math.ceil(words / 180.0).toInt().coerceAtLeast(if (words > 0) 1 else 0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "$words শব্দ • $sentences বাক্য",
                    subtitle = "মোট অক্ষর: ${inputText.length} (স্পেস ছাড়া $charsNoSpace) • পড়ার সময় ~$readMins মি."
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("আপনার অ্যাসাইনমেন্ট বা রচনা এখানে লিখুন/পেস্ট করুন") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        "citation_gen" -> {
            var author by remember { mutableStateOf("ড. মো. আনোয়ার হোসেন") }
            var year by remember { mutableStateOf("2024") }
            var title by remember { mutableStateOf("রাষ্ট্রচিন্তার ইতিহাস") }
            var publisher by remember { mutableStateOf("ঢাকা: বাংলা একাডেমি") }
            var isApa by remember { mutableStateOf(true) }
            val cited = SuperToolsEngine.buildCitation(author, year, title, publisher, isApa)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isApa, onClick = { isApa = true }, label = { Text("APA 7th") })
                    FilterChip(selected = !isApa, onClick = { isApa = false }, label = { Text("MLA 9th") })
                }
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("লেখকের নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("বই বা নিবন্ধের নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("সাল") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    OutlinedTextField(value = publisher, onValueChange = { publisher = it }, label = { Text("প্রকাশক") }, singleLine = true, modifier = Modifier.weight(1.4f))
                }
                ToolResultBanner(headline = cited, subtitle = "রেফারেন্স তৈরি হয়েছে")
                CopyTextActionButton(context, "সাইটেশন", cited)
            }
        }

        "roman_numeral" -> {
            var numStr by remember { mutableStateOf("2026") }
            val n = numStr.toIntOrNull() ?: 0
            val roman = SuperToolsEngine.toRomanNumeral(n)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = roman, subtitle = "সংখ্যা $n এর রোমান রূপ")
                OutlinedTextField(value = numStr, onValueChange = { numStr = it }, label = { Text("সংখ্যা লিখুন (১–৩৯৯৯)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "marks_percentage" -> {
            var obtainedStr by remember { mutableStateOf("425") }
            var totalStr by remember { mutableStateOf("500") }
            val obt = obtainedStr.toDoubleOrNull() ?: 0.0
            val tot = (totalStr.toDoubleOrNull() ?: 100.0).coerceAtLeast(1.0)
            val pct = (obt / tot) * 100.0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%.2f%% নম্বর", pct),
                    subtitle = String.format(Locale.US, "%.0f এর মধ্যে প্রাপ্ত: %.1f", tot, obt)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = obtainedStr, onValueChange = { obtainedStr = it }, label = { Text("প্রাপ্ত নম্বর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = totalStr, onValueChange = { totalStr = it }, label = { Text("মোট নম্বর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "spaced_revision" -> {
            var topic by remember { mutableStateOf("প্লেটোর আদর্শ রাষ্ট্র") }
            val schedule = remember { SuperToolsEngine.nextSpacedRevisionDates() }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("আজ কী পড়লেন?") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                schedule.forEach { (step, dt) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(step, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text(dt, color = Emerald600, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "quick_flashcards" -> {
            val deck = remember {
                mutableStateListOf(
                    "জাতীয় বিশ্ববিদ্যালয় কবে প্রতিষ্ঠিত হয়?" to "১৯৯২ সালের ২১ অক্টোবর",
                    "The Republic গ্রন্থের লেখক কে?" to "দার্শনিক প্লেটো",
                    "বাংলাদেশের সংবিধান কবে কার্যকর হয়?" to "১৬ ডিসেম্বর ১৯৭২"
                )
            }
            var qIn by remember { mutableStateOf("") }
            var aIn by remember { mutableStateOf("") }
            var idx by remember { mutableIntStateOf(0) }
            var revealed by remember { mutableStateOf(false) }
            val current = deck.getOrNull(idx % deck.size.coerceAtLeast(1))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (current != null) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("কার্ড ${(idx % deck.size) + 1} / ${deck.size}", style = MaterialTheme.typography.labelSmall)
                            Text(current.first, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (revealed) {
                                Text("উত্তর: ${current.second}", color = Emerald600, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { revealed = !revealed }) { Text(if (revealed) "লুকান" else "উত্তর দেখুন") }
                                OutlinedButton(onClick = { idx = (idx + 1) % deck.size; revealed = false }) { Text("পরের কার্ড") }
                            }
                        }
                    }
                }
                OutlinedTextField(value = qIn, onValueChange = { qIn = it }, label = { Text("নতুন প্রশ্ন") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = aIn, onValueChange = { aIn = it }, label = { Text("উত্তর") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    if (qIn.isNotBlank() && aIn.isNotBlank()) {
                        deck.add(0, qIn.trim() to aIn.trim())
                        idx = 0; revealed = false; qIn = ""; aIn = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("কার্ডে যোগ করুন") }
            }
        }

        "periodic_table" -> {
            var q by remember { mutableStateOf("") }
            val filtered = HundredFeaturesCatalog.periodicElements.filter {
                q.isBlank() || it.symbol.contains(q, true) || it.nameEn.contains(q, true) || it.nameBn.contains(q, true) || "${it.atomicNumber}" == q.trim()
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("মৌলের নাম, প্রতীক বা সংখ্যা খুঁজুন (যেমন O, Fe, 79)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                filtered.take(15).forEach { el ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${el.atomicNumber}. ${el.symbol} — ${el.nameBn} (${el.nameEn})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(el.categoryBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${el.atomicMass} u", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MathDailyToolWorkspace(toolId: String) {
    when (toolId) {
        "scientific_expr" -> {
            var expr by remember { mutableStateOf("(1250 * 3) + 450 - 120") }
            val res = SuperToolsEngine.evaluateSimpleExpression(expr)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = res.fold(
                        onSuccess = { String.format(Locale.US, "ফলাফল: %.4f", it).trimEnd('0').trimEnd('.') },
                        onFailure = { "সঠিক সমীকরণ দিন" }
                    ),
                    subtitle = "+, -, *, /, ^, ( ) সব কাজ করবে"
                )
                OutlinedTextField(value = expr, onValueChange = { expr = it }, label = { Text("গাণিতিক হিসাব লিখুন") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "discount_calc" -> {
            var priceStr by remember { mutableStateOf("1850") }
            var pctStr by remember { mutableStateOf("20") }
            val p = priceStr.toDoubleOrNull() ?: 0.0
            val pct = (pctStr.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)
            val saved = p * (pct / 100.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "দিতে হবে: ৳ %.2f টাকা", p - saved),
                    subtitle = String.format(Locale.US, "আপনার সাশ্রয় হচ্ছে: ৳ %.2f টাকা (%.0f%%)", saved, pct)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("মূল দাম (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pctStr, onValueChange = { pctStr = it }, label = { Text("ছাড় (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "vat_tax_calc" -> {
            var amtStr by remember { mutableStateOf("1000") }
            var vatRate by remember { mutableStateOf(15.0) }
            val amt = amtStr.toDoubleOrNull() ?: 0.0
            val vat = amt * (vatRate / 100.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "ভ্যাটসহ মোট: ৳ %.2f", amt + vat),
                    subtitle = String.format(Locale.US, "ভ্যাট (%.1f%%): ৳ %.2f • ভ্যাট ছাড়া: ৳ %.2f", vatRate, vat, amt / (1.0 + vatRate / 100.0))
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(5.0, 7.5, 10.0, 15.0)) { r ->
                        FilterChip(selected = vatRate == r, onClick = { vatRate = r }, label = { Text("$r% VAT") })
                    }
                }
                OutlinedTextField(value = amtStr, onValueChange = { amtStr = it }, label = { Text("টাকার পরিমাণ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "mess_meal_rate" -> {
            val members = remember {
                mutableStateListOf(
                    MessMemberExpense("সদস্য ১ (রহিম)", 3500.0, 48.0),
                    MessMemberExpense("সদস্য ২ (করিম)", 3000.0, 44.0),
                    MessMemberExpense("সদস্য ৩ (সুমন)", 4000.0, 52.0)
                )
            }
            var mName by remember { mutableStateOf("") }
            var mDeposit by remember { mutableStateOf("") }
            var mMeals by remember { mutableStateOf("") }
            val summary = SuperToolsEngine.calculateMessMealRate(members)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মিল রেট: ৳ %.2f / মিল", summary.mealRateBdt),
                    subtitle = String.format(Locale.US, "মোট বাজার/জমা: ৳ %.0f • মোট মিল: %.1f", summary.totalDepositBdt, summary.totalMeals)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = mName, onValueChange = { mName = it }, label = { Text("নাম") }, singleLine = true, modifier = Modifier.weight(1.2f))
                    OutlinedTextField(value = mDeposit, onValueChange = { mDeposit = it }, label = { Text("জমা ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.9f))
                    OutlinedTextField(value = mMeals, onValueChange = { mMeals = it }, label = { Text("মিল") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(0.7f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val dep = mDeposit.toDoubleOrNull() ?: 0.0
                        val ml = mMeals.toDoubleOrNull() ?: 0.0
                        if (mName.isNotBlank()) {
                            members.add(MessMemberExpense(mName.trim(), dep, ml))
                            mName = ""; mDeposit = ""; mMeals = ""
                        }
                    }, modifier = Modifier.weight(1f)) { Text("সদস্য যোগ") }
                    if (members.isNotEmpty()) {
                        OutlinedButton(onClick = { members.removeAt(members.lastIndex) }) { Text("শেষজন বাদ") }
                    }
                }
                summary.settlements.forEach { st ->
                    val status = if (st.netBalanceBdt >= 0) "পাবেন +৳${String.format(Locale.US, "%.0f", st.netBalanceBdt)}" else "দিবেন -৳${String.format(Locale.US, "%.0f", kotlin.math.abs(st.netBalanceBdt))}"
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${st.name} (খরচ ৳${String.format(Locale.US, "%.0f", st.mealCostBdt)})", style = MaterialTheme.typography.bodySmall)
                            Text(status, fontWeight = FontWeight.Bold, color = if (st.netBalanceBdt >= 0) Emerald600 else CrimsonError, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "bill_tip_split" -> {
            var billStr by remember { mutableStateOf("2400") }
            var tipPctStr by remember { mutableStateOf("5") }
            var peopleStr by remember { mutableStateOf("4") }
            val bill = billStr.toDoubleOrNull() ?: 0.0
            val tip = bill * ((tipPctStr.toDoubleOrNull() ?: 0.0) / 100.0)
            val total = bill + tip
            val people = (peopleStr.toIntOrNull() ?: 1).coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "জনপ্রতি: ৳ %.2f টাকা", total / people),
                    subtitle = String.format(Locale.US, "মোট বিল (টিপসসহ): ৳ %.2f (%d জন)", total, people)
                )
                OutlinedTextField(value = billStr, onValueChange = { billStr = it }, label = { Text("মোট বিল (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tipPctStr, onValueChange = { tipPctStr = it }, label = { Text("টিপস/সার্ভিস (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = peopleStr, onValueChange = { peopleStr = it }, label = { Text("মোট মানুষ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "percent_change" -> {
            var oldStr by remember { mutableStateOf("500") }
            var newStr by remember { mutableStateOf("625") }
            val oldV = oldStr.toDoubleOrNull() ?: 1.0
            val newV = newStr.toDoubleOrNull() ?: 0.0
            val diff = newV - oldV
            val pct = if (oldV != 0.0) (diff / kotlin.math.abs(oldV)) * 100.0 else 0.0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%+.2f%% (%s)", pct, if (diff >= 0) "বৃদ্ধি" else "হ্রাস"),
                    subtitle = String.format(Locale.US, "মোট পার্থক্য: %+.2f", diff)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = oldStr, onValueChange = { oldStr = it }, label = { Text("আগের মান") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newStr, onValueChange = { newStr = it }, label = { Text("নতুন মান") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "ratio_solver" -> {
            var aStr by remember { mutableStateOf("4") }
            var bStr by remember { mutableStateOf("5") }
            var cStr by remember { mutableStateOf("20") }
            val a = (aStr.toDoubleOrNull() ?: 1.0).let { if (it == 0.0) 1.0 else it }
            val b = bStr.toDoubleOrNull() ?: 0.0
            val c = cStr.toDoubleOrNull() ?: 0.0
            val x = (b * c) / a
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = String.format(Locale.US, "X = %.4f", x).trimEnd('0').trimEnd('.'), subtitle = "$aStr : $bStr = $cStr : X")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cStr, onValueChange = { cStr = it }, label = { Text("C") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "stats_analyzer" -> {
            var listStr by remember { mutableStateOf("10, 20, 25, 30, 45, 50") }
            val nums = listStr.split(",", " ", "\n").mapNotNull { it.trim().toDoubleOrNull() }
            val st = SuperToolsEngine.calculateStats(nums)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = if (st != null) String.format(Locale.US, "গড়: %.2f • মধ্যমা: %.2f", st.mean, st.median) else "সংখ্যা দিন",
                    subtitle = if (st != null) String.format(Locale.US, "মোট: %.2f • সর্বনিম্ন: %.1f • সর্বোচ্চ: %.1f • SD: %.2f", st.sum, st.min, st.max, st.stdDev) else "কমা দিয়ে একাধিক সংখ্যা লিখুন"
                )
                OutlinedTextField(value = listStr, onValueChange = { listStr = it }, label = { Text("কমা বা স্পেস দিয়ে সংখ্যাগুলো দিন") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        }

        "gcd_lcm_prime" -> {
            var aStr by remember { mutableStateOf("24") }
            var bStr by remember { mutableStateOf("36") }
            val a = aStr.toLongOrNull() ?: 1L
            val b = bStr.toLongOrNull() ?: 1L
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "গসাগু (GCD): ${SuperToolsEngine.gcd(a, b)} • লসাগু (LCM): ${SuperToolsEngine.lcm(a, b)}",
                    subtitle = "$a: ${if (SuperToolsEngine.isPrime(a)) "মৌলিক" else "যৌগিক"} | $b: ${if (SuperToolsEngine.isPrime(b)) "মৌলিক" else "যৌগিক"}"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("১ম সংখ্যা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("২য় সংখ্যা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "quadratic_solver" -> {
            var aStr by remember { mutableStateOf("1") }
            var bStr by remember { mutableStateOf("-5") }
            var cStr by remember { mutableStateOf("6") }
            val sol = SuperToolsEngine.solveQuadratic(aStr.toDoubleOrNull() ?: 0.0, bStr.toDoubleOrNull() ?: 0.0, cStr.toDoubleOrNull() ?: 0.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = sol.summaryBn, subtitle = String.format(Locale.US, "নিশ্চায়ক (D = b²-4ac): %.2f", sol.discriminant))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("a (x²)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("b (x)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = cStr, onValueChange = { cStr = it }, label = { Text("c") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "profit_loss" -> {
            var costStr by remember { mutableStateOf("800") }
            var sellStr by remember { mutableStateOf("960") }
            val cost = (costStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.01)
            val sell = sellStr.toDoubleOrNull() ?: 0.0
            val diff = sell - cost
            val pct = (diff / cost) * 100.0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%s: ৳ %.2f (%.2f%%)", if (diff >= 0) "লাভ" else "ক্ষতি", kotlin.math.abs(diff), kotlin.math.abs(pct)),
                    subtitle = "ক্রয়মূল্য ৳$costStr -> বিক্রয়মূল্য ৳$sellStr"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("ক্রয়মূল্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sellStr, onValueChange = { sellStr = it }, label = { Text("বিক্রয়মূল্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "electricity_bill" -> {
            var unitStr by remember { mutableStateOf("180") }
            val units = unitStr.toDoubleOrNull() ?: 0.0
            val (energy, vat, total) = SuperToolsEngine.estimateBdElectricityBill(units)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "সম্ভাব্য বিল: ৳ %.2f টাকা", total),
                    subtitle = String.format(Locale.US, "বিদ্যুৎ চার্জ ৳%.0f + ডিমান্ড চার্জ ৳৮৪ + ৫%% ভ্যাট (৳%.1f)", energy, vat)
                )
                OutlinedTextField(value = unitStr, onValueChange = { unitStr = it }, label = { Text("ব্যবহৃত ইউনিট (kWh)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "fuel_trip_cost" -> {
            var distStr by remember { mutableStateOf("120") }
            var mileageStr by remember { mutableStateOf("45") }
            var priceStr by remember { mutableStateOf("130") }
            val dist = distStr.toDoubleOrNull() ?: 0.0
            val mileage = (mileageStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
            val liters = dist / mileage
            val cost = liters * (priceStr.toDoubleOrNull() ?: 0.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মোট তেল খরচ: ৳ %.0f টাকা", cost),
                    subtitle = String.format(Locale.US, "প্রয়োজনীয় তেল: %.2f লিটার (মাইলেজ %.0f কিমি/লি.)", liters, mileage)
                )
                OutlinedTextField(value = distStr, onValueChange = { distStr = it }, label = { Text("দূরত্ব (কিলোমিটার)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mileageStr, onValueChange = { mileageStr = it }, label = { Text("মাইলেজ (km/L)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("তেলের দাম (৳/L)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "age_difference", "date_duration" -> {
            var y1 by remember { mutableStateOf("1999") }
            var m1 by remember { mutableStateOf("5") }
            var d1 by remember { mutableStateOf("15") }
            var y2 by remember { mutableStateOf("2026") }
            var m2 by remember { mutableStateOf("12") }
            var d2 by remember { mutableStateOf("6") }
            val c1 = Calendar.getInstance().apply { set(y1.toIntOrNull() ?: 2000, ((m1.toIntOrNull() ?: 1) - 1).coerceIn(0, 11), (d1.toIntOrNull() ?: 1).coerceIn(1, 31)) }
            val c2 = Calendar.getInstance().apply { set(y2.toIntOrNull() ?: 2026, ((m2.toIntOrNull() ?: 1) - 1).coerceIn(0, 11), (d2.toIntOrNull() ?: 1).coerceIn(1, 31)) }
            val diffDays = kotlin.math.abs((c2.timeInMillis - c1.timeInMillis) / (1000L * 60L * 60L * 24L))
            val approxYears = diffDays / 365
            val remMonths = (diffDays % 365) / 30
            val remDays = (diffDays % 365) % 30
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "মোট $diffDays দিন (${diffDays / 7} সপ্তাহ)",
                    subtitle = "প্রায় $approxYears বছর $remMonths মাস $remDays দিন (কর্মদিবস ~${(diffDays * 5) / 7} দিন)"
                )
                Text("১ম তারিখ (দিন / মাস / বছর):", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = d1, onValueChange = { d1 = it }, label = { Text("দিন") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = m1, onValueChange = { m1 = it }, label = { Text("মাস") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = y1, onValueChange = { y1 = it }, label = { Text("বছর") }, singleLine = true, modifier = Modifier.weight(1.2f))
                }
                Text("২য় তারিখ (দিন / মাস / বছর):", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = d2, onValueChange = { d2 = it }, label = { Text("দিন") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = m2, onValueChange = { m2 = it }, label = { Text("মাস") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = y2, onValueChange = { y2 = it }, label = { Text("বছর") }, singleLine = true, modifier = Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
fun ToolResultBanner(headline: String, subtitle: String) {
    Surface(
        color = Emerald600.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Emerald600)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CopyTextActionButton(context: Context, label: String, textToCopy: String) {
    Button(
        onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(label, textToCopy))
            Toast.makeText(context, "$label কপি করা হয়েছে।", Toast.LENGTH_SHORT).show()
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text("কপি করুন") }
}
