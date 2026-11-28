package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.baseshimmer.SkeletonBox
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

/**
 * Option model for [AppSingleSelectBottomSheet].
 */
data class SingleSelectOption<T>(
    val id: T,
    val label: String,
)

/**
 * Shared single-select bottom sheet (Figma: Selection Sheet / Simple Single Select).
 *
 * Renders a titled [AppModalBottomSheet] with a grouped list of [AppRadioOptionRow]s.
 * Use for language, reference type, and other single-choice pickers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppSingleSelectBottomSheet(
    title: String,
    options: List<SingleSelectOption<T>>,
    selectedId: T?,
    onOptionSelected: (T) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val spacing = MaterialTheme.spacing
    // Figma option-group-wrap: px 12, py 8.
    val contentHorizontal = spacing.md - spacing.xs

    AppModalBottomSheet(
        title = title,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        contentHorizontalPadding = contentHorizontal,
    ) {
        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                repeat(5) {
                    SkeletonBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(spacing.xxl + spacing.xs),
                        cornerRadius = spacing.sm,
                    )
                }
            }
        } else if (!errorMessage.isNullOrBlank()) {
            AppErrorView(
                message = errorMessage,
                onRetry = onRetry,
                retryButtonText = stringResource(R.string.action_retry),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.xxl * 4),
            )
        } else if (options.isEmpty()) {
            AppEmptyView(
                title = stringResource(R.string.empty_options),
                description = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.lg),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.sm)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.appColors.surfaceBase)
                    .verticalScroll(rememberScrollState()),
            ) {
                options.forEachIndexed { index, option ->
                    AppRadioOptionRow(
                        label = option.label,
                        selected = option.id == selectedId,
                        showDivider = index < options.lastIndex,
                        onClick = { onOptionSelected(option.id) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppSingleSelectBottomSheetPreview() {
    AppBasePreview {
        AppSingleSelectBottomSheet(
            title = stringResource(R.string.login_language_sheet_title),
            options = listOf(
                SingleSelectOption(
                    id = "en",
                    label = stringResource(R.string.language_english),
                ),
                SingleSelectOption(
                    id = "gu",
                    label = stringResource(R.string.language_gujarati),
                ),
                SingleSelectOption(
                    id = "hi",
                    label = stringResource(R.string.language_hindi),
                ),
            ),
            selectedId = "gu",
            onOptionSelected = {},
            onDismissRequest = {},
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppSingleSelectBottomSheetLoadingPreview() {
    AppBasePreview {
        AppSingleSelectBottomSheet(
            title = stringResource(R.string.login_language_sheet_title),
            options = emptyList<SingleSelectOption<String>>(),
            selectedId = null,
            onOptionSelected = {},
            onDismissRequest = {},
            isLoading = true,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AppComponentPreviews
@Composable
private fun AppSingleSelectBottomSheetErrorPreview() {
    AppBasePreview {
        AppSingleSelectBottomSheet(
            title = stringResource(R.string.login_language_sheet_title),
            options = emptyList<SingleSelectOption<String>>(),
            selectedId = null,
            onOptionSelected = {},
            onDismissRequest = {},
            errorMessage = stringResource(R.string.error_something_went_wrong),
            onRetry = {},
        )
    }
}
