package com.pgdiscovery.marketplace.core.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.compose.animation.core.animate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pgdiscovery.marketplace.R
import com.pgdiscovery.marketplace.core.designsystem.theme.spacing
import com.pgdiscovery.marketplace.core.ui.preview.AppBasePreview
import com.pgdiscovery.marketplace.core.ui.preview.AppComponentPreviews
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * State representing asynchronous image loading for the full screen image viewer.
 */
sealed interface ImageViewerLoadState {
    data object Loading : ImageViewerLoadState
    data class Success(val bitmap: ImageBitmap) : ImageViewerLoadState
    data class Error(val message: String? = null) : ImageViewerLoadState
}

/**
 * Common reusable Full-Screen Image Viewer Dialog for the application.
 *
 * Key Features:
 * 1. Full-Screen Dialog: Occupies the entire screen without margins or gaps.
 * 2. Close Button: Clearly visible cancel (`X`) icon in the top-right corner.
 * 3. Pinch-to-Zoom: Pinch gestures zoom in/out (1x to 5x), with smooth two-axis panning bounded to image boundaries.
 * 4. Double-Tap Zoom: Double tapping zooms in to 2.5x centered on tap, or resets smoothly to 1x.
 * 5. Aspect Ratio Preservation: Image rendered via [ContentScale.Fit] to maintain original aspect ratio.
 * 6. Dismiss & State Preservation: Back button or close icon dismisses the dialog without impacting caller screen state.
 *
 * @param model The image source. Can be a [String] (URI/URL/file path), [Uri], [File], [Bitmap], or [ImageBitmap].
 * @param onDismiss Invoked when the dialog should be dismissed.
 * @param modifier Optional modifier applied to the dialog content.
 * @param title Optional title displayed on the top bar.
 */
@Composable
fun AppFullScreenImageViewerDialog(
    model: Any?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    if (model == null) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        AppFullScreenImageViewerContent(
            model = model,
            onDismiss = onDismiss,
            modifier = modifier,
            title = title,
        )
    }
}

/**
 * Stateless content composable for the Full-Screen Image Viewer.
 */
@Composable
fun AppFullScreenImageViewerContent(
    model: Any,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    val spacing = MaterialTheme.spacing
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    var loadState by remember(model) { mutableStateOf<ImageViewerLoadState>(ImageViewerLoadState.Loading) }

    LaunchedEffect(model) {
        if (isInspection) {
            loadState = ImageViewerLoadState.Success(createSamplePreviewBitmap().asImageBitmap())
            return@LaunchedEffect
        }

        when (model) {
            is ImageBitmap -> {
                loadState = ImageViewerLoadState.Success(model)
            }
            is Bitmap -> {
                loadState = ImageViewerLoadState.Success(model.asImageBitmap())
            }
            else -> {
                loadState = ImageViewerLoadState.Loading
                val loadedBitmap = withContext(Dispatchers.IO) {
                    decodeImageSafely(context = context, source = model)
                }
                loadState = if (loadedBitmap != null) {
                    ImageViewerLoadState.Success(loadedBitmap.asImageBitmap())
                } else {
                    ImageViewerLoadState.Error()
                }
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.scrim,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = loadState) {
                is ImageViewerLoadState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = stringResource(R.string.image_viewer_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                is ImageViewerLoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(spacing.xxl),
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        Text(
                            text = stringResource(R.string.image_viewer_error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.inverseOnSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                is ImageViewerLoadState.Success -> {
                    ImageViewerTransformableContent(
                        bitmap = state.bitmap,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Top Header Bar with optional title and close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = spacing.md, vertical = spacing.sm)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = spacing.sm),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(spacing.xl + spacing.sm)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                            shape = CircleShape,
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.image_viewer_close_cd),
                        tint = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.size(spacing.lg),
                    )
                }
            }
        }
    }
}

/**
 * Renders the image with pinch-to-zoom, pan, double-tap zoom/reset, and bound constraints.
 */
