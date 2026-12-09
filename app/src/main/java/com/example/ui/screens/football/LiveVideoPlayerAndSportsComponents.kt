package com.example.ui.screens.football

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.core.AppSecurityGuard
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveSportEventItem
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.MatchState
import com.example.data.model.UiState
import com.example.data.repository.FootballRepository
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold500

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

fun openOfficialSportPortalUrl(context: Context, rawUrl: String) {
    val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl) ?: return
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@OptIn(UnstableApi::class)
@Composable
fun LiveHlsVideoPlayerSheet(
    channel: LiveBroadcastChannel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findHostActivity() }
    val streamUrl = remember(channel.hlsStreamUrl) {
        AppSecurityGuard.sanitizeHttpsUrl(channel.hlsStreamUrl).orEmpty()
    }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var isMuted by rememberSaveable { mutableStateOf(false) }
    var isLandscape by rememberSaveable { mutableStateOf(false) }

    val exoPlayer = remember(streamUrl, channel.userAgent, channel.referrer) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(15_000)
            .setUserAgent(channel.userAgent.ifBlank { FootballRepository.BROWSER_USER_AGENT })
        if (channel.referrer.isNotBlank()) {
            httpFactory.setDefaultRequestProperties(mapOf("Referer" to channel.referrer))
        }
        val mediaSourceFactory = DefaultMediaSourceFactory(
            DefaultDataSource.Factory(context, httpFactory)
        ).setLiveTargetOffsetMs(5000)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build().apply {
                if (streamUrl.isNotBlank()) {
                    val itemBuilder = MediaItem.Builder().setUri(streamUrl)
                    if (streamUrl.contains(".m3u8", ignoreCase = true)) {
                        itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                    }
                    setMediaItem(itemBuilder.build())
                    playWhenReady = true
                    prepare()
                }
            }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                    exoPlayer.seekToDefaultPosition()
                    exoPlayer.prepare()
                } else {
                    isBuffering = false
                    playbackError = error.localizedMessage
                        ?: "লাইভ স্ট্রিম চালু করা যায়নি। নিচের অফিসিয়াল পোর্টাল বাটন ব্যবহার করুন।"
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = Color(0xFF07131E),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .testTag("live_hls_player_sheet")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LivePulsingBadge(label = channel.badge.ifBlank { "LIVE" })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (channel.sportType.isNotBlank()) {
                            Text(
                                text = channel.sportType,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        isMuted = !isMuted
                        exoPlayer.volume = if (isMuted) 0f else 1f
                    }) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute" else "Mute",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = {
                        isLandscape = !isLandscape
                        activity?.requestedOrientation = if (isLandscape) {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }) {
                        Icon(
                            imageVector = if (isLandscape) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Fullscreen",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            onDismiss()
                        },
                        modifier = Modifier.testTag("live_player_close_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "বন্ধ করুন", tint = Color.White)
                    }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                if (streamUrl.isNotBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = exoPlayer
                                useController = true
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        update = { view ->
                            if (view.player !== exoPlayer) {
                                view.player = exoPlayer
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (isBuffering && playbackError == null) {
                    CircularProgressIndicator(color = Emerald600)
                }

                if (playbackError != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.82f),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = playbackError.orEmpty(),
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    playbackError = null
                                    isBuffering = true
                                    exoPlayer.seekToDefaultPosition()
                                    exoPlayer.prepare()
                                    exoPlayer.playWhenReady = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আবার লোড করুন")
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        exoPlayer.seekToDefaultPosition()
                        exoPlayer.playWhenReady = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.LiveTv, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live Edge", color = Color.White)
                }
                if (channel.officialPortalUrl.isNotBlank()) {
                    Button(
                        onClick = { openOfficialSportPortalUrl(context, channel.officialPortalUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("অফিসিয়াল পোর্টাল")
                    }
                }
            }
        }
    }
}

@Composable
fun CricketMatchesSection(
    cricketState: UiState<List<LiveSportEventItem>>,
    searchQuery: String,
    onRetry: () -> Unit,
    onOpenLiveTv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allEvents = (cricketState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(allEvents, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allEvents else allEvents.filter {
            q in it.homeName.lowercase() ||
                q in it.awayName.lowercase() ||
                q in it.seriesName.lowercase() ||
                q in it.statusDetail.lowercase()
        }
    }

    when (cricketState) {
        is UiState.Idle, is UiState.Loading -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Emerald600)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("লাইভ ক্রিকেট স্কোর লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is UiState.Error -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SportsCricket, contentDescription = null, tint = Emerald600, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(cricketState.message, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Emerald600)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        is UiState.Success -> {
            if (filtered.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SportsCricket, contentDescription = null, tint = Emerald600, modifier = Modifier.size(44.dp))
                        Text(
                            text = "এই মুহূর্তে কোনো সক্রিয় আন্তর্জাতিক বা লিগ ক্রিকেট ম্যাচ পাওয়া যায়নি।",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(onClick = onOpenLiveTv) {
                            Icon(Icons.Default.Tv, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("অফিসিয়াল ক্রিকেট চ্যানেল দেখুন")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .testTag("cricket_matches_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { "crk_${it.id}" }) { event ->
                        MultiSportEventCard(
                            event = event,
                            onWatchClick = onOpenLiveTv
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OtherSportsSection(
    otherState: UiState<List<LiveSportEventItem>>,
    searchQuery: String,
    onRetry: () -> Unit,
    onOpenLiveTv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allEvents = (otherState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(allEvents, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) allEvents else allEvents.filter {
            q in it.homeName.lowercase() ||
                q in it.awayName.lowercase() ||
                q in it.seriesName.lowercase() ||
                q in it.sportCode.lowercase()
        }
    }

    when (otherState) {
        is UiState.Idle, is UiState.Loading -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Emerald600)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("টেনিস ও বাস্কেটবল লাইভ স্কোর লোড হচ্ছে...", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is UiState.Error -> {
            Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SportsTennis, contentDescription = null, tint = Emerald600, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(otherState.message, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Emerald600)) {
                        Text("আবার চেষ্টা করুন")
                    }
                }
            }
        }
        is UiState.Success -> {
            if (filtered.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(24.dp)) {
                    Text(
                        text = "আজ কোনো NBA বা ATP/WTA টেনিস ম্যাচ তালিকাভুক্ত নেই।",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .testTag("other_sports_list"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { "${it.sportCode}_${it.id}" }) { event ->
                        MultiSportEventCard(
                            event = event,
                            onWatchClick = onOpenLiveTv
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiSportEventCard(
    event: LiveSportEventItem,
    onWatchClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (event.matchState == MatchState.LIVE) CrimsonError.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = event.seriesName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Emerald600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (event.formatLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Emerald600.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = event.formatLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = Emerald600,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                when (event.matchState) {
                    MatchState.LIVE -> LivePulsingBadge(label = "LIVE")
                    MatchState.UPCOMING -> Text(
                        text = event.kickoffLabel.ifBlank { "আসন্ন" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    MatchState.FINISHED -> Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "সমাপ্ত",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            SportTeamScoreRow(
                name = event.homeName,
                short = event.homeShort,
                logoUrl = event.homeLogoUrl,
                score = event.homeScore,
                isLive = event.matchState == MatchState.LIVE
            )
            SportTeamScoreRow(
                name = event.awayName,
                short = event.awayShort,
                logoUrl = event.awayLogoUrl,
                score = event.awayScore,
                isLive = event.matchState == MatchState.LIVE
            )

            val footerNote = event.situationNote.ifBlank { event.statusDetail }
            if (footerNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = footerNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (event.venue.isNotBlank() || event.broadcastLabel.isNotBlank() || event.matchState == MatchState.LIVE) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = listOf(event.venue, event.broadcastLabel)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (event.matchState == MatchState.LIVE || event.broadcastLabel.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Emerald600.copy(alpha = 0.14f),
                            modifier = Modifier.clickable(onClick = onWatchClick)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Default.Tv, contentDescription = null, tint = Emerald600, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "লাইভ দেখুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald600
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SportTeamScoreRow(
    name: String,
    short: String,
    logoUrl: String,
    score: String,
    isLive: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            TeamCrestBadge(teamName = short.ifBlank { name }, logoUrl = logoUrl, sizeDp = 30)
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = score.ifBlank { "-" },
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.ExtraBold,
            color = if (isLive && score != "-") Emerald600 else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LiveChannelsWatchSection(
    channelsConfig: LiveSportsChannelsConfig,
    onPlayStream: (LiveBroadcastChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var customStreamUrl by rememberSaveable { mutableStateOf("") }
    var customUrlError by remember { mutableStateOf<String?>(null) }

    val hlsChannels = remember(channelsConfig.channels) {
        channelsConfig.channels.filter { it.hlsStreamUrl.isNotBlank() }
    }
    val portalChannels = remember(channelsConfig.channels) {
        channelsConfig.channels.filter { it.hlsStreamUrl.isBlank() && it.officialPortalUrl.isNotBlank() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("live_channels_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Emerald600.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.LiveTv, contentDescription = null, tint = Emerald600)
                        Text(
                            text = "অ্যাপের ভেতরে লাইভ প্লেয়ার (HLS .m3u8 / MP4)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = channelsConfig.noticeText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customStreamUrl,
                        onValueChange = {
                            customStreamUrl = it
                            customUrlError = null
                        },
                        label = { Text("নিজের অথবা বৈধ স্ট্রিম লিংক (https://...m3u8)") },
                        placeholder = { Text("https://example.com/live/stream.m3u8") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_hls_url_input")
                    )
                    if (customUrlError != null) {
                        Text(
                            text = customUrlError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonError
                        )
                    }
                    Button(
                        onClick = {
                            val safe = AppSecurityGuard.sanitizeHttpsUrl(customStreamUrl.trim())
                            if (safe == null) {
                                customUrlError = "সঠিক https:// স্ট্রিম URL দিন (.m3u8 বা .mp4)।"
                            } else {
                                onPlayStream(
                                    LiveBroadcastChannel(
                                        id = "custom_stream",
                                        title = "কাস্টম লাইভ স্ট্রিম",
                                        subtitle = safe,
                                        sportType = "Live Video Player",
                                        hlsStreamUrl = safe,
                                        badge = "PLAYER",
                                        sourceKind = "hls"
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("custom_hls_play_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ইন-অ্যাপ লাইভ প্লেয়ারে চালান")
                    }
                }
            }
        }

        if (hlsChannels.isNotEmpty()) {
            item {
                Text(
                    text = "লাইভ ইন-অ্যাপ চ্যানেল (Admin যুক্ত)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Emerald600
                )
            }
            items(hlsChannels, key = { "hls_${it.id}_${it.title}" }) { ch ->
                BroadcastChannelCard(
                    channel = ch,
                    actionLabel = "এখনই প্লে করুন",
                    isInAppPlayer = true,
                    onClick = { onPlayStream(ch) }
                )
            }
        }

        item {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "অফিসিয়াল স্পোর্টস ও লাইভ টিভি পোর্টাল",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }

        items(portalChannels, key = { "portal_${it.id}_${it.title}" }) { ch ->
            BroadcastChannelCard(
                channel = ch,
                actionLabel = "অফিসিয়াল পোর্টাল খুলুন",
                isInAppPlayer = false,
                onClick = { openOfficialSportPortalUrl(context, ch.officialPortalUrl) }
            )
        }
    }
}

@Composable
private fun BroadcastChannelCard(
    channel: LiveBroadcastChannel,
    actionLabel: String,
    isInAppPlayer: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isInAppPlayer) Emerald600.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isInAppPlayer) Emerald600.copy(alpha = 0.14f) else Gold500.copy(alpha = 0.16f))
            ) {
                Icon(
                    imageVector = if (isInAppPlayer) Icons.Default.PlayArrow else Icons.Default.Tv,
                    contentDescription = null,
                    tint = if (isInAppPlayer) Emerald600 else Gold500
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isInAppPlayer) CrimsonError.copy(alpha = 0.14f) else Emerald600.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = channel.badge.ifBlank { "LIVE" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isInAppPlayer) CrimsonError else Emerald600,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (channel.subtitle.isNotBlank()) {
                    Text(
                        text = channel.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${channel.sportType} • $actionLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald600,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(
                imageVector = if (isInAppPlayer) Icons.Default.PlayArrow else Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = actionLabel,
                tint = Emerald600
            )
        }
    }
}
