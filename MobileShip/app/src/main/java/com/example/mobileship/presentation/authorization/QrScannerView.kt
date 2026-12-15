package com.example.mobileship.presentation.authorization

import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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

    // Настройки распознавания QR-кодов.
    val scannerOptions = remember {
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    }

    // Не допускаем многократную обработку одного QR-кода.
    val hasScanned = remember {
        AtomicBoolean(false)
    }

    // Управление камерой и ML Kit.
    DisposableEffect(lifecycleOwner, previewView, context) {
        var isActive = true
        var cameraProvider: ProcessCameraProvider? = null

        // Отдельный поток для анализа изображений.
        val cameraExecutor = Executors.newSingleThreadExecutor()

        // Создаём клиент ML Kit с обработкой возможной ошибки.
        val barcodeScanner: BarcodeScanner? = try {
            BarcodeScanning.getClient(scannerOptions)
        } catch (exception: Exception) {
            Log.e(
                "QrScannerView",
                "Не удалось создать ML Kit BarcodeScanner",
                exception
            )
            null
        }

        try {
            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(context)

            cameraProviderFuture.addListener(
                {
                    if (!isActive) {
                        return@addListener
                    }

                    try {
                        val provider = cameraProviderFuture.get()
                        cameraProvider = provider

                        // Настройка превью камеры.
                        val preview = Preview.Builder()
                            .build()
                            .also {
                                it.setSurfaceProvider(
                                    previewView.surfaceProvider
                                )
                            }

                        // Настройка анализа изображения.
                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(Size(1280, 720))
                            .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                            )
                            .build()

                        // Если ML Kit успешно создал сканер,
                        // подключаем анализ кадров.
                        barcodeScanner?.let { scanner ->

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

                                    scanner.process(image)
                                        .addOnSuccessListener { barcodes ->

                                            val qrCode = barcodes
                                                .firstOrNull()
                                                ?.rawValue

                                            if (
                                                qrCode != null &&
                                                hasScanned.compareAndSet(
                                                    false,
                                                    true
                                                )
                                            ) {
                                                currentOnQrCodeScanned.value(
                                                    qrCode
                                                )
                                            }
                                        }
                                        .addOnFailureListener { exception ->
                                            Log.e(
                                                "QrScannerView",
                                                "Ошибка распознавания QR-кода",
                                                exception
                                            )
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }

                                } catch (exception: Exception) {
                                    Log.e(
                                        "QrScannerView",
                                        "Ошибка обработки кадра камеры",
                                        exception
                                    )
                                    imageProxy.close()
                                }
                            }
                        }

                        // Отключаем предыдущие подключения камеры.
                        provider.unbindAll()

                        // Подключаем камеру к жизненному циклу экрана.
                        if (barcodeScanner != null) {
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageAnalysis
                            )
                        } else {
                            // Если ML Kit недоступен,
                            // оставляем возможность показать превью камеры.
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview
                            )
                        }

                    } catch (exception: Exception) {
                        Log.e(
                            "QrScannerView",
                            "Не удалось запустить камеру",
                            exception
                        )
                    }
                },
                ContextCompat.getMainExecutor(context)
            )

        } catch (exception: Exception) {
            Log.e(
                "QrScannerView",
                "Ошибка инициализации камеры",
                exception
            )
        }

        // Освобождаем ресурсы при закрытии экрана.
        onDispose {
            isActive = false

            cameraProvider?.unbindAll()

            cameraExecutor.shutdown()

            barcodeScanner?.close()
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
