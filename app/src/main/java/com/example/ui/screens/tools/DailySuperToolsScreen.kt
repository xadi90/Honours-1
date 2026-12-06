package com.example.ui.screens.tools

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppSecurityGuard
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.CurrencyRatesData
import com.example.data.model.PrayerTimingsData
import com.example.data.model.UiState
import com.example.data.model.WeatherForecastData
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.SecureInAppWebBrowser
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.SuperAppViewModel
import java.util.Locale

@Composable
fun DailySuperToolsScreen(
    viewModel: SuperAppViewModel,
    initialTab: Int = 0,
    onOpenSuperHub: () -> Unit = {},
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val districtId by viewModel.preferredDistrictId.collectAsStateWithLifecycle()
    val weatherState by viewModel.weather.collectAsStateWithLifecycle()
    val prayerState by viewModel.prayerTimings.collectAsStateWithLifecycle()
    val currencyState by viewModel.currencyRates.collectAsStateWithLifecycle()
    val studyTasks by viewModel.studyTasks.collectAsStateWithLifecycle()
    val attendanceCourses by viewModel.attendanceCourses.collectAsStateWithLifecycle()
    val focusMinutes by viewModel.totalFocusMinutes.collectAsStateWithLifecycle()
    val expenseEntries by viewModel.expenseEntries.collectAsStateWithLifecycle()
    val quickNotes by viewModel.quickNotes.collectAsStateWithLifecycle()

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }
    var activeBrowserTitle by remember { mutableStateOf("") }
    var activeBrowserUrl by remember { mutableStateOf("") }

    LaunchedEffect(districtId) {
        viewModel.refreshDailyUtilities(districtId)
    }

    val openPortal: (String, String) -> Unit = { title, rawUrl ->
        val safe = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safe == null) {
            Toast.makeText(context, "অবৈধ বা অনিরাপদ লিংক।", Toast.LENGTH_SHORT).show()
        } else {
            activeBrowserTitle = title
            activeBrowserUrl = safe
        }
    }

    val dialNumber: (String) -> Unit = { number ->
        val safeUri = AppSecurityGuard.sanitizeActionUri("tel:$number")
        if (safeUri != null) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(safeUri)))
            }.onFailure {
                Toast.makeText(context, "ডায়ালার চালু করা যায়নি।", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (activeBrowserUrl.isNotBlank()) {
        SecureInAppWebBrowser(
            pageTitle = activeBrowserTitle,
            initialUrl = activeBrowserUrl,
            onClose = {
                activeBrowserTitle = ""
                activeBrowserUrl = ""
            }
        )
        return
    }

    val tabs = listOf(
        "আবহাওয়া ও নামাজ",
        "ফোকাস ও রুটিন",
        "৭৫% ক্লাস হাজিরা",
        "জরুরি সেবা ও নাগরিক",
        "হিসাব, জমি ও স্বাস্থ্য",
        "নোট, আবেদন ও ভোকাবুলারি"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "দৈনন্দিন ও স্টুডেন্ট সুপার-টুলস",
            subtitle = "১২+ ফিচার: আবহাওয়া • নামাজ • হিসাব • EMI • জমি • BMI • নোট • আবেদন",
            onBackClick = onBackClick,
            actions = {
                IconButton(
                    onClick = { viewModel.refreshDailyUtilities(districtId) },
                    modifier = Modifier.testTag("tools_refresh_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "রিফ্রেশ")
                }
            }
        )

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("tools_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    onClick = onOpenSuperHub,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy900),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_open_100_hub_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Navy900, Color(0xFF1E3A8A))))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "১০০+ সম্পূর্ণ সুপার-টুলস ও ক্যালকুলেটর হাব",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "একাডেমিক, মেস, বিকাশ/ব্যাংক, জমি, স্বাস্থ্য, ইসলামিক ও ICT →",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(color = Gold500, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                text = "খুলুন",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Navy900,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            when (selectedTab) {
                0 -> {
                    item {
                        Text(
                            text = "আপনার জেলা নির্বাচন করুন",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SuperAppCatalog.bangladeshDistricts, key = { it.id }) { district ->
                                FilterChip(
                                    selected = districtId == district.id,
                                    onClick = { viewModel.selectDistrict(district.id) },
                                    label = { Text(district.nameBn) },
                                    modifier = Modifier.testTag("district_chip_${district.id}")
                                )
                            }
                        }
                    }

                    item { WeatherCardSection(weatherState) }
                    item { PrayerTimingsCardSection(prayerState) }
                    item { CurrencyConverterCardSection(currencyState) }
                }

                1 -> {
                    item {
                        PomodoroAndPlannerTabContent(
                            tasks = studyTasks,
                            totalFocusMinutes = focusMinutes,
                            onAddFocusMinutes = { viewModel.recordFocusMinutes(it) },
                            onAddTask = { title, subj -> viewModel.addStudyTask(title, subj) },
                            onToggleTask = { viewModel.toggleStudyTask(it) },
                            onDeleteTask = { viewModel.deleteStudyTask(it) }
                        )
                    }
                }

                2 -> {
                    item {
                        ClassAttendanceTabContent(
                            courses = attendanceCourses,
                            onAddCourse = { viewModel.addAttendanceCourse(it) },
                            onRecordAttendance = { id, present -> viewModel.recordAttendance(id, present) },
                            onDeleteCourse = { viewModel.deleteAttendanceCourse(it) }
                        )
                    }
                }

                3 -> {
                    item {
                        Text(
                            text = "বাংলাদেশ জাতীয় জরুরি হেল্পলাইন (এক ট্যাপে কল)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(SuperAppCatalog.emergencyHelplines, key = { it.id }) { help ->
                        Card(
                            onClick = { dialNumber(help.number) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("helpline_${help.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = CrimsonError.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = help.number,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CrimsonError
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(help.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        help.descriptionBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { dialNumber(help.number) }) {
                                    Icon(Icons.Default.Call, contentDescription = "${help.number} কল করুন", tint = Emerald600)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "নাগরিক ও সরকারি ই-সেবা পোর্টাল (HTTPS)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(SuperAppCatalog.civicPortals, key = { it.id }) { portal ->
                        Card(
                            onClick = { openPortal(portal.titleBn, portal.url) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth().testTag("civic_portal_${portal.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(portal.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(portal.descriptionBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(onClick = { openPortal(portal.titleBn, portal.url) }) {
                                    Text("খুলুন")
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        FinanceLandAndHealthTabContent(
                            expenses = expenseEntries,
                            onAddExpense = { title, cat, amt, type ->
                                viewModel.addExpenseEntry(title, cat, amt, type)
                            },
                            onDeleteExpense = { viewModel.deleteExpenseEntry(it) }
                        )
                    }
                }

                5 -> {
                    item {
                        NotesLettersAndVocabTabContent(
                            notes = quickNotes,
                            onAddNote = { title, body, tag ->
                                viewModel.addQuickNote(title, body, tag)
                            },
                            onDeleteNote = { viewModel.deleteQuickNote(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherCardSection(state: UiState<WeatherForecastData>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C4A6E)),
        modifier = Modifier.fillMaxWidth().testTag("weather_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7))))
                .padding(16.dp)
        ) {
            when (state) {
                is UiState.Idle, is UiState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                        Text("আবহাওয়ার তথ্য লোড হচ্ছে...", color = Color.White)
                    }
                }
                is UiState.Error -> {
                    Text("আবহাওয়া লোড হয়নি: ${state.message}", color = Color.White)
                }
                is UiState.Success -> {
                    val w = state.data
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "লাইভ আবহাওয়া • ${w.districtNameBn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f°C • %s", w.temperatureC, w.conditionBn),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Icon(Icons.Default.WbSunny, contentDescription = null, tint = Gold500, modifier = Modifier.size(38.dp))
                        }
                        Text(
                            text = String.format(
                                Locale.US,
                                "সর্বোচ্চ %.0f°C / সর্বনিম্ন %.0f°C • আর্দ্রতা %d%% • বাতাস %.1f km/h",
                                w.maxTempC, w.minTempC, w.humidityPercent, w.windSpeedKmh
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimingsCardSection(state: UiState<PrayerTimingsData>) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("prayer_timings_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Mosque, contentDescription = null, tint = Emerald600)
                Text("নামাজের সময়সূচি ও সেহরি/ইফতার", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            when (state) {
                is UiState.Idle, is UiState.Loading -> Text("সময়সূচি লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                is UiState.Error -> Text("নামাজের সময় পাওয়া যায়নি (${state.message})", style = MaterialTheme.typography.bodySmall)
                is UiState.Success -> {
                    val p = state.data
                    Text(
                        text = "${p.districtNameBn} • ${p.readableDate} (${p.hijriDate})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val rows = listOf(
                        "সেহরি শেষ (ইমসাক)" to p.imsak,
                        "ফজর" to p.fajr,
                        "সূর্যোদয়" to p.sunrise,
                        "যোহর" to p.dhuhr,
                        "আসর" to p.asr,
                        "মাগরিব / ইফতার" to p.maghrib,
                        "ইশা" to p.isha
                    )
                    rows.forEach { (label, time) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall)
                            Text(time, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Navy900)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyConverterCardSection(state: UiState<CurrencyRatesData>) {
    var amountText by remember { mutableStateOf("100") }
    var selectedCurrency by remember { mutableStateOf("USD") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("currency_converter_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CurrencyExchange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("লাইভ বৈদেশিক মুদ্রা -> টাকা (BDT)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            when (state) {
                is UiState.Idle, is UiState.Loading -> Text("বিনিময় হার লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                is UiState.Error -> Text("মুদ্রা বিনিময় হার লোড হয়নি", style = MaterialTheme.typography.bodySmall)
                is UiState.Success -> {
                    val rates = state.data.ratesToBdt
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rates.keys.toList()) { code ->
                            FilterChip(
                                selected = selectedCurrency == code,
                                onClick = { selectedCurrency = code },
                                label = { Text(code) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("পরিমাণ ($selectedCurrency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val unitRate = rates[selectedCurrency] ?: 0.0
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val totalBdt = amount * unitRate
                    Surface(
                        color = Emerald600.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = String.format(Locale.US, "%.2f %s = ৳ %.2f BDT", amount, selectedCurrency, totalBdt),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Emerald600
                            )
                            Text(
                                text = String.format(Locale.US, "১ %s = ৳ %.2f টাকা", selectedCurrency, unitRate),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
