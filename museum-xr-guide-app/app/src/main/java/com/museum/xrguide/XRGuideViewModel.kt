package com.museum.xrguide

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.museum.xrguide.audio.NarrationEngine
import com.museum.xrguide.data.Exhibit
import com.museum.xrguide.data.ExhibitRepository
import com.museum.xrguide.data.RecognitionLabel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

sealed interface NarrationState {
    object Idle : NarrationState
    object Paused : NarrationState
    data class Playing(val exhibitId: String) : NarrationState
}

data class XRGuideUiState(
    val cameraPermissionGranted: Boolean = false,
    val recognizedExhibit: Exhibit? = null,
    val recognitionConfidence: Float = 0f,
    val narrationState: NarrationState = NarrationState.Idle,
    val statusMessage: String = "Сканируем пространство вокруг экспонатов..."
)

class XRGuideViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ExhibitRepository()
    private val narrationEngine = NarrationEngine(application)

    private val _uiState = MutableStateFlow(XRGuideUiState())
    val uiState: StateFlow<XRGuideUiState> = _uiState

    private var lastRecognizedId: String? = null
    private var lastRecognitionTimestamp: Long = 0L

    fun onCameraPermissionChanged(granted: Boolean) {
        _uiState.update { it.copy(cameraPermissionGranted = granted) }
    }

    fun onRecognition(label: RecognitionLabel) {
        val exhibit = repository.findByLabel(label.value) ?: return
        val now = System.currentTimeMillis()
        if (lastRecognizedId == exhibit.id && now - lastRecognitionTimestamp < RECOGNITION_COOLDOWN_MS) {
            return
        }
        lastRecognizedId = exhibit.id
        lastRecognitionTimestamp = now
        _uiState.update {
            it.copy(
                recognizedExhibit = exhibit,
                recognitionConfidence = label.confidence,
                narrationState = NarrationState.Playing(exhibit.id),
                statusMessage = "Распознано: ${exhibit.title}"
            )
        }
        narrationEngine.playNarration(exhibit) {
            _uiState.update { state -> state.copy(narrationState = NarrationState.Idle) }
        }
    }

    fun toggleNarration() {
        val exhibit = _uiState.value.recognizedExhibit ?: return
        when (_uiState.value.narrationState) {
            is NarrationState.Playing -> {
                narrationEngine.stop()
                _uiState.update { it.copy(narrationState = NarrationState.Paused) }
            }

            NarrationState.Idle, NarrationState.Paused -> {
                _uiState.update { it.copy(narrationState = NarrationState.Playing(exhibit.id)) }
                narrationEngine.playNarration(exhibit) {
                    _uiState.update { state -> state.copy(narrationState = NarrationState.Idle) }
                }
            }
        }
    }

    override fun onCleared() {
        narrationEngine.release()
        super.onCleared()
    }

    companion object {
        private const val RECOGNITION_COOLDOWN_MS = 4_000L
    }
}
