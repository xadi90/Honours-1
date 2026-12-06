package com.example.ui.screens.superhub

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.SuperToolsEngine
import com.example.data.catalog.HundredFeaturesCatalog
import com.example.ui.screens.tools.FinanceAndHealthCalculator
import com.example.ui.theme.Emerald600
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HealthToolWorkspace(toolId: String) {
    when (toolId) {
        "bmi_calc" -> {
            var wtStr by remember { mutableStateOf("65") }
            var htStr by remember { mutableStateOf("170") }
            val res = FinanceAndHealthCalculator.calculateBmi(wtStr.toDoubleOrNull() ?: 60.0, htStr.toDoubleOrNull() ?: 165.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "BMI: %.1f • %s", res.bmi, res.categoryBn),
                    subtitle = String.format(Locale.US, "আদর্শ ওজন সীমা: %.0f–%.0f কেজি • দৈনিক পানি: %.1f লিটার", res.idealMinKg, res.idealMaxKg, res.dailyWaterLiters)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = wtStr, onValueChange = { wtStr = it }, label = { Text("ওজন (কেজি)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = htStr, onValueChange = { htStr = it }, label = { Text("উচ্চতা (সেমি)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "bmr_tdee" -> {
            var wtStr by remember { mutableStateOf("65") }
            var htStr by remember { mutableStateOf("170") }
            var ageStr by remember { mutableStateOf("23") }
            var isMale by remember { mutableStateOf(true) }
            var mult by remember { mutableStateOf(1.375) }
            val (bmr, tdee) = SuperToolsEngine.calculateBmrTdee(wtStr.toDoubleOrNull() ?: 60.0, htStr.toDoubleOrNull() ?: 168.0, ageStr.toIntOrNull() ?: 22, isMale, mult)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "দৈনিক ক্যালরি (TDEE): %.0f kcal", tdee),
                    subtitle = String.format(Locale.US, "BMR: %.0f kcal • ওজন কমাতে ~%.0f kcal • বাড়াতে ~%.0f kcal", bmr, tdee - 450, tdee + 450)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("পুরুষ") })
                    FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("নারী") })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(1.2 to "কম পরিশ্রম", 1.375 to "হালকা ব্যায়াম", 1.55 to "মাঝারি", 1.725 to "বেশি পরিশ্রম")) { (m, lbl) ->
                        FilterChip(selected = mult == m, onClick = { mult = m }, label = { Text(lbl) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = wtStr, onValueChange = { wtStr = it }, label = { Text("ওজন (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = htStr, onValueChange = { htStr = it }, label = { Text("উচ্চতা (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = ageStr, onValueChange = { ageStr = it }, label = { Text("বয়স") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
            }
        }

        "water_tracker" -> {
            var wtStr by remember { mutableStateOf("65") }
            var glasses by remember { mutableIntStateOf(3) }
            val goalLiters = ((wtStr.toDoubleOrNull() ?: 60.0) * 0.035).coerceIn(1.5, 5.0)
            val goalGlasses = kotlin.math.ceil((goalLiters * 1000.0) / 250.0).toInt()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "আজ খাওয়া হয়েছে: $glasses / $goalGlasses গ্লাস",
                    subtitle = String.format(Locale.US, "লক্ষ্য: %.1f লিটার (১ গ্লাস = ২৫০ মি.লি.)", goalLiters)
                )
                LinearProgressIndicator(progress = { (glasses.toFloat() / goalGlasses.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { glasses += 1 }, modifier = Modifier.weight(1f)) { Text("+ ১ গ্লাস পানি") }
                    OutlinedButton(onClick = { if (glasses > 0) glasses -= 1 }) { Text("- ১ গ্লাস") }
                    OutlinedButton(onClick = { glasses = 0 }) { Text("রিসেট") }
                }
                OutlinedTextField(value = wtStr, onValueChange = { wtStr = it }, label = { Text("আপনার ওজন (কেজি)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "sleep_cycle" -> {
            var hour by remember { mutableIntStateOf(23) }
            var minute by remember { mutableIntStateOf(0) }
            val suggestions = SuperToolsEngine.calculateSleepCyclesFromBedtime(hour, minute)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "ঘুমাতে যাওয়ার সময়: ${String.format(Locale.US, "%02d:%02d", hour, minute)}",
                    subtitle = "প্রতিটি ঘুম চক্র ৯০ মিনিট — চক্র শেষে উঠলে শরীর ফ্রেশ থাকে"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(22 to "১০:০০ PM", 23 to "১১:০০ PM", 0 to "১২:০০ AM", 1 to "১:০০ AM").forEach { (h, lbl) ->
                        FilterChip(selected = hour == h, onClick = { hour = h; minute = 0 }, label = { Text(lbl) })
                    }
                }
                suggestions.forEach { s ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(s, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        "breathing_478" -> {
            var running by remember { mutableStateOf(false) }
            var tick by remember { mutableIntStateOf(0) }
            LaunchedEffect(running) {
                while (running) {
                    delay(1000L)
                    tick = (tick + 1) % 19
                }
            }
            val (phase, secInPhase, targetScale) = when {
                tick < 4 -> Triple("গভীর শ্বাস নিন (Inhale)", 4 - tick, 1.25f)
                tick < 11 -> Triple("শ্বাস ধরে রাখুন (Hold)", 11 - tick, 1.25f)
                else -> Triple("ধীরে শ্বাস ছাড়ুন (Exhale)", 19 - tick, 0.85f)
            }
            val scaleAnim by animateFloatAsState(targetValue = if (running) targetScale else 1f, animationSpec = tween(850), label = "breath_scale")
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(130.dp)
                        .scale(scaleAnim)
                        .clip(CircleShape)
                        .background(Emerald600.copy(alpha = 0.2f))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (running) "$secInPhase" else "4-7-8", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Emerald600)
                        Text(if (running) phase else "শান্ত হোন", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Button(onClick = { running = !running; if (!running) tick = 0 }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (running) "বিরতি দিন" else "৪-৭-৮ ব্যায়াম শুরু করুন")
                }
            }
        }

        "blood_donor" -> {
            var selectedGroup by remember { mutableStateOf("A+") }
            val info = HundredFeaturesCatalog.bloodCompatibilityList.first { it.bloodGroup == selectedGroup }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(HundredFeaturesCatalog.bloodCompatibilityList) { item ->
                        FilterChip(selected = selectedGroup == item.bloodGroup, onClick = { selectedGroup = item.bloodGroup }, label = { Text(item.bloodGroup) })
                    }
                }
                ToolResultBanner(
                    headline = "রক্তের গ্রুপ: ${info.bloodGroup}",
                    subtitle = "রক্ত দিতে পারবেন: ${info.canDonateTo}\nরক্ত নিতে পারবেন: ${info.canReceiveFrom}"
                )
            }
        }

        "due_date_est" -> {
            var weeksAgoStr by remember { mutableStateOf("12") }
            val weeks = (weeksAgoStr.toIntOrNull() ?: 8).coerceIn(1, 40)
            val cal = Calendar.getInstance().apply { add(Calendar.WEEK_OF_YEAR, 40 - weeks) }
            val dt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "সম্ভাব্য তারিখ (EDD): $dt",
                    subtitle = "বর্তমান সময়: $weeks সপ্তাহ • বাকি আছে ${40 - weeks} সপ্তাহ (মোট ৪০ সপ্তাহ হিসাব)"
                )
                OutlinedTextField(value = weeksAgoStr, onValueChange = { weeksAgoStr = it }, label = { Text("শেষ মাসিকের কত সপ্তাহ হয়েছে?") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "step_calorie" -> {
            var stepsStr by remember { mutableStateOf("7500") }
            var wtStr by remember { mutableStateOf("65") }
            val steps = (stepsStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val wt = (wtStr.toDoubleOrNull() ?: 65.0).coerceAtLeast(25.0)
            val km = (steps * 0.76) / 1000.0
            val kcal = steps * 0.04 * (wt / 65.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%.2f কিমি • %.0f ক্যালরি বার্ন", km, kcal),
                    subtitle = "প্রতিদিন ৮,০০০+ ধাপ হাঁটা হৃদযন্ত্রের জন্য অত্যন্ত উপকারী"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stepsStr, onValueChange = { stepsStr = it }, label = { Text("মোট ধাপ (Steps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = wtStr, onValueChange = { wtStr = it }, label = { Text("ওজন (কেজি)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "body_fat" -> {
            var isMale by remember { mutableStateOf(true) }
            var hStr by remember { mutableStateOf("170") }
            var wStr by remember { mutableStateOf("84") }
            var nStr by remember { mutableStateOf("38") }
            var hipStr by remember { mutableStateOf("94") }
            val pct = SuperToolsEngine.calculateBodyFatNavy(isMale, hStr.toDoubleOrNull() ?: 170.0, wStr.toDoubleOrNull() ?: 82.0, nStr.toDoubleOrNull() ?: 37.0, hipStr.toDoubleOrNull() ?: 94.0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "আনুমানিক বডি ফ্যাট: %.1f%%", pct),
                    subtitle = "US Navy পরিমাপ পদ্ধতি অনুযায়ী হিসাব"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("পুরুষ") })
                    FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("নারী") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = hStr, onValueChange = { hStr = it }, label = { Text("উচ্চতা cm") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = wStr, onValueChange = { wStr = it }, label = { Text("কোমর cm") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = nStr, onValueChange = { nStr = it }, label = { Text("ঘাড় cm") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                if (!isMale) {
                    OutlinedTextField(value = hipStr, onValueChange = { hipStr = it }, label = { Text("হিপ (Hip) cm") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        "heart_rate_zone" -> {
            var ageStr by remember { mutableStateOf("24") }
            val age = (ageStr.toIntOrNull() ?: 24).coerceIn(10, 95)
            val maxHr = 220 - age
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolResultBanner(
                    headline = "সর্বোচ্চ হার্ট রেট: $maxHr BPM",
                    subtitle = "ফ্যাট বার্ন (৬০-৭০%): ${(maxHr * 0.6).toInt()}–${(maxHr * 0.7).toInt()} BPM • কার্ডিও (৭০-৮৫%): ${(maxHr * 0.7).toInt()}–${(maxHr * 0.85).toInt()} BPM"
                )
                OutlinedTextField(value = ageStr, onValueChange = { ageStr = it }, label = { Text("বয়স (বছর)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "daily_habit_check" -> {
            val habits = remember {
                mutableStateListOf(
                    "সকালে ঘুম থেকে উঠে ১ গ্লাস পানি ও হালকা ব্যায়াম" to true,
                    "সকাল ও রাতের নির্ধারিত ভিটামিন / ওষুধ" to false,
                    "অন্তত ৩০ মিনিট হাঁটা বা শারীরিক পরিশ্রম" to false,
                    "মোবাইল স্ক্রিন বন্ধ করে রাত ১১টার মধ্যে ঘুম" to false
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                habits.forEachIndexed { idx, (label, checked) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Checkbox(checked = checked, onCheckedChange = { habits[idx] = label to it })
                            Text(label, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "first_aid_guide" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HundredFeaturesCatalog.firstAidTipsBn.forEach { (title, guide) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                            Text(guide, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CareerAndTextToolWorkspace(toolId: String) {
    val context = LocalContext.current
    when (toolId) {
        "num_bangla_words", "num_english_words" -> {
            val isBangla = toolId == "num_bangla_words"
            var numStr by remember { mutableStateOf("12550") }
            val num = numStr.filter { it.isDigit() || it == '-' }.toLongOrNull() ?: 0L
            val words = if (isBangla) "${SuperToolsEngine.numberToBanglaWords(num)} টাকা মাত্র" else "${SuperToolsEngine.numberToEnglishWords(num)} Taka Only"
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = words, subtitle = "সংখ্যা: $num")
                OutlinedTextField(value = numStr, onValueChange = { numStr = it }, label = { Text("সংখ্যা বা টাকার অঙ্ক লিখুন") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                CopyTextActionButton(context, "কথায় লেখা", words)
            }
        }

        "text_cleaner" -> {
            var text by remember { mutableStateOf("") }
            var output by remember { mutableStateOf("") }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it; output = it }, label = { Text("টেক্সট পেস্ট করুন") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { output = text.uppercase() }, modifier = Modifier.weight(1f)) { Text("UPPER") }
                    OutlinedButton(onClick = { output = text.lowercase() }, modifier = Modifier.weight(1f)) { Text("lower") }
                    OutlinedButton(onClick = { output = text.replace(Regex("[ \\t]+"), " ").trim() }, modifier = Modifier.weight(1f)) { Text("ক্লিন") }
                }
                if (output.isNotBlank()) {
                    ToolResultBanner(headline = output, subtitle = "রূপান্তরিত টেক্সট")
                    CopyTextActionButton(context, "ক্লিন টেক্সট", output)
                }
            }
        }

        "password_studio" -> {
            var pwd by remember { mutableStateOf(SuperToolsEngine.generateSecurePassword(14, true)) }
            val (score, label) = SuperToolsEngine.evaluatePasswordStrength(pwd)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = pwd, subtitle = "শক্তি: $label ($score/100)")
                LinearProgressIndicator(progress = { score / 100f }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pwd, onValueChange = { pwd = it }, label = { Text("নিজের পাসওয়ার্ড যাচাই করুন") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(onClick = { pwd = SuperToolsEngine.generateSecurePassword(14, true) }, modifier = Modifier.fillMaxWidth()) { Text("নতুন শক্তিশালী পাসওয়ার্ড তৈরি করুন") }
                CopyTextActionButton(context, "পাসওয়ার্ড", pwd)
            }
        }

        "typing_wpm_test" -> {
            val sample = "National University Honours students can succeed in BCS and bank exams with daily practice."
            var typed by remember { mutableStateOf("") }
            var startedAtMs by remember { mutableLongStateOf(0L) }
            var nowMs by remember { mutableLongStateOf(0L) }
            LaunchedEffect(typed) {
                if (typed.isNotEmpty() && startedAtMs == 0L) startedAtMs = System.currentTimeMillis()
                nowMs = System.currentTimeMillis()
            }
            val elapsedSec = if (startedAtMs > 0L) ((nowMs - startedAtMs) / 1000.0).coerceAtLeast(1.0) else 1.0
            val wordsTyped = typed.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
            val wpm = if (typed.isEmpty()) 0 else ((wordsTyped / elapsedSec) * 60.0).toInt()
            val matches = typed.indices.count { i -> i < sample.length && typed[i] == sample[i] }
            val acc = if (typed.isEmpty()) 100 else ((matches * 100.0) / typed.length).toInt()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = "গতি: $wpm WPM • নির্ভুলতা: $acc%", subtitle = "নিচের বাক্যটি দেখে দ্রুত টাইপ করুন:")
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(sample, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp))
                }
                OutlinedTextField(value = typed, onValueChange = { typed = it }, label = { Text("এখানে টাইপ করা শুরু করুন") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { typed = ""; startedAtMs = 0L }, modifier = Modifier.fillMaxWidth()) { Text("আবার শুরু করুন") }
            }
        }

        "viva_prep_guide" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "১. Introduce Yourself (নিজের পরিচয়)" to "My name is [Name]. I completed my Honours in Political Science from Sujat Ali Honours College under National University. My strengths are analytical thinking, clear communication, and consistent hard work.",
                    "২. কেন এই চাকরি / ক্যাডার পছন্দ করেছেন?" to "এই পদটি আমাকে সরাসরি জনসেবা, প্রশাসনিক দক্ষতা উন্নয়ন এবং আমার একাডেমিক জ্ঞান বাস্তবে প্রয়োগ করার সুযোগ দেবে।",
                    "৩. আপনার নিজের জেলা সম্পর্কে ৩টি গুরুত্বপূর্ণ তথ্য" to "ভৌগোলিক অবস্থান, ঐতিহাসিক ও মুক্তিযুদ্ধের অবদান এবং প্রধান কৃষি/অর্থনৈতিক অবদান গুছিয়ে রাখুন।"
                ).forEach { (q, a) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(q, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text(a, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "email_sms_tpl" -> {
            val msgs = listOf(
                "জরুরি ছুটির SMS (অফিস/কলেজ)" to "Assalamu Alaikum Sir, due to sudden unavoidable personal reasons, I am unable to attend today. Kindly grant me 1 day leave. Regards, [Your Name].",
                "চাকরির CV পাঠানোর ইমেইল" to "Dear Hiring Manager,\nPlease find attached my CV for the advertised position. I hold an Honours degree under National University and look forward to an interview.\nBest regards,\n[Your Name]",
                "শিক্ষকের নিকট নোট/পরামর্শ চাওয়া" to "Assalamu Alaikum Sir, could you please share your valuable guideline on the upcoming Honours exam syllabus? Thank you."
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                msgs.forEach { (title, body) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text(body, style = MaterialTheme.typography.bodySmall)
                            CopyTextActionButton(context, title, body)
                        }
                    }
                }
            }
        }
    }
}
