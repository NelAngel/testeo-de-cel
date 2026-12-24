package com.diagnostico.app

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.diagnostico.domain.findImeis
import com.diagnostico.domain.isValidImei
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

@Composable
fun ImeiPanel() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(InputImage.fromFilePath(context, uri))
                .addOnSuccessListener { result ->
                    val found = findImeis(result.text)
                    first = found.getOrElse(0) { "" }
                    second = found.getOrElse(1) { "" }
                    message = if (found.isEmpty()) "No se encontró un IMEI. Escríbelo a mano."
                    else "Compara los números con los de la pantalla *#06#."
                }
                .addOnFailureListener { message = "No se pudo leer la imagen." }
                .addOnCompleteListener { recognizer.close() }
        }.onFailure { message = "No se pudo abrir la imagen." }
    }

    Text("1. Marca *#06# y haz una captura de pantalla.\n2. Vuelve y elige la captura.\n3. Verifica y pega el número en OSIPTEL.")
    OutlinedButton({
        runCatching { context.startActivity(Intent(Intent.ACTION_DIAL)) }
    }, Modifier.fillMaxWidth()) { Text("Abrir Teléfono") }
    Button({
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }, Modifier.fillMaxWidth()) { Text("Leer IMEI de la captura") }
    Text(message)

    listOf(first, second).forEachIndexed { i, imei ->
        OutlinedTextField(
            imei,
            { v -> v.filter(Char::isDigit).take(15).let { if (i == 0) first = it else second = it } },
            Modifier.fillMaxWidth(),
            label = { Text("IMEI ${i + 1}") },
        )
        if (isValidImei(imei)) Button({
            clipboard.setText(AnnotatedString(imei))
            message = "IMEI ${i + 1} copiado. Pégalo en OSIPTEL."
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://checatuimei.renteseg.osiptel.gob.pe/")))
            }.onFailure { message = "No se encontró un navegador." }
        }, Modifier.fillMaxWidth()) { Text("Verificar IMEI ${i + 1}") }
    }
}
