package com.pgdiscovery.marketplace.core.permission

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

internal data class PendingPermissionRequest(
    val permission: AppPermission,
    val onResult: (PermissionStatus) -> Unit,
)

/**
 * Root permission host. Register this once (MainActivity) so every screen can
 * request permissions through [LocalPermissionController].
 *
 * After splash, pass [requestStartup] = true to ask [AppPermission.startup]
 * permissions (currently notifications) with an in-app rationale first.
 */
@Composable
fun AppPermissionHost(
    requestStartup: Boolean,
    modifier: Modifier = Modifier,
    startupPermissions: List<AppPermission> = AppPermission.startup,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current ?: context as? Activity
    val activityState = rememberUpdatedState(activity)
    val handler = rememberAppPermissionHandler()

    var rationalePermission by remember { mutableStateOf<AppPermission?>(null) }
    var startupRequested by rememberSaveable { mutableStateOf(false) }

    val controllerHolder = remember {
        mutableStateOf<PermissionControllerImpl?>(null)
    }

    val singleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        controllerHolder.value?.onSystemResult()
    }
    val multipleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        controllerHolder.value?.onSystemResult()
    }

    val controller = remember(handler) {
        PermissionControllerImpl(
            handler = handler,
            activityProvider = { activityState.value },
            showRationale = { request -> rationalePermission = request.permission },
            hideRationale = { rationalePermission = null },
            launchSingle = { singleLauncher.launch(it) },
            launchMultiple = { multipleLauncher.launch(it) },
        ).also { controllerHolder.value = it }
    }

    val resolvedStartupPermissions = remember(startupPermissions) { startupPermissions }

    LaunchedEffect(requestStartup) {
        if (!requestStartup || startupRequested) return@LaunchedEffect
        startupRequested = true
        resolvedStartupPermissions.forEach { permission ->
            controller.requestOnStartup(permission)
        }
    }

    CompositionLocalProvider(LocalPermissionController provides controller) {
        content()
        val pending = rationalePermission
        if (pending != null) {
            val isPermanentlyDenied =
                controller.status(pending) == PermissionStatus.PermanentlyDenied
            PermissionRationaleSheet(
                permission = pending,
                isPermanentlyDenied = isPermanentlyDenied,
                onConfirm = controller::onRationaleConfirmed,
                onDismiss = controller::onRationaleDismissed,
                modifier = modifier,
            )
        }
    }
}

internal class PermissionControllerImpl(
    private val handler: PermissionHandler,
    private val activityProvider: () -> Activity?,
    private val showRationale: (PendingPermissionRequest) -> Unit,
    private val hideRationale: () -> Unit,
    private val launchSingle: (String) -> Unit,
    private val launchMultiple: (Array<String>) -> Unit,
) : PermissionController {

    private val queue = ArrayDeque<PendingPermissionRequest>()
    private var current: PendingPermissionRequest? = null

    override fun status(permission: AppPermission): PermissionStatus =
        handler.status(permission, activityProvider())

    override fun request(
        permission: AppPermission,
        onResult: (PermissionStatus) -> Unit,
    ) {
        enqueue(PendingPermissionRequest(permission, onResult))
    }

    override fun requestOnStartup(
        permission: AppPermission,
        onResult: (PermissionStatus) -> Unit,
    ) {
        if (!handler.shouldRequestOnStartup(permission, activityProvider())) {
            onResult(status(permission))
            return
        }
        request(permission, onResult)
    }

    fun onSystemResult() {
        val request = current ?: return
        handler.markPrompted(request.permission)
        complete(handler.status(request.permission, activityProvider()))
    }

    fun onRationaleConfirmed() {
        val request = current ?: return
        val activity = activityProvider()
        val currentStatus = handler.status(request.permission, activity)
        if (currentStatus == PermissionStatus.PermanentlyDenied) {
            handler.openAppSettings(activity)
            handler.markPrompted(request.permission)
            complete(handler.status(request.permission, activity))
            return
        }
        hideRationale()
        launchSystemDialog(request.permission)
    }

    fun onRationaleDismissed() {
        val request = current ?: return
        handler.markPrompted(request.permission)
        complete(PermissionStatus.Denied)
    }

    private fun enqueue(request: PendingPermissionRequest) {
        queue.addLast(request)
        if (current == null) {
            startNext()
        }
    }

    private fun startNext() {
        val request = queue.removeFirstOrNull()
        if (request == null) {
            current = null
            hideRationale()
            return
        }
        current = request
        val activity = activityProvider()
        val currentStatus = handler.status(request.permission, activity)
        if (currentStatus.isEffectivelyGranted) {
            complete(currentStatus)
            return
        }
        val presentRationale = request.permission.requiresInAppRationale ||
            currentStatus == PermissionStatus.PermanentlyDenied ||
            (activity != null && handler.shouldShowRationale(activity, request.permission))
        if (presentRationale) {
            showRationale(request)
        } else {
            launchSystemDialog(request.permission)
        }
    }

    private fun launchSystemDialog(permission: AppPermission) {
        val keys = permission.runtimeManifestPermissions()
        if (keys.isEmpty()) {
            complete(handler.status(permission, activityProvider()))
            return
        }
        if (keys.size == 1) {
            launchSingle(keys.first())
        } else {
            launchMultiple(keys.toTypedArray())
        }
    }

    private fun complete(status: PermissionStatus) {
        val request = current
        current = null
        hideRationale()
        request?.onResult?.invoke(status)
        startNext()
    }
}
