package com.example.ui.screens.superhub

import android.util.Base64
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.SuperToolsEngine
import com.example.data.catalog.HundredFeaturesCatalog
import com.example.data.catalog.SuperAppCatalog
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy900
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun IslamicToolWorkspace(toolId: String) {
    when (toolId) {
        "digital_tasbih" -> {
            var count by remember { mutableIntStateOf(0) }
            var totalAll by remember { mutableIntStateOf(0) }
            var target by remember { mutableIntStateOf(33) }
            var dhikr by remember { mutableStateOf("সুবহানাল্লাহ (SubhanAllah)") }
            val phrases = listOf("সুবহানাল্লাহ (SubhanAllah)", "আলহামদুলিল্লাহ (Alhamdulillah)", "আল্লাহু আকবার (Allahu Akbar)", "আস্তাগফিরুল্লাহ (Astaghfirullah)")
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(phrases) { p ->
                        FilterChip(selected = dhikr == p, onClick = { dhikr = p }, label = { Text(p.substringBefore(" ")) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(33, 99, 100).forEach { t ->
                        FilterChip(selected = target == t, onClick = { target = t }, label = { Text("লক্ষ্য $t") })
                    }
                }
                ToolResultBanner(headline = "$count / $target", subtitle = "$dhikr • মোট গণনা: $totalAll")
                Button(
                    onClick = {
                        count = if (count + 1 > target) 1 else count + 1
                        totalAll += 1
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                ) {
                    Text("তসবীহ পড়ুন (+১)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { count = 0 }, modifier = Modifier.fillMaxWidth()) { Text("বর্তমান চক্র রিসেট") }
            }
        }

        "qibla_angle" -> {
            var selectedDistrict by remember { mutableStateOf(SuperAppCatalog.bangladeshDistricts.first()) }
            val qiblaDeg = SuperToolsEngine.calculateQiblaAngleDegrees(selectedDistrict.latitude, selectedDistrict.longitude)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SuperAppCatalog.bangladeshDistricts, key = { it.id }) { d ->
                        FilterChip(selected = selectedDistrict.id == d.id, onClick = { selectedDistrict = d }, label = { Text(d.nameBn) })
                    }
                }
                Canvas(modifier = Modifier.size(140.dp)) {
                    val r = size.minDimension / 2f - 8f
                    drawCircle(color = Navy900, radius = r, style = Stroke(width = 4f))
                    val rad = (qiblaDeg - 90.0) * PI / 180.0
                    val end = Offset(
                        x = center.x + (r * 0.8f * cos(rad)).toFloat(),
                        y = center.y + (r * 0.8f * sin(rad)).toFloat()
                    )
                    drawLine(color = Gold500, start = center, end = end, strokeWidth = 8f)
                    drawCircle(color = Emerald600, radius = 8f, center = end)
                }
                ToolResultBanner(
                    headline = "কিবলা কোণ: $qiblaDeg° (উত্তর-পশ্চিম / WNW)",
                    subtitle = "${selectedDistrict.nameBn} থেকে কাবা শরীফ ঠিক পশ্চিম থেকে সামান্য উত্তর-পশ্চিম দিকে।"
                )
            }
        }

        "hijri_bangla_cal" -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("আরবি / হিজরি ১২ মাস", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                HundredFeaturesCatalog.hijriMonthsBn.forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(4.dp))
                Text("বাংলা ১২ মাস ও ৬ ঋতু", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                HundredFeaturesCatalog.banglaMonthsBn.forEach { m ->
                    Text("• $m", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        "faraid_miras" -> {
            var estateStr by remember { mutableStateOf("1000000") }
            var sonsStr by remember { mutableStateOf("1") }
            var daughtersStr by remember { mutableStateOf("1") }
            var hasWife by remember { mutableStateOf(true) }
            var hasFather by remember { mutableStateOf(false) }
            var hasMother by remember { mutableStateOf(true) }
            val res = SuperToolsEngine.calculateFaraidInheritance(
                estateBdt = estateStr.toDoubleOrNull() ?: 0.0,
                sons = sonsStr.toIntOrNull() ?: 0,
                daughters = daughtersStr.toIntOrNull() ?: 0,
                hasWife = hasWife,
                hasHusband = false,
                hasFather = hasFather,
                hasMother = hasMother
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = estateStr, onValueChange = { estateStr = it }, label = { Text("মোট সম্পত্তি / টাকা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sonsStr, onValueChange = { sonsStr = it }, label = { Text("পুত্র সংখ্যা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = daughtersStr, onValueChange = { daughtersStr = it }, label = { Text("কন্যা সংখ্যা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = hasWife, onClick = { hasWife = !hasWife }, label = { Text("স্ত্রী") })
                    FilterChip(selected = hasFather, onClick = { hasFather = !hasFather }, label = { Text("পিতা") })
                    FilterChip(selected = hasMother, onClick = { hasMother = !hasMother }, label = { Text("মাতা") })
                }
                ToolResultBanner(
                    headline = String.format(Locale.US, "প্রতি পুত্র: ৳ %.0f • প্রতি কন্যা: ৳ %.0f", res.perSonShareBdt, res.perDaughterShareBdt),
                    subtitle = String.format(Locale.US, "স্ত্রী: ৳%.0f • মাতা: ৳%.0f • পিতা: ৳%.0f\n%s", res.wifeShareBdt, res.motherShareBdt, res.fatherShareBdt, res.summaryNotes)
                )
            }
        }

        "daily_amal_check" -> {
            val amals = remember {
                mutableStateListOf(
                    "ফজর নামাজ" to false, "যোহর নামাজ" to false, "আসর নামাজ" to false,
                    "মাগরিব নামাজ" to false, "ইশা নামাজ" to false,
                    "সকাল-সন্ধ্যা দোয়া ও তিলাওয়াত" to false
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                amals.forEachIndexed { idx, (label, checked) ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                            Checkbox(checked = checked, onCheckedChange = { amals[idx] = label to it })
                            Text(label, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "masnun_dua" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HundredFeaturesCatalog.masnunDuas.forEach { d ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(d.occasionBn, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Text(d.arabicText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("উচ্চারণ: ${d.pronunciationBn}", style = MaterialTheme.typography.bodySmall, color = Emerald600)
                            Text("অর্থ: ${d.meaningBn}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        "bangla_idioms" -> {
            var q by remember { mutableStateOf("") }
            val filtered = HundredFeaturesCatalog.banglaIdioms.filter { q.isBlank() || it.idiom.contains(q) || it.meaning.contains(q) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("বাগধারা খুঁজুন...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                filtered.forEach { item ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${item.idiom} — ${item.meaning}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text("উদাহরণ: ${item.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        "weekday_finder" -> {
            var dStr by remember { mutableStateOf("16") }
            var mStr by remember { mutableStateOf("12") }
            var yStr by remember { mutableStateOf("1971") }
            val y = yStr.toIntOrNull() ?: 2000
            val m = ((mStr.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
            val d = (dStr.toIntOrNull() ?: 1).coerceIn(1, 31)
            val cal = Calendar.getInstance().apply { set(y, m, d) }
            val dayName = SimpleDateFormat("EEEE (dd MMM yyyy)", Locale.getDefault()).format(cal.time)
            val isLeap = (y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = dayName,
                    subtitle = "$y সাল ${if (isLeap) "একটি অধিবর্ষ (Leap Year)" else "অধিবর্ষ নয়"}"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = dStr, onValueChange = { dStr = it }, label = { Text("দিন") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mStr, onValueChange = { mStr = it }, label = { Text("মাস") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = yStr, onValueChange = { yStr = it }, label = { Text("বছর") }, singleLine = true, modifier = Modifier.weight(1.2f))
                }
            }
        }
    }
}

@Composable
fun TechIctToolWorkspace(toolId: String) {
    val context = LocalContext.current
    when (toolId) {
        "base_converter" -> {
            var decStr by remember { mutableStateOf("42") }
            val n = decStr.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "Binary: ${n.toString(2)}  •  Hex: ${n.toString(16).uppercase()}",
                    subtitle = "Decimal: $n  •  Octal: ${n.toString(8)}"
                )
                OutlinedTextField(value = decStr, onValueChange = { decStr = it }, label = { Text("দশমিক সংখ্যা (Decimal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "base64_url_tool" -> {
            var raw by remember { mutableStateOf("Solución Super App") }
            val b64 = Base64.encodeToString(raw.toByteArray(), Base64.NO_WRAP)
            val urlEnc = SuperToolsEngine.encodeUrlSafe(raw)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("ইনপুট টেক্সট / URL") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                ToolResultBanner(headline = "Base64: $b64", subtitle = "URL Encoded: $urlEnc")
                CopyTextActionButton(context, "Base64", b64)
            }
        }

        "json_formatter" -> {
            var jsonIn by remember { mutableStateOf("""{"app":"Solución","tagline":"Learn • Solve • Excel","active":true}""") }
            val formatted = SuperToolsEngine.formatAndValidateJson(jsonIn)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = jsonIn, onValueChange = { jsonIn = it }, label = { Text("JSON লিখুন বা পেস্ট করুন") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                ToolResultBanner(
                    headline = if (formatted.isSuccess) "বৈধ JSON (Valid)" else "JSON ফরম্যাট ভুল আছে",
                    subtitle = formatted.getOrElse { it.localizedMessage ?: "Invalid JSON" }
                )
                formatted.getOrNull()?.let { CopyTextActionButton(context, "Formatted JSON", it) }
            }
        }

        "color_inspector" -> {
            var r by remember { mutableIntStateOf(25) }
            var g by remember { mutableIntStateOf(118) }
            var b by remember { mutableIntStateOf(210) }
            val hex = String.format(Locale.US, "#%02X%02X%02X", r, g, b)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(14.dp)).background(Color(r, g, b)))
                ToolResultBanner(headline = hex, subtitle = "RGB($r, $g, $b)")
                Text("Red: $r", style = MaterialTheme.typography.labelSmall)
                Slider(value = r.toFloat(), onValueChange = { r = it.toInt() }, valueRange = 0f..255f)
                Text("Green: $g", style = MaterialTheme.typography.labelSmall)
                Slider(value = g.toFloat(), onValueChange = { g = it.toInt() }, valueRange = 0f..255f)
                Text("Blue: $b", style = MaterialTheme.typography.labelSmall)
                Slider(value = b.toFloat(), onValueChange = { b = it.toInt() }, valueRange = 0f..255f)
                CopyTextActionButton(context, "Hex Color", hex)
            }
        }

        "lap_stopwatch" -> {
            var running by remember { mutableStateOf(false) }
            var elapsedMs by remember { mutableLongStateOf(0L) }
            val laps = remember { mutableStateListOf<String>() }
            LaunchedEffect(running) {
                while (running) {
                    delay(100L)
                    elapsedMs += 100L
                }
            }
            val sec = (elapsedMs / 1000L) % 60L
            val min = (elapsedMs / 60000L)
            val tenths = (elapsedMs % 1000L) / 100L
            val formatted = String.format(Locale.US, "%02d:%02d.%d", min, sec, tenths)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ToolResultBanner(headline = formatted, subtitle = "মোট ল্যাপ: ${laps.size}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "বিরতি" else "শুরু") }
                    OutlinedButton(onClick = { if (elapsedMs > 0L) laps.add(0, "ল্যাপ ${laps.size + 1}: $formatted") }) { Text("ল্যাপ") }
                    OutlinedButton(onClick = { running = false; elapsedMs = 0L; laps.clear() }) { Text("রিসেট") }
                }
                laps.take(8).forEach { l -> Text(l, style = MaterialTheme.typography.bodySmall) }
            }
        }

        "custom_countdown" -> {
            var minsStr by remember { mutableStateOf("5") }
            var remainingSec by remember { mutableIntStateOf(300) }
            var running by remember { mutableStateOf(false) }
            LaunchedEffect(running) {
                while (running && remainingSec > 0) {
                    delay(1000L)
                    remainingSec -= 1
                    if (remainingSec == 0) running = false
                }
            }
            val m = remainingSec / 60
            val s = remainingSec % 60
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = String.format(Locale.US, "%02d:%02d", m, s), subtitle = if (remainingSec == 0) "সময় শেষ!" else "কাউন্টডাউন চলছে")
                OutlinedTextField(value = minsStr, onValueChange = { minsStr = it; if (!running) remainingSec = ((it.toIntOrNull() ?: 1).coerceIn(1, 240)) * 60 }, label = { Text("মিনিট সেট করুন") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) { Text(if (running) "বিরতি" else "শুরু করুন") }
                    OutlinedButton(onClick = { running = false; remainingSec = ((minsStr.toIntOrNull() ?: 5).coerceIn(1, 240)) * 60 }) { Text("রিসেট") }
                }
            }
        }

        "random_picker" -> {
            var optionsStr by remember { mutableStateOf("বই পড়া, রিভিশন দেওয়া, মডেল টেস্ট, বিরতি") }
            var result by remember { mutableStateOf("বাছাই করতে বাটনে চাপুন") }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(headline = result, subtitle = "নিরপেক্ষ র‍্যান্ডম ফলাফল")
                OutlinedTextField(value = optionsStr, onValueChange = { optionsStr = it }, label = { Text("কমা দিয়ে অপশন লিখুন") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val list = optionsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        if (list.isNotEmpty()) result = "নির্বাচিত: ${list[Random.nextInt(list.size)]}"
                    }, modifier = Modifier.weight(1f)) { Text("লটারি") }
                    OutlinedButton(onClick = { result = if (Random.nextBoolean()) "কয়েন টস: হেড (Heads)" else "কয়েন টস: টেইল (Tails)" }) { Text("কয়েন") }
                    OutlinedButton(onClick = { result = "ছক্কা (Dice): ${Random.nextInt(1, 7)}" }) { Text("ছক্কা") }
                }
            }
        }

        "ict_logic_gates" -> {
            val gates = listOf("AND", "OR", "NOT", "NAND", "NOR", "XOR", "XNOR")
            var gate by remember { mutableStateOf("AND") }
            var a by remember { mutableStateOf(true) }
            var b by remember { mutableStateOf(false) }
            val out = SuperToolsEngine.evaluateLogicGate(gate, a, b)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(gates) { g -> FilterChip(selected = gate == g, onClick = { gate = g }, label = { Text(g) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Input A: ${if (a) 1 else 0}", fontWeight = FontWeight.Bold)
                    Switch(checked = a, onCheckedChange = { a = it })
                    if (gate != "NOT") {
                        Text("Input B: ${if (b) 1 else 0}", fontWeight = FontWeight.Bold)
                        Switch(checked = b, onCheckedChange = { b = it })
                    }
                }
                ToolResultBanner(
                    headline = "আউটপুট ($gate): ${if (out) "1 (HIGH / TRUE)" else "0 (LOW / FALSE)"}",
                    subtitle = if (gate == "NOT") "NOT গেটে কেবল Input A উল্টে যায়" else "A=${if (a) 1 else 0}, B=${if (b) 1 else 0} এর আউটপুট"
                )
            }
        }
    }
}
