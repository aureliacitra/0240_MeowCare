package com.example.meowcare.ui.reservasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.HewanRequest
import com.example.meowcare.data.model.Layanan
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.data.model.PelangganRequest
import com.example.meowcare.data.model.Reservasi
import com.example.meowcare.data.model.ReservasiRequest
import com.example.meowcare.data.repository.HewanRepository
import com.example.meowcare.data.repository.LayananRepository
import com.example.meowcare.data.repository.PelangganRepository
import com.example.meowcare.data.repository.ReservasiRepository
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(FlowPreview::class)
class ReservasiViewModel(
    private val repository: ReservasiRepository,
    private val pelangganRepository: PelangganRepository,
    private val hewanRepository: HewanRepository,
    private val layananRepository: LayananRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _listState = MutableStateFlow<UiState<List<Reservasi>>>(UiState.Loading)
    val listState: StateFlow<UiState<List<Reservasi>>> = _listState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    // Dipakai untuk hapus dan bayar
    private val _actionState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val actionState: StateFlow<UiState<Unit>> = _actionState.asStateFlow()

    // Dipakai saat menambah pelanggan atau hewan langsung dari form reservasi
    private val _quickState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val quickState: StateFlow<UiState<Unit>> = _quickState.asStateFlow()

    private val _pelangganList = MutableStateFlow<List<Pelanggan>>(emptyList())
    val pelangganList: StateFlow<List<Pelanggan>> = _pelangganList.asStateFlow()

    private val _hewanList = MutableStateFlow<List<Hewan>>(emptyList())
    val hewanList: StateFlow<List<Hewan>> = _hewanList.asStateFlow()

    private val _layananList = MutableStateFlow<List<Layanan>>(emptyList())
    val layananList: StateFlow<List<Layanan>> = _layananList.asStateFlow()

    init {
        viewModelScope.launch {
            _query.debounce(Constants.SEARCH_DEBOUNCE_MS).collectLatest { load(it) }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun refresh() {
        viewModelScope.launch { load(_query.value) }
    }

    // Dipanggil saat form dibuka, supaya pilihan selalu data terbaru
    fun loadOptions() {
        viewModelScope.launch {
            pelangganRepository.getAll(null).onSuccess { _pelangganList.value = it }
            hewanRepository.getAll(null).onSuccess { _hewanList.value = it }
            layananRepository.getAll(null).onSuccess { _layananList.value = it }
        }
    }

    private suspend fun load(search: String) {
        if (_listState.value !is UiState.Success) {
            _listState.value = UiState.Loading
        }
        repository.getAll(search).fold(
            onSuccess = { _listState.value = UiState.Success(it) },
            onFailure = { _listState.value = it.toUiError() }
        )
    }

    fun addPelanggan(
        nama: String,
        noHp: String,
        alamat: String,
        onCreated: (Int) -> Unit
    ) {
        if (nama.isBlank() || noHp.isBlank() || alamat.isBlank()) {
            _quickState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        if (noHp.length !in Constants.NO_HP_MIN_LENGTH..Constants.NO_HP_MAX_LENGTH) {
            _quickState.value = UiState.Error(ErrorKind.INVALID_PHONE)
            return
        }
        viewModelScope.launch {
            _quickState.value = UiState.Loading
            pelangganRepository
                .create(PelangganRequest(nama.trim(), noHp.trim(), alamat.trim(), null))
                .fold(
                    onSuccess = { created ->
                        _pelangganList.value = _pelangganList.value + created
                        _quickState.value = UiState.Idle
                        onCreated(created.id)
                    },
                    onFailure = { _quickState.value = it.toUiError() }
                )
        }
    }

    fun addHewan(
        pelangganId: Int,
        nama: String,
        ras: String,
        umur: String,
        jenisKelamin: String,
        warna: String,
        onCreated: (Int) -> Unit
    ) {
        if (nama.isBlank() || ras.isBlank() || warna.isBlank() || umur.isBlank()) {
            _quickState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val umurInt = umur.toIntOrNull()
        if (umurInt == null || umurInt < 0) {
            _quickState.value = UiState.Error(ErrorKind.INVALID_AGE)
            return
        }
        viewModelScope.launch {
            _quickState.value = UiState.Loading
            hewanRepository
                .create(
                    HewanRequest(
                        pelangganId = pelangganId,
                        nama = nama.trim(),
                        ras = ras.trim(),
                        umur = umurInt,
                        jenisKelamin = jenisKelamin,
                        warna = warna.trim(),
                        kondisiKhusus = null,
                        foto = null
                    )
                )
                .fold(
                    onSuccess = { created ->
                        _hewanList.value = _hewanList.value + created
                        _quickState.value = UiState.Idle
                        onCreated(created.id)
                    },
                    onFailure = { _quickState.value = it.toUiError() }
                )
        }
    }

    fun save(
        id: Int?,
        pelangganId: Int?,
        hewanId: Int?,
        layananId: Int?,
        tglMasuk: String?,
        tglKeluar: String?,
        status: String,
        metode: String?
    ) {
        if (pelangganId == null || hewanId == null || layananId == null ||
            tglMasuk == null || tglKeluar == null || status.isBlank()
        ) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val keluarSebelumMasuk = runCatching {
            LocalDate.parse(tglKeluar).isBefore(LocalDate.parse(tglMasuk))
        }.getOrNull()
        if (keluarSebelumMasuk == null || keluarSebelumMasuk) {
            _saveState.value = UiState.Error(ErrorKind.INVALID_DATE_RANGE)
            return
        }
        val request = ReservasiRequest(
            pelangganId = pelangganId,
            hewanId = hewanId,
            layananId = layananId,
            tglMasuk = tglMasuk,
            tglKeluar = tglKeluar,
            status = status,
            // Reservasi yang dibatalkan tidak boleh punya metode pembayaran
            metodePembayaran = if (status == Constants.STATUS_DIBATALKAN) null else metode
        )
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            val result = if (id == null) {
                repository.create(request).map { }
            } else {
                repository.update(id, request).map { }
            }
            result.fold(
                onSuccess = {
                    _saveState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _saveState.value = it.toUiError() }
            )
        }
    }

    fun pay(item: Reservasi, metode: String) {
        val request = ReservasiRequest(
            pelangganId = item.pelangganId,
            hewanId = item.hewanId,
            layananId = item.layananId,
            tglMasuk = item.tglMasuk,
            tglKeluar = item.tglKeluar,
            status = item.status,
            metodePembayaran = metode
        )
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            repository.update(item.id, request).fold(
                onSuccess = {
                    _actionState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _actionState.value = it.toUiError() }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            repository.delete(id).fold(
                onSuccess = {
                    _actionState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _actionState.value = it.toUiError() }
            )
        }
    }

    fun resetSave() {
        _saveState.value = UiState.Idle
    }

    fun resetAction() {
        _actionState.value = UiState.Idle
    }

    fun resetQuick() {
        _quickState.value = UiState.Idle
    }
}