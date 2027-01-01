package com.ik.keyboard

import android.app.Application
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val trace = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                File(filesDir, "ik-last-crash.txt").writeText(
                    "ik. crash report\nTime: $timestamp\nThread: ${thread.name}\n\n$trace"
                )
            } catch (_: Throwable) { }
            previous?.uncaughtException(thread, error)
        }
    }
}
