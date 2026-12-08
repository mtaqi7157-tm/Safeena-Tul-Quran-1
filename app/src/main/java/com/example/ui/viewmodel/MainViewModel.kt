package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioController
import com.example.data.local.*
import com.example.data.preferences.CmsSettings
import com.example.data.preferences.ReaderSettings
import com.example.data.preferences.ReadingProgress
import com.example.data.repository.QuranSearchResults
import com.example.data.repository.SafeenatRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: SafeenatRepository,
    private val seeder: QuranDatabaseSeeder,
    private val audioController: QuranAudioController
) : ViewModel() {

    val seedState: StateFlow<SeedState> = seeder.seedState
    val audioState: StateFlow<AudioPlaybackState> = audioController.state

    val readerSettings: StateFlow<ReaderSettings> = repository.readerSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderSettings())

    val readingProgress: StateFlow<ReadingProgress> = repository.readingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingProgress())

    val cmsSettings: StateFlow<CmsSettings> = repository.cmsSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CmsSettings())

    val surahs: StateFlow<List<SurahEntity>> = repository.observeAllSurahs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val juzSummaries: StateFlow<List<JuzSummary>> = repository.observeJuzSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedDuas: StateFlow<List<DuaEntity>> = repository.observePublishedDuas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedHadiths: StateFlow<List<HadithEntity>> = repository.observePublishedHadiths()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = repository.observePublishedCalendarEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.observePublishedAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enabledReciters: StateFlow<List<AudioReciterEntity>> = repository.observeEnabledReciters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyAyah: StateFlow<AyahWithSurah?> = combine(seedState, cmsSettings) { seed, cms ->
        if (seed is SeedState.Ready) {
            repository.getAyahWithSurah(cms.dailyAyahSurahId, cms.dailyAyahNumber)
                ?: repository.getAyahWithSurah(1, 1)
        } else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyHadith: StateFlow<HadithEntity?> = combine(publishedHadiths, cmsSettings) { list, cms ->
        list.firstOrNull { it.id == cms.dailyHadithId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyDua: StateFlow<DuaEntity?> = combine(publishedDuas, cmsSettings) { list, cms ->
        list.firstOrNull { it.id == cms.dailyDuaId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow(QuranSearchResults())
    val searchResults: StateFlow<QuranSearchResults> = _searchResults.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = QuranSearchResults()
                _isSearching.value = false
            } else {
                _isSearching.value = true
                _searchResults.value = repository.searchQuran(query)
                _isSearching.value = false
            }
        }
    }

    // Reader helpers
    fun observeSurah(surahId: Int): Flow<SurahEntity?> = repository.observeSurah(surahId)
    fun observeAyahs(surahId: Int): Flow<List<AyahEntity>> = repository.observeAyahsForSurah(surahId)

    fun saveLastRead(surah: SurahEntity, ayah: AyahEntity) {
        viewModelScope.launch {
            repository.saveLastReadPosition(surah, ayah)
        }
    }

    fun toggleBookmark(surah: SurahEntity, ayah: AyahEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(surah, ayah)
        }
    }

    fun removeBookmark(surahId: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.removeBookmark(surahId, ayahNumber)
        }
    }

    fun toggleDuaBookmark(dua: DuaEntity) {
        viewModelScope.launch {
            repository.toggleDuaBookmark(dua)
        }
    }

    fun updateArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.updateArabicFontSize(sizeSp) }
    }

    fun updateUrduFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.updateUrduFontSize(sizeSp) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setShowEnglish(enabled: Boolean) {
        viewModelScope.launch { repository.setShowEnglish(enabled) }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch { repository.setSelectedReciter(reciterId) }
    }

    // Audio controls
    fun playAyah(surah: SurahEntity, ayahs: List<AyahEntity>, ayahNumber: Int) {
        val reciters = enabledReciters.value
        val active = reciters.firstOrNull { it.id == readerSettings.value.selectedReciterId }
            ?: reciters.firstOrNull()
        if (active == null) {
            audioController.playExternalUrl(
                title = surah.englishName,
                subtitle = "Ayah $ayahNumber",
                url = null
            )
            return
        }
        audioController.playAyah(surah, ayahs, ayahNumber, active)
    }

    fun playFullSurah(surah: SurahEntity) {
        val reciters = enabledReciters.value
        val active = reciters.firstOrNull { it.id == readerSettings.value.selectedReciterId }
            ?: reciters.firstOrNull()
        if (active == null) {
            audioController.playExternalUrl(
                title = surah.englishName,
                subtitle = "Full Surah",
                url = null
            )
            return
        }
        audioController.playFullSurah(surah, active)
    }

    fun playDuaAudio(dua: DuaEntity) {
        audioController.playExternalUrl(
            title = dua.titleEn,
            subtitle = dua.reference,
            url = dua.audioUrl
        )
    }

    fun togglePlayPause() = audioController.togglePlayPause()
    fun nextAyahAudio() = audioController.nextAyah()
    fun previousAyahAudio() = audioController.previousAyah()
    fun seekAudio(ms: Int) = audioController.seekTo(ms)
    fun setAudioVolume(v: Float) {
        audioController.setVolume(v)
        viewModelScope.launch { repository.setAudioVolume(v) }
    }
    fun setPlaybackSpeed(speed: Float) {
        audioController.setPlaybackSpeed(speed)
        viewModelScope.launch { repository.setPlaybackSpeed(speed) }
    }
    fun cycleRepeatMode() = audioController.cycleRepeatMode()
    fun dismissAudioPlayer() = audioController.dismissPlayer()

    class Factory(
        private val repository: SafeenatRepository,
        private val seeder: QuranDatabaseSeeder,
        private val audioController: QuranAudioController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, seeder, audioController) as T
        }
    }
}
