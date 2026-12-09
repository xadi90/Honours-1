package com.example.ui.screens.sms

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsMessageLog
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsRecipientConsent
import com.example.data.model.SmsSubscription
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.KeyFingerIndexRight
import com.example.ui.theme.KeyFingerPinkyRight
import com.example.ui.theme.SolucionPrimaryBlue

internal fun readPickedPhoneNumber(context: Context, intent: Intent?): Pair<String, String>? {
    val uri = intent?.data ?: return null
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                val num = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                if (num.isNotBlank()) name to num else null
            } else {
                null
            }
        }
    }.getOrNull()
}

@Composable
fun SendSmsScreen(
    subscription: SmsSubscription?,
    consents: List<SmsRecipientConsent>,
    campaigns: List<SmsCampaign>,
    messageLogs: List<SmsMessageLog>,
    orderIntervalSeconds: Int,
    nowMs: Long,
    isBusy: Boolean,
    onSendSms: (recipient: String, message: String, confirmOptIn: Boolean) -> Unit,
    onOpenPlans: () -> Unit
) {
    val context = LocalContext.current
    var recipientInput by rememberSaveable { mutableStateOf("") }
    var messageBody by rememberSaveable { mutableStateOf("") }
    var optInConfirmed by rememberSaveable { mutableStateOf(false) }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            readPickedPhoneNumber(context, result.data)?.let { (_, pickedPhone) ->
                recipientInput = pickedPhone
            }
        }
    }

    val isActiveSub = subscription?.isActiveNow(nowMs) == true
    val countdownText = if (isActiveSub && subscription != null) {
        SmsPhoneFormatter.formatCountdown(subscription.resolvedExpiresAtMs, nowMs)
    } else {
        "No Active Plan"
    }
    val planBadgeText = when {
        subscription == null || !isActiveSub -> "PLAN: INACTIVE"
        subscription.isUnlimitedPlan -> "PLAN: UNLIMITED"
        else -> "PLAN: LIMITED (${subscription.effectiveRemainingSms()} LEFT)"
    }
    val lastSentAtMs = subscription?.lastSentAtMs ?: 0L
    val cooldownRemainingSec = if (lastSentAtMs > 0L) {
        ((lastSentAtMs + orderIntervalSeconds * 1000L - nowMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    } else 0

    val normalizedEntered = SmsPhoneFormatter.normalizeToE164(recipientInput)
    val alreadyOnConsentList = normalizedEntered != null &&
        consents.any { it.consented && it.phoneNormalized == normalizedEntered }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SoftGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("send_sms_composer_card"),
                shape = RoundedCornerShape(26.dp),
                elevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Send SMS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Enter consented recipient mobile number and dispatch securely",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Status & Countdown pills matching Screenshot 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MinimalBadgeChip(
                            text = planBadgeText,
                            containerColor = if (isActiveSub) Emerald100 else CrimsonContainerLight,
                            contentColor = if (isActiveSub) Emerald600 else CrimsonError
                        )
                        MinimalBadgeChip(
                            text = countdownText,
                            containerColor = Color(0xFFFFEFEF),
                            contentColor = CrimsonError
                        )
                    }

                    // Prominent coral countdown box matching Screenshot 2
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_expiry_countdown_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Expiry countdown",
                                    tint = CrimsonError,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Plan Expiry Countdown:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CrimsonError
                                )
                            }
                            Text(
                                text = countdownText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrimsonError
                            )
                        }
                    }

                    // Remaining quota indicator
                    if (subscription != null && isActiveSub) {
                        val quotaLabel = if (subscription.isUnlimitedPlan) {
                            val dailyCap = if (subscription.dailyLimit > 0) "${subscription.dailyUsedCount}/${subscription.dailyLimit} daily safety cap" else "${subscription.usedSmsCount} sent"
                            "Quota: Unlimited Plan ($dailyCap)"
                        } else {
                            "Remaining Quota: ${subscription.effectiveRemainingSms()} / ${subscription.totalSmsQuota} SMS"
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = quotaLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!subscription.isUnlimitedPlan && subscription.totalSmsQuota > 0) {
                                LinearProgressIndicator(
                                    progress = {
                                        (subscription.effectiveRemainingSms().toFloat() / subscription.totalSmsQuota.toFloat())
                                            .coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onOpenPlans,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sms_activate_plan_prompt_btn")
                        ) {
                            Text("Activate or Renew an SMS Plan to Dispatch")
                        }
                    }

                    // Recipient Mobile Number + Paste + Contact Picker
                    Text(
                        text = "RECIPIENT NUMBER",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = recipientInput,
                        onValueChange = { recipientInput = it },
                        placeholder = { Text("01XXXXXXXXX") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Recipient number",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clip: ClipData? = cm?.primaryClip
                                        val pasted = clip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                        if (pasted.isNotBlank()) recipientInput = pasted.trim()
                                    },
                                    modifier = Modifier.testTag("sms_paste_number_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Paste mobile number",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val pickIntent = Intent(
                                            Intent.ACTION_PICK,
                                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                                        )
                                        contactPickerLauncher.launch(pickIntent)
                                    },
                                    modifier = Modifier.testTag("sms_pick_contact_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Contacts,
                                        contentDescription = "Select from contacts",
                                        tint = KeyFingerIndexRight
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sms_recipient_input")
                    )

                    // Quick pick from verified consent contacts
                    if (consents.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Consented list",
                                tint = Emerald600,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Quick pick consented contact:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            consents.filter { it.consented }.take(5).forEach { contact ->
                                FilterChip(
                                    selected = normalizedEntered == contact.phoneNormalized,
                                    onClick = { recipientInput = contact.phoneNormalized },
                                    label = {
                                        Text(
                                            text = "${contact.recipientName} (${contact.phoneNormalized.takeLast(8)})",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Message Composer & Live Preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MESSAGE COMPOSER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val segments = if (messageBody.isBlank()) 0 else ((messageBody.length - 1) / 160) + 1
                        Text(
                            text = "${messageBody.length}/480 • $segments SMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { if (it.length <= 480) messageBody = it },
                        placeholder = { Text("Write clear opt-in campaign message (e.g. Exam alert, delivery update)...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sms_message_composer_input")
                    )

                    if (messageBody.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sms_message_preview_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Live Message Preview • To ${normalizedEntered ?: recipientInput.ifBlank { "01XXXXXXXXX" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = messageBody.trim(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Explicit Recipient Consent Check
                    if (!alreadyOnConsentList) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { optInConfirmed = !optInConfirmed }
                                .padding(vertical = 4.dp)
                                .testTag("sms_consent_confirm_row")
                        ) {
                            Checkbox(
                                checked = optInConfirmed,
                                onCheckedChange = { optInConfirmed = it }
                            )
                            Text(
                                text = "I confirm recipient opted in to receive this campaign SMS (consent saved for compliance).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        MinimalBadgeChip(
                            text = "✓ Recipient opt-in consent verified on file",
                            containerColor = Emerald100,
                            contentColor = Emerald600
                        )
                    }

                    // Large Dispatch CTA Button matching Screenshot 2 vibrant blue-indigo pill
                    val canDispatch = !isBusy &&
                        isActiveSub &&
                        cooldownRemainingSec == 0 &&
                        normalizedEntered != null &&
                        messageBody.isNotBlank() &&
                        (alreadyOnConsentList || optInConfirmed)

                    Button(
                        onClick = {
                            onSendSms(
                                recipientInput,
                                messageBody,
                                !alreadyOnConsentList && optInConfirmed
                            )
                        },
                        enabled = canDispatch,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        contentPadding = PaddingValues(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .background(
                                brush = if (canDispatch) {
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0E2CF5), Color(0xFF3E3CF7))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("sms_dispatch_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("Dispatching...", color = Color.White, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Consented SMS",
                                    tint = if (canDispatch) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (cooldownRemainingSec > 0) {
                                        "Wait ${cooldownRemainingSec}s (Interval Cooldown)"
                                    } else {
                                        "Send Consented SMS"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (canDispatch) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = "Order interval set by Admin: ${orderIntervalSeconds}s between orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Campaign Status & Delivery Reports Section
        item {
            CampaignStatusAndReportsSection(
                campaigns = campaigns,
                messageLogs = messageLogs
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomSmsScreen(
    subscription: SmsSubscription?,
    consents: List<SmsRecipientConsent>,
    campaigns: List<SmsCampaign>,
    messageLogs: List<SmsMessageLog>,
    orderIntervalSeconds: Int,
    nowMs: Long,
    isBusy: Boolean,
    onSendBatchCampaign: (campaignName: String, recipients: List<String>, message: String, confirmOptIn: Boolean) -> Unit,
    onOpenPlans: () -> Unit
) {
    var campaignName by rememberSaveable { mutableStateOf("") }
    var manualNumbersText by rememberSaveable { mutableStateOf("") }
    var messageBody by rememberSaveable { mutableStateOf("") }
    var optInConfirmed by rememberSaveable { mutableStateOf(false) }
    val selectedConsentedPhones = remember { mutableStateListOf<String>() }

    val parsedManual = manualNumbersText
        .split(",", "\n", ";", " ")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    val allRecipients = (selectedConsentedPhones + parsedManual)
        .mapNotNull { SmsPhoneFormatter.normalizeToE164(it) }
        .distinct()

    val isActiveSub = subscription?.isActiveNow(nowMs) == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SoftGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("custom_sms_campaign_card"),
                shape = RoundedCornerShape(24.dp),
                elevation = 5.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Custom SMS Campaign",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Dispatch structured notifications to multiple opted-in recipients with delivery tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = campaignName,
                        onValueChange = { campaignName = it },
                        label = { Text("Campaign Name") },
                        placeholder = { Text("e.g. Exam Schedule Update") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_sms_campaign_name_input")
                    )

                    if (consents.any { it.consented }) {
                        Text(
                            text = "Select Consented Recipients (${selectedConsentedPhones.size} chosen)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            consents.filter { it.consented }.forEach { contact ->
                                val isSel = contact.phoneNormalized in selectedConsentedPhones
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        if (isSel) selectedConsentedPhones.remove(contact.phoneNormalized)
                                        else selectedConsentedPhones.add(contact.phoneNormalized)
                                    },
                                    label = { Text("${contact.recipientName} • ${contact.phoneNormalized.takeLast(6)}") }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = manualNumbersText,
                        onValueChange = { manualNumbersText = it },
                        label = { Text("Additional Recipient Numbers (comma or newline separated)") },
                        placeholder = { Text("01711000001, 01812000002") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_sms_manual_numbers_input")
                    )

                    OutlinedTextField(
                        value = messageBody,
                        onValueChange = { if (it.length <= 480) messageBody = it },
                        label = { Text("Campaign Message (${messageBody.length}/480)") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_sms_body_input")
                    )

                    if (parsedManual.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { optInConfirmed = !optInConfirmed }
                        ) {
                            Checkbox(checked = optInConfirmed, onCheckedChange = { optInConfirmed = it })
                            Text(
                                text = "Confirm explicit opt-in consent for manually entered numbers.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    if (!isActiveSub) {
                        OutlinedButton(
                            onClick = onOpenPlans,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Activate a Plan to Launch Campaigns")
                        }
                    }

                    val canSendBatch = !isBusy &&
                        isActiveSub &&
                        allRecipients.isNotEmpty() &&
                        messageBody.isNotBlank() &&
                        (parsedManual.isEmpty() || optInConfirmed)

                    Button(
                        onClick = {
                            onSendBatchCampaign(
                                campaignName.ifBlank { "Custom SMS Campaign" },
                                allRecipients,
                                messageBody,
                                parsedManual.isNotEmpty() && optInConfirmed
                            )
                        },
                        enabled = canSendBatch,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SolucionPrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("custom_sms_launch_btn")
                    ) {
                        Text(
                            text = "Launch Campaign (${allRecipients.size} recipients)",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Per-campaign cap: ${subscription?.campaignLimit ?: 10} • Interval: ${orderIntervalSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            CampaignStatusAndReportsSection(
                campaigns = campaigns,
                messageLogs = messageLogs
            )
        }
    }
}

@Composable
fun CampaignStatusAndReportsSection(
    campaigns: List<SmsCampaign>,
    messageLogs: List<SmsMessageLog>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Campaign Status & Delivery Reports",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (campaigns.isEmpty() && messageLogs.isEmpty()) {
            SoftGlassSurface(shape = RoundedCornerShape(18.dp), elevation = 1.dp) {
                Text(
                    text = "No SMS campaigns dispatched yet. Verified delivery reports and recent activity will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            campaigns.take(5).forEach { campaign ->
                SoftGlassSurface(
                    shape = RoundedCornerShape(18.dp),
                    elevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sms_campaign_item_${campaign.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = campaign.campaignName.ifBlank { "SMS Campaign" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            MinimalBadgeChip(
                                text = campaign.status.uppercase(),
                                containerColor = if (campaign.failedCount == campaign.recipientCount && campaign.recipientCount > 0) CrimsonContainerLight else Emerald100,
                                contentColor = if (campaign.failedCount == campaign.recipientCount && campaign.recipientCount > 0) CrimsonError else Emerald600
                            )
                        }
                        Text(
                            text = campaign.messageBody,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Recipients: ${campaign.recipientCount}", style = MaterialTheme.typography.labelSmall)
                            Text("Sent: ${campaign.sentCount}", style = MaterialTheme.typography.labelSmall, color = SolucionPrimaryBlue)
                            Text("Delivered: ${campaign.deliveredCount}", style = MaterialTheme.typography.labelSmall, color = Emerald600)
                            if (campaign.failedCount > 0) {
                                Text("Failed: ${campaign.failedCount}", style = MaterialTheme.typography.labelSmall, color = CrimsonError)
                            }
                        }
                    }
                }
            }

            if (messageLogs.isNotEmpty()) {
                Text(
                    text = "Recent Delivery Activity",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                messageLogs.take(10).forEach { log ->
                    SoftGlassSurface(shape = RoundedCornerShape(14.dp), elevation = 1.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val icon = when (log.status.lowercase()) {
                                    "delivered" -> Icons.Default.DoneAll
                                    "failed" -> Icons.Default.ErrorOutline
                                    else -> Icons.Default.MarkEmailRead
                                }
                                val tint = when (log.status.lowercase()) {
                                    "delivered" -> Emerald600
                                    "failed" -> CrimsonError
                                    else -> KeyFingerPinkyRight
                                }
                                Icon(icon, contentDescription = log.status, tint = tint, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(
                                        text = log.recipientPhone,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (log.failureReason.isNotBlank()) {
                                        Text(
                                            text = log.failureReason,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrimsonError
                                        )
                                    }
                                }
                            }
                            MinimalBadgeChip(
                                text = log.status.uppercase(),
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
