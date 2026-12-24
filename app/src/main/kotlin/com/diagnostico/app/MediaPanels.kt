package com.diagnostico.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.Camera2Interop
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.diagnostico.hardware.AudioTester
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

@Composable
private fun WithPermission(permission: String, content: @Composable () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED)
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    if (granted) content() else {
        Text("Se necesita permiso solo para esta prueba. Si no aparece el aviso, actívalo en Ajustes.")
        Button({ ask.launch(permission) }) { Text("Dar permiso") }
    }
}

@Composable
fun AudioPanel() {
    val context = LocalContext.current
    val audio = remember { AudioTester(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Sube el volumen antes de probar.") }
    fun run(action: () -> Unit) {
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching(action) }
            message = if (result.isSuccess) "¿Se oyó claro, sin ruidos?" else "No se pudo reproducir."
            busy = false
        }
    }
    Text(message)
    listOf<Pair<String, () -> Unit>>(
        "Tono grave (200 Hz)" to { audio.tone(200) },
        "Tono medio (1000 Hz)" to { audio.tone(1000) },
        "Tono agudo (6000 Hz)" to { audio.tone(6000) },
        "Canal izquierdo" to { audio.tone(1000, pan = -1) },
        "Canal derecho" to { audio.tone(1000, pan = 1) },
        "Auricular de llamadas (acércalo al oído)" to { audio.tone(1000, earpiece = true) },
    ).forEach { (label, action) ->
        OutlinedButton({ run(action) }, Modifier.fillMaxWidth(), enabled = !busy) { Text(label) }
    }
}

@Composable
fun MicPanel() = WithPermission(Manifest.permission.RECORD_AUDIO) {
    val context = LocalContext.current
    val audio = remember { AudioTester(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Toca grabar y habla durante 4 segundos.") }
    var busy by remember { mutableStateOf(false) }
    Text(status)
    Button({
        busy = true
        status = "Grabando…"
        scope.launch {
            status = withContext(Dispatchers.IO) {
                runCatching {
                    val data = audio.record()
                    val rms = sqrt(data.sumOf { it.toDouble() * it } / data.size).toInt()
                    audio.play(data)
                    if (rms < 100) "Señal muy baja (nivel $rms). Repite hablando más cerca."
                    else "Señal detectada (nivel $rms). ¿Tu voz se oyó clara?"
                }.getOrDefault("No se pudo usar el micrófono.")
            }
            busy = false
        }
    }, enabled = !busy) { Text("Grabar y escuchar") }
}

@Composable
fun CameraPanel() = WithPermission(Manifest.permission.CAMERA) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val view = remember {
        PreviewView(context).apply { implementationMode = PreviewView.ImplementationMode.COMPATIBLE }
    }
    var index by remember { mutableIntStateOf(0) }
    var cameras by remember { mutableStateOf(emptyList<CameraInfo>()) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var capture by remember { mutableStateOf<ImageCapture?>(null) }
    var photo by remember { mutableStateOf<Pair<Bitmap, Int>?>(null) }
    var torch by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var lens by remember { mutableStateOf<String?>(null) }
    var lenses by remember { mutableStateOf(emptyList<Pair<String, String>>()) }

    DisposableEffect(index, lens) {
        val future = ProcessCameraProvider.getInstance(context)
        var active = true
        future.addListener({
            if (active) runCatching {
                val provider = future.get()
                cameras = provider.availableCameraInfos
                val info = cameras[index]
                val selector = CameraSelector.Builder()
                    .addCameraFilter { list -> list.filter { it == info } }.build()
                lenses = physicalLenses(context, Camera2CameraInfo.from(info).cameraId)
                val previewBuilder = Preview.Builder()
                val shotBuilder = ImageCapture.Builder()
                val physical = lens
                if (physical != null && Build.VERSION.SDK_INT >= 28) {
                    Camera2Interop.Extender(previewBuilder).setPhysicalCameraId(physical)
                    Camera2Interop.Extender(shotBuilder).setPhysicalCameraId(physical)
                }
                val preview = previewBuilder.build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val shot = shotBuilder.build()
                provider.unbindAll()
                camera = provider.bindToLifecycle(owner, selector, preview, shot)
                capture = shot
                error = ""
            }.onFailure { capture = null; error = "Error al abrir la cámara: ${it.message}" }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            active = false
            if (future.isDone) future.get().unbindAll()
        }
    }

    cameras.forEachIndexed { i, info ->
        val side = if (info.lensFacing == CameraSelector.LENS_FACING_FRONT) "frontal" else "trasera"
        OutlinedButton({ index = i; lens = null; photo = null; torch = false }, Modifier.fillMaxWidth()) {
            Text("Cámara ${i + 1} ($side)" + if (i == index) " ✓" else "")
        }
    }
    lenses.forEach { (id, label) ->
        OutlinedButton({ lens = id; photo = null; torch = false }, Modifier.fillMaxWidth()) {
            Text(label + if (id == lens) " ✓" else "")
        }
    }
    camera?.cameraInfo?.zoomState?.value?.let { zoom ->
        Text("Zoom (menos de 1× suele usar la gran angular):")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(zoom.minZoomRatio, 1f, 2f, zoom.maxZoomRatio).distinct()
                .filter { it in zoom.minZoomRatio..zoom.maxZoomRatio }
                .forEach { z ->
                    OutlinedButton({ camera?.cameraControl?.setZoomRatio(z) }) { Text("%.1f×".format(z)) }
                }
        }
    }
    AndroidView({ view }, Modifier.fillMaxWidth().height(320.dp))
    if (error.isNotEmpty()) Text(error)
    Button({
        capture?.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                photo = image.toBitmap() to image.imageInfo.rotationDegrees
                image.close()
            }
            override fun onError(exception: ImageCaptureException) {
                error = "Falló la foto: ${exception.message}"
            }
        })
    }, enabled = capture != null) { Text("Tomar foto de prueba") }
    if (camera?.cameraInfo?.hasFlashUnit() == true) OutlinedButton({
        torch = !torch
        camera?.cameraControl?.enableTorch(torch)
    }) { Text(if (torch) "Apagar flash" else "Encender flash") }
    photo?.let { (bitmap, degrees) ->
        Image(bitmap.asImageBitmap(), "Foto de prueba", Modifier.fillMaxWidth().height(320.dp).rotate(degrees.toFloat()))
    }
}

/** Lentes físicos que Android expone dentro de una cámara lógica (API 28+). */
private fun physicalLenses(context: Context, id: String): List<Pair<String, String>> {
    if (Build.VERSION.SDK_INT < 28) return emptyList()
    val manager = context.getSystemService(CameraManager::class.java)
    return manager.getCameraCharacteristics(id).physicalCameraIds.map { physical ->
        val focal = manager.getCameraCharacteristics(physical)
            .get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.firstOrNull()
        physical to "Lente $physical · focal ${focal ?: "?"} mm"
    }
}
