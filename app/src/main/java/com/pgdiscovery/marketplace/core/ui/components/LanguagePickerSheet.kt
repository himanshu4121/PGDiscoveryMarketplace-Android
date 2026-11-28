package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.locale.AppLanguage
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Shared language picker bottom sheet.
 *
 * Built on [AppSingleSelectBottomSheet] so any screen can present the same
 * language selection UI without re-implementing sheet styling or option rows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    selectedLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppSingleSelectBottomSheet(
        title = stringResource(R.string.login_language_sheet_title),
        options = AppLanguage.entries.map { language ->
            SingleSelectOption(
                id = language,
                label = stringResource(language.displayNameRes),
            )
        },
        selectedId = selectedLanguage,
        onOptionSelected = onLanguageSelected,
        onDismissRequest = onDismiss,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun LanguagePickerSheetPreview() {
    AppBasePreview {
        LanguagePickerSheet(
            selectedLanguage = AppLanguage.GUJARATI,
            onDismiss = {},
            onLanguageSelected = {},
        )
    }
}
