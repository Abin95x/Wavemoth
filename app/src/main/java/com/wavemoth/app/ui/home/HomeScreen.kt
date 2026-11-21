@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.wavemoth.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import com.wavemoth.app.ui.components.Motion
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.wavemoth.app.WavemothApp
import com.wavemoth.app.data.VisualizerProgress
import com.wavemoth.app.playback.PlayerControls
import com.wavemoth.app.playback.PlayerUiState
import com.wavemoth.app.ui.components.CompactIconCard
import com.wavemoth.app.ui.components.PillButton
import com.wavemoth.app.ui.components.pressClick
import com.wavemoth.app.ui.theme.WavemothColors

/** Home: shortcuts and a visualizer for what's playing. */
@Composable
fun HomeScreen(
    state: PlayerUiState,
    player: PlayerControls,
    onOpenPlayer: () -> Unit,
    onOpenLiked: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val app = WavemothApp.instance
    val liked by app.library.liked.collectAsState()
    val downloaded by app.downloads.songs.collectAsState()

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(
                Modifier.statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    buildAnnotatedString {
                        append("wavemoth")
                        withStyle(SpanStyle(color = WavemothColors.Accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = WavemothColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onOpenSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = WavemothColors.TextSecondary) }
            }
        }

        item {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactIconCard(Icons.Filled.Favorite, "Liked Songs", "${liked.size} songs", Modifier.weight(1f), onOpenLiked)
                CompactIconCard(Icons.Filled.Download, "Downloads", "${downloaded.size} songs", Modifier.weight(1f), onOpenDownloads)
            }
        }

        item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center) {
                ViewSwitch(onOpenSong = if (state.current != null) onOpenPlayer else onOpenSearch)
            }
            NowPlaying(state, player, onOpenPlayer, onOpenSearch)
        }
    }
}

/** Visualizer is what Home shows; Song opens the full player (or Search, with nothing playing). */
@Composable
private fun ViewSwitch(onOpenSong: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(WavemothColors.Card, WavemothColors.Surface)))
            .border(1.dp, WavemothColors.Hairline, shape)
            .padding(3.dp),
    ) {
        ViewOption("Visualizer", Icons.Filled.GraphicEq, selected = true) {}
        ViewOption("Song", Icons.Filled.Album, selected = false, onClick = onOpenSong)
    }
}

@Composable
private fun ViewOption(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(if (selected) WavemothColors.AccentFill else Color.Transparent, tween(Motion.MEDIUM), label = "viewBg")
    val content by animateColorAsState(if (selected) WavemothColors.OnAccent else WavemothColors.TextSecondary, tween(Motion.MEDIUM), label = "viewFg")
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = content, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = content)
    }
}

/** The visualizer with the playing song under it; tap the song to open the player. */
@Composable
private fun NowPlaying(
    state: PlayerUiState,
    player: PlayerControls,
    onOpenPlayer: () -> Unit,
    onOpenSearch: () -> Unit,
) {
    val current = state.current
    val style by WavemothApp.instance.settings.visualizerStyle.collectAsState()
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Visualizer(
            style = style,
            playing = state.isPlaying,
            progress = { player.progress.value },
            actions = current?.let { VisualizerActions(player::togglePlay, player::seekTo) },
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)
                .aspectRatio(if (style.progress == VisualizerProgress.Straight) 1.2f else 1f),
        )
        if (current != null) {
            Column(
                Modifier.fillMaxWidth().pressClick(onClick = onOpenPlayer),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    current.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WavemothColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    current.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WavemothColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            Text("Nothing playing", style = MaterialTheme.typography.titleMedium, color = WavemothColors.TextPrimary)
            Spacer(Modifier.height(12.dp))
            PillButton("Search songs", Icons.Filled.Search, onOpenSearch, filled = true)
        }
    }
}
