package com.wavemoth.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavemoth.app.ui.theme.WavemothColors

val CardShape = RoundedCornerShape(16.dp)

/** [icon] in black on a small white circle: the marker on every card and settings row. */
@Composable
fun IconBadge(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(modifier.size(34.dp).clip(CircleShape).background(WavemothColors.AccentFill), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = WavemothColors.OnAccent, modifier = Modifier.size(18.dp))
    }
}

/** Rows grouped on one card, with hairlines between them. */
@Composable
fun CardGroup(modifier: Modifier = Modifier, rows: List<@Composable () -> Unit>) {
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).card()) {
        rows.forEachIndexed { i, row ->
            if (i > 0) HorizontalDivider(color = WavemothColors.Hairline, modifier = Modifier.padding(start = 64.dp))
            row()
        }
    }
}

/** The card look shared by Search's Browse and the Library: dark gradient, hairline edge, rounded. */
fun Modifier.card(): Modifier = clip(CardShape)
    .background(Brush.linearGradient(listOf(WavemothColors.Card, WavemothColors.Surface)))
    .border(1.dp, WavemothColors.Hairline, CardShape)

/**
 * A card with [icon] in a white circle and [title] (and [subtitle]) at the bottom. With
 * [watermark], a large faint copy of the icon is tucked in the corner (Search's Browse).
 */
@Composable
fun IconCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    watermark: Boolean = false,
    onClick: () -> Unit,
) {
    Box(modifier.height(100.dp).pressClick(onClick = onClick).card()) {
        if (watermark) {
            Icon(
                icon, null,
                tint = WavemothColors.TextPrimary.copy(alpha = 0.07f),
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = 18.dp).size(84.dp).rotate(-14f),
            )
        }
        IconBadge(icon, Modifier.padding(14.dp))
        CardText(title, subtitle, Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 14.dp, end = 16.dp))
    }
}

/** A square card: [icon] in a white circle at the top, [title] and [subtitle] at the bottom. */
@Composable
fun SquareIconCard(icon: ImageVector, title: String, subtitle: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.aspectRatio(1f).pressClick(onClick = onClick).card()) {
        IconBadge(icon, Modifier.padding(14.dp))
        CardText(title, subtitle, Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 14.dp, end = 16.dp))
    }
}

/** A short card: [icon] in a white circle beside [title] and [subtitle]. */
@Composable
fun CompactIconCard(icon: ImageVector, title: String, subtitle: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.pressClick(onClick = onClick).card().padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon)
        Spacer(Modifier.width(12.dp))
        CardText(title, subtitle, Modifier.weight(1f))
    }
}

@Composable
private fun CardText(title: String, subtitle: String?, modifier: Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = WavemothColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = WavemothColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
