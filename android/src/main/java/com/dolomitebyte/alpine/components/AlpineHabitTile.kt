package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * TookAction habit tile. Height 76 dp, 48 dp check control with 12 dp corners,
 * Manrope title 15 sp and accent subtitle 12 sp.
 */
@Composable
fun AlpineHabitTile(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val hairline = colors.hairline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .height(76.dp)
            .testTag("alpine_habit_tile")
            .background(colors.bg)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(hairline, Offset(0f, 0f), Offset(size.width, 0f), stroke)
                drawLine(hairline, Offset(0f, size.height), Offset(size.width, size.height), stroke)
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AlpineText(
                text = title,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = AlpineManrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AlpineText(
                text = subtitle,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = AlpineManrope,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
                color = colors.accent.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (checked) colors.accent.primary else colors.surface2)
                .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
                .testTag("alpine_habit_tile_check"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = title,
                tint = if (checked) colors.accent.onPrimary else colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview(name = "Habit tile", showBackground = true, widthDp = 390, backgroundColor = 0xFF0B0C0E)
@Preview(
    name = "Habit tile light",
    showBackground = true,
    widthDp = 390,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
private fun AlpineHabitTilePreview() {
    AlpineTheme(darkTheme = true) {
        AlpineHabitTile(
            title = "10 Minuten lesen",
            subtitle = "Täglich · Serie: 12 Tage",
            checked = false,
            onCheckedChange = {},
        )
    }
}
