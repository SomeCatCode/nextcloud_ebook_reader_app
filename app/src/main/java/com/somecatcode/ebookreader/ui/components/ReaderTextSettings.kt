package com.somecatcode.ebookreader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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

/** Images of text books on the dark themes (`ReaderSettings.darkImages`). */
val READER_DARK_IMAGES = listOf(
    "none" to R.string.reader_images_none,
    "dim" to R.string.reader_images_dim,
    "invert" to R.string.reader_images_invert,
)

/**
 * A slider with whole positions for a setting that can also keep the value of the book.
 * Position -1 = the value of the book (only with [fromBook]), position n = n * [step].
 */
class SteppedSetting(val step: Double, val positions: Int, val fromBook: Boolean) {
    val first: Int get() = if (fromBook) -1 else 0

    /** Slider position of a stored value. */
    fun positionOf(value: Double): Int =
        if (value < 0) first else (value / step).roundToInt().coerceIn(0, positions)

    /** Stored value of a slider position; a negative value means "from the book". */
    fun valueOf(position: Float): Double {
        val p = position.roundToInt().coerceIn(first, positions)
        return if (p < 0) -1.0 else (p * step * 100).roundToInt() / 100.0
    }
}

/** Space between paragraphs: from the book, or 0 to 2 em. */
val PARAGRAPH_SPACING = SteppedSetting(step = 0.2, positions = 10, fromBook = true)

/** Indent of the first line: from the book, or 0 to 3 em. */
val TEXT_INDENT = SteppedSetting(step = 0.5, positions = 6, fromBook = true)

/** Additional space between words: 0 to 8 px. */
val WORD_SPACING = SteppedSetting(step = 1.0, positions = 8, fromBook = false)

/** Additional space between characters: 0 to 3 px. */
val LETTER_SPACING = SteppedSetting(step = 0.5, positions = 6, fromBook = false)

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

    val locale = LocalLocale.current.platformLocale
    val fromBook = stringResource(R.string.reader_from_book)
    SteppedSlider(
        PARAGRAPH_SPACING, settings.paragraphSpacing, "reader_paragraph_spacing",
        label = { v -> stringResource(R.string.reader_paragraph_spacing, if (v < 0) fromBook else String.format(locale, "%.1f", v)) },
    ) { v -> onChange { it.copy(paragraphSpacing = v) } }
    SteppedSlider(
        TEXT_INDENT, settings.textIndent, "reader_text_indent",
        label = { v -> stringResource(R.string.reader_text_indent, if (v < 0) fromBook else String.format(locale, "%.1f", v)) },
    ) { v -> onChange { it.copy(textIndent = v) } }
    SteppedSlider(
        WORD_SPACING, settings.wordSpacing, "reader_word_spacing",
        label = { v -> stringResource(R.string.reader_word_spacing, String.format(locale, "%.0f", v)) },
    ) { v -> onChange { it.copy(wordSpacing = v) } }
    SteppedSlider(
        LETTER_SPACING, settings.letterSpacing, "reader_letter_spacing",
        label = { v -> stringResource(R.string.reader_letter_spacing, String.format(locale, "%.1f", v)) },
    ) { v -> onChange { it.copy(letterSpacing = v) } }
    SwitchRow(R.string.reader_justify, settings.justify, "reader_justify") { v -> onChange { it.copy(justify = v) } }
    SwitchRow(R.string.reader_hyphenate, settings.hyphenate, "reader_hyphenate") { v -> onChange { it.copy(hyphenate = v) } }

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
    SwitchRow(R.string.reader_override_colors, settings.overrideColors, "reader_override_colors") { v -> onChange { it.copy(overrideColors = v) } }

    Text(stringResource(R.string.reader_images_dark), style = MaterialTheme.typography.bodyLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        READER_DARK_IMAGES.forEach { (mode, label) ->
            FilterChip(
                selected = settings.darkImages == mode,
                onClick = { onChange { it.copy(darkImages = mode) } },
                label = { Text(stringResource(label)) },
                modifier = Modifier.testTag("reader_images_$mode"),
            )
        }
    }
}

/** A label with the current value and a slider with whole positions. */
@Composable
private fun SteppedSlider(
    setting: SteppedSetting,
    value: Double,
    tag: String,
    label: @Composable (Double) -> String,
    onValue: (Double) -> Unit,
) {
    val position = setting.positionOf(value)
    Text(label(setting.valueOf(position.toFloat())), style = MaterialTheme.typography.bodyLarge)
    Slider(
        value = position.toFloat(),
        onValueChange = { p -> onValue(setting.valueOf(p)) },
        valueRange = setting.first.toFloat()..setting.positions.toFloat(),
        steps = setting.positions - setting.first - 1,
        modifier = Modifier.testTag(tag),
    )
}

/** A label with a switch; the whole row toggles. */
@Composable
fun SwitchRow(label: Int, checked: Boolean, tag: String, onChecked: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onChecked).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked, onCheckedChange = null)
    }
}
