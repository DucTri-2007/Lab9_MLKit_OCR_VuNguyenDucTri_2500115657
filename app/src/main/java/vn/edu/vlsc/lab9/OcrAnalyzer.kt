package vn.edu.vlsc.lab9

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage

/**
 * Chuyển ImageProxy -> InputImage -> TextRecognizer.
 *
 * Invariant: imageProxy.close() phải được gọi đúng một lần cho mỗi khung hình,
 * kể cả khi bỏ qua khung, khi thành công và khi thất bại.
 *
 * Chi phí mỗi khung (YUV_420_888, 1920x1080):
 * - Bộ nhớ khung: 1920 * 1080 * 1.5 = 3 110 400 byte (~2.97 MiB).
 * - Thời gian: O(W * H) cho chuyển đổi định dạng, do ML Kit thực hiện.
 * - Analyzer không sao chép khung. InputImage.fromMediaImage chỉ bọc tham chiếu.
 *
 * Analyzer không giữ tham chiếu Activity, chỉ giữ lambda trả về ViewModel.
 */
@OptIn(ExperimentalGetImage::class)
class OcrAnalyzer(
    private val repository: OcrRepository,
    private val shouldProcess: () -> Boolean,
    private val onText: (String) -> Unit,
    private val onError: (Exception) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(imageProxy: ImageProxy) {
        // Tạm dừng: bỏ khung ngay để tiết kiệm CPU và pin.
        if (!shouldProcess()) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        repository.process(inputImage)
            .addOnSuccessListener { visionText -> onText(visionText.text) }
            .addOnFailureListener { error -> onError(error) }
            .addOnCompleteListener { imageProxy.close() }
    }
}
