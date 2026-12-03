package com.example.roy.presentation.legal

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_back

internal data class LegalCopy(
    val title: String,
    val backLabel: String,
    val publishedLink: String,
    val publishedVersion: String,
    val draftLink: String,
    val loading: String,
    val loadError: String,
    val openError: String,
    val retry: String,
)

@Composable
internal fun LegalView(
    viewState: LegalViewState,
    copy: LegalCopy,
    eventHandler: (LegalViewEvent) -> Unit,
) {
    val dimensions = RoyTheme.dimensions
    val spacing = dimensions.spacing
    // rememberScrollState uses rememberSaveable and restores the reader position on Back.
    val scroll = rememberScrollState()
    val bodyStyle = RoyTheme.typography.body.copy(
        color = RoyTheme.colors.textPrimary,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    )
    Column(
        Modifier.fillMaxSize().background(RoyTheme.colors.background).safeDrawingPadding()
            .padding(top = spacing.small, bottom = spacing.medium),
    ) {
        Box(
            Modifier.padding(start = spacing.comfortable).size(dimensions.minimumTouchTarget)
                .clickable(role = Role.Button) { eventHandler(LegalViewEvent.OnBack) },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painterResource(Res.drawable.auth_back),
                contentDescription = copy.backLabel,
                modifier = Modifier.size(dimensions.iconSize),
                colorFilter = ColorFilter.tint(RoyTheme.colors.textPrimary),
            )
        }
        Box(
            Modifier.fillMaxWidth().weight(1f).legalScrollbar(
                scroll = scroll,
                trackColor = RoyTheme.colors.outline,
                thumbColor = RoyTheme.colors.textSecondary,
                thickness = spacing.extraSmall,
                edgeGap = spacing.extraSmall,
                minimumThumbHeight = spacing.large,
            ),
        ) {
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll)
                    .padding(horizontal = spacing.comfortable).padding(top = spacing.compact),
                verticalArrangement = Arrangement.spacedBy(spacing.compact),
            ) {
                BasicText(
                    copy.title,
                    Modifier.semantics { heading() },
                    style = RoyTheme.typography.headingLarge.copy(color = RoyTheme.colors.textPrimary),
                )
                when {
                    viewState.isLoading -> LegalNotice(copy.loading, bodyStyle)
                    viewState.hasLoadError -> {
                        LegalNotice(copy.loadError, bodyStyle)
                        TertiaryButton(copy.retry, { eventHandler(LegalViewEvent.OnRetry) })
                    }
                    else -> LegalMarkdown(
                        document = viewState.document,
                        bodyStyle = bodyStyle,
                        indentParagraphs = viewState.section == LegalSection.Privacy,
                    )
                }
                if (viewState.isPublishedAvailable) {
                    LegalLink(copy.publishedLink, bodyStyle) { eventHandler(LegalViewEvent.OnOpenPublished) }
                    BasicText(copy.publishedVersion, style = RoyTheme.typography.caption.copy(color = RoyTheme.colors.textSecondary))
                }
                if (viewState.hasOpenError) LegalNotice(copy.openError, bodyStyle)
                if (viewState.section == LegalSection.Privacy) {
                    LegalLink(copy.draftLink, bodyStyle) { eventHandler(LegalViewEvent.OnOpenTerms) }
                }
            }
        }
    }
}

/** A persistent position indicator in the right gutter, outside the text and its touch area. */
private fun Modifier.legalScrollbar(
    scroll: ScrollState,
    trackColor: Color,
    thumbColor: Color,
    thickness: Dp,
    edgeGap: Dp,
    minimumThumbHeight: Dp,
): Modifier = drawWithContent {
    drawContent()
    val maximum = scroll.maxValue
    val viewport = size.height
    if (maximum <= 0 || maximum == Int.MAX_VALUE || viewport <= 0f) return@drawWithContent
    val width = thickness.toPx().coerceAtMost(size.width)
    val x = (size.width - edgeGap.toPx() - width).coerceAtLeast(0f)
    val thumbHeight = (viewport * viewport / (viewport + maximum))
        .coerceIn(minimumThumbHeight.toPx().coerceAtMost(viewport), viewport)
    val y = (viewport - thumbHeight) * (scroll.value.toFloat() / maximum).coerceIn(0f, 1f)
    val radius = CornerRadius(width / 2f, width / 2f)
    drawRoundRect(trackColor, Offset(x, 0f), Size(width, viewport), radius)
    drawRoundRect(thumbColor, Offset(x, y), Size(width, thumbHeight), radius)
}

@Composable
private fun LegalLink(label: String, style: TextStyle, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = RoyTheme.dimensions.minimumTouchTarget)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicText(label, style = style.copy(textDecoration = TextDecoration.Underline))
    }
}

@Composable
private fun LegalNotice(text: String, style: TextStyle) {
    BasicText(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = style)
}

@Composable
private fun LegalMarkdown(document: String, bodyStyle: TextStyle, indentParagraphs: Boolean) {
    val blocks = remember(document) { markdownBlocks(document) }
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(RoyTheme.dimensions.spacing.compact)) {
            blocks.forEach { block ->
                val isHeading = block.startsWith('#')
                val isListItem = block.startsWith("- ") || Regex("^\\d+\\. ").containsMatchIn(block)
                val paragraphStyle = if (indentParagraphs && !isListItem) {
                    bodyStyle.copy(textIndent = TextIndent(firstLine = 24.sp))
                } else bodyStyle
                val text = block.trimStart('#', ' ')
                    .replace(Regex("\\[([^]]+)\\]\\(([^)]+)\\)"), "$1 ($2)")
                    .replace("**", "")
                BasicText(
                    text,
                    if (isHeading) Modifier.semantics { heading() } else Modifier,
                    style = if (isHeading) RoyTheme.typography.headingSmall.copy(color = RoyTheme.colors.textPrimary) else paragraphStyle,
                )
            }
        }
    }
}

/** Keep list items separate and join only soft-wrapped paragraph lines. */
private fun markdownBlocks(document: String): List<String> = buildList {
    val paragraph = StringBuilder()
    fun flush() {
        if (paragraph.isNotEmpty()) {
            add(paragraph.toString())
            paragraph.clear()
        }
    }
    document.lineSequence().forEach { raw ->
        val line = raw.trim()
        when {
            line.isEmpty() -> flush()
            line.startsWith('#') || line.startsWith("- ") || Regex("^\\d+\\. ").containsMatchIn(line) -> {
                flush()
                add(line)
            }
            else -> {
                if (paragraph.isNotEmpty()) paragraph.append(' ')
                paragraph.append(line)
            }
        }
    }
    flush()
}
