package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.PowerManager
import com.example.data.local.AudioReciterEntity
import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RepeatMode {
    NONE,
    REPEAT_AYAH,
    REPEAT_SURAH
}

enum class AudioMode {
    AYAH_BY_AYAH,
    FULL_SURAH,
    CUSTOM_URL
}

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val currentSurahId: Int = 1,
    val currentAyahNumber: Int = 1,
    val currentGlobalNumber: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val volume: Float = 1.0f,
    val speed: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val audioMode: AudioMode = AudioMode.AYAH_BY_AYAH,
    val activeReciterId: String = "ar.alafasy",
    val activeReciterName: String = "Mishary Rashid Alafasy",
    val isVisible: Boolean = false
)

class QuranAudioController(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private var playlistSurah: SurahEntity? = null
    private var playlistAyahs: List<AyahEntity> = emptyList()
    private var currentIndex: Int = 0
    private var currentReciter: AudioReciterEntity? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playAyah(
        surah: SurahEntity,
        ayahs: List<AyahEntity>,
        startAyahNumber: Int,
        reciter: AudioReciterEntity
    ) {
        if (reciter.ayahBaseUrl.isBlank()) {
            _state.update {
                it.copy(
                    isVisible = true,
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = "Audio source unavailable for ${reciter.nameEn}."
                )
            }
            return
        }
        val idx = ayahs.indexOfFirst { it.numberInSurah == startAyahNumber }.coerceAtLeast(0)
        playlistSurah = surah
        playlistAyahs = ayahs
        currentIndex = idx
        currentReciter = reciter

        val ayah = ayahs.getOrNull(idx) ?: return
        val url = "${reciter.ayahBaseUrl.trimEnd('/')}/${ayah.globalNumber}.mp3"

        _state.update {
            it.copy(
                isVisible = true,
                audioMode = AudioMode.AYAH_BY_AYAH,
                currentSurahId = surah.id,
                currentAyahNumber = ayah.numberInSurah,
                currentGlobalNumber = ayah.globalNumber,
                totalAyahsInSurah = surah.ayahCount,
                currentTitle = "${surah.englishName} (${surah.nameUr})",
                currentSubtitle = "Ayah ${ayah.numberInSurah} of ${surah.ayahCount} • ${reciter.nameEn}",
                activeReciterId = reciter.id,
                activeReciterName = reciter.nameEn,
                errorMessage = null
            )
        }
        startMediaUrl(url)
    }

    fun playFullSurah(surah: SurahEntity, reciter: AudioReciterEntity) {
        if (reciter.surahBaseUrl.isBlank()) {
            _state.update {
                it.copy(
                    isVisible = true,
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = "Surah-wise audio source unavailable for ${reciter.nameEn}."
                )
            }
            return
        }
        playlistSurah = surah
        playlistAyahs = emptyList()
        currentReciter = reciter
        val url = "${reciter.surahBaseUrl.trimEnd('/')}/${surah.id}.mp3"

        _state.update {
            it.copy(
                isVisible = true,
                audioMode = AudioMode.FULL_SURAH,
                currentSurahId = surah.id,
                currentAyahNumber = 1,
                totalAyahsInSurah = surah.ayahCount,
                currentTitle = "Full Surah: ${surah.englishName}",
                currentSubtitle = "${surah.nameUr} • ${reciter.nameEn}",
                activeReciterId = reciter.id,
                activeReciterName = reciter.nameEn,
                errorMessage = null
            )
        }
        startMediaUrl(url)
    }

    fun playExternalUrl(title: String, subtitle: String, url: String?) {
        if (url.isNullOrBlank()) {
            _state.update {
                it.copy(
                    isVisible = true,
                    isLoading = false,
                    isPlaying = false,
                    currentTitle = title,
                    currentSubtitle = subtitle,
                    errorMessage = "Audio recitation is currently unavailable for this item."
                )
            }
            return
        }
        _state.update {
            it.copy(
                isVisible = true,
                audioMode = AudioMode.CUSTOM_URL,
                currentTitle = title,
                currentSubtitle = subtitle,
                errorMessage = null
            )
        }
        startMediaUrl(url)
    }

    private fun startMediaUrl(url: String) {
        releasePlayer()
        _state.update { it.copy(isLoading = true, isPlaying = false, errorMessage = null, positionMs = 0, durationMs = 0) }

        val mp = MediaPlayer()
        mediaPlayer = mp
        try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setWakeMode(context.applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            mp.setDataSource(url)
            mp.setOnPreparedListener { prepared ->
                val vol = _state.value.volume
                prepared.setVolume(vol, vol)
                applySpeed(prepared, _state.value.speed)
                prepared.start()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = true,
                        durationMs = prepared.duration.coerceAtLeast(0),
                        errorMessage = null
                    )
                }
                QuranAudioService.updateForeground(
                    context,
                    _state.value.currentTitle,
                    _state.value.currentSubtitle
                )
                startProgressLoop()
            }
            mp.setOnCompletionListener {
                handleTrackCompletion()
            }
            mp.setOnErrorListener { _, what, extra ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorMessage = "Unable to stream audio (code $what/$extra). Please check your connection or choose another reciter."
                    )
                }
                QuranAudioService.stopForeground(context)
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isLoading = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Audio source could not be loaded."
                )
            }
        }
    }

    private fun handleTrackCompletion() {
        val current = _state.value
        when (current.audioMode) {
            AudioMode.AYAH_BY_AYAH -> {
                when (current.repeatMode) {
                    RepeatMode.REPEAT_AYAH -> {
                        val surah = playlistSurah
                        val reciter = currentReciter
                        val ayah = playlistAyahs.getOrNull(currentIndex)
                        if (surah != null && reciter != null && ayah != null) {
                            playAyah(surah, playlistAyahs, ayah.numberInSurah, reciter)
                        }
                    }
                    RepeatMode.REPEAT_SURAH -> {
                        if (currentIndex + 1 < playlistAyahs.size) {
                            nextAyah()
                        } else {
                            val surah = playlistSurah
                            val reciter = currentReciter
                            val first = playlistAyahs.firstOrNull()
                            if (surah != null && reciter != null && first != null) {
                                playAyah(surah, playlistAyahs, first.numberInSurah, reciter)
                            }
                        }
                    }
                    RepeatMode.NONE -> {
                        if (currentIndex + 1 < playlistAyahs.size) {
                            nextAyah()
                        } else {
                            _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                            QuranAudioService.stopForeground(context)
                        }
                    }
                }
            }
            AudioMode.FULL_SURAH -> {
                if (current.repeatMode == RepeatMode.REPEAT_SURAH || current.repeatMode == RepeatMode.REPEAT_AYAH) {
                    val surah = playlistSurah
                    val reciter = currentReciter
                    if (surah != null && reciter != null) {
                        playFullSurah(surah, reciter)
                    }
                } else {
                    _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                    QuranAudioService.stopForeground(context)
                }
            }
            AudioMode.CUSTOM_URL -> {
                _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
                QuranAudioService.stopForeground(context)
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
                QuranAudioService.stopForeground(context)
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                QuranAudioService.updateForeground(context, _state.value.currentTitle, _state.value.currentSubtitle)
                startProgressLoop()
            }
        } catch (_: Exception) {
        }
    }

    fun nextAyah() {
        val surah = playlistSurah ?: return
        val reciter = currentReciter ?: return
        if (currentIndex + 1 < playlistAyahs.size) {
            val next = playlistAyahs[currentIndex + 1]
            playAyah(surah, playlistAyahs, next.numberInSurah, reciter)
        }
    }

    fun previousAyah() {
        val surah = playlistSurah ?: return
        val reciter = currentReciter ?: return
        if (currentIndex - 1 >= 0) {
            val prev = playlistAyahs[currentIndex - 1]
            playAyah(surah, playlistAyahs, prev.numberInSurah, reciter)
        }
    }

    fun seekTo(positionMs: Int) {
        try {
            mediaPlayer?.seekTo(positionMs)
            _state.update { it.copy(positionMs = positionMs) }
        } catch (_: Exception) {
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(speed = clamped) }
        mediaPlayer?.let { applySpeed(it, clamped) }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.NONE -> RepeatMode.REPEAT_AYAH
            RepeatMode.REPEAT_AYAH -> RepeatMode.REPEAT_SURAH
            RepeatMode.REPEAT_SURAH -> RepeatMode.NONE
        }
        _state.update { it.copy(repeatMode = next) }
    }

    fun dismissPlayer() {
        releasePlayer()
        QuranAudioService.stopForeground(context)
        _state.update { it.copy(isVisible = false, isPlaying = false, isLoading = false, errorMessage = null) }
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val params: PlaybackParams = mp.playbackParams
                params.speed = speed
                mp.playbackParams = params
            } catch (_: Exception) {
            }
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(350)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
