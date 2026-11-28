package com.pgdiscovery.marketplace.core.logging

import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

/**
 * Thin facade over Timber with consistent category tags for grepping.
 * Tracks the current screen so every file log line can include a readable name.
 */
object AppLogger {

    enum class Category(val tag: String) {
        NAV("NAV"),
        API("API"),
        UI("UI"),
        ERR("ERR"),
        LIFE("LIFE"),
        ACTION("ACTION"),
    }

    private val currentScreenRef = AtomicReference("Unknown Screen")

    fun currentScreen(): String = currentScreenRef.get()

    /**
     * Updates the active screen label and writes a NAV breadcrumb.
     * Example: `Opened Sales Order Details Screen (orderId=...)`
     */
    fun setCurrentScreen(screenName: String, detail: String? = null) {
        val label = screenName.ifBlank { "Unknown Screen" }
        currentScreenRef.set(label)
        val message = if (detail.isNullOrBlank()) {
            "Opened $label"
        } else {
            "Opened $label ($detail)"
        }
        nav(message)
    }

    fun d(category: Category, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(category.tag).d(throwable, message)
        } else {
            Timber.tag(category.tag).d(message)
        }
    }

    fun i(category: Category, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(category.tag).i(throwable, message)
        } else {
            Timber.tag(category.tag).i(message)
        }
    }

    fun w(category: Category, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(category.tag).w(throwable, message)
        } else {
            Timber.tag(category.tag).w(message)
        }
    }

    fun e(category: Category, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Timber.tag(category.tag).e(throwable, message)
        } else {
            Timber.tag(category.tag).e(message)
        }
    }

    fun nav(message: String) = i(Category.NAV, message)

    fun api(message: String, throwable: Throwable? = null) =
        if (throwable != null) e(Category.API, message, throwable) else i(Category.API, message)

    fun life(message: String) = i(Category.LIFE, message)

    fun action(message: String) = i(Category.ACTION, message)

    fun err(message: String, throwable: Throwable? = null) =
        e(Category.ERR, message, throwable)
}
