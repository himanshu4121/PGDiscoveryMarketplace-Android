package com.pgdiscovery.marketplace.core.common.utils

/**
 * App-wide constants: preference keys, broadcast actions, HTTP codes, and API routes.
 */
object Constants {

    // region Preference keys
    const val AUTH_TOKEN = "AUTH_TOKEN"
    const val REF_TOKEN = "REF_TOKEN"
    const val IS_LOGGED_IN = "IS_LOGGED_IN"
    const val DEVICE_TOKEN = "DEVICE_TOKEN"
    const val NOTIFICATION_TYPE = "NOTIFICATION_TYPE"
    const val NOTIFICATION_DATA = "NOTIFICATION_DATA"
    const val CURRENT_USER = "CURRENT_USER"
    const val USER_NAME = "USER_NAME"
    const val PERMISSION_NOTIFICATIONS_PROMPTED = "PERMISSION_NOTIFICATIONS_PROMPTED"
    const val PERMISSION_CAMERA_PROMPTED = "PERMISSION_CAMERA_PROMPTED"
    // endregion

    const val REFRESH_TOKEN = Api.REFRESH_TOKEN

    object Api {
        const val BASE = "api/v1/"
        const val LOGIN = BASE + "auth/login"
        const val REFRESH_TOKEN = BASE + "auth/refresh"
        const val AUTH_ME = BASE + "auth/me"
        const val AUTH_PERMISSIONS = BASE + "auth/permissions"
        const val APP_VERSION = BASE + "app-version"
        const val STORAGE_PRESIGNED_URLS = BASE + "storage/presigned-urls"
        /** POST binary PDF download; success is raw application/pdf, errors use the JSON envelope. */
        const val REPORTS_PDF = BASE + "reports/pdf"
        const val NOTIFICATIONS_FCM_TOKEN = BASE + "notifications/fcm-token"
    }

    const val CLOUDFRONT_BASE_URL = "CLOUDFRONT_BASE_URL"
}
