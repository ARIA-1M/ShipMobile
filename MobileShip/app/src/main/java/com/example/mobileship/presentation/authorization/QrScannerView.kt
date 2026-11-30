package com.example.mobileship.presentation.authorization

import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Компонент для отображения камеры и сканирования QR-кодов.
 *
 * Разрешение на камеру проверяется и запрашивается
 * на экране AuthorizationScreen.
 *
 * @param modifier Модификатор для настройки размера.
 * @param onQrCodeScanned Колбэк при успешном сканировании.
 */
@OptIn(ExperimentalGetImage::class)
@Composable
fun QrScannerView(
    modifier: Modifier = Modifier,
    onQrCodeScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Получаем актуальную версию callback.
    val currentOnQrCodeScanned = rememberUpdatedState(onQrCodeScanned)

    // Создаём PreviewView для отображения изображения камеры.
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // Отдельный поток для анализа изображений.
    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    // Настройки распознавания QR-кодов.
    val scannerOptions = remember {
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    }

    // Клиент ML Kit.
    val barcodeScanner: BarcodeScanner = remember(scannerOptions) {
        BarcodeScanning.getClient(scannerOptions)
    }

    // Не допускаем многократную обработку одного QR-кода.
    val hasScanned = remember {
        AtomicBoolean(false)
    }

    // Управление камерой.
    DisposableEffect(lifecycleOwner, previewView) {

        var isActive = true
        var cameraProvider: ProcessCameraProvider? = null

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            if (!isActive) return@addListener

            try {

                val provider = cameraProviderFuture.get()
                cameraProvider = provider

                // Настройка превью камеры.
                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                // Настройка анализа изображения.
                val imageAnalysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                // Передача кадров в ML Kit.
                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->

                    val mediaImage = imageProxy.image

                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    try {

                        val image = InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )

                        barcodeScanner.process(image)
                            .addOnSuccessListener { barcodes ->

                                val qrCode = barcodes
                                    .firstOrNull()
                                    ?.rawValue

                                if (
                                    qrCode != null &&
                                    hasScanned.compareAndSet(false, true)
                                ) {
                                    currentOnQrCodeScanned.value(qrCode)
                                }
                            }
                            .addOnFailureListener { exception ->
                                exception.printStackTrace()
                            }
                            .addOnCompleteListener {
                                imageProxy.close()
                            }

                    } catch (exception: Exception) {

                        exception.printStackTrace()
                        imageProxy.close()
                    }
                }

                // Привязываем камеру к жизненному циклу экрана.
                provider.unbindAll()

                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )

            } catch (exception: Exception) {

                exception.printStackTrace()
            }

        }, ContextCompat.getMainExecutor(context))

        // Освобождаем ресурсы при закрытии экрана.
        onDispose {

            isActive = false

            cameraProvider?.unbindAll()

            cameraExecutor.shutdown()

            barcodeScanner.close()
        }
    }

    // Отображаем превью камеры.
    AndroidView(
        factory = {
            previewView
        },
        modifier = modifier.fillMaxSize()
    )
}