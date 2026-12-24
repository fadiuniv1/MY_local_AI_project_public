package com.example.mylocalai

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Minimal crash recorder: saves the uncaught exception to filesDir/crashes/
 * (no network, capped at 10 files) and mirrors it to logcat under [TAG] so the
 * enhancement loop can pick it up from a connected device.
 */
object CrashLogger {
    const val TAG = "MyLocalAI-Crash"
    private const val MAX_FILES = 10

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                record(appContext, thread, throwable)
            } catch (_: Exception) {
                // never let the crash logger change crash behavior
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    private fun record(context: Context, thread: Thread, throwable: Throwable) {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val dir = File(context.filesDir, "crashes").apply { mkdirs() }
        val file = File(dir, "crash-$stamp.txt")
        val text = buildString {
            appendLine("time: ${Date()}")
            appendLine("thread: ${thread.name}")
            appendLine("app: ${context.packageName}")
            try {
                val info = context.packageManager.getPackageInfo(context.packageName, 0)
                val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
                appendLine("version: ${info.versionName} ($code)")
            } catch (_: Exception) {
            }
            appendLine("device: ${Build.MANUFACTURER} ${Build.MODEL} / Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("exception: ${throwable.javaClass.name}: ${throwable.message}")
            appendLine(Log.getStackTraceString(throwable))
        }
        file.writeText(text)
        Log.e(TAG, text)
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(MAX_FILES)?.forEach { it.delete() }
    }
}
