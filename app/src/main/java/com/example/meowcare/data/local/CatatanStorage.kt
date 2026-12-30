package com.example.meowcare.data.local

import android.content.Context
import com.example.meowcare.data.model.CatatanPerawatan
import com.example.meowcare.util.Constants
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class CatatanReadResult(
    val items: List<CatatanPerawatan>,
    val unreadable: Boolean
)

class CatatanStorage(context: Context) {

    private val gson = Gson()
    private val file = File(context.filesDir, Constants.CATATAN_FILE_NAME)
    private val tempFile = File(context.filesDir, Constants.CATATAN_FILE_NAME + Constants.TEMP_SUFFIX)
    private val listType = object : TypeToken<List<CatatanPerawatan>>() {}.type

    fun readAll(): CatatanReadResult {
        if (!file.exists()) return CatatanReadResult(emptyList(), false)
        return try {
            val parsed: List<CatatanPerawatan>? = gson.fromJson(file.readText(), listType)
            CatatanReadResult(parsed.orEmpty(), false)
        } catch (e: IOException) {
            CatatanReadResult(emptyList(), true)
        } catch (e: JsonParseException) {
            CatatanReadResult(emptyList(), true)
        }
    }

    @Throws(IOException::class)
    fun writeAll(items: List<CatatanPerawatan>) {
        tempFile.writeText(gson.toJson(items))
        try {
            Files.move(
                tempFile.toPath(),
                file.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (e: AtomicMoveNotSupportedException) {
            Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}