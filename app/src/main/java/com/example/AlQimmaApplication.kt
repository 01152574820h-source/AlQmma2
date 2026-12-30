package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import java.io.PrintWriter
import java.io.StringWriter

class AlQimmaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        installCrashRecorder()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "FirebaseApp initialization skipped/failed", t)
            saveStartupError(this, t)
        }
    }

    private fun installCrashRecorder() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                saveCrashReport(this, thread.name, throwable)
            } catch (_: Throwable) {
                // Never throw inside crash recorder
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        private const val TAG = "AlQimmaApp"
        private const val PREFS_NAME = "alqimma_diagnostics"
        private const val KEY_LAST_CRASH = "last_crash_report"
        private const val KEY_STARTUP_ERROR = "startup_error"

        @android.annotation.SuppressLint("ApplySharedPref")
        fun saveCrashReport(context: Context, threadName: String, throwable: Throwable) {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            val report = "[$threadName] ${throwable.javaClass.simpleName}: ${throwable.message}\n" +
                sw.toString().lineSequence().take(18).joinToString("\n")
            // Synchronous commit required because the process is terminating on an uncaught exception.
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_CRASH, report)
                .commit()
        }

        fun consumeLastCrash(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val report = prefs.getString(KEY_LAST_CRASH, null)
            if (!report.isNullOrBlank()) {
                prefs.edit().remove(KEY_LAST_CRASH).apply()
            }
            return report?.takeIf { it.isNotBlank() }
        }

        fun saveStartupError(context: Context, throwable: Throwable) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STARTUP_ERROR, "${throwable.javaClass.simpleName}: ${throwable.message}")
                .apply()
        }

        fun getStartupError(context: Context): String? =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_STARTUP_ERROR, null)
    }
}
