
package com.example.mobileship.presentation.authorization

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.mobileship.R
import com.example.mobileship.presentation.components.AppBackground

/**
 * Экран авторизации пользователя.
 *
 * Позволяет войти в приложение с помощью QR-кода.
 * Запрашивает разрешение на использование камеры.
 *
 * Поддерживает разные размеры экранов и ориентации устройства.
 */
@Composable
fun AuthorizationScreen(
    onUserLoginSuccess: (Int) -> Unit,
    onAdminLoginSuccess: () -> Unit,
    onManagerLoginSuccess: () -> Unit,
    viewModel: AuthorizationViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    // Определяем, используется ли планшет.
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    // Проверяем, есть ли разрешение на использование камеры.
    var hasCameraPermission by remember {
        mutableStateOf(viewModel.hasCameraPermission())
    }

    // Проверяем, нужно ли показать объяснение разрешения.
    var shouldShowRationale by remember {
        mutableStateOf(
            activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.CAMERA
                )
            } ?: false
        )
    }

    // Запоминание факта запроса разрешения.
    var hasRequestedPermission by rememberSaveable {
        mutableStateOf(false)
    }

    // Сообщение об ошибке авторизации.
    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    // Защита от повторной обработки одного QR-кода.
    var isProcessing by remember {
        mutableStateOf(false)
    }

    // Запрос разрешения на использование камеры.
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->

        hasCameraPermission = isGranted
        hasRequestedPermission = true

        shouldShowRationale = !isGranted && (
                activity?.let {
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        it,
                        Manifest.permission.CAMERA
                    )
                } ?: false
                )

        if (isGranted) {
            errorMessage = null
        }
    }

    // При первом открытии экрана запрашиваем разрешение.
    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !hasRequestedPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    // Проверяем разрешение после возвращения из настроек.
    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {

                hasCameraPermission = viewModel.hasCameraPermission()

                shouldShowRationale = !hasCameraPermission && (
                        activity?.let {
                            ActivityCompat.shouldShowRequestPermissionRationale(
                                it,
                                Manifest.permission.CAMERA
                            )
                        } ?: false
                        )
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AppBackground {

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {

            // Определяем, достаточно ли высоты экрана.
            val compactHeight = maxHeight < 700.dp

            // Адаптивный размер QR-сканера.
            val scannerSize = minOf(
                maxWidth * 0.8f,
                when {
                    isTablet && !compactHeight -> 380.dp
                    isTablet -> 280.dp
                    compactHeight -> 220.dp
                    else -> 320.dp
                }
            )

            // Размеры текста для телефона и планшета.
            val headingSize = if (isTablet) 20.sp else 16.sp
            val appNameSize = if (isTablet) 42.sp else 32.sp
            val descriptionSize = if (isTablet) 19.sp else 14.sp
            val bodySize = if (isTablet) 18.sp else 14.sp
            val hintSize = if (isTablet) 20.sp else 16.sp

            Column(
                modifier = Modifier
                    .widthIn(max = 700.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isTablet) 40.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Заголовок экрана.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = if (compactHeight) 16.dp else 32.dp,
                            bottom = 16.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "АВТОРИЗАЦИЯ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = headingSize
                        ),
                        color = MaterialTheme.colorScheme.onBackground.copy(
                            alpha = 0.6f
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                // Логотип и основное содержимое.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Image(
                        painter = painterResource(id = R.drawable.ship_logo),
                        contentDescription = "Логотип CruiseMind",
                        modifier = Modifier
                            .size(
                                when {
                                    isTablet && !compactHeight -> 130.dp
                                    isTablet -> 100.dp
                                    compactHeight -> 76.dp
                                    else -> 100.dp
                                }
                            ),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "CruiseMind",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = appNameSize
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Ваш персональный ИИ консьерж на борту",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = descriptionSize
                        ),
                        color = MaterialTheme.colorScheme.onBackground.copy(
                            alpha = 0.7f
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(
                            if (compactHeight) 20.dp
                            else if (isTablet) 40.dp
                            else 36.dp
                        )
                    )

                    // Если разрешение есть — отображаем камеру.
                    if (hasCameraPermission) {

                        QrScannerView(
                            modifier = Modifier
                                .size(scannerSize)
                                .clip(RoundedCornerShape(32.dp))
                                .semantics {
                                    contentDescription =
                                        "Камера для сканирования QR-кода"
                                }
                        ) { scannedQr ->

                            if (!isProcessing) {

                                isProcessing = true
                                errorMessage = null

                                viewModel.onQrCodeScanned(
                                    qrCode = scannedQr,

                                    onSuccess = { user ->

                                        when (user.role.lowercase()) {

                                            "user" -> {

                                                val cabinNumber = user.cabinNumber

                                                if (cabinNumber != null) {
                                                    onUserLoginSuccess(cabinNumber)
                                                } else {
                                                    errorMessage =
                                                        "В QR-коде не указан номер каюты"

                                                    isProcessing = false
                                                }
                                            }

                                            "admin" -> {
                                                onAdminLoginSuccess()
                                            }

                                            "manager" -> {
                                                onManagerLoginSuccess()
                                            }

                                            else -> {
                                                errorMessage =
                                                    "Неизвестная роль пользователя"

                                                isProcessing = false
                                            }
                                        }
                                    },

                                    onError = { error ->
                                        errorMessage = error
                                        isProcessing = false
                                    }
                                )
                            }
                        }

                    } else {

                        // Заглушка, если разрешение на камеру отсутствует.
                        Box(
                            modifier = Modifier
                                .size(scannerSize)
                                .clip(RoundedCornerShape(32.dp)),
                            contentAlignment = Alignment.Center
                        ) {

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {

                                Text(
                                    text = "Для входа необходимо разрешение на камеру",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = bodySize
                                    )
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Камера используется только для сканирования QR-кода. " +
                                            "QR-код позволяет определить вашу роль и номер каюты " +
                                            "для входа в приложение.",
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = bodySize
                                    )
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                when {

                                    // Пользователь ранее отказал,
                                    // но Android разрешает повторный запрос.
                                    shouldShowRationale -> {

                                        Button(
                                            onClick = {
                                                launcher.launch(Manifest.permission.CAMERA)
                                            }
                                        ) {
                                            Text(
                                                text = "Предоставить доступ",
                                                fontSize = if (isTablet) 18.sp else 14.sp
                                            )
                                        }
                                    }

                                    // Разрешение запрещено окончательно.
                                    hasRequestedPermission -> {

                                        Text(
                                            text = "Доступ к камере запрещён. " +
                                                    "Разрешите его в настройках приложения.",
                                            color = MaterialTheme.colorScheme.error,
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = bodySize
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = {

                                                val intent = Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.fromParts(
                                                        "package",
                                                        context.packageName,
                                                        null
                                                    )
                                                )

                                                context.startActivity(intent)
                                            }
                                        ) {
                                            Text(
                                                text = "Открыть настройки",
                                                fontSize = if (isTablet) 18.sp else 14.sp
                                            )
                                        }
                                    }

                                    // Первый запрос разрешения.
                                    else -> {

                                        Button(
                                            onClick = {
                                                launcher.launch(Manifest.permission.CAMERA)
                                            }
                                        ) {
                                            Text(
                                                text = "Предоставить доступ",
                                                fontSize = if (isTablet) 18.sp else 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Отображение ошибок авторизации.
                    if (errorMessage != null) {

                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = bodySize
                            ),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (hasCameraPermission) {
                            "Наведите камеру на QR-код\nв вашей каюте"
                        } else {
                            "Для сканирования необходимо разрешение на камеру"
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = hintSize
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
