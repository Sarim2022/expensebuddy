package com.example.moneybud.settings

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.moneybud.data.Transaction
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object TransactionPdfExporter {

    private const val PAGE_W = 595
    private const val PAGE_H = 842

    fun createPdfFile(context: Context, transactions: List<Transaction>, currencySymbol: String): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 18f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.DKGRAY
            textSize = 11f
        }
        val dateFmt = SimpleDateFormat.getDateInstance(SimpleDateFormat.MEDIUM, Locale.getDefault())
        var y = 48f
        canvas.drawText("Moneybud — transactions", 48f, y, titlePaint)
        y += 36f
        canvas.drawText("Generated: ${dateFmt.format(Date())}", 48f, y, bodyPaint)
        y += 28f
        if (transactions.isEmpty()) {
            canvas.drawText("No transactions.", 48f, y, bodyPaint)
        } else {
            for (t in transactions) {
                val line = "${t.title}  |  $currencySymbol${String.format(Locale.getDefault(), "%.2f", t.amount)}  |  " +
                    "${t.category.name}  |  ${dateFmt.format(Date(t.dateMillis))}"
                y += drawWrappedLine(canvas, line, 48f, y, PAGE_W - 96f, bodyPaint)
                y += 6f
                if (y > PAGE_H - 60f) break
            }
        }
        document.finishPage(page)
        val out = File(context.cacheDir, "moneybud_export_${System.currentTimeMillis()}.pdf")
        FileOutputStream(out).use { document.writeTo(it) }
        document.close()
        return out
    }

    private fun drawWrappedLine(canvas: Canvas, text: String, x: Float, startY: Float, maxWidth: Float, paint: Paint): Float {
        var y = startY
        var remaining = text
        while (remaining.isNotEmpty()) {
            var count = paint.breakText(remaining, true, maxWidth, null)
            if (count <= 0) count = remaining.length.coerceAtLeast(1)
            val chunk = remaining.take(count)
            canvas.drawText(chunk, x, y, paint)
            y += paint.fontSpacing + 2f
            remaining = remaining.drop(count).trimStart()
        }
        return y - startY
    }

    fun pdfUriForShare(context: Context, file: File): Uri =
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
}
