package com.pgdiscovery.marketplace.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.appColors
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.modifiers.clickableWithoutRipple
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews

private const val DefaultMinQueryLength = 2

/**
 * Searchable exposed dropdown menu with Material 3 [ExposedDropdownMenuBox].
 *
 * Displays a styled [AppTextField] anchor with an interactive trailing chevron and an
 * [ExposedDropdownMenu] popup. Suggestions appear when the query length is at least
 * [minQueryLength] and matching options exist, or when the dropdown chevron is tapped.
 * Selecting an item populates the field and closes the menu; free-text typing is fully preserved.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppExposedDropdownMenu(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<T>,
    onSuggestionSelected: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    showValidCheck: Boolean = false,
    elevated: Boolean = false,
    minQueryLength: Int = DefaultMinQueryLength,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    itemLabel: (T) -> String = { it.toString() },
    itemFilterKey: (T) -> String = itemLabel,
    itemContent: (@Composable (T) -> Unit)? = null,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.appColors
    val shape = MaterialTheme.shapes.medium
    val focusManager = LocalFocusManager.current
    val focused by interactionSource.collectIsFocusedAsState()

    var expanded by remember { mutableStateOf(false) }
    var suppressSuggestions by remember { mutableStateOf(false) }

    val queryTrimmed = value.trim()
    val queryReady = queryTrimmed.length >= minQueryLength

    val filtered = remember(queryTrimmed, suggestions, minQueryLength, itemFilterKey) {
        when {
            queryTrimmed.isEmpty() -> suggestions
            queryTrimmed.length < minQueryLength -> emptyList()
            else -> suggestions.filter { option ->
                itemFilterKey(option).contains(queryTrimmed, ignoreCase = true)
            }
        }
    }

    // Auto-open when user is actively focused, has typed enough characters, and matching suggestions arrive.
    LaunchedEffect(focused, filtered, queryReady) {
        if (focused && queryReady && filtered.isNotEmpty() && !suppressSuggestions) {
            expanded = true
        } else if (!focused) {
            expanded = false
            suppressSuggestions = false
        }
    }

    val isMenuVisible = expanded && filtered.isNotEmpty()

    ExposedDropdownMenuBox(
        expanded = isMenuVisible,
        onExpandedChange = { nextExpanded ->
            if (enabled) {
                suppressSuggestions = false
                expanded = nextExpanded
            }
        },
        modifier = modifier.fillMaxWidth(),
    ) {
        val chevronRotation by animateFloatAsState(
            targetValue = if (isMenuVisible) 180f else 0f,
            label = "exposed_dropdown_chevron_rotation",
        )

        val resolvedTrailingIcon: (@Composable () -> Unit)? = when {
            trailingIcon != null -> trailingIcon
            else -> {
                {
                    Icon(
                        painter = painterResource(R.drawable.iv_down),
                        contentDescription = null,
                        tint = colors.textTertiary,
                        modifier = Modifier
                            .size(spacing.md)
                            .rotate(chevronRotation)
                            .clickableWithoutRipple(enabled = enabled) {
                                suppressSuggestions = false
                                expanded = !expanded
                            },
                    )
                }
            }
        }

        AppTextField(
            value = value,
            onValueChange = { newValue ->
                suppressSuggestions = false
                onValueChange(newValue)
                if (newValue.trim().length >= minQueryLength) {
                    expanded = true
                }
            },
            label = label,
            placeholder = placeholder,
            enabled = enabled,
            isError = isError,
            errorMessage = errorMessage,
            showValidCheck = showValidCheck && !isMenuVisible,
            elevated = elevated,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            leadingIcon = leadingIcon,
            trailingIcon = resolvedTrailingIcon,
            modifier = Modifier.fillMaxWidth(),
            textFieldModifier = Modifier
                .menuAnchor(type = MenuAnchorType.PrimaryEditable, enabled = enabled)
                .then(textFieldModifier),
        )

        ExposedDropdownMenu(
            expanded = isMenuVisible,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface, shape)
                .border(
                    width = 1.dp,
                    color = colors.borderDefault,
                    shape = shape,
                )
                .heightIn(max = spacing.xxl * 4),
            shape = shape,
            containerColor = MaterialTheme.colorScheme.surface,
            shadowElevation = spacing.xs,
        ) {
            filtered.forEachIndexed { index, suggestion ->
                DropdownMenuItem(
                    text = {
                        if (itemContent != null) {
                            itemContent(suggestion)
                        } else {
                            Text(
                                text = itemLabel(suggestion),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary,
                            )
                        }
                    },
                    onClick = {
                        suppressSuggestions = true
                        expanded = false
                        onSuggestionSelected(suggestion)
                        focusManager.clearFocus()
                    },
                    contentPadding = PaddingValues(
                        horizontal = spacing.md,
                        vertical = spacing.sm,
                    ),
                )
                if (index < filtered.lastIndex) {
                    HorizontalDivider(
                        color = colors.borderDefault,
                        thickness = 1.dp,
                    )
                }
            }
        }
    }
}

/**
 * Backward-compatible alias for [AppExposedDropdownMenu].
 */
@Composable
fun <T> AppAutocompleteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<T>,
    onSuggestionSelected: (T) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    textFieldModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    showValidCheck: Boolean = false,
    elevated: Boolean = false,
    minQueryLength: Int = DefaultMinQueryLength,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    trailingIcon: (@Composable () -> Unit)? = null,
    itemLabel: (T) -> String = { it.toString() },
    itemFilterKey: (T) -> String = itemLabel,
    itemContent: (@Composable (T) -> Unit)? = null,
) {
    AppExposedDropdownMenu(
        value = value,
        onValueChange = onValueChange,
        suggestions = suggestions,
        onSuggestionSelected = onSuggestionSelected,
        label = label,
        modifier = modifier,
        textFieldModifier = textFieldModifier,
        placeholder = placeholder,
        enabled = enabled,
        isError = isError,
        errorMessage = errorMessage,
        showValidCheck = showValidCheck,
        elevated = elevated,
        minQueryLength = minQueryLength,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        trailingIcon = trailingIcon,
        itemLabel = itemLabel,
        itemFilterKey = itemFilterKey,
        itemContent = itemContent,
    )
}

@AppComponentPreviews
@Composable
private fun AppExposedDropdownMenuCollapsedPreview() {
    AppBasePreview {
        var query by remember { mutableStateOf("") }
        AppExposedDropdownMenu(
            value = query,
            onValueChange = { query = it },
            suggestions = listOf("Mahesh Patel", "Mahesh Mistry", "Rahul Architect"),
            onSuggestionSelected = { query = it },
            label = "Reference Contact Name",
            placeholder = "Search or select name",
            elevated = true,
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppExposedDropdownMenuFilledPreview() {
    AppBasePreview {
        var query by remember { mutableStateOf("Mahesh Patel") }
        AppExposedDropdownMenu(
            value = query,
            onValueChange = { query = it },
            suggestions = listOf("Mahesh Patel", "Mahesh Mistry", "Rahul Architect"),
            onSuggestionSelected = { query = it },
            label = "Reference Contact Name",
            placeholder = "Search or select name",
            elevated = true,
            showValidCheck = true,
            modifier = Modifier.padding(MaterialTheme.spacing.md),
        )
    }
}
