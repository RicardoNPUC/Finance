package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.Expense
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExportUtils {

    fun exportToCsv(context: Context, expenses: List<Expense>) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val csvHeader = "ID,Data,Descrição,Categoria,Valor,Tags,Recorrente,Sincronizado\n"
        val csvRows = expenses.joinToString("\n") { expense ->
            val dateStr = dateFormat.format(Date(expense.dateTimestamp))
            val cleanDesc = expense.description.replace(",", ";")
            val cleanTags = expense.tags.replace(",", ";")
            "${expense.id},$dateStr,$cleanDesc,${expense.category},${expense.amount},$cleanTags,${if (expense.isRecurring) "Sim" else "Não"},${if (expense.synced) "Sim" else "Não"}"
        }
        val csvContent = csvHeader + csvRows

        val file = File(context.cacheDir, "relatorio_despesas.csv")
        file.writeText(csvContent, Charsets.UTF_8)

        shareFile(context, file, "text/csv", "Exportar Relatório CSV")
    }

    fun exportToPdf(context: Context, expenses: List<Expense>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paintTitle = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
            color = AndroidColor.BLACK
        }

        val paintSubtitle = Paint().apply {
            textSize = 12f
            color = AndroidColor.DKGRAY
        }

        val paintBody = Paint().apply {
            textSize = 10f
            color = AndroidColor.BLACK
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        canvas.drawText("Controle de Orçamento Pessoal", 40f, 50f, paintTitle)
        canvas.drawText("Relatório Gerado em: ${dateFormat.format(Date())}", 40f, 75f, paintSubtitle)

        var yPosition = 120f

        // Table headers
        canvas.drawText("Data", 40f, yPosition, paintSubtitle)
        canvas.drawText("Descrição", 130f, yPosition, paintSubtitle)
        canvas.drawText("Categoria", 300f, yPosition, paintSubtitle)
        canvas.drawText("Valor (R$)", 470f, yPosition, paintSubtitle)

        yPosition += 10f
        paintSubtitle.strokeWidth = 1.5f
        canvas.drawLine(40f, yPosition, 550f, yPosition, paintSubtitle)
        yPosition += 20f

        var totalAmount = 0.0
        // Limit list to fitting items on single A4 sheet for clean presentation
        for (expense in expenses.take(25)) {
            val dateStr = dateFormat.format(Date(expense.dateTimestamp))
            canvas.drawText(dateStr, 40f, yPosition, paintBody)

            val desc = if (expense.description.length > 25) "${expense.description.take(22)}..." else expense.description
            canvas.drawText(desc, 130f, yPosition, paintBody)

            canvas.drawText(expense.category, 300f, yPosition, paintBody)

            val amountStr = String.format(Locale.getDefault(), "%.2f", expense.amount)
            canvas.drawText(amountStr, 470f, yPosition, paintBody)

            totalAmount += expense.amount
            yPosition += 22f
        }

        canvas.drawLine(40f, yPosition, 550f, yPosition, paintSubtitle)
        yPosition += 25f

        paintSubtitle.isFakeBoldText = true
        val totalAmountStr = String.format(Locale.getDefault(), "%.2f", expenses.sumOf { it.amount })
        canvas.drawText("Soma Total de Despesas", 300f, yPosition, paintSubtitle)
        canvas.drawText(totalAmountStr, 470f, yPosition, paintSubtitle)

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "relatorio_despesas.pdf")
        pdfDocument.writeTo(file.outputStream())
        pdfDocument.close()

        shareFile(context, file, "application/pdf", "Exportar Relatório PDF")
    }

    private fun shareFile(context: Context, file: File, mimeType: String, pickerTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "com.aistudio.despesardiarias.jptbzv.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, pickerTitle))
    }
}
