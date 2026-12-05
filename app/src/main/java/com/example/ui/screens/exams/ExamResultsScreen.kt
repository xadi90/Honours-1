package com.example.ui.screens.exams

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.AppSecurityGuard
import com.example.data.catalog.ExamResultsCatalog
import com.example.data.model.ExamResultCategory
import com.example.data.model.ExamResultPortal
import com.example.ui.components.HonoursTopBar
import java.util.Locale

private data class CgpaCourseEntry(
    val id: Int,
    val label: String,
    val creditsText: String = "4",
    val gpaText: String = "3.50"
)

@Composable
fun ExamResultsScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var activePortal by remember { mutableStateOf<ExamResultPortal?>(null) }
    var activePortalUrl by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExamResultCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showSmsBuilder by remember { mutableStateOf(false) }
    var showCgpaCalculator by remember { mutableStateOf(false) }

    val openPortalInApp: (ExamResultPortal, String) -> Unit = { portal, rawUrl ->
        val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "শুধুমাত্র নিরাপদ HTTPS সাইট অনুমোদিত।", Toast.LENGTH_SHORT).show()
        } else {
            activePortal = portal
            activePortalUrl = safeUrl
        }
    }

    val openUrlExternally: (String) -> Unit = { rawUrl ->
        val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl)
        if (safeUrl == null) {
            Toast.makeText(context, "অবৈধ বা অনিরাপদ লিংক।", Toast.LENGTH_SHORT).show()
        } else {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
            }.onFailure {
                Toast.makeText(context, "ব্রাউজার চালু করা যায়নি।", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val portalToView = activePortal
    if (portalToView != null && activePortalUrl.isNotBlank()) {
        SecureResultWebBrowser(
            portalTitle = portalToView.titleBn,
            initialUrl = activePortalUrl,
            onClose = {
                activePortal = null
                activePortalUrl = ""
            },
            onOpenExternal = openUrlExternally
        )
        return
    }

    val filteredPortals = remember(selectedCategory, searchQuery) {
        ExamResultsCatalog.portals.filter { portal ->
            val matchesCat = selectedCategory == ExamResultCategory.ALL || portal.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                portal.titleBn.contains(searchQuery, ignoreCase = true) ||
                portal.titleEn.contains(searchQuery, ignoreCase = true) ||
                portal.badgeLabel.contains(searchQuery, ignoreCase = true) ||
                portal.descriptionBn.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "সকল পরীক্ষার রেজাল্ট",
            subtitle = "All Bangladesh Official Result Portals (HTTPS)",
            onBackClick = onBackClick
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C4A6E)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0C4A6E), Color(0xFF0284C7))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF38BDF8))
                            Text(
                                text = "সরকারি ও অফিশিয়াল রেজাল্ট সাইট হাব",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "NU অনার্স/ডিগ্রি/মাস্টার্স, SSC, HSC, দাখিল, আলিম, কারিগরি, মেডিকেল ও বিশ্ববিদ্যালয় ভর্তির সব ফলাফল এক জায়গায় সরাসরি অ্যাপের ভেতর দেখুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showSmsBuilder = !showSmsBuilder },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).testTag("toggle_sms_result_btn")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "16222 SMS রেজাল্ট",
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showCgpaCalculator = !showCgpaCalculator },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).testTag("toggle_cgpa_calc_btn")
                            ) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "NU CGPA হিসাব",
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (showSmsBuilder) {
                item {
                    Sms16222ResultCard()
                }
            }

            if (showCgpaCalculator) {
                item {
                    NuCgpaCalculatorCard()
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("পরীক্ষা বা বোর্ড খুঁজুন (যেমন: NU, HSC, BTEB, Medical)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("exam_result_search")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExamResultCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.labelBn) }
                        )
                    }
                }
            }

            items(filteredPortals, key = { it.id }) { portal ->
                Card(
                    onClick = { openPortalInApp(portal, portal.url) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("result_portal_${portal.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF0284C7).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = portal.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0369A1),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "HTTPS Official",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF059669),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = portal.titleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = portal.titleEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = portal.descriptionBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { openPortalInApp(portal, portal.url) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("অ্যাপে দেখুন")
                            }
                            if (portal.secondaryUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { openPortalInApp(portal, portal.secondaryUrl) }
                                ) {
                                    Text("সার্ভার-২")
                                }
                            }
                            IconButton(onClick = { openUrlExternally(portal.url) }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open in external browser"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SecureResultWebBrowser(
    portalTitle: String,
    initialUrl: String,
    onClose: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    val context = LocalContext.current
    var currentUrl by remember { mutableStateOf(initialUrl) }
    var progress by remember { mutableIntStateOf(10) }
    var isLoading by remember { mutableStateOf(true) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = true) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onClose()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HonoursTopBar(
            title = portalTitle,
            subtitle = currentUrl.removePrefix("https://").substringBefore("/"),
            onBackClick = onClose,
            actions = {
                IconButton(onClick = { webViewRef?.reload() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "পুনরায় লোড করুন")
                }
                IconButton(onClick = { onOpenExternal(currentUrl) }) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Chrome-এ খুলুন")
                }
            }
        )

        if (isLoading && progress < 100) {
            LinearProgressIndicator(
                progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize().testTag("exam_result_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            builtInZoomControls = true
                            displayZoomControls = false
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            allowFileAccess = false
                            allowContentAccess = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val nextUrl = request?.url?.toString().orEmpty()
                                val safe = AppSecurityGuard.sanitizeHttpsUrl(nextUrl)
                                return if (safe == null) {
                                    Toast.makeText(
                                        context,
                                        "নিরাপত্তার জন্য অনিরাপদ লিংক ব্লক করা হয়েছে।",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    true
                                } else {
                                    currentUrl = safe
                                    false
                                }
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                if (!url.isNullOrBlank()) currentUrl = url
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                if (!url.isNullOrBlank()) currentUrl = url
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                if (newProgress >= 100) isLoading = false
                            }
                        }
                        webViewRef = this
                        loadUrl(initialUrl)
                    }
                }
            )
        }
    }
}

