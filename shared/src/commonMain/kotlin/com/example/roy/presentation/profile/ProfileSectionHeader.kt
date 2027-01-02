package com.example.roy.presentation.profile

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_back

@Composable
internal fun ProfileSectionHeader(title: String, isBackEnabled: Boolean, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ScreenBackButton(onBack, stringResource(Res.string.profile_back), isEnabled = isBackEnabled)
        BasicText(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = AppTheme.typography.headingSmall.copy(
                color = AppTheme.colors.textPrimary, fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified,
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 20.sp, stepSize = 0.5.sp),
        )
    }
}
