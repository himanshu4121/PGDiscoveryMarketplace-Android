package com.pgdiscovery.marketplace.core.logging

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages date-wise log files under [Context.getFilesDir]/logs/.
 *
 * Retention: last [RETENTION_DAYS] calendar days only. Older days' log data is cleared
 * automatically when the app starts or when a new day file is opened.
 */
@Singleton
class LogFileManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val session: LogSession,
    private val sanitizer: LogSanitizer,
) {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "app-file-logger").apply { isDaemon = true }
    }

    private val logsDir: File by lazy {
        File(context.filesDir, LOGS_DIR_NAME).also { it.mkdirs() }
    }

    private val cacheDir: File by lazy {
        File(context.cacheDir, LOGS_CACHE_DIR_NAME).also { it.mkdirs() }
    }

    @Volatile
    private var currentFile: File? = null

    @Volatile
    private var currentDayKey: String = ""

    @Volatile
    private var dateBannerWrittenForDay: String = ""

    @Volatile
    private var headerWritten: Boolean = false

    fun enqueue(priority: Int, tag: String?, message: String, throwable: Throwable?) {
        val seq = session.nextSeq()
        val sanitizedMessage = sanitizer.sanitize(message)
        val stack = throwable?.let { sanitizer.sanitize(it.stackTraceToString()) }
        executor.execute {
            writeLine(priority, tag, sanitizedMessage, stack, seq)
        }
    }

    fun flush(timeoutMs: Long = FLUSH_TIMEOUT_MS) {
        val latch = CountDownLatch(1)
        executor.execute { latch.countDown() }
        latch.await(timeoutMs, TimeUnit.MILLISECONDS)
    }

    /**
     * Clears log data older than [RETENTION_DAYS]. Keeps the same day-wise files for
     * retained days; expired days have their content wiped (data removed).
     */
    fun pruneExpiredLogs() {
        executor.execute {
            pruneExpiredLogsLocked()
        }
        flush()
    }

    /**
     * Builds one UTF-8 upload artifact for the last 7 days, oldest → newest,
     * with a readable date banner before each day's content.
     */
    fun prepareLogUploadBytes(): ByteArray? {
        flush()
        pruneExpiredLogs()
        val dayFiles = listRetainedDayFilesOldestFirst()
        if (dayFiles.isEmpty()) return null

        val out = ByteArrayOutputStream()
        var remaining = MAX_UPLOAD_BYTES
        val chunks = ArrayDeque<ByteArray>()

        for (dayFile in dayFiles.asReversed()) {
            if (remaining <= 0) break
            val body = runCatching { dayFile.file.readBytes() }.getOrNull() ?: continue
            if (body.isEmpty()) continue
            val take = minOf(body.size.toLong(), remaining).toInt()
            val slice = if (take == body.size) {
                body
            } else {
                // Prefer the end of newer days when capping.
                body.copyOfRange(body.size - take, body.size)
            }
            chunks.addFirst(slice)
            remaining -= take.toLong()
        }

        if (chunks.isEmpty()) return null
        chunks.forEachIndexed { index, bytes ->
            if (index > 0) {
                // 4 blank lines between completed day and next day section.
                out.write(DAY_SEPARATOR_BLANK_LINES.toByteArray(StandardCharsets.UTF_8))
            }
            out.write(bytes)
        }
        return out.toByteArray().takeIf { it.isNotEmpty() }
    }

    fun createShareZip(): File? {
        flush()
        pruneExpiredLogs()
        val dayFiles = listRetainedDayFilesOldestFirst()
        if (dayFiles.isEmpty()) return null

        val stamp = FILE_STAMP_FORMAT.format(Date())
        val zipFile = File(cacheDir, "logs-$stamp.zip")
        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zip ->
            dayFiles.forEach { dayFile ->
                if (dayFile.file.length() <= 0L) return@forEach
                // Zip entry uses readable date, e.g. "12-June-2026.log"
                val entryName = "${dayKeyToReadableDate(dayFile.dayKey)}.log"
                FileInputStream(dayFile.file).use { input ->
                    zip.putNextEntry(ZipEntry(entryName))
                    input.copyTo(zip)
                    zip.closeEntry()
                }
            }
        }
        return zipFile.takeIf { it.exists() && it.length() > 0L }
    }

    fun clearLogs() {
        flush()
        executor.execute {
            // Remove log data from all day files; keep directory structure.
            logsDir.listFiles { f -> f.isFile && f.name.endsWith(".log") }
                ?.forEach { clearFileData(it) }
            currentFile = null
            currentDayKey = ""
            dateBannerWrittenForDay = ""
            headerWritten = false
            ensureActiveFileLocked()
            writeDateBannerIfNeededLocked()
            writeSessionHeaderLocked()
        }
        flush()
    }

    fun logStats(): LogStats {
        flush()
        pruneExpiredLogs()
        val files = listRetainedDayFilesOldestFirst()
        val totalBytes = files.sumOf { it.file.length() }
        return LogStats(
            fileCount = files.size,
            totalBytes = totalBytes,
            oldestReadableDate = files.firstOrNull()?.let { dayKeyToReadableDate(it.dayKey) },
            newestReadableDate = files.lastOrNull()?.let { dayKeyToReadableDate(it.dayKey) },
        )
    }

    fun listLogFilesOldestFirst(): List<File> =
        listRetainedDayFilesOldestFirst().map { it.file }

    fun writeSessionHeader(
        appVersion: String,
        flavor: String,
        buildType: String,
        deviceModel: String,
        sdkInt: Int,
        userId: String?,
    ) {
        executor.execute {
            pruneExpiredLogsLocked()
            ensureActiveFileLocked()
            writeDateBannerIfNeededLocked()
            val header = buildString {
                appendLine("==== session start ====")
                appendLine("sessionId=${session.sessionId}")
                appendLine("appVersion=$appVersion")
                appendLine("flavor=$flavor")
                appendLine("buildType=$buildType")
                appendLine("device=$deviceModel")
                appendLine("sdk=$sdkInt")
                appendLine("userId=${userId?.takeIf { it.isNotBlank() } ?: "anonymous"}")
                appendLine("retentionDays=$RETENTION_DAYS")
                appendLine("====")
            }
            appendToActiveFileLocked(header)
            headerWritten = true
        }
    }

    private fun writeLine(
        priority: Int,
        tag: String?,
        message: String,
        stack: String?,
        seq: Long,
    ) {
        ensureActiveFileLocked()
        writeDateBannerIfNeededLocked()
        val level = priorityToLetter(priority)
        val ts = ISO_FORMAT.format(Date())
        val tagPart = tag?.takeIf { it.isNotBlank() } ?: "App"
        val screen = AppLogger.currentScreen()
        val isError = priority >= android.util.Log.ERROR
        val line = buildString {
            append(ts)
            append(' ')
            append(level)
            append(" sess=")
            append(session.sessionId)
            append(" seq=")
            append(seq)
            append(" screen=")
            append(screen)
            append(" tag=")
            append(tagPart)
            append(' ')
            append(message)
            append('\n')
            if (!stack.isNullOrBlank()) {
                append(stack)
                if (!stack.endsWith("\n")) append('\n')
            }
        }
        // ANSI red for ERROR/ASSERT so terminals / capable editors show errors in red.
        // Plain editors (Notepad, many mobile apps) will still show the text; color codes may appear as symbols.
        appendToActiveFileLocked(if (isError) colorizeError(line) else line)
    }

    private fun colorizeError(text: String): String =
        "$ANSI_RED$text$ANSI_RESET"

    private fun ensureActiveFileLocked() {
        val dayKey = DAY_KEY_FORMAT.format(Date())
        val existing = currentFile
        if (existing != null && existing.exists() && dayKey == currentDayKey) {
            return
        }
        // New calendar day → drop expired days' data first.
        if (currentDayKey.isNotBlank() && currentDayKey != dayKey) {
            pruneExpiredLogsLocked()
        }
        currentDayKey = dayKey
        currentFile = File(logsDir, dayFileName(dayKey))
        pruneExpiredLogsLocked()
    }

    private fun writeDateBannerIfNeededLocked() {
        val dayKey = currentDayKey.ifBlank { DAY_KEY_FORMAT.format(Date()) }
        if (dateBannerWrittenForDay == dayKey) return
        val file = currentFile ?: return
        val needsBanner = !file.exists() || file.length() == 0L ||
            !fileHasDateBanner(file, dayKeyToReadableDate(dayKey))
        if (needsBanner) {
            val readable = dayKeyToReadableDate(dayKey)
            val hasCompletedPriorDay = listAllNonEmptyDayFilesOldestFirst()
                .any { it.dayKey < dayKey }
            // After a completed day: 4 blank lines, then the new day banner.
            val prefix = if (hasCompletedPriorDay) DAY_SEPARATOR_BLANK_LINES else ""
            appendToActiveFileLocked(prefix + dateSectionBanner(readable) + "\n\n")
        }
        dateBannerWrittenForDay = dayKey
    }

    private fun fileHasDateBanner(file: File, readableDate: String): Boolean {
        return runCatching {
            file.bufferedReader(StandardCharsets.UTF_8).use { reader ->
                repeat(5) {
                    val line = reader.readLine() ?: return false
                    if (line.contains(readableDate)) return true
                }
                false
            }
        }.getOrDefault(false)
    }

    private fun writeSessionHeaderLocked() {
        val header = "==== session resume sess=${session.sessionId} ====\n"
        appendToActiveFileLocked(header)
        headerWritten = true
    }

    private fun appendToActiveFileLocked(text: String) {
        val file = currentFile ?: return
        FileOutputStream(file, true).use { fos ->
            fos.write(text.toByteArray(StandardCharsets.UTF_8))
            fos.fd.sync()
        }
    }

    /**
     * Removes log data for days outside the last [RETENTION_DAYS] window.
     * Clears expired files' content only (does not delete the day file shell).
     * Empty / expired files are ignored by share, upload, and stats.
     */
    private fun pruneExpiredLogsLocked() {
        if (!logsDir.exists()) return
        val cutoff = retentionCutoffDayKey()
        logsDir.listFiles { f -> f.isFile && f.name.endsWith(".log") }
            ?.forEach { file ->
                val dayKey = parseDayKeyFromFileName(file.name)
                val shouldClear = dayKey == null || dayKey < cutoff
                if (!shouldClear) return@forEach
                if (file.length() > 0L) {
                    clearFileData(file)
                }
                if (currentFile?.absolutePath == file.absolutePath) {
                    currentFile = null
                    currentDayKey = ""
                    dateBannerWrittenForDay = ""
                    headerWritten = false
                }
            }
    }

    private fun clearFileData(file: File) {
        runCatching {
            FileOutputStream(file, false).use { it.channel.truncate(0) }
        }
    }

    private fun retentionCutoffDayKey(): String {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        // Keep today + previous (RETENTION_DAYS - 1) days → 7 days total.
        cal.add(Calendar.DAY_OF_YEAR, -(RETENTION_DAYS - 1))
        return DAY_KEY_FORMAT.format(cal.time)
    }

    private fun listRetainedDayFilesOldestFirst(): List<DayLogFile> {
        val cutoff = retentionCutoffDayKey()
        return listAllNonEmptyDayFilesOldestFirst().filter { it.dayKey >= cutoff }
    }

    private fun listAllNonEmptyDayFilesOldestFirst(): List<DayLogFile> {
        if (!logsDir.exists()) return emptyList()
        return logsDir.listFiles { f -> f.isFile && f.name.endsWith(".log") }
            .orEmpty()
            .mapNotNull { file ->
                val dayKey = parseDayKeyFromFileName(file.name) ?: return@mapNotNull null
                if (file.length() <= 0L) return@mapNotNull null
                DayLogFile(dayKey = dayKey, file = file)
            }
            .sortedBy { it.dayKey }
    }

    private fun parseDayKeyFromFileName(name: String): String? {
        // Expected: app-yyyy-MM-dd.log  (also tolerate legacy app-yyyyMMdd-HHmmss.log → skip)
        val match = DAY_FILE_REGEX.matchEntire(name) ?: return null
        return match.groupValues[1]
    }

    private fun dayFileName(dayKey: String): String = "app-$dayKey.log"

    private fun dayKeyToReadableDate(dayKey: String): String {
        return runCatching {
            val date = DAY_KEY_FORMAT.parse(dayKey) ?: return dayKey
            READABLE_DATE_FORMAT.format(date)
        }.getOrDefault(dayKey)
    }

    private fun dateSectionBanner(readableDate: String): String =
        "========== $readableDate =========="

    private fun priorityToLetter(priority: Int): String = when (priority) {
        android.util.Log.VERBOSE -> "V"
        android.util.Log.DEBUG -> "D"
        android.util.Log.INFO -> "I"
        android.util.Log.WARN -> "W"
        android.util.Log.ERROR -> "E"
        android.util.Log.ASSERT -> "A"
        else -> "D"
    }

    private data class DayLogFile(
        val dayKey: String,
        val file: File,
    )

    data class LogStats(
        val fileCount: Int,
        val totalBytes: Long,
        val oldestReadableDate: String? = null,
        val newestReadableDate: String? = null,
    )

    companion object {
        const val LOGS_DIR_NAME = "logs"
        const val LOGS_CACHE_DIR_NAME = "logs_share"
        const val RETENTION_DAYS = 7
        private const val MAX_UPLOAD_BYTES = 5L * 1024L * 1024L
        private const val FLUSH_TIMEOUT_MS = 2_000L

        /** Four blank lines between the end of one day and the start of the next. */
        private const val DAY_SEPARATOR_BLANK_LINES = "\n\n\n\n"

        /** Terminal / IDE ANSI colors (red for errors). */
        private const val ANSI_RED = "\u001B[31m"
        private const val ANSI_RESET = "\u001B[0m"

        private val DAY_FILE_REGEX = Regex("""app-(\d{4}-\d{2}-\d{2})\.log""")

        private val DAY_KEY_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        private val READABLE_DATE_FORMAT = SimpleDateFormat("d-MMMM-yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getDefault()
        }
        private val FILE_STAMP_FORMAT = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        private val ISO_FORMAT = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
    }
}
