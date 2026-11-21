package com.wavemoth.app.ui.settings

import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.ui.graphics.vector.ImageVector
import com.wavemoth.app.ui.components.CardGroup
import com.wavemoth.app.ui.components.IconBadge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import coil.imageLoader
import com.wavemoth.app.BuildConfig
import com.wavemoth.app.WavemothApp
import com.wavemoth.app.data.VisualizerProgress
import com.wavemoth.app.data.VisualizerStyle
import com.wavemoth.app.ui.components.ConfirmDialog
import com.wavemoth.app.ui.components.SectionLabel
import com.wavemoth.app.ui.home.VisualizerPreview
import com.wavemoth.app.ui.theme.WavemothColors
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val app = WavemothApp.instance
    val stopOnSwipe by app.settings.stopOnSwipe.collectAsState()
    val visualizerStyle by app.settings.visualizerStyle.collectAsState()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var cacheBytes by remember { mutableLongStateOf(-1L) }
    var downloadBytes by remember { mutableLongStateOf(-1L) }
    val downloaded by app.downloads.songs.collectAsState()
    var confirmRemove by remember { mutableStateOf(false) }

    suspend fun measureCache() {
        cacheBytes = withContext(Dispatchers.IO) {
            app.audioCache.cacheSpace + (context.imageLoader.diskCache?.size ?: 0L)
        }
    }
    LaunchedEffect(Unit) { measureCache() }
    LaunchedEffect(downloaded.size) { downloadBytes = withContext(Dispatchers.IO) { app.downloadCache.cacheSpace } }

    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = WavemothColors.TextPrimary) }
        }
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = WavemothColors.TextPrimary, modifier = Modifier.padding(start = 20.dp, bottom = 4.dp))

        CoffeeButton { runCatching { uriHandler.openUri(BUY_ME_A_COFFEE_URL) } }

        SectionHeader("Playback")
        CardGroup(rows = listOf(
            {
                SwitchRow(
                    icon = Icons.Filled.PowerSettingsNew,
                    title = "Stop music when app is closed",
                    subtitle = "Swiping Wavemoth away from Recents stops playback and removes the notification. Open the app again to carry on where you left off",
                    checked = stopOnSwipe,
                    onChange = app.settings::setStopOnSwipe,
                )
            },
            { InfoRow(Icons.Filled.HighQuality, "Audio quality", "Highest available: Opus 160 kbps") },
        ))

        SectionHeader("Visualizer")
        CardGroup(
            Modifier.selectableGroup(),
            rows = VisualizerStyle.entries.map { style ->
                { VisualizerStyleRow(style, selected = style == visualizerStyle) { app.settings.setVisualizerStyle(style) } }
            },
        )

        SectionHeader("Downloads")
        CardGroup(rows = listOf(
            {
                InfoRow(
                    Icons.Filled.Download,
                    title = "Downloaded songs",
                    subtitle = if (downloadBytes < 0) "Calculating…" else "${downloaded.size} songs · ${formatSize(downloadBytes)}",
                )
            },
            {
                InfoRow(
                    Icons.Filled.DeleteSweep,
                    title = "Remove all downloads",
                    subtitle = "Songs stay in your library and stream again",
                    onClick = if (downloaded.isEmpty()) null else ({ confirmRemove = true }),
                )
            },
        ))

        SectionHeader("Storage")
        CardGroup(rows = listOf({
            InfoRow(
                Icons.Filled.CleaningServices,
                title = "Clear cache",
                subtitle = when {
                    cacheBytes < 0 -> "Calculating…"
                    else -> "${formatSize(cacheBytes)} of saved songs and album art. Your library is kept."
                },
                onClick = {
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            app.audioCache.keys.toList().forEach { runCatching { app.audioCache.removeResource(it) } }
                            context.imageLoader.diskCache?.clear()
                        }
                        context.imageLoader.memoryCache?.clear()
                        measureCache()
                    }
                },
            )
        }))

        SectionHeader("About")
        CardGroup(rows = listOf(
            { InfoRow(Icons.Filled.Info, "Version", BuildConfig.VERSION_NAME) },
            { InfoRow(Icons.Filled.MusicNote, "Music", "Streams from YouTube Music") },
            { InfoRow(Icons.Filled.Lyrics, "Lyrics", "Provided by LRCLIB (lrclib.net)") },
        ))
    }

    ConfirmDialog(
        visible = confirmRemove,
        title = "Remove all downloads?",
        message = "Songs stay in your library and will stream again.",
        confirmLabel = "Remove",
        onDismiss = { confirmRemove = false },
        onConfirm = app.downloads::removeAll,
    )
}

@Composable
private fun SectionHeader(text: String) {
    SectionLabel(text, Modifier.padding(bottom = 0.dp))
}

@Composable
private fun SwitchRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = WavemothColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WavemothColors.TextSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,  // the whole row toggles
            colors = SwitchDefaults.colors(
                checkedThumbColor = WavemothColors.OnAccent,
                checkedTrackColor = WavemothColors.AccentFill,
                checkedBorderColor = WavemothColors.AccentFill,
                uncheckedThumbColor = WavemothColors.TextSecondary,
                uncheckedTrackColor = WavemothColors.Background,
                uncheckedBorderColor = WavemothColors.Hairline,
            ),
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, title: String, subtitle: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = WavemothColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = WavemothColors.TextSecondary)
        }
    }
}

@Composable
private fun VisualizerStyleRow(style: VisualizerStyle, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = if (style.progress == VisualizerProgress.Straight) RoundedCornerShape(12.dp) else CircleShape
        VisualizerPreview(style, Modifier.size(40.dp).clip(shape).background(Color.Black))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(style.label, style = MaterialTheme.typography.bodyLarge, color = WavemothColors.TextPrimary)
            Text(style.description, style = MaterialTheme.typography.bodySmall, color = WavemothColors.TextSecondary)
        }
        Spacer(Modifier.width(12.dp))
        RadioButton(
            selected = selected,
            onClick = null,  // the whole row selects
            colors = RadioButtonDefaults.colors(selectedColor = WavemothColors.Accent, unselectedColor = WavemothColors.TextSecondary),
        )
    }
}

/** Support link, in Buy Me a Coffee's yellow so it stands out from the rest of the page. */
@Composable
private fun CoffeeButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clip(shape)
            .background(CoffeeYellow)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.LocalCafe, null, tint = Color.Black, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text("Buy me a coffee", style = MaterialTheme.typography.titleMedium, color = Color.Black)
            Text("Wavemoth is free. If you enjoy it, you can support it here", style = MaterialTheme.typography.bodySmall, color = Color.Black.copy(alpha = 0.7f))
        }
    }
}

private val CoffeeYellow = Color(0xFFFFDD00)

private const val BUY_ME_A_COFFEE_URL = "https://buymeacoffee.com/abin95x"

private fun formatSize(bytes: Long): String = when {
    bytes >= 1024L * 1024 * 1024 -> "%.1f GB".format(bytes / (1024.0 * 1024 * 1024))
    bytes >= 1024L * 1024 -> "%.0f MB".format(bytes / (1024.0 * 1024))
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}
