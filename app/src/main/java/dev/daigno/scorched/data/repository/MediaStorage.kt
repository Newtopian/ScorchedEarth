package dev.daigno.scorched.data.repository

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

/**
 * Copies picker-returned content:// Uris into app-private storage so the DB
 * only ever holds a stable local path (see docs/Architecture.md).
 */
class MediaStorage(private val context: Context) {

    private val mediaDir: File
        get() = File(context.filesDir, "media").apply { mkdirs() }

    fun importPhoto(source: Uri): String {
        val destination = File(mediaDir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(source)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        }
        return destination.toUri()
    }

    private fun File.toUri(): String = Uri.fromFile(this).toString()
}
