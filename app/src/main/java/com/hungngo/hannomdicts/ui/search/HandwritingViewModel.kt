package com.hungngo.hannomdicts.ui.search

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hungngo.hannomdicts.data.repository.DictionaryRepository
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * HandwritingViewModel — Wraps Google ML Kit Digital Ink Recognition.
 *
 * Models are downloaded once from Google Play Services and cached permanently.
 * Recognized candidates are stored in [candidates] for display in the UI.
 */
@HiltViewModel
class HandwritingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dictRepo: DictionaryRepository,
) : ViewModel() {

    val candidates = mutableStateListOf<String>()

    /** ML Kit models are downloaded on first use; make that requirement visible in the UI. */
    var modelReady by mutableStateOf(false)
        private set
    var modelError by mutableStateOf<String?>(null)
        private set

    private var inkBuilder = Ink.builder()
    private var currentStrokeBuilder: Ink.Stroke.Builder? = null

    private var langTag = "ja"
    var langLabel by mutableStateOf("Tiếng Nhật")
        private set

    private var recognizer: DigitalInkRecognizer? = null

    private fun getRecognizer(): DigitalInkRecognizer {
        recognizer?.let { return it }
        val modelId = DigitalInkRecognitionModelIdentifier.fromLanguageTag(langTag)!!
        val model = DigitalInkRecognitionModel.builder(modelId).build()
        return DigitalInkRecognition.getClient(DigitalInkRecognizerOptions.builder(model).build())
            .also { recognizer = it }
    }

    /** Checks (and if needed downloads) the script model, exposing clear status to the UI. */
    fun prepareModel() {
        val modelId = DigitalInkRecognitionModelIdentifier.fromLanguageTag(langTag)
        if (modelId == null) {
            modelError = "Mô hình nhận diện không hỗ trợ ngôn ngữ này."
            return
        }
        val model = DigitalInkRecognitionModel.builder(modelId).build()
        val manager = com.google.mlkit.common.model.RemoteModelManager.getInstance()
        manager.isModelDownloaded(model)
            .addOnSuccessListener { downloaded ->
                if (downloaded == true) {
                    modelReady = true
                    modelError = null
                } else {
                    modelError = "Cần kết nối internet lần đầu để tải mô hình nhận diện chữ tay."
                    manager.download(model, com.google.mlkit.common.model.DownloadConditions.Builder().build())
                        .addOnSuccessListener {
                            modelReady = true
                            modelError = null
                        }
                        .addOnFailureListener {
                            modelError = "Không tải được mô hình. Hãy kiểm tra kết nối internet rồi thử lại."
                        }
                }
            }
            .addOnFailureListener {
                modelError = "Không kiểm tra được mô hình. Hãy kiểm tra kết nối internet rồi thử lại."
            }
    }

    fun startStroke(x: Float, y: Float) {
        currentStrokeBuilder = Ink.Stroke.builder()
        currentStrokeBuilder?.addPoint(Ink.Point.create(x, y, System.currentTimeMillis()))
    }

    fun addPoint(x: Float, y: Float, timestamp: Long) {
        currentStrokeBuilder?.addPoint(Ink.Point.create(x, y, timestamp))
    }

    fun endStroke() {
        currentStrokeBuilder?.build()?.let { inkBuilder.addStroke(it) }
        currentStrokeBuilder = null
    }

    fun undoStroke() {
        // Rebuild ink without last stroke — ML Kit Ink is immutable so recreate
        val strokes = inkBuilder.build().strokes.dropLast(1)
        inkBuilder = Ink.builder()
        strokes.forEach { inkBuilder.addStroke(it) }
    }

    fun clearStrokes() {
        inkBuilder = Ink.builder()
        currentStrokeBuilder = null
        candidates.clear()
    }

    fun recognize() {
        val ink = inkBuilder.build()
        if (ink.strokes.isEmpty()) {
            candidates.clear()
            return
        }
        if (!modelReady) {
            candidates.clear()
            if (modelError == null) modelError = "Cần kết nối internet lần đầu để tải mô hình nhận diện chữ tay."
            return
        }
        getRecognizer().recognize(ink)
            .addOnSuccessListener { result ->
                // Take top 10 single-character candidates only.
                val raw = result.candidates
                    .filter { it.text.codePointCount(0, it.text.length) == 1 }
                    .take(10)
                    .map { it.text }
                if (langTag == "ja") {
                    // Japanese mode: drop kanji that do not exist in Japanese.
                    viewModelScope.launch(Dispatchers.Main.immediate) {
                        val allowed = dictRepo.filterToJapanese(raw.map { it.codePointAt(0) })
                        // Discard stale results if the pad was cleared while filtering.
                        if (inkBuilder.build().strokes.isEmpty()) return@launch
                        candidates.clear()
                        raw.filter { it.codePointAt(0) in allowed }.forEach(candidates::add)
                    }
                } else {
                    candidates.clear()
                    candidates.addAll(raw)
                }
            }
            .addOnFailureListener { error ->
                modelError = "Lỗi nhận diện: ${error.localizedMessage ?: "không xác định"}"
            }
    }

    fun toggleLang() {
        langTag = if (langTag == "ja") "zh-Hani" else "ja"
        langLabel = if (langTag == "ja") "Tiếng Nhật" else "Tiếng Trung / Nôm"
        clearStrokes()
        recognizer?.close()
        recognizer = null
        modelReady = false
        modelError = null
        prepareModel()
    }

    override fun onCleared() {
        recognizer?.close()
        super.onCleared()
    }
}