@Composable
private fun Sms16222ResultCard() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var examType by remember { mutableStateOf("HSC") }
    var boardCode by remember { mutableStateOf("DHA") }
    var rollNumber by remember { mutableStateOf("") }
    var passYear by remember { mutableStateOf("2026") }

    val formattedSms = remember(examType, boardCode, rollNumber, passYear) {
        ExamResultsCatalog.buildBoardSmsText(examType, boardCode, rollNumber, passYear)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "16222 SMS রেজাল্ট ফরম্যাট",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("SSC", "HSC", "DAKHIL", "ALIM")) { ex ->
                    FilterChip(selected = examType == ex, onClick = { examType = ex }, label = { Text(ex) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExamResultsCatalog.boardSmsCodes) { (code, label) ->
                    FilterChip(selected = boardCode == code, onClick = { boardCode = code }, label = { Text(label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rollNumber,
                    onValueChange = { rollNumber = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text("Roll No") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = passYear,
                    onValueChange = { passYear = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(110.dp)
                )
            }
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "SMS Preview (to 16222): $formattedSms",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(formattedSms))
                        Toast.makeText(context, "SMS কপি হয়েছে: $formattedSms", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("কপি করুন")
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:16222")).apply {
                            putExtra("sms_body", formattedSms)
                        }
                        runCatching { context.startActivity(intent) }.onFailure {
                            Toast.makeText(context, "SMS অ্যাপ চালু করা যায়নি।", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("16222-এ পাঠান")
                }
            }
        }
    }
}

@Composable
private fun NuCgpaCalculatorCard() {
    var nextId by remember { mutableIntStateOf(5) }
    val courses = remember {
        mutableStateListOf(
            CgpaCourseEntry(1, "Course 1", "4", "3.50"),
            CgpaCourseEntry(2, "Course 2", "4", "3.75"),
            CgpaCourseEntry(3, "Course 3", "4", "3.25"),
            CgpaCourseEntry(4, "Course 4", "4", "3.50")
        )
    }

    val totalCredits = courses.sumOf { it.creditsText.toDoubleOrNull()?.coerceIn(0.0, 20.0) ?: 0.0 }
    val weightedSum = courses.sumOf { entry ->
        val c = entry.creditsText.toDoubleOrNull()?.coerceIn(0.0, 20.0) ?: 0.0
        val g = entry.gpaText.toDoubleOrNull()?.coerceIn(0.0, 4.0) ?: 0.0
        c * g
    }
    val cgpa = if (totalCredits > 0.0) weightedSum / totalCredits else 0.0
    val grade = ExamResultsCatalog.nuLetterGradeForCgpa(cgpa)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = Color(0xFF0F766E))
                    Text(
                        text = "NU Honours CGPA ক্যালকুলেটর",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = {
                        courses.add(CgpaCourseEntry(nextId, "Course $nextId", "4", "3.50"))
                        nextId++
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("কোর্স যোগ")
                }
            }

            courses.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(72.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    OutlinedTextField(
                        value = item.creditsText,
                        onValueChange = { v ->
                            courses[index] = item.copy(creditsText = v.filter { it.isDigit() || it == '.' }.take(4))
                        },
                        label = { Text("Credit") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = item.gpaText,
                        onValueChange = { v ->
                            courses[index] = item.copy(gpaText = v.filter { it.isDigit() || it == '.' }.take(4))
                        },
                        label = { Text("GPA") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (courses.size > 1) {
                        IconButton(onClick = { courses.removeAt(index) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove course")
                        }
                    }
                }
            }

            HorizontalDivider()
            Surface(
                color = Color(0xFF0F766E).copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("মোট ক্রেডিট: ${String.format(Locale.US, "%.1f", totalCredits)}", style = MaterialTheme.typography.labelMedium)
                        Text("গ্রেড: $grade", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
                    }
                    Text(
                        text = "CGPA ${String.format(Locale.US, "%.2f", cgpa)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F766E)
                    )
                }
            }
        }
    }
}
