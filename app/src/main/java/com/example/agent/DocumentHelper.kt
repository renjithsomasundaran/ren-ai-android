package com.example.agent

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class LoadedDocument(
    val fileName: String,
    val mimeType: String,
    val extractedText: String,
    val note: String
)

object DocumentHelper {

    private const val MAX_DOCX_XML_BYTES = 2 * 1024 * 1024 // 2 MB zip-bomb safety cap
    private const val MAX_PDF_SCAN_BYTES = 200_000

    fun loadDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: "Selected document"
        } catch (_: Exception) {
            "Selected document"
        }
    }

    private fun loadFileSizeBytes(context: Context, uri: Uri): Long {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) c.getLong(0) else -1L
            } ?: -1L
        } catch (_: Exception) {
            -1L
        }
    }

    fun readDocument(context: Context, uri: Uri): LoadedDocument {
        val name = loadDisplayName(context, uri)
        val mime = context.contentResolver.getType(uri).orEmpty()
        val lower = name.lowercase()

        return try {
            when {
                lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".csv") || mime.startsWith("text/") -> {
                    val text = context.contentResolver.openInputStream(uri)?.use { input ->
                        BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                            val buf = CharArray(12_000)
                            val n = reader.read(buf)
                            if (n > 0) String(buf, 0, n) else ""
                        }
                    }.orEmpty()
                    LoadedDocument(name, mime, text, "Extracted ${text.length} characters")
                }

                lower.endsWith(".docx") || mime.contains("wordprocessingml") -> {
                    val text = extractDocxText(context, uri).take(12_000)
                    if (text.isNotBlank()) {
                        LoadedDocument(name, mime, text, "Extracted DOCX text (${text.length} chars)")
                    } else {
                        LoadedDocument(name, mime, "", "Could not extract text from DOCX. Please verify it is a valid Word file.")
                    }
                }

                lower.endsWith(".pdf") || mime == "application/pdf" -> {
                    val sizeBytes = loadFileSizeBytes(context, uri)
                    val sizeLabel = if (sizeBytes > 0) "~${(sizeBytes / 1024).coerceAtLeast(1)}KB" else "unknown size"
                    val previewText = extractSimplePdfText(context, uri).take(8_000)
                    val note = if (previewText.length > 80) {
                        "PDF loaded ($sizeLabel). Extracted readable text preview."
                    } else {
                        "PDF attached ($sizeLabel). Compressed/scanned PDFs work best as DOCX/TXT or a clear screenshot for Gemini Vision."
                    }
                    LoadedDocument(name, mime, previewText, note)
                }

                else -> {
                    LoadedDocument(name, mime, "", "Unsupported format ($mime). Please select TXT, DOCX, PDF, or an image.")
                }
            }
        } catch (e: Exception) {
            LoadedDocument(name, mime, "", "Read error: ${e.localizedMessage ?: "unknown"}")
        }
    }

    internal fun decodeXmlEntities(input: String): String = input
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&#160;", " ")

    private fun extractDocxText(context: Context, uri: Uri): String {
        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        // Read with bounded buffer to prevent zip-bomb OOM crashes
                        val out = ByteArrayOutputStream()
                        val buf = ByteArray(8192)
                        var total = 0
                        while (total < MAX_DOCX_XML_BYTES) {
                            val read = zip.read(buf, 0, minOf(buf.size, MAX_DOCX_XML_BYTES - total))
                            if (read <= 0) break
                            out.write(buf, 0, read)
                            total += read
                        }
                        val xml = out.toString(Charsets.UTF_8.name())
                        val stripped = xml
                            .replace(Regex("</w:p>"), "\n")
                            .replace(Regex("<[^>]+>"), " ")
                        return decodeXmlEntities(stripped)
                            .replace(Regex("[ \\t]+"), " ")
                            .replace(Regex("\\n{3,}"), "\n\n")
                            .trim()
                    }
                    entry = zip.nextEntry
                }
            }
        }
        return ""
    }

    private fun extractSimplePdfText(context: Context, uri: Uri): String {
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (total < MAX_PDF_SCAN_BYTES) {
                    val read = input.read(buf, 0, minOf(buf.size, MAX_PDF_SCAN_BYTES - total))
                    if (read <= 0) break
                    out.write(buf, 0, read)
                    total += read
                }
                out.toByteArray()
            } ?: return ""
            val raw = String(bytes, Charsets.ISO_8859_1)
            Regex("\\(([\\x20-\\x7E]{3,})\\)").findAll(raw)
                .map { it.groupValues[1].trim() }
                .filter { it.any(Char::isLetter) }
                .take(300)
                .joinToString(" ")
                .replace(Regex("\\s{2,}"), " ")
                .trim()
        } catch (_: Exception) {
            ""
        }
    }

    fun loadScaledBitmap(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565 // Halves RAM usage for Gemini Vision uploads
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (_: Exception) {
            null
        }
    }
}
