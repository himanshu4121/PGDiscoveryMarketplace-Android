package com.pgdiscovery.marketplace.core.baseshimmer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import kotlinx.coroutines.launch

/**
 * Defines a vast library of premium shimmer gradient types including theme-based, vibrant,
 * and a wide variety of white-based pastel combinations.
 */
enum class ShimmerType {
    THEME, // Uses app primary and secondary colors
    GREY, // Classic subtle grey

    // White + Pastel Combinations
    SNOW_BLUE, // Pure white and sky blue
    PEARL_PINK, // Soft pearl white and rose pink
    ICE_MINT, // Frosty white and mint green
    CHALK_GOLD, // Chalky white and soft gold
    IVORY_PEACH, // Ivory white and soft peach
    GHOST_GREY, // Ghostly white and faint grey
    SILK_LAVENDER, // Silky white and pale lavender
    COTTON_YELLOW, // Cotton white and pale yellow
    MISTY_TEAL, // Misty white and pale teal
    PETAL_ROSE, // Petal white and soft rose
    BREEZE_CYAN, // Breezy white and pale cyan
    SAND_BEIGE, // Sandy white and pale beige
    CLOUD_PURPLE, // Cloudy white and pale purple
    FRESH_ORANGE, // Fresh white and pale orange

    CUSTOM, // User-provided custom colors
}

/**
 * A highly performant shimmer effect implemented using the Modifier.Node API.
 */
class ShimmerNode(
    var type: ShimmerType,
    var customColors: List<Color> = emptyList(),
    var themePrimary: Color = Color.Unspecified,
    var themeSecondary: Color = Color.Unspecified,
) : Modifier.Node(), DrawModifierNode {
    private val shimmerProgress = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            shimmerProgress.animateTo(
                targetValue = 1500f,
                animationSpec =
                    infiniteRepeatable(
                        animation = tween(1500, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
            )
        }
    }

    override fun ContentDrawScope.draw() {
        val shimmerColors =
            when (type) {
                ShimmerType.THEME -> listOf(themePrimary, themeSecondary, themePrimary)
                ShimmerType.GREY -> listOf(Color(0xFFE0E0E0), Color(0xFFF5F5F5), Color(0xFFE0E0E0))

                // White Combinations
                ShimmerType.SNOW_BLUE -> listOf(Color.White, Color(0xFFE3F2FD), Color.White)
                ShimmerType.PEARL_PINK -> listOf(Color.White, Color(0xFFFCE4EC), Color.White)
                ShimmerType.ICE_MINT -> listOf(Color.White, Color(0xFFE8F5E9), Color.White)
                ShimmerType.CHALK_GOLD -> listOf(Color.White, Color(0xFFFFF8E1), Color.White)
                ShimmerType.IVORY_PEACH -> listOf(Color.White, Color(0xFFFFF3E0), Color.White)
                ShimmerType.GHOST_GREY -> listOf(Color.White, Color(0xFFF8F9FA), Color.White)
                ShimmerType.SILK_LAVENDER -> listOf(Color.White, Color(0xFFF3E5F5), Color.White)
                ShimmerType.COTTON_YELLOW -> listOf(Color.White, Color(0xFFFFFDE7), Color.White)
                ShimmerType.MISTY_TEAL -> listOf(Color.White, Color(0xFFE0F2F1), Color.White)
                ShimmerType.PETAL_ROSE -> listOf(Color.White, Color(0xFFFFEBEE), Color.White)
                ShimmerType.BREEZE_CYAN -> listOf(Color.White, Color(0xFFE0F7FA), Color.White)
                ShimmerType.SAND_BEIGE -> listOf(Color.White, Color(0xFFF5F5DC), Color.White)
                ShimmerType.CLOUD_PURPLE -> listOf(Color.White, Color(0xFFEDE7F6), Color.White)
                ShimmerType.FRESH_ORANGE -> listOf(Color.White, Color(0xFFFFF3E0), Color.White)

                ShimmerType.CUSTOM ->
                    customColors.ifEmpty {
                        listOf(
                            Color.Gray,
                            Color.LightGray,
                            Color.Gray,
                        )
                    }
            }.map { it.copy(alpha = 0.65f) }

        val brush =
            Brush.linearGradient(
                colors = shimmerColors,
                start = Offset.Zero,
                end = Offset(x = shimmerProgress.value, y = shimmerProgress.value),
            )

        drawRect(brush)
        drawContent()
    }

    fun updateNode(
        type: ShimmerType,
        customColors: List<Color>,
        themePrimary: Color,
        themeSecondary: Color,
    ) {
        this.type = type
        this.customColors = customColors
        this.themePrimary = themePrimary
        this.themeSecondary = themeSecondary
    }
}

private data class ShimmerElement(
    val type: ShimmerType,
    val customColors: List<Color>,
    val themePrimary: Color,
    val themeSecondary: Color,
) : ModifierNodeElement<ShimmerNode>() {
    override fun create(): ShimmerNode = ShimmerNode(type, customColors, themePrimary, themeSecondary)

    override fun update(node: ShimmerNode) {
        node.updateNode(type, customColors, themePrimary, themeSecondary)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shimmerEffect"
        properties["type"] = type
    }
}

/**
 * Applies a premium shimmer loading effect with a wide library of color options.
 *
 * @param type The curated color palette to use.
 * @param customColors Optional list of colors for the CUSTOM type.
 */
@Composable
fun Modifier.shimmerEffect(
    type: ShimmerType = ShimmerType.THEME,
    customColors: List<Color> = emptyList(),
): Modifier {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    return this then
        ShimmerElement(
            type = type,
            customColors = customColors,
            themePrimary = primary,
            themeSecondary = secondary,
        )
}
