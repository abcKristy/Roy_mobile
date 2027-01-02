package com.example.roy.presentation.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_football
import roy.shared.generated.resources.onboarding_point_people
import roy.shared.generated.resources.onboarding_point_place
import roy.shared.generated.resources.onboarding_point_time
import roy.shared.generated.resources.onboarding_point_title
import roy.shared.generated.resources.onboarding_ticket_calendar
import roy.shared.generated.resources.onboarding_ticket_people
import roy.shared.generated.resources.onboarding_ticket_place

@Composable
internal fun OnboardingMeetingTicket() {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val pitchLines = colors.textOnPrimary.copy(alpha = 0.75f)
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(dimensions.radii.extraLarge))
            .background(Brush.linearGradient(listOf(colors.surface, colors.primaryGradient.start.copy(alpha = 0.13f), colors.surface)))
            .drawBehind {
                val lineWidth = 2.dp.toPx()
                val center = Offset(size.width * 0.52f, size.height * 0.88f)
                drawLine(pitchLines, Offset(0f, size.height * 0.91f), Offset(size.width, size.height * 0.85f), lineWidth)
                drawOval(pitchLines, topLeft = Offset(center.x - 26.dp.toPx(), center.y - 17.dp.toPx()),
                    size = Size(52.dp.toPx(), 34.dp.toPx()), style = Stroke(lineWidth))
            }
            .padding(start = spacing.compact, end = spacing.compact, top = spacing.extraLarge, bottom = spacing.space48),
    ) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).rotate(-4f).shadow(8.dp, TicketShape)
                .background(colors.surfaceElevated, TicketShape),
        ) {
            Column(
                Modifier.weight(1f).padding(start = spacing.medium, top = spacing.large, end = spacing.small, bottom = spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.compact),
            ) {
                BasicText(
                    stringResource(Res.string.onboarding_point_title),
                    style = AppTheme.typography.headingSmall.copy(color = colors.textPrimary, fontWeight = FontWeight.Bold),
                )
                TicketDetail(Res.drawable.onboarding_ticket_calendar, stringResource(Res.string.onboarding_point_time))
                TicketDetail(Res.drawable.onboarding_ticket_place, stringResource(Res.string.onboarding_point_place))
                TicketDetail(Res.drawable.onboarding_ticket_people, stringResource(Res.string.onboarding_point_people))
            }
            Canvas(Modifier.fillMaxHeight().width(1.dp).padding(vertical = spacing.small)) {
                drawLine(
                    colors.textSecondary, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height),
                    strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 5.dp.toPx())),
                )
            }
            Column(
                Modifier.width(64.dp).fillMaxHeight().padding(horizontal = spacing.small),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.medium, Alignment.CenterVertically),
            ) {
                Image(
                    painterResource(Res.drawable.map_football), contentDescription = null, modifier = Modifier.size(42.dp),
                    colorFilter = ColorFilter.tint(colors.primaryActionBackground),
                )
                Canvas(Modifier.width(38.dp).height(18.dp)) {
                    val widths = listOf(1, 2, 1, 2, 3, 1, 2, 1, 3)
                    val unit = size.width / (widths.sum() + widths.size - 1)
                    var x = 0f
                    widths.forEach { width ->
                        drawRect(colors.textPrimary, topLeft = Offset(x, 0f), size = Size(width * unit, size.height))
                        x += (width + 1) * unit
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketDetail(icon: DrawableResource, text: String) {
    val colors = AppTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp),
            colorFilter = ColorFilter.tint(colors.textPrimary),
        )
        BasicText(text, Modifier.weight(1f), AppTheme.typography.bodySmall.copy(color = colors.textPrimary))
    }
}

private object TicketShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline = with(density) {
        val corner = 16.dp.toPx()
        val notch = 9.dp.toPx()
        val stub = 64.dp.toPx()
        val paper = Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(corner)))
        }
        val cutouts = Path().apply {
            addOval(Rect(Offset(0f, size.height / 2), notch))
            addOval(Rect(Offset(size.width, size.height / 2), notch))
            val perforation = if (layoutDirection == LayoutDirection.Ltr) size.width - stub else stub
            addOval(Rect(Offset(perforation, 0f), notch / 2))
            addOval(Rect(Offset(perforation, size.height), notch / 2))
        }
        Outline.Generic(Path.combine(PathOperation.Difference, paper, cutouts))
    }
}
