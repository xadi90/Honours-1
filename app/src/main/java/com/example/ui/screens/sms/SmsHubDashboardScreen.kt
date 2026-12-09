package com.example.ui.screens.sms

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.SmsCampaign
import com.example.data.model.SmsPhoneFormatter
import com.example.data.model.SmsRecipientConsent
import com.example.data.model.SmsSubscription
import com.example.data.model.SmsSuppression
import com.example.data.model.SmsWallet
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassSurface
import com.example.ui.theme.CrimsonContainerLight
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.KeyFingerIndexRight
import com.example.ui.theme.SolucionPrimaryBlue

@Composable
fun SmsHubDashboardScreen(
    subscription: SmsSubscription?,
    wallet: SmsWallet,
    consents: List<SmsRecipientConsent>,
    suppressions: List<SmsSuppression>,
    campaigns: List<SmsCampaign>,
    nowMs: Long,
    onOpenSendSms: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenWallet: () -> Unit,
    onAddConsent: (name: String, phone: String, source: String) -> Unit,
    onDeleteConsent: (consentId: String) -> Unit,
    onAddSuppression: (phone: String, reason: String) -> Unit,
    onRemoveSuppression: (suppressionId: String) -> Unit
) {
    val context = LocalContext.current
    var consentName by rememberSaveable { mutableStateOf("") }
    var consentPhone by rememberSaveable { mutableStateOf("") }
    var suppressPhone by rememberSaveable { mutableStateOf("") }

    val contactPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            readPickedPhoneNumber(context, res.data)?.let { (name, num) ->
                if (consentName.isBlank()) consentName = name
                consentPhone = num
            }
        }
    }

    val isActiveSub = subscription?.isActiveNow(nowMs) == true
    val totalSent = campaigns.sumOf { it.sentCount }
    val totalDelivered = campaigns.sumOf { it.deliveredCount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subscription & Analytics Hero Card
        item {
            SoftGlassSurface(
                shape = RoundedCornerShape(24.dp),
                elevation = 5.dp,
                tinted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("sms_dashboard_summary_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Active Subscription",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isActiveSub) subscription?.packageName.orEmpty() else "No Active Plan",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        MinimalBadgeChip(
                            text = if (isActiveSub) "ACTIVE" else "EXPIRED / NONE",
                            containerColor = if (isActiveSub) Emerald100 else CrimsonContainerLight,
                            contentColor = if (isActiveSub) Emerald600 else CrimsonError
                        )
                    }

                    if (isActiveSub && subscription != null) {
                        Text(
                            text = "Expires in: ${SmsPhoneFormatter.formatCountdown(subscription.resolvedExpiresAtMs, nowMs)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = KeyFingerIndexRight
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardStatTile("Wallet", SmsPhoneFormatter.formatBdt(wallet.balanceBdt), Modifier.weight(1f), onOpenWallet)
                        DashboardStatTile("Consents", "${consents.count { it.consented }}", Modifier.weight(1f), {})
                        DashboardStatTile("SMS Sent", "$totalSent ($totalDelivered DR)", Modifier.weight(1f), onOpenSendSms)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenSendSms,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SolucionPrimaryBlue),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_open_send_sms_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Send SMS")
                        }
                        OutlinedButton(
                            onClick = onOpenPlans,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_open_plans_btn")
                        ) {
                            Icon(Icons.Default.CardMembership, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Packages")
                        }
                    }
                }
            }
        }

        // Consented Recipients Registry
        item {
            SoftGlassSurface(
                shape = RoundedCornerShape(22.dp),
                elevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("sms_consent_registry_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Emerald600)
                        Text(
                            text = "Verified Recipient Consent Registry",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Only consented, non-suppressed mobile numbers can receive SMS campaigns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = consentName,
                        onValueChange = { consentName = it },
                        label = { Text("Recipient Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = consentPhone,
                        onValueChange = { consentPhone = it },
                        label = { Text("Mobile Number (01XXXXXXXXX)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    contactPicker.launch(
                                        Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Contacts, contentDescription = "Pick contact")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("consent_phone_input")
                    )
                    Button(
                        onClick = {
                            onAddConsent(consentName, consentPhone, "Dashboard opt-in registry")
                            consentName = ""
                            consentPhone = ""
                        },
                        enabled = consentPhone.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("consent_save_btn")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("Save Consented Contact")
                    }
                }
            }
        }

        items(consents, key = { it.id }) { consent ->
            SoftGlassSurface(
                shape = RoundedCornerShape(14.dp),
                elevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(consent.recipientName, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${consent.phoneNormalized} • ${consent.consentSource}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteConsent(consent.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove consent", tint = CrimsonError)
                    }
                }
            }
        }

        // Opt-Out / Suppression List
        item {
            SoftGlassSurface(
                shape = RoundedCornerShape(22.dp),
                elevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = CrimsonError)
                        Text(
                            text = "Opt-Out Suppression List (${suppressions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = suppressPhone,
                        onValueChange = { suppressPhone = it },
                        label = { Text("Block / Suppress Number (STOP)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            onAddSuppression(suppressPhone, "Manual opt-out suppression")
                            suppressPhone = ""
                        },
                        enabled = suppressPhone.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to Suppression List")
                    }
                    suppressions.forEach { sup ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${sup.phoneNormalized} (${sup.reason})", style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { onRemoveSuppression(sup.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Unsuppress", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
        }
    }
}
