package dev.practicejournal.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.practicejournal.ui.theme.AppTheme

/** A stand-in body for a tab whose screen arrives in a later stage. */
@Composable
fun ComingSoon(@StringRes title: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AppTheme.spacing.screenEdge),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(title),
            style = AppTheme.type.displayMonth,
            color = AppTheme.colors.textPrimary,
        )
        Text(
            text = stringResource(dev.practicejournal.R.string.common_coming_soon),
            style = AppTheme.type.label,
            color = AppTheme.colors.textSecondary,
        )
    }
}
