package com.parcelpilot.driver.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.parcelpilot.driver.R
import com.parcelpilot.driver.model.Driver
import com.parcelpilot.driver.model.DriverShift
import com.parcelpilot.driver.model.Parcel
import java.io.File
import java.io.FileOutputStream

object PdfReportUtils {

    private val orange =
        Color.parseColor("#FF681D")

    private val black =
        Color.parseColor("#18181B")

    private val gray =
        Color.parseColor("#71717A")

    private val green =
        Color.parseColor("#168B58")

    private val border =
        Color.parseColor("#E4E4E7")

    private const val PAGE_WIDTH = 595

    private const val PAGE_HEIGHT = 842

    fun createDeliveryReceipt(
        context: Context,
        parcel: Parcel
    ): File {

        require(parcel.deliveredAt != null) {
            "Delivery has not been completed."
        }

        val document = PdfDocument()

        try {

            val page = document.startPage(
                PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH,
                    PAGE_HEIGHT,
                    1
                ).create()
            )

            val canvas = page.canvas

            drawHeader(
                context,
                canvas,
                "PROOF OF DELIVERY"
            )

            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            paint.color = green

            canvas.drawRoundRect(
                RectF(40f, 135f, 555f, 173f),
                8f,
                8f,
                paint
            )

            drawText(
                canvas,
                "SUCCESSFULLY DELIVERED",
                55f,
                159f,
                13f,
                Color.WHITE,
                true
            )

            var y = 195f

            y = drawField(
                canvas,
                "TRACKING ID",
                parcel.trackingId,
                y
            )

            y = drawField(
                canvas,
                "RECIPIENT",
                parcel.recipientName,
                y
            )

            y = drawField(
                canvas,
                "DELIVERY ADDRESS",
                parcel.address,
                y
            )

            y = drawField(
                canvas,
                "DELIVERED AT",
                DateTimeUtils.formatDateTime(
                    parcel.deliveredAt
                ),
                y
            )

            y = drawField(
                canvas,
                "DRIVER ID",
                parcel.driverId,
                y
            )

            y = drawField(
                canvas,
                "VEHICLE ID",
                parcel.vehicleId.ifBlank {
                    "Unassigned"
                },
                y
            )

            y = drawField(
                canvas,
                "DELIVERY LOCATION",
                parcel.deliveryLocation.ifBlank {
                    "Not specified"
                },
                y
            )

            drawText(
                canvas,
                "PHOTOGRAPHIC PROOF",
                40f,
                y + 8f,
                11f,
                black,
                true
            )

            val photo = ImageUtils.base64ToBitmap(
                parcel.photoBase64
            )

            val imageTop = y + 20f

            val availableHeight =
                (775f - imageTop)
                    .coerceAtLeast(0f)

            if (
                photo != null &&
                availableHeight >= 40f
            ) {

                val scale = minOf(
                    515f / photo.width,
                    availableHeight / photo.height
                )

                val width = photo.width * scale

                val height = photo.height * scale

                val left =
                    (PAGE_WIDTH - width) / 2f

                val destination = RectF(
                    left,
                    imageTop,
                    left + width,
                    imageTop + height
                )

                paint.isFilterBitmap = true

                canvas.drawBitmap(
                    photo,
                    null,
                    destination,
                    paint
                )

            } else {

                drawText(
                    canvas,
                    "Photograph unavailable on this page.",
                    40f,
                    imageTop + 15f,
                    11f,
                    gray
                )
            }

            drawFooter(canvas)

            document.finishPage(page)

            return saveDocument(
                context,
                document,
                "ParcelPilot_Delivery_${parcel.id}.pdf"
            )

        } finally {

            document.close()
        }
    }

    fun createShiftReport(
        context: Context,
        driver: Driver,
        shift: DriverShift
    ): File {

        require(shift.endedAt != null) {
            "Complete the shift first."
        }

        require(driver.id == shift.driverId) {
            "Driver information does not match."
        }

        val document = PdfDocument()

        try {

            val page = document.startPage(
                PdfDocument.PageInfo.Builder(
                    PAGE_WIDTH,
                    PAGE_HEIGHT,
                    1
                ).create()
            )

            val canvas = page.canvas

            drawHeader(
                context,
                canvas,
                "DRIVER SHIFT REPORT"
            )

            var y = 145f

            y = drawField(
                canvas,
                "DRIVER NAME",
                driver.fullName,
                y
            )

            y = drawField(
                canvas,
                "EMPLOYEE ID",
                driver.id,
                y
            )

            y = drawField(
                canvas,
                "OPERATIONS CENTRE",
                driver.location,
                y
            )

            y = drawField(
                canvas,
                "SHIFT DATE",
                DateTimeUtils.formatDate(
                    shift.startedAt
                ),
                y
            )

            y = drawField(
                canvas,
                "CLOCK IN",
                DateTimeUtils.formatDateTime(
                    shift.startedAt
                ),
                y
            )

            y = drawField(
                canvas,
                "CLOCK OUT",
                DateTimeUtils.formatDateTime(
                    shift.endedAt
                ),
                y
            )

            y = drawField(
                canvas,
                "TOTAL WORKING TIME",
                DateTimeUtils.formatDuration(
                    shift.getWorkingDuration()
                ),
                y
            )

            y = drawField(
                canvas,
                "TOTAL BREAK TIME",
                DateTimeUtils.formatDuration(
                    shift.totalBreakMillis
                ),
                y
            )

            val paint = Paint(
                Paint.ANTI_ALIAS_FLAG
            )

            paint.color = black

            canvas.drawRoundRect(
                RectF(
                    40f,
                    y + 12f,
                    555f,
                    y + 115f
                ),
                12f,
                12f,
                paint
            )

            drawText(
                canvas,
                "DELIVERY SUMMARY",
                58f,
                y + 35f,
                11f,
                orange,
                true
            )

            drawText(
                canvas,
                shift.completedDeliveries.toString(),
                58f,
                y + 72f,
                30f,
                Color.WHITE,
                true
            )

            drawText(
                canvas,
                "Successful deliveries",
                58f,
                y + 94f,
                11f,
                Color.WHITE
            )

            drawText(
                canvas,
                shift.failedDeliveries.toString(),
                320f,
                y + 72f,
                30f,
                Color.WHITE,
                true
            )

            drawText(
                canvas,
                "Failed deliveries",
                320f,
                y + 94f,
                11f,
                Color.WHITE
            )

            drawFooter(canvas)

            document.finishPage(page)

            return saveDocument(
                context,
                document,
                "ParcelPilot_Shift_${shift.id}.pdf"
            )

        } finally {

            document.close()
        }
    }

    private fun drawHeader(
        context: Context,
        canvas: Canvas,
        title: String
    ) {

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        )

        paint.color = black

        canvas.drawRect(
            0f,
            0f,
            PAGE_WIDTH.toFloat(),
            110f,
            paint
        )

        val logo = ContextCompat.getDrawable(
            context,
            R.drawable.parcelpilot_logo
        )

        logo?.setBounds(
            35,
            20,
            100,
            85
        )

        logo?.draw(canvas)

        drawText(
            canvas,
            "parcelpilot.",
            115f,
            45f,
            28f,
            orange,
            true
        )

        drawText(
            canvas,
            "Every parcel. Every mile.",
            116f,
            65f,
            11f,
            Color.WHITE
        )

        drawText(
            canvas,
            title,
            116f,
            89f,
            12f,
            Color.WHITE,
            true
        )
    }

    private fun drawField(
        canvas: Canvas,
        label: String,
        value: String,
        y: Float
    ): Float {

        drawText(
            canvas,
            label,
            40f,
            y,
            9f,
            gray,
            true
        )

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            color = black

            textSize = 12f
        }

        var remaining =
            value.replace("\n", " ").trim()

        if (remaining.isBlank()) {

            remaining = "Not available"
        }

        var lineY = y + 17f

        var lineCount = 0

        while (
            remaining.isNotEmpty() &&
            lineCount < 3
        ) {

            val count = paint.breakText(
                remaining,
                true,
                515f,
                null
            ).coerceAtLeast(1)

            var line = remaining.take(count)

            remaining =
                remaining.drop(count).trimStart()

            if (
                lineCount == 2 &&
                remaining.isNotEmpty()
            ) {

                while (
                    paint.measureText("$line...") > 515f &&
                    line.isNotEmpty()
                ) {

                    line = line.dropLast(1)
                }

                line += "..."
            }

            canvas.drawText(
                line,
                40f,
                lineY,
                paint
            )

            lineY += 15f

            lineCount++
        }

        paint.color = border

        paint.strokeWidth = 1f

        canvas.drawLine(
            40f,
            lineY - 5f,
            555f,
            lineY - 5f,
            paint
        )

        return lineY + 14f
    }

    private fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            this.color = color

            textSize = size

            typeface = Typeface.create(

                Typeface.DEFAULT,

                if (bold) {
                    Typeface.BOLD
                } else {
                    Typeface.NORMAL
                }
            )
        }

        canvas.drawText(
            text,
            x,
            y,
            paint
        )
    }

    private fun drawFooter(
        canvas: Canvas
    ) {

        val paint = Paint(
            Paint.ANTI_ALIAS_FLAG
        )

        paint.color = orange

        canvas.drawRect(
            40f,
            790f,
            555f,
            794f,
            paint
        )

        drawText(
            canvas,
            "ParcelPilot Operations | Academic Demonstration",
            40f,
            811f,
            9f,
            gray
        )

        drawText(
            canvas,
            "Page 1",
            515f,
            811f,
            9f,
            gray
        )
    }

    private fun saveDocument(
        context: Context,
        document: PdfDocument,
        fileName: String
    ): File {

        val directory = File(
            context.cacheDir,
            "reports"
        )

        if (!directory.exists()) {

            check(directory.mkdirs()) {
                "Unable to create reports folder."
            }
        }

        val file = File(
            directory,
            fileName
        )

        FileOutputStream(file).use {

            document.writeTo(it)
        }

        return file
    }

    fun sharePdf(
        context: Context,
        file: File
    ) {

        val uri = FileProvider.getUriForFile(

            context,

            "${context.packageName}.fileprovider",

            file
        )

        val intent = Intent(
            Intent.ACTION_SEND
        ).apply {

            type = "application/pdf"

            putExtra(
                Intent.EXTRA_STREAM,
                uri
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            clipData =
                android.content.ClipData.newRawUri(
                    "ParcelPilot report",
                    uri
                )
        }

        context.startActivity(

            Intent.createChooser(
                intent,
                "Share ParcelPilot Report"
            ).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
            )
        )
    }
}
