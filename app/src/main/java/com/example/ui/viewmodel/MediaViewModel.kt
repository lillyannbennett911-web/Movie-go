package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiTranslationService
import com.example.data.local.DownloadDatabase
import com.example.data.model.CaptionLine
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MediaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DownloadDatabase.getDatabase(application)
    private val repository = MediaRepository(database.downloadDao())

    // --- State: Catalog and Downloads ---
    val preloadedCatalog: List<MediaItem> = repository.preloadedCatalog

    val localDownloads: StateFlow<List<MediaItem>> = repository.allDownloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Simulates an offline switch inside the app to showcase offline behaviors clearly
    private val _isOfflineSimulated = MutableStateFlow(false)
    val isOfflineSimulated: StateFlow<Boolean> = _isOfflineSimulated.asStateFlow()

    // --- State: Dynamic Catalog ---
    private val _dynamicCatalog = MutableStateFlow<List<MediaItem>>(repository.preloadedCatalog)
    val dynamicCatalog: StateFlow<List<MediaItem>> = _dynamicCatalog.asStateFlow()

    fun addDynamicItem(item: MediaItem) {
        if (_dynamicCatalog.value.none { it.id == item.id }) {
            _dynamicCatalog.value = listOf(item) + _dynamicCatalog.value
        }
    }

    // --- State: Online Movie Request / YouTube Search ---
    sealed class OnlineSearchState {
        object Idle : OnlineSearchState()
        object Searching : OnlineSearchState()
        data class Success(val mediaItem: MediaItem) : OnlineSearchState()
        data class Error(val message: String) : OnlineSearchState()
    }

    private val _onlineSearchState = MutableStateFlow<OnlineSearchState>(OnlineSearchState.Idle)
    val onlineSearchState: StateFlow<OnlineSearchState> = _onlineSearchState.asStateFlow()

    fun searchAndRequestFreeMovie(query: String) {
        if (query.isBlank()) return
        _onlineSearchState.value = OnlineSearchState.Searching
        viewModelScope.launch {
            try {
                val item = GeminiTranslationService.searchFreeMovieOnYoutube(query)
                _onlineSearchState.value = OnlineSearchState.Success(item)
            } catch (e: Exception) {
                _onlineSearchState.value = OnlineSearchState.Error(e.message ?: "Failed to locate free stream")
            }
        }
    }

    fun clearOnlineSearch() {
        _onlineSearchState.value = OnlineSearchState.Idle
    }

    // --- State: Live Player ---
    private val _activePlayerItem = MutableStateFlow<MediaItem?>(null)
    val activePlayerItem: StateFlow<MediaItem?> = _activePlayerItem.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgressMs = MutableStateFlow(0L)
    val playbackProgressMs: StateFlow<Long> = _playbackProgressMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    // --- State: Active Caption Translations ---
    private val _areCaptionsEnabled = MutableStateFlow(true)
    val areCaptionsEnabled: StateFlow<Boolean> = _areCaptionsEnabled.asStateFlow()

    private val _isAiTranslationActive = MutableStateFlow(true)
    val isAiTranslationActive: StateFlow<Boolean> = _isAiTranslationActive.asStateFlow()

    private val _targetLanguage = MutableStateFlow("English")
    val targetLanguage: StateFlow<String> = _targetLanguage.asStateFlow()

    // Caches translations: Key is "text_sourceLang_targetLang", Value is Translated String
    private val translationCache = mutableMapOf<String, String>()

    private val _translatingState = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val translatingState = _translatingState.asStateFlow()

    private val _currentActiveCaption = MutableStateFlow("")
    val currentActiveCaption: StateFlow<String> = _currentActiveCaption.asStateFlow()

    // --- State: Download Progress map (ID -> Percent, 0-100) ---
    val downloadingProgress = mutableStateMapOf<String, Int>()

    private val downloadJobs = mutableMapOf<String, Job>()
    private var playbackTickerJob: Job? = null

    init {
        // Observe playing item state changes to control tick
        viewModelScope.launch {
            activePlayerItem.collect { item ->
                if (item != null) {
                    resetPlayback()
                    startPlaybackTicker()
                } else {
                    stopPlaybackTicker()
                }
            }
        }
    }

    // --- Actions: Connectivity ---
    fun setOfflineMode(enabled: Boolean) {
        _isOfflineSimulated.value = enabled
        if (enabled && _activePlayerItem.value != null) {
            // If playing an item that isn't downloaded, stop playing it when going offline
            val currentId = _activePlayerItem.value?.id ?: ""
            viewModelScope.launch {
                val downloadedIds = localDownloads.value.map { it.id }
                if (currentId !in downloadedIds) {
                    _activePlayerItem.value = null
                }
            }
        }
    }

    // --- Actions: Download Manager ---
    fun downloadItem(item: MediaItem) {
        if (downloadingProgress.containsKey(item.id)) return // Already downloading

        val job = viewModelScope.launch {
            repository.startSimulatedDownload(item).collect { progress ->
                downloadingProgress[item.id] = progress
            }
            downloadingProgress.remove(item.id)
            downloadJobs.remove(item.id)
        }
        downloadJobs[item.id] = job
    }

    fun removeDownloadedItem(item: MediaItem) {
        viewModelScope.launch {
            repository.removeDownload(item.id)
        }
    }

    // --- Actions: Player Controls ---
    fun selectPlayerItem(item: MediaItem?) {
        _activePlayerItem.value = item
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
        if (_isPlaying.value) {
            startPlaybackTicker()
        } else {
            stopPlaybackTicker()
        }
    }

    fun seekTo(progressMs: Long) {
        _playbackProgressMs.value = progressMs
        updateCurrentCaption(progressMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    private fun resetPlayback() {
        _playbackProgressMs.value = 0L
        _isPlaying.value = true
        _currentActiveCaption.value = ""
    }

    private fun startPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = viewModelScope.launch {
            while (_isPlaying.value) {
                delay(100)
                val currentMs = _playbackProgressMs.value
                val increment = (100 * _playbackSpeed.value).toLong()
                
                val item = _activePlayerItem.value
                if (item != null) {
                    if (item.isLive) {
                        // Live stream keeps advancing continuously without end
                        _playbackProgressMs.value = currentMs + increment
                        updateCurrentCaption(currentMs + increment)
                    } else {
                        // Standard movie/show loops or pauses when reaching simulated duration
                        val maxDurationMs = parseDurationToMs(item.duration)
                        if (currentMs + increment >= maxDurationMs) {
                            _playbackProgressMs.value = 0L // Loop
                        } else {
                            _playbackProgressMs.value = currentMs + increment
                        }
                        updateCurrentCaption(_playbackProgressMs.value)
                    }
                }
            }
        }
    }

    private fun stopPlaybackTicker() {
        playbackTickerJob?.cancel()
        playbackTickerJob = null
    }

    private fun parseDurationToMs(duration: String): Long {
        return when {
            duration.contains("h") && duration.contains("m") -> {
                val h = duration.substringBefore("h").trim().toLongOrNull() ?: 0L
                val m = duration.substringAfter("h").substringBefore("m").trim().toLongOrNull() ?: 0L
                (h * 3600 + m * 60) * 1000L
            }
            duration.contains("m") -> {
                val m = duration.substringBefore("m").trim().toLongOrNull() ?: 0L
                m * 60 * 1000L
            }
            else -> 60000L // Default mock 1 minute
        }
    }

    // --- Actions: Captioning & Translations ---
    fun toggleCaptions() {
        _areCaptionsEnabled.value = !_areCaptionsEnabled.value
    }

    fun toggleAiTranslation() {
        _isAiTranslationActive.value = !_isAiTranslationActive.value
        // Retrigger caption update
        updateCurrentCaption(_playbackProgressMs.value)
    }

    fun selectTargetLanguage(language: String) {
        _targetLanguage.value = language
        // Retrigger caption update
        updateCurrentCaption(_playbackProgressMs.value)
    }

    private fun updateCurrentCaption(currentMs: Long) {
        val item = _activePlayerItem.value ?: return
        if (!_areCaptionsEnabled.value) {
            _currentActiveCaption.value = ""
            return
        }

        // Map absolute timeline for Live Streams since they advance endlessly
        val timelineMs = if (item.isLive) {
            currentMs % 15000L // Loop mock captions every 15 seconds
        } else {
            currentMs
        }

        val originalCaption = item.originalCaptions.firstOrNull {
            timelineMs >= it.startMs && timelineMs <= it.endMs
        }

        if (originalCaption == null) {
            _currentActiveCaption.value = ""
            return
        }

        // If AI translation is NOT active or target is same as source language
        if (!_isAiTranslationActive.value || item.language.lowercase() == _targetLanguage.value.lowercase()) {
            _currentActiveCaption.value = originalCaption.text
            return
        }

        // Load from translation cache or call service
        val cacheKey = "${originalCaption.text}_${item.languageCode}_${_targetLanguage.value}"
        val cachedTranslation = translationCache[cacheKey]

        if (cachedTranslation != null) {
            _currentActiveCaption.value = cachedTranslation
        } else {
            // Call API asynchronously and update
            _currentActiveCaption.value = "${originalCaption.text} (Translating...)"
            translateCaptionAsync(originalCaption.text, item.language, _targetLanguage.value, cacheKey)
        }
    }

    private fun translateCaptionAsync(text: String, sourceLang: String, targetLang: String, cacheKey: String) {
        if (_translatingState.value[cacheKey] == true) return // Already active request

        _translatingState.value = _translatingState.value + (cacheKey to true)

        viewModelScope.launch {
            try {
                val translation = GeminiTranslationService.translateCaptions(text, sourceLang, targetLang)
                translationCache[cacheKey] = translation
                _translatingState.value = _translatingState.value - cacheKey
                
                // Re-evaluate current caption with the newly cached translation
                updateCurrentCaption(_playbackProgressMs.value)
            } catch (e: Exception) {
                _translatingState.value = _translatingState.value - cacheKey
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlaybackTicker()
        downloadJobs.values.forEach { it.cancel() }
    }
}
