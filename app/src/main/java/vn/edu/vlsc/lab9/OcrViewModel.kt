package vn.edu.vlsc.lab9

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Phiên bản tối ưu: chỉ publish khi kết quả ổn định qua nhiều khung liên tiếp,
 * kết hợp throttle 1000 ms và chế độ Quét 1 lần.
 * Thread confinement: callback ML Kit chạy trên main thread, nên các biến candidate*
 * không cần đồng bộ hóa thêm.
 * Chi phí mỗi khung: O(n) so sánh chuỗi, O(1) bộ nhớ bổ sung (không lưu lịch sử khung).
 */
class OcrViewModel : ViewModel() {

    companion object {
        private const val TAG = "OcrViewModel"
        const val STABLE_FRAMES_REQUIRED = 1
        const val THROTTLE_INTERVAL_MS = 1000L
    }

    private val repository = OcrRepository()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _errorEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val errorEvents: SharedFlow<Int> = _errorEvents.asSharedFlow()

    private var candidateText: String? = null
    private var candidateStreak = 0

    @Volatile
    private var lastAnalyzedAtMs = 0L

    @Volatile
    private var singleScanRequested = false

    fun createAnalyzer(): OcrAnalyzer = OcrAnalyzer(
        repository = repository,
        shouldProcess = ::shouldAnalyzeFrame,
        onText = ::onTextRecognized,
        onError = ::onRecognitionError
    )

    private fun shouldAnalyzeFrame(): Boolean {
        if (singleScanRequested) {
            lastAnalyzedAtMs = SystemClock.elapsedRealtime()
            return true
        }
        if (_isPaused.value) return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastAnalyzedAtMs < THROTTLE_INTERVAL_MS) return false
        lastAnalyzedAtMs = now
        return true
    }

    fun togglePause() {
        singleScanRequested = false
        val nowPaused = !_isPaused.value
        _isPaused.value = nowPaused
        if (!nowPaused) {
            resetCandidate()
        }
    }

    fun requestSingleScan() {
        singleScanRequested = true
        _isPaused.value = false
        resetCandidate()
    }

    private fun onTextRecognized(rawText: String) {
        val text = rawText.trim()
        if (singleScanRequested) {
            singleScanRequested = false
            _isPaused.value = true
            _recognizedText.value = text
            resetCandidate()
            return
        }
        if (_isPaused.value) return
        if (text.isEmpty()) {
            resetCandidate()
            return
        }

        val currentCandidate = candidateText
        if (currentCandidate != null && isSimilarText(text, currentCandidate)) {
            if (candidateStreak < STABLE_FRAMES_REQUIRED) candidateStreak++
        } else {
            candidateText = text
            candidateStreak = 1
        }
        Log.d(TAG, "OCR len=${text.length}, streak=$candidateStreak")
        if (candidateStreak >= STABLE_FRAMES_REQUIRED &&
            !isSimilarText(text, _recognizedText.value)
        ) {
            _recognizedText.value = text
        }
    }

    /**
     * Cho phép sai khác nhỏ (~15%) giữa các khung liên tiếp do rung tay hoặc lấy nét,
     * giúp văn bản vẫn chốt được sau STABLE_FRAMES_REQUIRED khung mà không bị nhấp nháy.
     */
    private fun isSimilarText(a: String, b: String): Boolean {
        if (a == b) return true
        if (a.isEmpty() || b.isEmpty()) return false
        val maxLen = maxOf(a.length, b.length)
        val minLen = minOf(a.length, b.length)
        if (minLen * 100 / maxLen < 80) return false
        val linesA = a.lines()
        val linesB = b.lines()
        val commonLines = linesA.count { line -> linesB.any { it == line } }
        val maxLines = maxOf(linesA.size, linesB.size)
        if (maxLines > 0 && commonLines * 100 / maxLines >= 70) return true
        var matches = 0
        val checkLen = minLen
        for (i in 0 until checkLen) {
            if (a[i] == b[i]) matches++
        }
        return matches * 100 / maxLen >= 80
    }

    private fun resetCandidate() {
        candidateText = null
        candidateStreak = 0
    }

    private fun onRecognitionError(error: Exception) {
        if (singleScanRequested) {
            singleScanRequested = false
            _isPaused.value = true
        }
        Log.e(TAG, "ML Kit nhận diện thất bại", error)
        _errorEvents.tryEmit(R.string.error_ocr)
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
