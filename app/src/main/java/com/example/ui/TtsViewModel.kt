package com.example.ui

import android.app.Application
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SavedPhrase
import com.example.data.SpeechHistory
import com.example.data.TtsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class VoiceStylePreset(
    val id: String,
    val name: String,
    val description: String,
    val locale: Locale,
    val pitch: Float,
    val speechRate: Float,
    val iconName: String
)

data class TtsUiState(
    val textToSpeak: String = "",
    val selectedLanguage: Locale = Locale.US,
    val pitch: Float = 1.0f,
    val speechRate: Float = 1.0f,
    val isSpeaking: Boolean = false,
    val isInitialized: Boolean = false,
    val initError: String? = null,
    val availableLanguages: List<Locale> = emptyList(),
    val availableVoices: List<Voice> = emptyList(),
    val selectedVoice: Voice? = null,
    val selectedPresetId: String = "cosmic"
)

class TtsViewModel(
    application: Application,
    private val repository: TtsRepository
) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val _uiState = MutableStateFlow(TtsUiState())
    val uiState: StateFlow<TtsUiState> = _uiState.asStateFlow()

    private var tts: TextToSpeech? = null

    // Pre-defined high quality voice styles
    val presets = listOf(
        VoiceStylePreset(
            id = "cosmic",
            name = "Cosmic Broadcaster",
            description = "Balanced & modern. Ideal for daily reading.",
            locale = Locale.US,
            pitch = 1.0f,
            speechRate = 1.0f,
            iconName = "language"
        ),
        VoiceStylePreset(
            id = "royal",
            name = "Royal Narrator",
            description = "British accent. Warm, clear, and storytelling.",
            locale = Locale.UK,
            pitch = 0.95f,
            speechRate = 0.9f,
            iconName = "mic"
        ),
        VoiceStylePreset(
            id = "cute",
            name = "Cute Sprite",
            description = "High-pitched, upbeat and cheerful voice.",
            locale = Locale.US,
            pitch = 1.7f,
            speechRate = 1.2f,
            iconName = "face"
        ),
        VoiceStylePreset(
            id = "deep",
            name = "Deep Cave",
            description = "Slow, resonant, and very low pitch.",
            locale = Locale.US,
            pitch = 0.55f,
            speechRate = 0.85f,
            iconName = "volume_down"
        ),
        VoiceStylePreset(
            id = "android",
            name = "Futuristic Android",
            description = "Fast-paced, high-tech synthetic tone.",
            locale = Locale.UK,
            pitch = 0.7f,
            speechRate = 1.45f,
            iconName = "android"
        ),
        VoiceStylePreset(
            id = "teacher",
            name = "Gentle Guide",
            description = "Slowly paced and articulate for tutoring.",
            locale = Locale.US,
            pitch = 1.05f,
            speechRate = 0.75f,
            iconName = "school"
        )
    )

    // Flow from Room Repository
    val savedPhrases: StateFlow<List<SavedPhrase>> = repository.allSavedPhrases
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val speechHistory: StateFlow<List<SpeechHistory>> = repository.allSpeechHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        tts = TextToSpeech(application, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val ttsEngine = tts
            if (ttsEngine != null) {
                // Configure progress listener to track active speech state
                ttsEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _uiState.update { it.copy(isSpeaking = true) }
                    }

                    override fun onDone(utteranceId: String?) {
                        _uiState.update { it.copy(isSpeaking = false) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _uiState.update { it.copy(isSpeaking = false) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _uiState.update { it.copy(isSpeaking = false) }
                    }
                })

                // Collect available languages
                val languages = Locale.getAvailableLocales()
                    .filter { locale ->
                        try {
                            val result = ttsEngine.isLanguageAvailable(locale)
                            result == TextToSpeech.LANG_AVAILABLE ||
                                    result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                                    result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
                        } catch (e: Exception) {
                            false
                        }
                    }
                    .sortedBy { it.displayName }

                // Get available voices
                val voices = try {
                    ttsEngine.voices?.toList()?.sortedBy { it.name } ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }

                _uiState.update {
                    it.copy(
                        isInitialized = true,
                        availableLanguages = languages,
                        availableVoices = voices
                    )
                }

                // Apply initial default preset (Cosmic Broadcaster)
                applyPreset(presets.first())
            }
        } else {
            _uiState.update {
                it.copy(
                    isInitialized = false,
                    initError = "Failed to initialize TTS Engine. Error code: $status"
                )
            }
        }
    }

    fun updateText(text: String) {
        _uiState.update { it.copy(textToSpeak = text) }
    }

    fun setPitch(pitch: Float) {
        _uiState.update { it.copy(pitch = pitch, selectedPresetId = "custom") }
    }

    fun setSpeechRate(rate: Float) {
        _uiState.update { it.copy(speechRate = rate, selectedPresetId = "custom") }
    }

    fun setLanguage(locale: Locale) {
        _uiState.update { it.copy(selectedLanguage = locale, selectedPresetId = "custom") }
        // Update voice if one exists for this locale
        val voiceForLocale = _uiState.value.availableVoices.firstOrNull { it.locale == locale }
        if (voiceForLocale != null) {
            _uiState.update { it.copy(selectedVoice = voiceForLocale) }
        }
    }

    fun setVoice(voice: Voice) {
        _uiState.update {
            it.copy(
                selectedVoice = voice,
                selectedLanguage = voice.locale,
                selectedPresetId = "custom"
            )
        }
    }

    fun applyPreset(preset: VoiceStylePreset) {
        _uiState.update {
            val matchingVoice = it.availableVoices.firstOrNull { voice ->
                voice.locale.language == preset.locale.language &&
                        voice.locale.country == preset.locale.country
            } ?: it.availableVoices.firstOrNull { voice ->
                voice.locale.language == preset.locale.language
            }

            it.copy(
                selectedLanguage = preset.locale,
                pitch = preset.pitch,
                speechRate = preset.speechRate,
                selectedVoice = matchingVoice,
                selectedPresetId = preset.id
            )
        }
    }

    fun speak() {
        val text = _uiState.value.textToSpeak
        if (text.isBlank()) return

        val ttsEngine = tts ?: return
        
        // Setup configuration before speaking
        ttsEngine.setPitch(_uiState.value.pitch)
        ttsEngine.setSpeechRate(_uiState.value.speechRate)

        val voice = _uiState.value.selectedVoice
        if (voice != null) {
            try {
                ttsEngine.voice = voice
            } catch (e: Exception) {
                ttsEngine.language = _uiState.value.selectedLanguage
            }
        } else {
            ttsEngine.language = _uiState.value.selectedLanguage
        }

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "tts_speak_id_${System.currentTimeMillis()}")
        }

        // Speak flush
        ttsEngine.speak(text, TextToSpeech.QUEUE_FLUSH, params, params.getString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID))

        // Record speech in the background history
        viewModelScope.launch {
            val voiceLabel = voice?.name ?: _uiState.value.selectedLanguage.displayName
            val activePresetName = presets.firstOrNull { it.id == _uiState.value.selectedPresetId }?.name ?: "Custom Style"
            
            repository.insertSpeechHistory(
                SpeechHistory(
                    text = text,
                    voiceName = "$activePresetName ($voiceLabel)",
                    language = _uiState.value.selectedLanguage.displayLanguage,
                    pitch = _uiState.value.pitch,
                    speechRate = _uiState.value.speechRate
                )
            )
        }
    }

    fun speakSpecificText(text: String) {
        if (text.isBlank()) return
        _uiState.update { it.copy(textToSpeak = text) }
        speak()
    }

    fun stop() {
        tts?.stop()
        _uiState.update { it.copy(isSpeaking = false) }
    }

    // Database operations
    fun savePhrase(text: String, label: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.insertSavedPhrase(
                SavedPhrase(
                    text = text,
                    label = if (label.isBlank()) "Saved Phrase" else label
                )
            )
        }
    }

    fun deleteSavedPhrase(id: Int) {
        viewModelScope.launch {
            repository.deleteSavedPhrase(id)
        }
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteSpeechHistory(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearSpeechHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.shutdown()
    }
}

class TtsViewModelFactory(
    private val application: Application,
    private val repository: TtsRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TtsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TtsViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
