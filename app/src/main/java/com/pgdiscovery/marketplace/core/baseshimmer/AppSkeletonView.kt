package com.pgdiscovery.marketplace.core.baseshimmer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp? = null,
    cornerRadius: Dp = 8.dp,
    shimmerType: ShimmerType = ShimmerType.SILK_LAVENDER,
) {
    val finalModifier =
        modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .then(if (height != null) Modifier.height(height) else Modifier)
            .clip(RoundedCornerShape(cornerRadius))
            .shimmerEffect(type = shimmerType)

    Box(modifier = finalModifier)
}
