package com.somecatcode.ebookreader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.somecatcode.ebookreader.R
import com.somecatcode.ebookreader.reader.ReaderSettings
import kotlin.math.roundToInt

/** Reader themes in the order of the chips; `black` is a dark theme with a black background. */
val READER_THEMES = listOf(
    "auto" to R.string.reader_theme_auto,
    "light" to R.string.theme_light,
    "sepia" to R.string.reader_theme_sepia,
    "dark" to R.string.theme_dark,
    "black" to R.string.reader_theme_black,
)

/** Fonts of the reader as CSS font families; empty = the font of the book. */
val READER_FONTS = listOf(
    "" to R.string.reader_font_book,
    "serif" to R.string.reader_font_serif,
    "sans-serif" to R.string.reader_font_sans,
)

/** Text colours the reader offers (`#rrggbb`), light colours first. The reader accepts only this format. */
val READER_TEXT_COLORS = listOf(
    "#ffffff", "#d8d8d8", "#9e9e9e", "#f4ecd8", "#ffb74d", "#a5d6a7", "#90caf9", "#5b4636", "#333333", "#000000",
)

const val LINE_HEIGHT_MIN = 1.0
const val LINE_HEIGHT_MAX = 2.4
const val SIDE_MARGIN_MIN = 2
const val SIDE_MARGIN_MAX = 20

/** Slider position to a line height with one decimal inside the allowed range. */
fun lineHeightOf(value: Float): Double =
    ((value * 10f).roundToInt() / 10.0).coerceIn(LINE_HEIGHT_MIN, LINE_HEIGHT_MAX)

/** Slider position to a side margin in percent inside the allowed range. */
fun sideMarginOf(value: Float): Int = value.roundToInt().coerceIn(SIDE_MARGIN_MIN, SIDE_MARGIN_MAX)

/** `#rrggbb` to a colour; null for any other text. */
fun parseReaderColor(hex: String): Color? {
    if (!Regex("^#[0-9a-fA-F]{6}$").matches(hex)) {
        return null
    }
    return Color(0xFF000000 or hex.substring(1).toLong(16))
}

/**
 * Text settings of the reader for books with flowing text: font, line spacing, side margin and text colour.
 * Used by the reader sheet and by the reader defaults in the app settings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReaderTextSettings(settings: ReaderSettings, onChange: ((ReaderSettings) -> ReaderSettings) -> Unit) {
    Text(stringResource(R.string.reader_font), style = MaterialTheme.typography.bodyLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        READER_FONTS.forEach { (family, label) ->
            FilterChip(
                selected = settings.fontFamily == family,
                onClick = { onChange { it.copy(fontFamily = family) } },
                label = { Text(stringResource(label)) },
                modifier = Modifier.testTag("reader_font_${family.ifEmpty { "book" }}"),
            )
        }
    }

    val lineHeight = String.format(LocalLocale.current.platformLocale, "%.1f", settings.lineHeight)
    Text(stringResource(R.string.reader_line_height, lineHeight), style = MaterialTheme.typography.bodyLarge)
    Slider(
        value = settings.lineHeight.toFloat().coerceIn(LINE_HEIGHT_MIN.toFloat(), LINE_HEIGHT_MAX.toFloat()),
        onValueChange = { v -> onChange { it.copy(lineHeight = lineHeightOf(v)) } },
        valueRange = LINE_HEIGHT_MIN.toFloat()..LINE_HEIGHT_MAX.toFloat(),
        modifier = Modifier.testTag("reader_line_height"),
    )

    Text(stringResource(R.string.reader_side_margin, settings.sideMargin), style = MaterialTheme.typography.bodyLarge)
    Slider(
        value = settings.sideMargin.toFloat().coerceIn(SIDE_MARGIN_MIN.toFloat(), SIDE_MARGIN_MAX.toFloat()),
        onValueChange = { v -> onChange { it.copy(sideMargin = sideMarginOf(v)) } },
        valueRange = SIDE_MARGIN_MIN.toFloat()..SIDE_MARGIN_MAX.toFloat(),
        modifier = Modifier.testTag("reader_side_margin"),
    )

    val colorLabel = stringResource(R.string.reader_text_color)
    Text(colorLabel, style = MaterialTheme.typography.bodyLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = settings.textColor.isEmpty(),
            onClick = { onChange { it.copy(textColor = "") } },
            label = { Text(stringResource(R.string.reader_text_color_theme)) },
            modifier = Modifier.testTag("reader_text_color_theme"),
        )
        READER_TEXT_COLORS.forEach { hex ->
            val color = parseReaderColor(hex) ?: return@forEach
            val selected = settings.textColor.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    )
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onChange { it.copy(textColor = hex) } })
                    .semantics { contentDescription = "$colorLabel $hex" }
                    .testTag("reader_text_color_${hex.drop(1)}"),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = if (color.luminance() > 0.5f) Color.Black else Color.White)
                }
            }
        }
    }
    Text(
        stringResource(R.string.reader_text_color_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
