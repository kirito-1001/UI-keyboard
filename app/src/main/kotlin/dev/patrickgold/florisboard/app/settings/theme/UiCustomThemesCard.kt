package dev.patrickgold.florisboard.app.settings.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.uikb.UiIcons
import org.florisboard.lib.compose.stringRes

/**
 * Entry card of Settings > Appearance that opens the custom themes. A picture fills the card, a white rim
 * with a soft inner glow and a soft shadow surround it (same look as the mock Khaled approved).
 */
@Composable
fun UiCustomThemesCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    val ink = Color(0xFF1C2233)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = Color(0xFF505A82),
                spotColor = Color(0xFF505A82),
            )
            .height(112.dp)
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Image(
            modifier = Modifier.matchParentSize(),
            painter = painterResource(R.drawable.ui_custom_card_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        // Soft inner glow along the rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.30f),
                        0.22f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1f to Color.White.copy(alpha = 0.30f),
                    ),
                ),
        )
        // White rim
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(2.5.dp, Color.White.copy(alpha = 0.95f), shape),
        )
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                modifier = Modifier.size(72.dp),
                imageVector = UiIcons.Brush,
                contentDescription = null,
                tint = ink,
            )
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = stringRes(R.string.ui__custom__title),
                    style = MaterialTheme.typography.titleMedium,
                    color = ink,
                )
                Text(
                    modifier = Modifier.padding(top = 2.dp),
                    text = stringRes(R.string.ui__custom__summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink.copy(alpha = 0.85f),
                )
            }
        }
    }
}
