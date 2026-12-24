package com.diagnostico.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.diagnostico.domain.isValidImei

@Composable
fun ImeiPanel() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var message by remember { mutableStateOf("") }
    fun open(url: String) {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { message = "No se encontró un navegador." }
    }

    Text("Marca *#06# en la app Teléfono y copia aquí cada IMEI. Android no permite que la app lo lea sola.")
    listOf(1, 2).forEach { n ->
        var imei by rememberSaveable(key = "imei$n") { mutableStateOf("") }
        OutlinedTextField(
            imei, { imei = it.filter(Char::isDigit).take(15) },
            Modifier.fillMaxWidth(),
            label = { Text("IMEI $n") },
            supportingText = {
                Text(
                    if (imei.length < 15) "${imei.length} de 15 dígitos"
                    else if (isValidImei(imei)) "Formato correcto (no garantiza que sea legal)"
                    else "Número no válido: revisa lo que escribiste"
                )
            },
        )
        if (isValidImei(imei)) TextButton({
            clipboard.setText(AnnotatedString(imei))
            message = "IMEI $n copiado. Pégalo en la página de OSIPTEL."
        }) { Text("Copiar IMEI $n") }
    }
    Text(message)
    Text("Consulta oficial de OSIPTEL (Perú), con internet:")
    Button({ open("https://checatuimei.renteseg.osiptel.gob.pe/") }, Modifier.fillMaxWidth()) {
        Text("Checa tu IMEI")
    }
    Text("Revisa cada IMEI por separado. Si aparece reportado, no compres el equipo sin aclararlo.")
}
