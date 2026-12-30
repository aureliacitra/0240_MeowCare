package com.example.meowcare.data.repository

import com.example.meowcare.data.local.CatatanReadResult
import com.example.meowcare.data.local.CatatanStorage
import com.example.meowcare.data.model.CatatanPerawatan
import com.example.meowcare.util.ApiException
import com.example.meowcare.util.ErrorKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

class CatatanRepository(private val storage: CatatanStorage) {

    private val mutex = Mutex()

    // Catatan satu hewan (hewanId diisi) atau semua hewan (hewanId null).
    // Terbaru di atas, dengan pencarian pada judul atau isi.
    suspend fun getByHewan(hewanId: Int?, search: String?): CatatanReadResult =
        withContext(Dispatchers.IO) {
            val result = storage.readAll()
            val keyword = search?.trim().orEmpty()
            val items = result.items
                .filter { hewanId == null || it.hewanId == hewanId }
                .filter {
                    keyword.isEmpty() ||
                            it.judul.contains(keyword, ignoreCase = true) ||
                            it.isi.contains(keyword, ignoreCase = true)
                }
                .sortedByDescending { it.tanggal }
            CatatanReadResult(items, result.unreadable)
        }

    suspend fun add(catatan: CatatanPerawatan): Result<Unit> =
        mutate { list -> list + catatan }

    suspend fun update(catatan: CatatanPerawatan): Result<Unit> =
        mutate { list -> list.map { if (it.id == catatan.id) catatan else it } }

    suspend fun delete(id: String): Result<Unit> =
        mutate { list -> list.filterNot { it.id == id } }

    // Dipakai saat hewan dihapus: seluruh catatan milik hewan itu ikut terhapus
    suspend fun deleteByHewan(hewanId: Int): Result<Unit> =
        mutate { list -> list.filterNot { it.hewanId == hewanId } }

    private suspend fun mutate(
        change: (List<CatatanPerawatan>) -> List<CatatanPerawatan>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                storage.writeAll(change(storage.readAll().items))
                Result.success(Unit)
            } catch (e: IOException) {
                Result.failure(ApiException(ErrorKind.STORAGE))
            }
        }
    }
}