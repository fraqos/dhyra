package com.dhyra.browser

import android.app.ActivityManager
import android.app.Application
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.util.Log

/**
 * Reads Android's system-reported reason for the previous app-process exit.
 * This is diagnostic only: it does not install a global crash handler or alter process policy.
 * No browsing URLs, page text, cookies, credentials or user input are read or logged.
 */
class DhyraBrowserApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread({ reportPreviousProcessExits() }, "DhyraExitDiagnostics").apply {
            isDaemon = true
            start()
        }
    }

    private fun reportPreviousProcessExits() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Log.i(TAG, "process_exit_history=unsupported_api")
            return
        }

        val manager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return
        try {
            val preferences = getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            val lastReportedTimestamp = preferences.getLong(KEY_LAST_REPORTED_EXIT, 0L)
            val exits = manager.getHistoricalProcessExitReasons(packageName, 0, MAX_EXIT_RECORDS)
                .asSequence()
                .filter { it.timestamp > lastReportedTimestamp }
                .sortedBy { it.timestamp }
                .toList()

            if (exits.isEmpty()) {
                Log.i(TAG, "process_exit_history=no_new_records")
                return
            }

            val lowMemoryKillReportingSupported = ActivityManager.isLowMemoryKillReportSupported()
            exits.forEach { info ->
                // getDescription() and trace streams are deliberately omitted because they may
                // contain arbitrary system/provider text. Log only structured diagnostic fields.
                Log.w(
                    TAG,
                    "previous_process_exit process=${info.processName} pid=${info.pid} " +
                        "reason=${reasonName(info.reason)} reasonCode=${info.reason} " +
                        "status=${info.status} importance=${info.importance} " +
                        "rssKb=${info.rss} lowMemoryKillReportingSupported=$lowMemoryKillReportingSupported " +
                        "timestamp=${info.timestamp}"
                )
            }
            preferences.edit()
                .putLong(KEY_LAST_REPORTED_EXIT, exits.maxOf { it.timestamp })
                .apply()
        } catch (error: RuntimeException) {
            Log.w(TAG, "Unable to read Android process-exit history", error)
        }
    }

    private fun reasonName(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_UNKNOWN -> "UNKNOWN"
        ApplicationExitInfo.REASON_EXIT_SELF -> "EXIT_SELF"
        ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
        ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
        ApplicationExitInfo.REASON_CRASH -> "JAVA_CRASH"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "NATIVE_CRASH"
        ApplicationExitInfo.REASON_ANR -> "ANR"
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INITIALIZATION_FAILURE"
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "PERMISSION_CHANGE"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
        ApplicationExitInfo.REASON_USER_STOPPED -> "USER_STOPPED"
        ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED"
        ApplicationExitInfo.REASON_FREEZER -> "FREEZER"
        ApplicationExitInfo.REASON_PACKAGE_STATE_CHANGE -> "PACKAGE_STATE_CHANGE"
        ApplicationExitInfo.REASON_PACKAGE_UPDATED -> "PACKAGE_UPDATED"
        ApplicationExitInfo.REASON_OTHER -> "OTHER"
        else -> "UNRECOGNIZED_$reason"
    }

    private companion object {
        const val TAG = "DhyraExitInfo"
        const val PREFERENCES = "dhyra_crash_diagnostics"
        const val KEY_LAST_REPORTED_EXIT = "last_reported_exit_timestamp"
        const val MAX_EXIT_RECORDS = 8
    }
}
