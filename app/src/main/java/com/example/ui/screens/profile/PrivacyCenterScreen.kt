package com.example.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.PdfToolkitUtils
import com.example.core.PdfUtils
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PrivacyCenterScreen(
    aiMemoryEnabled: Boolean,
    aiMemoryNotes: String,
    userEmail: String,
    onToggleAiMemory: (Boolean) -> Unit,
    onSaveAiMemoryNotes: (String) -> Unit,
    onBuildBackupJson: () -> String,
    onClearLocalWorkspaces: () -> Unit,
    onDeleteAccount: (onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onAccountDeletedSignOut: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var memoryDraft by remember(aiMemoryNotes) { mutableStateOf(aiMemoryNotes) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var deleteConfirmText by remember { mutableStateOf("") }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var exportCount by remember {
        mutableStateOf(PdfUtils.getExportDirectory(context).listFiles()?.size ?: 0)
    }
    var expandedLegalSection by remember { mutableStateOf<String?>("ai_disclosure") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HonoursTopBar(
            title = "Privacy & Data Center",
            subtitle = userEmail.ifBlank { "Full control over AI memory, exports & account" },
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MinimalSurfaceCard {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            MinimalBadgeChip(text = "Zero-Trust Control")
                        }
                        Text(
                            "Your personal notes, workspaces, and AI history stay private to your account. Manage AI memory, export a full JSON backup, or wipe local/cloud records anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                MinimalSurfaceCard {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text("Personal AI Memory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Include your profile preferences in Brain Studio prompts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = aiMemoryEnabled,
                                onCheckedChange = onToggleAiMemory,
                                modifier = Modifier.testTag("privacy_ai_memory_switch")
                            )
                        }
                        OutlinedTextField(
                            value = memoryDraft,
                            onValueChange = { memoryDraft = it },
                            label = { Text("Saved AI Memory Facts") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSaveAiMemoryNotes(memoryDraft.trim())
                                    Toast.makeText(context, "AI Memory updated", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Save Memory") }
                            OutlinedButton(onClick = {
                                memoryDraft = ""
                                onSaveAiMemoryNotes("")
                                Toast.makeText(context, "AI Memory cleared", Toast.LENGTH_SHORT).show()
                            }) { Text("Clear") }
                        }
                    }
                }
            }

            item {
                MinimalSurfaceCard {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Backup & Device Storage", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Exported documents & files on device: $exportCount file(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = {
                                scope.launch {
                                    val json = onBuildBackupJson()
                                    val file = withContext(Dispatchers.IO) {
                                        val out = File(PdfUtils.getExportDirectory(context), "solucion_backup_${System.currentTimeMillis()}.json")
                                        out.writeText(json)
                                        out
                                    }
                                    exportCount = PdfUtils.getExportDirectory(context).listFiles()?.size ?: 0
                                    PdfToolkitUtils.shareFile(context, file, "application/json", "Export Solución Backup JSON")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("privacy_export_backup_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Export Data Backup (JSON)")
                        }
                        OutlinedButton(
                            onClick = { showClearCacheDialog = !showClearCacheDialog },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("privacy_clear_local_button")
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Clear Local Data & Exports")
                        }
                        if (showClearCacheDialog) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "This clears your local tasks, habits, calendars, journals, notes, search history, AI memory notes, and exported files on this device. Cloud records remain intact.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { showClearCacheDialog = false }, modifier = Modifier.weight(1f)) {
                                        Text("Cancel")
                                    }
                                    Button(
                                        onClick = {
                                            onClearLocalWorkspaces()
                                            scope.launch(Dispatchers.IO) {
                                                PdfUtils.getExportDirectory(context).listFiles()?.forEach { it.delete() }
                                                withContext(Dispatchers.Main) {
                                                    exportCount = 0
                                                    showClearCacheDialog = false
                                                    Toast.makeText(context, "Local workspace data & exports cleared", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Clear Local Data") }
                                }
                            }
                        }
                    }
                }
            }

            item {
                MinimalSurfaceCard {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Danger Zone", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        Text("Permanently remove your Solución cloud profile, bookmarks, AI history, and local records.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = { deleteConfirmText = ""; showDeleteAccountDialog = !showDeleteAccountDialog },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("privacy_delete_account_button")
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Delete Account & Cloud Data")
                        }
                        if (showDeleteAccountDialog) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "This permanently deletes your cloud profile, bookmarks, AI conversations, saved answers, and local workspace history. Type DELETE to confirm.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                OutlinedTextField(
                                    value = deleteConfirmText,
                                    onValueChange = { deleteConfirmText = it },
                                    label = { Text("Type DELETE") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("delete_account_confirm_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        enabled = !isDeletingAccount,
                                        onClick = { showDeleteAccountDialog = false },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Cancel") }
                                    Button(
                                        onClick = {
                                            isDeletingAccount = true
                                            onDeleteAccount(
                                                {
                                                    isDeletingAccount = false
                                                    showDeleteAccountDialog = false
                                                    Toast.makeText(context, "Account deleted", Toast.LENGTH_SHORT).show()
                                                    onAccountDeletedSignOut()
                                                },
                                                { msg ->
                                                    isDeletingAccount = false
                                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                }
                                            )
                                        },
                                        enabled = deleteConfirmText.trim().equals("DELETE", ignoreCase = true) && !isDeletingAccount,
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (isDeletingAccount) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                                        else Text("Delete Permanently")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                ExpandableDisclosureCard(
                    title = "Data Collection & Google Gemini AI Disclosure",
                    icon = Icons.Default.Description,
                    expanded = expandedLegalSection == "ai_disclosure",
                    onToggle = {
                        expandedLegalSection = if (expandedLegalSection == "ai_disclosure") null else "ai_disclosure"
                    },
                    testTag = "ai_data_disclosure_card",
                    body = "When you submit prompts, images, or document excerpts in AI Studio or Question Solver, only the content you attach is transmitted securely over HTTPS via Firebase AI Logic & App Check to Google Gemini models. Your local notes, expenses, and tasks stay on-device unless you enable Cloud Learning Sync. Downloaded PDFs remain stored inside Solución private app storage."
                )
            }

            item {
                ExpandableDisclosureCard(
                    title = "Camera & Microphone Permissions Usage",
                    icon = Icons.Default.Mic,
                    expanded = expandedLegalSection == "permissions",
                    onToggle = {
                        expandedLegalSection = if (expandedLegalSection == "permissions") null else "permissions"
                    },
                    testTag = "permissions_disclosure_card",
                    body = "• Camera: Requested only when you tap 'Scan' or upload a question/homework photo or attach an image. Solución never activates your camera in the background.\n• Microphone: Requested only when you tap 'Hold/Tap to Record' for voice notes in Student Chat. Audio is recorded solely while actively recording."
                )
            }

            item {
                ExpandableDisclosureCard(
                    title = "Privacy Policy",
                    icon = Icons.Default.Policy,
                    expanded = expandedLegalSection == "privacy",
                    onToggle = {
                        expandedLegalSection = if (expandedLegalSection == "privacy") null else "privacy"
                    },
                    testTag = "privacy_policy_card",
                    body = "Solución collects only the Google Sign-In identity fields needed for your profile (UID, display name, email, avatar) plus study bookmarks, AI chats, and optional synced skill progress in Firebase Firestore secured by zero-trust owner rules. We never sell personal data to third parties. Contact xadiahmed23@gmail.com or use 'Delete Account & Cloud Data' above at any time."
                )
            }

            item {
                ExpandableDisclosureCard(
                    title = "Terms of Service",
                    icon = Icons.Default.Gavel,
                    expanded = expandedLegalSection == "terms",
                    onToggle = {
                        expandedLegalSection = if (expandedLegalSection == "terms") null else "terms"
                    },
                    testTag = "terms_of_service_card",
                    body = "Solución is an educational and productivity companion. AI-generated outputs should be reviewed for academic or professional accuracy before critical use. Users agree not to misuse community feeds, chat rooms, or file uploads, and to respect copyright when sharing study PDFs."
                )
            }
        }
    }
}

@Composable
private fun ExpandableDisclosureCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    body: String
) {
    MinimalSurfaceCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(14.dp)
                .testTag(testTag),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
            if (expanded) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
