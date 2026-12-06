package com.example.ui.screens.career

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhotoSizeSelectActual
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.CvDraftInput
import com.example.data.repository.SuperAppRepository
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600

@Composable
fun JobAgeAndGuideTabContent(
    onAskAiPrep: (String) -> Unit
) {
    var birthDate by remember { mutableStateOf("2001-05-15") }
    var cutoffDate by remember { mutableStateOf(SuperAppRepository.todayIsoYmd()) }
    val ageResult = remember(birthDate, cutoffDate) {
        SuperAppRepository.calculateGovJobAge(birthDate, cutoffDate)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Govt Job Age Calculator Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "সরকারি চাকুরির বয়স ক্যালকুলেটর",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "সার্কুলারে উল্লিখিত নির্দিষ্ট তারিখে আপনার সঠিক বয়স (বছর-মাস-দিন) ও ৩২ বছর সীমায় আবেদন যোগ্যতা যাচাই করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text("জন্ম তারিখ (YYYY-MM-DD)") },
                    placeholder = { Text("2001-05-15") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("job_age_birth_input")
                )

                OutlinedTextField(
                    value = cutoffDate,
                    onValueChange = { cutoffDate = it },
                    label = { Text("বিজ্ঞপ্তির হিসাব তারিখ (YYYY-MM-DD)") },
                    placeholder = { Text(SuperAppRepository.todayIsoYmd()) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("job_age_cutoff_input")
                )

                if (ageResult.isValid) {
                    Surface(
                        color = if (ageResult.standardGovtEligible) {
                            Emerald600.copy(alpha = 0.12f)
                        } else {
                            CrimsonError.copy(alpha = 0.12f)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("job_age_result_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "মোট বয়স: ${ageResult.years} বছর ${ageResult.months} মাস ${ageResult.days} দিন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (ageResult.standardGovtEligible) Emerald600 else CrimsonError
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (ageResult.standardGovtEligible) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (ageResult.standardGovtEligible) Emerald600 else CrimsonError,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (ageResult.standardGovtEligible) {
                                        "আপনার বয়স ৩২ বছর বা তার কম — বিসিএস ও সরকারি চাকুরিতে আবেদনের যোগ্য।"
                                    } else {
                                        "৩২ বছর অতিক্রম করেছে — বিভাগীয় প্রার্থী বা অভিজ্ঞতা কোটা প্রযোজ্য হতে পারে।"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = ageResult.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonError
                    )
                }
            }
        }

        // Teletalk Photo & Signature Spec Reference
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PhotoSizeSelectActual, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "টেলিটক ও বিসিএস ছবি/স্বাক্ষরের মাপ (অফিশিয়াল)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text("• পাসপোর্ট সাইজ ছবি: 300 x 300 pixel (ফাইল সাইজ সর্বোচ্চ 100 KB, JPG/JPEG)", style = MaterialTheme.typography.bodySmall)
                Text("• স্বাক্ষর (Signature): 300 x 80 pixel (ফাইল সাইজ সর্বোচ্চ 60 KB, সাদা কাগজে কালো কালিতে)", style = MaterialTheme.typography.bodySmall)
                Text("• আবেদন ফি পরিশোধ: Teletalk প্রিপেইড সিমের ১৬২২২ নম্বরে ২টি SMS পাঠাতে হয়।", style = MaterialTheme.typography.bodySmall)
            }
        }

        // BCS Preliminary 200-Mark Syllabus Breakdown + AI Prep Action
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "বিসিএস প্রিলিমিনারি ২০০ নম্বরের মানবণ্টন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                SuperAppCatalog.bcsPrelimsMarks.forEach { (subject, marks) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(subject, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(marks, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onAskAiPrep("বিসিএস প্রিলিমিনারি ও সরকারি চাকুরির প্রস্তুতির জন্য ৩ মাসের পূর্ণাঙ্গ রুটিন, সেরা বইয়ের তালিকা এবং বাংলা ও ইংরেজি প্রস্তুতি কৌশল দিন।")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI দিয়ে BCS ও ব্যাংক প্রস্তুতি প্ল্যান নিন")
                }
            }
        }
    }
}

@Composable
fun SmartCvBuilderTabContent(
    initialName: String,
    initialDepartment: String
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var headline by remember { mutableStateOf("Executive / Officer Candidate") }
    var fatherName by remember { mutableStateOf("") }
    var motherName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var degree by remember { mutableStateOf("B.S.S. / B.A. / B.Sc. (Honours)") }
    var department by remember(initialDepartment) {
        mutableStateOf(initialDepartment.ifBlank { "Political Science" })
    }
    var cgpa by remember { mutableStateOf("") }
    var passingYear by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("MS Word & Excel, Bangla & English Typing, Research, Presentation") }

    val formattedCv = remember(
        fullName, headline, fatherName, motherName, dob, phone, email, address,
        degree, department, cgpa, passingYear, skills
    ) {
        SuperAppRepository.formatCvText(
            CvDraftInput(
                fullName = fullName,
                headline = headline,
                fatherName = fatherName,
                motherName = motherName,
                dateOfBirth = dob,
                phone = phone,
                email = email,
                address = address,
                degreeTitle = degree,
                department = department,
                cgpaOrResult = cgpa,
                passingYear = passingYear,
                skills = skills
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "স্মার্ট CV / জীবনবৃত্তান্ত নির্মাতা",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "তথ্য পূরণ করলেই প্রফেশনাল চাকুরির CV তৈরি হবে — সরাসরি কপি বা শেয়ার করে যেকোনো আবেদনে ব্যবহার করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("পূর্ণ নাম (Full Name)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("cv_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("মোবাইল") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("ইমেইল") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fatherName,
                        onValueChange = { fatherName = it },
                        label = { Text("পিতার নাম") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = motherName,
                        onValueChange = { motherName = it },
                        label = { Text("মাতার নাম") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text("জন্ম তারিখ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = passingYear,
                        onValueChange = { passingYear = it },
                        label = { Text("পাসের সন") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it },
                        label = { Text("বিভাগ (Subject)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cgpa,
                        onValueChange = { cgpa = it },
                        label = { Text("CGPA / ফলাফল") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = degree,
                    onValueChange = { degree = it },
                    label = { Text("ডিগ্রির নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("বর্তমান ও স্থায়ী ঠিকানা") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = skills,
                    onValueChange = { skills = it },
                    label = { Text("দক্ষতা (কমা দিয়ে লিখুন)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text("পছন্দের পদবি (Job Headline)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "তৈরিকৃত CV প্রিভিউ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formattedCv,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(formattedCv))
                            Toast.makeText(context, "CV ক্লিপবোর্ডে কপি হয়েছে!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).testTag("copy_cv_btn")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("কপি করুন")
                    }
                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "CV - ${fullName.ifBlank { "Candidate" }}")
                                putExtra(Intent.EXTRA_TEXT, formattedCv)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "CV শেয়ার করুন"))
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("share_cv_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("শেয়ার করুন")
                    }
                }
            }
        }
    }
}
