package com.diagnostico.app

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File

fun history(context: Context): List<String> {
    val a = JSONArray(context.getSharedPreferences("h", 0).getString("list", "[]"))
    return List(a.length()) { a.getString(it) }
}

fun saveHistory(context: Context, list: List<String>) =
    context.getSharedPreferences("h", 0).edit().putString("list", JSONArray(list).toString()).apply()

fun sharePdf(context: Context, report: String) {
    val doc = PdfDocument()
    val paint = Paint().apply { textSize = 11f }
    // Divide líneas largas y pagina en A4.
    report.lines().flatMap { it.chunked(90).ifEmpty { listOf("") } }.chunked(50).forEachIndexed { n, lines ->
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, n + 1).create())
        lines.forEachIndexed { i, line -> page.canvas.drawText(line, 40f, 50f + i * 15, paint) }
        doc.finishPage(page)
    }
    val file = File(context.cacheDir, "testeo-lygane.pdf")
    file.outputStream().use { doc.writeTo(it) }
    doc.close()
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    val send = Intent(Intent.ACTION_SEND).setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, "Compartir informe"))
}
