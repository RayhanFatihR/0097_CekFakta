package com.example.a0097_cekfakta.data.local

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileStorageHelper(private val context: Context) {

    private val reportsDir: File
        get() = File(context.filesDir, "reports").apply {
            if (!exists()) mkdirs()
        }

    fun saveReport(title: String, status: String, summary: String): Result<File> {
        return runCatching {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val safeTitle = title.lowercase(Locale.getDefault())
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .take(30)
                .ifEmpty { "laporan" }

            val file = File(reportsDir, "${safeTitle}_$timestamp.txt")
            val content = buildString {
                appendLine("=== LAPORAN VERIFIKASI CEKFAKTA ===")
                appendLine("Judul   : $title")
                appendLine("Status  : $status")
                appendLine("Tanggal : $timestamp")
                appendLine("------------------------------------")
                appendLine(summary)
            }
            file.writeText(content, Charsets.UTF_8)
            file
        }
    }

    fun listReports(): List<File> {
        return reportsDir.listFiles()
            ?.filter { it.isFile && it.extension == "txt" }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun readReport(file: File): String = file.readText(Charsets.UTF_8)

    fun deleteReport(file: File): Boolean = file.delete()
}