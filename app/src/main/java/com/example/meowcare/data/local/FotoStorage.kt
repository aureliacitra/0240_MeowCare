package com.example.meowcare.data.local

import android.content.Context
import android.net.Uri
import com.example.meowcare.util.Constants
import java.io.File
import java.io.IOException
import java.util.UUID

class FotoStorage(private val context: Context) {

    fun save(uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, Constants.FOTO_DIR).apply { mkdirs() }
            val target = File(dir, "${UUID.randomUUID()}.${Constants.FOTO_EXTENSION}")
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { source ->
                target.outputStream().use { output -> source.copyTo(output) }
            }
            target.absolutePath
        } catch (e: IOException) {
            null
        }
    }

    fun delete(path: String?) {
        if (path != null) File(path).delete()
    }
}