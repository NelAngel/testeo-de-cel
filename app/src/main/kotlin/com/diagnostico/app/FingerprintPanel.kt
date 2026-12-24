package com.diagnostico.app

import android.content.Intent
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.provider.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun FingerprintPanel() {
    val context = LocalContext.current
    var message by remember { mutableStateOf("Usa un dedo ya registrado. Prueba varias veces.") }
    val cancel = remember { mutableStateOf<CancellationSignal?>(null) }
    DisposableEffect(Unit) { onDispose { cancel.value?.cancel() } }

    Text(message)
    if (Build.VERSION.SDK_INT < 28) Text("Prueba manual: bloquea el teléfono y desbloquéalo con tu huella.")
    else Button({
        val executor = context.mainExecutor
        val signal = CancellationSignal().also { cancel.value = it }
        BiometricPrompt.Builder(context)
            .setTitle("Coloca tu dedo en el lector")
            .setNegativeButton("Cancelar", executor) { _, _ -> message = "Prueba cancelada." }
            .build()
            .authenticate(signal, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    message = "Biometría reconocida. Si usaste el dedo, el lector responde."
                }
                override fun onAuthenticationFailed() { message = "No reconocida." }
                override fun onAuthenticationError(code: Int, text: CharSequence) { message = text.toString() }
            })
    }) { Text("Probar huella") }
    Text("La app no puede calibrar el lector. Si falla, borra la huella y regístrala otra vez en Ajustes.")
    OutlinedButton({ context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) }) { Text("Abrir Ajustes") }
}