@Composable
private fun ImageViewerTransformableContent(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    val imageAspect = if (bitmap.height > 0) bitmap.width.toFloat() / bitmap.height.toFloat() else 1f
    val viewportAspect = if (viewportSize.height > 0) viewportSize.width.toFloat() / viewportSize.height.toFloat() else 1f

    val fittedWidth = remember(viewportSize, imageAspect, viewportAspect) {
        if (viewportSize.width == 0 || viewportSize.height == 0) 0f
        else if (imageAspect > viewportAspect) viewportSize.width.toFloat()
        else viewportSize.height.toFloat() * imageAspect
    }

    val fittedHeight = remember(viewportSize, imageAspect, viewportAspect) {
        if (viewportSize.width == 0 || viewportSize.height == 0) 0f
        else if (imageAspect > viewportAspect) viewportSize.width.toFloat() / imageAspect
        else viewportSize.height.toFloat()
    }

    Box(
        modifier = modifier
            .onSizeChanged { viewportSize = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        coroutineScope.launch {
                            if (scale > 1.05f) {
                                // Smoothly reset back to 1f and center
                                val startScale = scale
                                val startOffset = offset
                                animate(0f, 1f) { fraction, _ ->
                                    scale = lerp(startScale, 1f, fraction)
                                    offset = Offset(
                                        lerp(startOffset.x, 0f, fraction),
                                        lerp(startOffset.y, 0f, fraction),
                                    )
                                }
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                // Smoothly zoom in to 2.5f focused at tap location
                                val targetScale = 2.5f
                                val center = Offset(viewportSize.width / 2f, viewportSize.height / 2f)
                                val maxOffsetX = ((fittedWidth * targetScale - viewportSize.width) / 2f).coerceAtLeast(0f)
                                val maxOffsetY = ((fittedHeight * targetScale - viewportSize.height) / 2f).coerceAtLeast(0f)
                                val targetOffsetX = ((center.x - tapOffset.x) * (targetScale - 1f)).coerceIn(-maxOffsetX, maxOffsetX)
                                val targetOffsetY = ((center.y - tapOffset.y) * (targetScale - 1f)).coerceIn(-maxOffsetY, maxOffsetY)

                                val startScale = scale
                                val startOffset = offset
                                animate(0f, 1f) { fraction, _ ->
                                    scale = lerp(startScale, targetScale, fraction)
                                    offset = Offset(
                                        lerp(startOffset.x, targetOffsetX, fraction),
                                        lerp(startOffset.y, targetOffsetY, fraction),
                                    )
                                }
                                scale = targetScale
                                offset = Offset(targetOffsetX, targetOffsetY)
                            }
                        }
                    },
                )
            }
            .pointerInput(viewportSize, fittedWidth, fittedHeight) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val oldScale = scale
                    val targetScale = (scale * zoom).coerceIn(1f, 5f)
                    scale = targetScale

                    if (targetScale > 1f) {
                        val zoomEff = targetScale / oldScale
                        val center = Offset(viewportSize.width / 2f, viewportSize.height / 2f)
                        val candidateOffset = (offset - (centroid - center)) * zoomEff + (centroid - center) + pan

                        val maxOffsetX = ((fittedWidth * targetScale - viewportSize.width) / 2f).coerceAtLeast(0f)
                        val maxOffsetY = ((fittedHeight * targetScale - viewportSize.height) / 2f).coerceAtLeast(0f)

                        offset = Offset(
                            x = candidateOffset.x.coerceIn(-maxOffsetX, maxOffsetX),
                            y = candidateOffset.y.coerceIn(-maxOffsetY, maxOffsetY),
                        )
                    } else {
                        offset = Offset.Zero
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                },
        )
    }
}

/**
 * Safely decodes a bitmap from various source formats on a background thread.
 */
