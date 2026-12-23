package com.example.data

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val MAX_INLINE_PDF_BYTES = 18 * 1024 * 1024 // 18 MB safe limit under Gemini 20 MB inline ceiling

data class PdfDocumentPayload(
    val fileName: String,
    val sizeBytes: Long,
    val pageCount: Int,
    val bytes: ByteArray
)

data class PdfExtractedChapter(
    val number: Int,
    val title: String,
    val topics: List<String>
)

data class UploadedPdfIndex(
    val fileName: String,
    val pageCount: Int,
    val detectedBookTitle: String,
    val detectedSubject: Subject,
    val detectedClassLevel: Int,
    val summary: String,
    val chapters: List<PdfExtractedChapter>,
    val bytes: ByteArray
)

object PdfUploadHelper {

    suspend fun readPdfFromUri(context: Context, uri: Uri): Result<PdfDocumentPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                var fileName = "NCERT_Textbook.pdf"
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) {
                            fileName = cursor.getString(nameIdx) ?: fileName
                        }
                    }
                }

                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Could not read the selected PDF file.")

                if (bytes.isEmpty()) {
                    error("The selected PDF file is empty.")
                }
                if (bytes.size > MAX_INLINE_PDF_BYTES) {
                    val mb = bytes.size / (1024f * 1024f)
                    error("This PDF is %.1f MB. Please upload a chapter PDF under 18 MB.".format(mb))
                }

                val pageCount = resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    PdfRenderer(pfd).use { renderer -> renderer.pageCount }
                } ?: 0

                PdfDocumentPayload(
                    fileName = fileName,
                    sizeBytes = bytes.size.toLong(),
                    pageCount = pageCount,
                    bytes = bytes
                )
            }
        }
}
