package com.example.roy.presentation.auth.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.auth.BirthDate
import com.example.roy.presentation.auth.currentBirthDate
import com.example.roy.presentation.components.RoyActionButton
import com.example.roy.presentation.theme.RoyTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun BirthDateDialog(date: BirthDate, onChange: (BirthDate) -> Unit, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val dimensions = RoyTheme.dimensions
    val colors = RoyTheme.colors
    val spacing = dimensions.spacing
    val dayList = rememberLazyListState(initialFirstVisibleItemIndex = date.day - 1)
    val monthList = rememberLazyListState(initialFirstVisibleItemIndex = date.month - 1)
    val yearList = rememberLazyListState(initialFirstVisibleItemIndex = date.year - 1900)
    val isScrolling = dayList.isScrollInProgress || monthList.isScrollInProgress || yearList.isScrollInProgress
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.padding(horizontal = spacing.extraLarge, vertical = spacing.large)
            .widthIn(max = 340.dp).fillMaxWidth()
            .background(colors.background, RoundedCornerShape(dimensions.radii.dialog))) {
            // A compact viewport still has room for three columns. Only enlarged text needs a vertical layout.
            val useVerticalWheels = LocalDensity.current.fontScale > 1.3f
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight)
                .padding(spacing.comfortable),
                verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                BasicText(stringResource(Res.string.registration_birth_date),
                    Modifier.padding(end = spacing.large).semantics { heading() },
                    style = RoyTheme.typography.headingSmall.copy(
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary))
                val months = stringResource(Res.string.registration_months).split(',')
                val year = currentBirthDate().year
                val wheels: @Composable (Modifier) -> Unit = { wheelModifier ->
                    DateWheel(stringResource(Res.string.registration_day),
                        (1..BirthDate.daysInMonth(date.year, date.month)).map(Int::toString), date.day - 1,
                        { onChange(date.copy(day = it + 1)) }, dayList, wheelModifier)
                    DateWheel(stringResource(Res.string.registration_month), months, date.month - 1,
                        { onChange(date.copy(month = it + 1)) }, monthList, wheelModifier)
                    DateWheel(stringResource(Res.string.registration_year), (1900..year).map(Int::toString), date.year - 1900,
                        { onChange(date.copy(year = it + 1900)) }, yearList, wheelModifier)
                }
                // Reserve the header and action before measuring scrollable wheels, keeping Done reachable.
                Column(Modifier.weight(1f, fill = false).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(end = spacing.large)) {
                    if (useVerticalWheels) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                            wheels(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                            wheels(Modifier.weight(1f))
                        }
                    }
                }
                RoyActionButton(stringResource(Res.string.registration_done), {
                    // Capture every visible centre synchronously; a queued wheel event cannot confirm a stale date.
                    onChange(BirthDate(
                        year = (yearList.centredIndex() ?: (date.year - 1900)) + 1900,
                        month = (monthList.centredIndex() ?: (date.month - 1)) + 1,
                        day = (dayList.centredIndex() ?: (date.day - 1)) + 1,
                    ).coerceDay())
                    onConfirm()
                }, Modifier.fillMaxWidth().padding(end = spacing.large), !isScrolling, false,
                    SolidColor(colors.primaryPressed.copy(alpha = if (isScrolling) .4f else 1f)), colors.textOnPrimary)
            }
            Box(Modifier.align(Alignment.TopEnd).size(dimensions.minimumTouchTarget)
                .clickable(role = Role.Button, onClick = onDismiss), contentAlignment = Alignment.Center) {
                Image(painterResource(Res.drawable.registration_close), stringResource(Res.string.registration_close),
                    Modifier.size(dimensions.iconSize), colorFilter = ColorFilter.tint(colors.textPrimary))
            }
        }
    }
}

@Composable
private fun DateWheel(label: String, options: List<String>, selected: Int, onSelect: (Int) -> Unit, list: LazyListState, modifier: Modifier) {
    val dimensions = RoyTheme.dimensions
    val colors = RoyTheme.colors
    val textHeight = with(LocalDensity.current) {
        RoyTheme.typography.button.lineHeight.toDp()
    }
    val rowHeight = maxOf(dimensions.minimumTouchTarget, textHeight + dimensions.spacing.medium)
    val latestOnSelect by rememberUpdatedState(onSelect)
    // A wheel emits only its settled centre, so incidental rows passed while scrolling are never confirmed.
    LaunchedEffect(list, options.size) {
        snapshotFlow {
            if (list.isScrollInProgress) null else {
                list.centredIndex()?.coerceIn(options.indices)
            }
        }
            .distinctUntilChanged().collect { index -> if (index != null) latestOnSelect(index) }
    }
    LaunchedEffect(selected, options.size) {
        if (!list.isScrollInProgress && list.firstVisibleItemIndex != selected) list.scrollToItem(selected)
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
        BasicText(label, style = RoyTheme.typography.caption.copy(
            fontWeight = FontWeight.Normal, color = colors.textSecondary))
        LazyColumn(state = list, modifier = Modifier.height(rowHeight * 3).fillMaxWidth()
            .semantics { contentDescription = label },
            contentPadding = PaddingValues(vertical = rowHeight),
            flingBehavior = rememberSnapFlingBehavior(list)) {
            itemsIndexed(options) { index, option ->
                val isSelected = index == selected
                Box(Modifier.fillMaxWidth().height(rowHeight)
                    .background(if (isSelected) colors.surface else colors.background,
                        RoundedCornerShape(dimensions.radii.medium))
                    .clickable(role = Role.RadioButton) { onSelect(index) }
                    .semantics { this.selected = isSelected }, contentAlignment = Alignment.Center) {
                    BasicText(option, style = RoyTheme.typography.button.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                        textAlign = TextAlign.Center))
                }
            }
        }
    }
}

private fun LazyListState.centredIndex(): Int? {
    val layout = layoutInfo
    val centre = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
    return layout.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - centre) }?.index
}