private fun decodeImageSafely(context: android.content.Context, source: Any): Bitmap? {
    return runCatching {
        when (source) {
            is Uri -> decodeFromUri(context, source)
            is File -> {
                if (source.exists()) BitmapFactory.decodeFile(source.absolutePath) else null
            }
            is String -> {
                when {
                    source.startsWith("content://") || source.startsWith("file://") -> {
                        decodeFromUri(context, Uri.parse(source))
                    }
                    source.startsWith("http://") || source.startsWith("https://") -> {
                        val connection = (URL(source).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 10_000
                            readTimeout = 15_000
                            doInput = true
                        }
                        connection.connect()
                        connection.inputStream.use { BitmapFactory.decodeStream(it) }
                    }
                    source.startsWith("photo_") || source.startsWith("mock_") -> {
                        createSamplePreviewBitmap(source)
                    }
                    else -> {
                        val cloudFront = runCatching {
                            com.pgdiscovery.marketplace.core.sharedprefs.SharedPrefsManager
                                .getStr(com.pgdiscovery.marketplace.core.common.utils.Constants.CLOUDFRONT_BASE_URL).orEmpty().trimEnd('/')
                        }.getOrNull().orEmpty()
                        val resolvedCloudFrontUrl = if (cloudFront.isNotBlank()) "$cloudFront/${source.trimStart('/')}" else null

                        if (resolvedCloudFrontUrl != null && (resolvedCloudFrontUrl.startsWith("http://") || resolvedCloudFrontUrl.startsWith("https://"))) {
                            val connection = (URL(resolvedCloudFrontUrl).openConnection() as HttpURLConnection).apply {
                                connectTimeout = 10_000
                                readTimeout = 15_000
                                doInput = true
                            }
                            connection.connect()
                            connection.inputStream.use { BitmapFactory.decodeStream(it) }
                        } else {
                            val file = File(source)
                            if (file.exists()) {
                                BitmapFactory.decodeFile(file.absolutePath)
                            } else {
                                decodeFromUri(context, Uri.parse(source))
                            }
                        }
                    }
                }
            }
            else -> null
        }
    }.getOrNull()
}

/**
 * Decodes bitmap from content/file URI with memory-safe dimension downsampling.
 */
private fun decodeFromUri(context: android.content.Context, uri: Uri): Bitmap? {
    val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOptions)
    }

    var sampleSize = 1
    val maxTextureDimension = 4096
    while (boundsOptions.outWidth / sampleSize > maxTextureDimension ||
        boundsOptions.outHeight / sampleSize > maxTextureDimension
    ) {
        sampleSize *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
    }
}

/**
 * Creates an in-memory sample bitmap for preview and mock URIs.
 */
private fun createSamplePreviewBitmap(label: String = "Preview Photo"): Bitmap {
    val width = 1080
    val height = 1440
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Dark sleek gradient surface
    val backgroundPaint = Paint().apply {
        color = android.graphics.Color.rgb(30, 35, 45)
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

    // Decorative inner box
    val innerBoxPaint = Paint().apply {
        color = android.graphics.Color.rgb(45, 55, 72)
    }
    canvas.drawRoundRect(80f, 80f, (width - 80).toFloat(), (height - 80).toFloat(), 40f, 40f, innerBoxPaint)

    // Text label
    val textPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 64f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    canvas.drawText(label, width / 2f, height / 2f, textPaint)

    return bitmap
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@AppComponentPreviews
@Composable
private fun AppFullScreenImageViewerSuccessPreview() {
    AppBasePreview {
        AppFullScreenImageViewerContent(
            model = createSamplePreviewBitmap("Sample Project Photo"),
            title = "Site Update Photo",
            onDismiss = {},
        )
    }
}

@AppComponentPreviews
@Composable
private fun AppFullScreenImageViewerLoadingPreview() {
    AppBasePreview {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.scrim,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))
                    Text(
                        text = stringResource(R.string.image_viewer_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@AppComponentPreviews
@Composable
private fun AppFullScreenImageViewerErrorPreview() {
    AppBasePreview {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.scrim,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(MaterialTheme.spacing.xxl),
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.md))
                    Text(
                        text = stringResource(R.string.image_viewer_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
