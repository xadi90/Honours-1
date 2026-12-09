package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveSportsChannelsConfig
import com.example.ui.components.SectionHeader

@Composable
fun AdminLiveChannelsCard(
    config: LiveSportsChannelsConfig,
    onSaveConfig: (LiveSportsChannelsConfig) -> Unit
) {
    var noticeInput by remember(config.noticeText) { mutableStateOf(config.noticeText) }
    var channelTitle by remember { mutableStateOf("") }
    var channelSport by remember { mutableStateOf("Cricket & Football") }
    var channelHlsUrl by remember { mutableStateOf("") }
    var channelPortalUrl by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_live_channels_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Tv, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                SectionHeader(
                    title = "লাইভ খেলা ও টিভি চ্যানেল ম্যানেজার",
                    subtitle = "এখান থেকে বৈধ HLS (.m3u8) স্ট্রিম বা অফিসিয়াল স্পোর্টস লিংক যোগ করলে সব ইউজার অ্যাপের ভেতরে লাইভ খেলা দেখতে পারবে।"
                )
            }

            OutlinedTextField(
                value = noticeInput,
                onValueChange = { noticeInput = it },
                label = { Text("লাইভ টিভি নোটিশ বার্তা") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = channelTitle,
                onValueChange = { channelTitle = it },
                label = { Text("নতুন চ্যানেলের নাম * (যেমন: Live Match HD)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_live_channel_title_input")
            )

            OutlinedTextField(
                value = channelSport,
                onValueChange = { channelSport = it },
                label = { Text("খেলার ধরন (যেমন: Football / Cricket)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = channelHlsUrl,
                onValueChange = { channelHlsUrl = it },
                label = { Text("HLS স্ট্রিম লিংক (https://...m3u8 বা .mp4)") },
                placeholder = { Text("https://example.com/live/stream.m3u8") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_live_channel_hls_input")
            )

            OutlinedTextField(
                value = channelPortalUrl,
                onValueChange = { channelPortalUrl = it },
                label = { Text("অথবা অফিসিয়াল ওয়েব/ব্রডকাস্ট URL (https://...)") },
                placeholder = { Text("https://www.tsports.com") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_live_channel_portal_input")
            )

            Button(
                onClick = {
                    val cleanTitle = channelTitle.trim()
                    val cleanHls = channelHlsUrl.trim()
                    val cleanPortal = channelPortalUrl.trim()
                    val updatedList = if (cleanTitle.isNotBlank() && (cleanHls.isNotBlank() || cleanPortal.isNotBlank())) {
                        val next = LiveBroadcastChannel(
                            id = "adm_${System.currentTimeMillis()}",
                            title = cleanTitle,
                            subtitle = if (cleanHls.isNotBlank()) "অ্যাপ ইন-বিল্ট HD লাইভ প্লেয়ার" else "অফিসিয়াল ব্রডকাস্ট পোর্টাল",
                            sportType = channelSport.trim().ifBlank { "Live Sports" },
                            hlsStreamUrl = cleanHls,
                            officialPortalUrl = cleanPortal,
                            badge = if (cleanHls.isNotBlank()) "LIVE HD" else "OFFICIAL",
                            active = true,
                            sourceKind = if (cleanHls.isNotBlank()) "hls" else "official"
                        )
                        listOf(next) + config.channels
                    } else {
                        config.channels
                    }
                    onSaveConfig(
                        LiveSportsChannelsConfig(
                            noticeText = noticeInput.trim().ifBlank { LiveSportsChannelsConfig().noticeText },
                            channels = updatedList
                        )
                    )
                    if (cleanTitle.isNotBlank()) {
                        channelTitle = ""
                        channelHlsUrl = ""
                        channelPortalUrl = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_live_channel_save_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (channelTitle.isNotBlank()) "চ্যানেল যোগ ও প্রকাশ করুন"
                    else "লাইভ টিভি সেটিংস সংরক্ষণ করুন"
                )
            }

            if (config.channels.isNotEmpty()) {
                Text(
                    text = "যুক্ত থাকা লাইভ চ্যানেলসমূহ (${config.channels.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                config.channels.forEach { ch ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = ch.hlsStreamUrl.ifBlank { ch.officialPortalUrl },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSaveConfig(
                                        config.copy(
                                            noticeText = noticeInput.trim().ifBlank { config.noticeText },
                                            channels = config.channels.filterNot { it.id == ch.id && it.title == ch.title }
                                        )
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
