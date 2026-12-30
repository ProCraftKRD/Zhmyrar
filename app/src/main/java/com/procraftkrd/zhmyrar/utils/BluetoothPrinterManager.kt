package com.procraftkrd.zhmyrar.utils

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.procraftkrd.zhmyrar.R
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.ReceiptDesignConfig
import com.procraftkrd.zhmyrar.ui.i18n.AppStrings
import com.procraftkrd.zhmyrar.ui.i18n.StringsCkb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BluetoothPrinterDevice(
    val name: String,
    val address: String,
    val isUsb: Boolean = false
)

object BluetoothPrinterManager {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private val PRINTER_NAME_KEYWORDS = listOf(
        "printer", "print", "pos", "esc", "thermal",
        "mpt", "mtp", "rpp", "zjiang", "zj-", "xprinter", "xp-",
        "gprinter", "gp-", "epson", "star", "bixolon", "sunmi",
        "imin", "urovo", "goojprt", "hoin", "milestone", "sewoo",
        "tsc", "zebra", "brother", "canon", "dymo", "niimbot",
        "phomemo", "peripage", "paperang", "bisofice", "munbyn",
        "rongta", "sprt", "pt-", "bt-58", "bt-80", "58mm", "80mm",
        "receipt", "ticket", "label"
    )

    private val NON_PRINTER_MAJOR_CLASSES = setOf(
        BluetoothClass.Device.Major.AUDIO_VIDEO,
        BluetoothClass.Device.Major.PHONE,
        BluetoothClass.Device.Major.COMPUTER,
        BluetoothClass.Device.Major.WEARABLE,
        BluetoothClass.Device.Major.HEALTH,
        BluetoothClass.Device.Major.TOY,
        BluetoothClass.Device.Major.NETWORKING,
        BluetoothClass.Device.Major.PERIPHERAL
    )

    /**
     * Pure classification helper so we only list real thermal/POS printers and hide
     * headphones, speakers, car stereos, phones, watches, etc.
     */
    fun isLikelyPrinter(
        name: String?,
        majorDeviceClass: Int?,
        deviceClass: Int?,
        hasSppUuid: Boolean
    ): Boolean {
        val lower = name?.trim()?.lowercase().orEmpty()
        val matchesPrinterName = PRINTER_NAME_KEYWORDS.any { lower.contains(it) }

        // Explicit Bluetooth Imaging -> Printer class (0x0600 major, 0x0080 printer bit)
        if (majorDeviceClass == BluetoothClass.Device.Major.IMAGING) {
            return deviceClass == null || (deviceClass and 0x0080) != 0 || deviceClass == BluetoothClass.Device.Major.IMAGING || matchesPrinterName
        }

        // Known thermal/POS printer name always wins (cheap ESC/POS printers often report UNCATEGORIZED)
        if (matchesPrinterName) return true

        // Exclude known non-printer categories (audio/headsets, cars, phones, laptops, watches)
        if (majorDeviceClass != null && majorDeviceClass in NON_PRINTER_MAJOR_CLASSES) {
            return false
        }

        // For UNCATEGORIZED/MISC devices without a clear non-printer class, require SPP UUID
        return hasSppUuid && (
            majorDeviceClass == null ||
                majorDeviceClass == BluetoothClass.Device.Major.UNCATEGORIZED ||
                majorDeviceClass == BluetoothClass.Device.Major.MISC
            )
    }

    @SuppressLint("MissingPermission")
    fun getPairedPrinters(context: Context): List<BluetoothPrinterDevice> {
        val printerList = mutableListOf<BluetoothPrinterDevice>()

        // 1. Connected USB POS Printers
        try {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
            if (usbManager != null) {
                for ((_, device) in usbManager.deviceList) {
                    val isPrinterClass = (0 until device.interfaceCount).any { idx ->
                        val intf = device.getInterface(idx)
                        intf.interfaceClass == UsbConstants.USB_CLASS_PRINTER ||
                            (intf.interfaceClass == UsbConstants.USB_CLASS_COMM && intf.interfaceSubclass == 2)
                    }
                    if (isPrinterClass || device.vendorId == 0x0416 || device.vendorId == 0x0fe6 || device.vendorId == 0x1fc9) {
                        val name = device.productName ?: "USB POS Printer (${device.deviceName})"
                        printerList.add(
                            BluetoothPrinterDevice(
                                name = name,
                                address = "USB:${device.deviceId}",
                                isUsb = true
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }

        // 2. Paired Bluetooth Devices — strictly filtered to likely thermal/POS printers
        try {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
            if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
                bluetoothAdapter.bondedDevices?.forEach { device ->
                    val name = device.name ?: return@forEach
                    val btClass = device.bluetoothClass
                    val hasSpp = device.uuids?.any { it.uuid == SPP_UUID } == true
                    if (isLikelyPrinter(name, btClass?.majorDeviceClass, btClass?.deviceClass, hasSpp)) {
                        printerList.add(
                            BluetoothPrinterDevice(
                                name = name,
                                address = device.address,
                                isUsb = false
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
        }

        return printerList
    }

    suspend fun printReceipt(
        context: Context,
        deviceMacOrUsb: String,
        receiptNumber: Long,
        sellerName: String,
        customerName: String,
        dateTimeStr: String,
        items: List<InvoiceItem>,
        totalAmount: Double,
        config: ReceiptDesignConfig = ReceiptDesignConfig(),
        strings: AppStrings = StringsCkb
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        if (deviceMacOrUsb.isBlank()) {
            return@withContext Result.failure(Exception(strings.printerMissing))
        }

        var receiptBitmap: Bitmap? = null
        try {
            receiptBitmap = createReceiptBitmap(
                context = context,
                receiptNumber = receiptNumber,
                sellerName = sellerName,
                customerName = customerName,
                dateTimeStr = dateTimeStr,
                items = items,
                totalAmount = totalAmount,
                config = config,
                strings = strings
            )
            val rasterBytes = decodeBitmapToEscPos(receiptBitmap)
            val printPayload = buildPrintPayload(rasterBytes, config)
            sendPayload(context, deviceMacOrUsb, printPayload)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            receiptBitmap?.recycle()
        }
    }

    suspend fun printTestReceipt(
        context: Context,
        deviceMacOrUsb: String,
        config: ReceiptDesignConfig = ReceiptDesignConfig(),
        warehouseName: String = "",
        customerName: String = "",
        actualItems: List<InvoiceItem> = emptyList(),
        receiptNumber: Long = 1001L,
        strings: AppStrings = StringsCkb
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        if (deviceMacOrUsb.isBlank()) {
            return@withContext Result.failure(Exception(strings.printerMissing))
        }

        val testItems = actualItems.ifEmpty {
            listOf(
                InvoiceItem(id = "test_1", materialId = "custom", customName = strings.sampleItem1, price = "2500", kg = "20", unit = "kg"),
                InvoiceItem(id = "test_2", materialId = "custom", customName = strings.sampleItem2, price = "4000", kg = "5", unit = "piece"),
                InvoiceItem(id = "test_3", materialId = "custom", customName = strings.sampleItem3, price = "1800", kg = "10", unit = "kg")
            )
        }
        val dateStr = SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.getDefault()).format(Date())
        val totalAmount = testItems.sumOf { it.totalAmount }

        printReceipt(
            context = context,
            deviceMacOrUsb = deviceMacOrUsb,
            receiptNumber = receiptNumber,
            sellerName = warehouseName.ifBlank { strings.warehouseDefault },
            customerName = customerName.ifBlank { if (actualItems.isEmpty()) strings.sampleSellerName else "" },
            dateTimeStr = dateStr,
            items = testItems,
            totalAmount = totalAmount,
            config = config,
            strings = strings
        )
    }

    private fun buildPrintPayload(rasterBytes: ByteArray, config: ReceiptDesignConfig): ByteArray {
        return buildByteArray {
            // ESC @ Initialize printer
            write(0x1B)
            write(0x40)

            write(rasterBytes)

            // Feed lines
            repeat(config.feedLines.coerceIn(1, 8)) {
                write(0x0A)
            }

            // GS V A 0 (partial cut) if enabled
            if (config.autoCut) {
                write(0x1D)
                write(0x56)
                write(0x41)
                write(0x00)
            }
        }
    }

    private fun sendPayload(
        context: Context,
        deviceMacOrUsb: String,
        payload: ByteArray
    ): Result<Boolean> {
        return if (deviceMacOrUsb.startsWith("USB:")) {
            sendPayloadViaUsb(context, deviceMacOrUsb, payload)
        } else {
            sendPayloadViaBluetooth(context, deviceMacOrUsb, payload)
        }
    }

    private fun sendPayloadViaUsb(
        context: Context,
        usbIdStr: String,
        payload: ByteArray
    ): Result<Boolean> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
            ?: return Result.failure(Exception("خزمەتگوزاری USB بەردەست نییە"))

        val targetDeviceId = usbIdStr.removePrefix("USB:").toIntOrNull()
            ?: return Result.failure(Exception("ئامێری USB نادروستە"))

        val usbDevice: UsbDevice = usbManager.deviceList.values.find { it.deviceId == targetDeviceId }
            ?: return Result.failure(Exception("چاپکەری USB نەدۆزرایەوە یان لێکراوەتەوە"))

        val connection: UsbDeviceConnection = usbManager.openDevice(usbDevice)
            ?: return Result.failure(Exception("مۆڵەتی دەستگەیشتن بە ئامێری USB نەدراوە"))

        var claimedInterface: UsbInterface? = null
        try {
            var outEndpoint: UsbEndpoint? = null
            for (i in 0 until usbDevice.interfaceCount) {
                val intf = usbDevice.getInterface(i)
                for (j in 0 until intf.endpointCount) {
                    val ep = intf.getEndpoint(j)
                    if (ep.direction == UsbConstants.USB_DIR_OUT &&
                        ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK
                    ) {
                        claimedInterface = intf
                        outEndpoint = ep
                        break
                    }
                }
                if (outEndpoint != null) break
            }

            if (claimedInterface == null || outEndpoint == null) {
                return Result.failure(Exception("دەرچەی ناردنی داتا بۆ ئەم چاپکەرە نەدۆزرایەوە"))
            }

            connection.claimInterface(claimedInterface, true)
            val bytesWritten = connection.bulkTransfer(outEndpoint, payload, payload.size, 8000)
            return if (bytesWritten >= 0) {
                Result.success(true)
            } else {
                Result.failure(Exception("ناردنی داتا بۆ چاپکەری USB سەرکەوتوو نەبوو"))
            }
        } catch (e: Exception) {
            return Result.failure(e)
        } finally {
            try {
                claimedInterface?.let { connection.releaseInterface(it) }
            } catch (_: Exception) {
            }
            try {
                connection.close()
            } catch (_: Exception) {
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendPayloadViaBluetooth(
        context: Context,
        deviceMac: String,
        payload: ByteArray
    ): Result<Boolean> {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            ?: return Result.failure(Exception("بلووتووس لەم ئامێرەدا نییە"))
        val bluetoothAdapter = bluetoothManager.adapter
            ?: return Result.failure(Exception("بلووتووس لەم ئامێرەدا نییە"))

        if (!bluetoothAdapter.isEnabled) {
            return Result.failure(Exception("تکایە بلووتووس دابگیرسێنە"))
        }

        val device: BluetoothDevice = try {
            bluetoothAdapter.getRemoteDevice(deviceMac)
        } catch (_: IllegalArgumentException) {
            return Result.failure(Exception("ناونیشانی چاپکەر نادروستە"))
        }

        var socket: BluetoothSocket? = null
        return try {
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            val outputStream: OutputStream = socket.outputStream
            outputStream.write(payload)
            outputStream.flush()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(Exception("پەیوەستبوون بە چاپکەری بلووتووس سەرکەوتوو نەبوو:\n${e.localizedMessage}"))
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Renders a dynamically-measured thermal receipt bitmap using the bundled Vazirmatn font
     * so Kurdish Sorani shaping is identical across all Android OEMs and never clips vertically.
     */
    fun createReceiptBitmap(
        context: Context,
        receiptNumber: Long,
        sellerName: String,
        customerName: String,
        dateTimeStr: String,
        items: List<InvoiceItem>,
        totalAmount: Double,
        config: ReceiptDesignConfig = ReceiptDesignConfig(),
        strings: AppStrings = StringsCkb
    ): Bitmap {
        val eastern = strings.useEasternDigits
        val width = if (config.paperWidth == "80mm") 576 else 384
        val horizontalPad = 14
        val contentWidth = width - (horizontalPad * 2)

        val baseFont = try {
            ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val boldFont = Typeface.create(baseFont, Typeface.BOLD)

        fun makeTextPaint(sizePx: Float, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = sizePx
            typeface = if (bold) boldFont else baseFont
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            strokeWidth = 2f
        }

        val ops = mutableListOf<(Canvas) -> Unit>()
        var y = 20f

        fun addCentered(text: String, paint: TextPaint, gapAfter: Float = 6f) {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            val top = y
            ops.add { canvas ->
                canvas.save()
                canvas.translate(horizontalPad.toFloat(), top)
                layout.draw(canvas)
                canvas.restore()
            }
            y += layout.height + gapAfter
        }

        fun addRightAligned(text: String, paint: TextPaint, gapAfter: Float = 6f) {
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .build()
            val top = y
            ops.add { canvas ->
                canvas.save()
                canvas.translate(horizontalPad.toFloat(), top)
                layout.draw(canvas)
                canvas.restore()
            }
            y += layout.height + gapAfter
        }

        fun addRow(rightText: String, leftText: String, rightPaint: TextPaint, leftPaint: TextPaint, gapAfter: Float = 6f) {
            val leftWidth = (leftPaint.measureText(leftText) + 12f).toInt().coerceAtMost(contentWidth / 2)
            val rightWidth = (contentWidth - leftWidth).coerceAtLeast(80)
            val rightLayout = StaticLayout.Builder.obtain(rightText, 0, rightText.length, rightPaint, rightWidth)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .build()
            val baseline = y + rightPaint.textSize
            val top = y
            ops.add { canvas ->
                canvas.save()
                canvas.translate((horizontalPad + leftWidth).toFloat(), top)
                rightLayout.draw(canvas)
                canvas.restore()
                leftPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(leftText, horizontalPad.toFloat(), baseline, leftPaint)
            }
            y += maxOf(rightLayout.height.toFloat(), leftPaint.textSize + 4f) + gapAfter
        }

        fun addDivider(gapBefore: Float = 6f, gapAfter: Float = 8f) {
            y += gapBefore
            val lineY = y
            ops.add { canvas ->
                canvas.drawLine(horizontalPad.toFloat(), lineY, (width - horizontalPad).toFloat(), lineY, linePaint)
            }
            y += gapAfter
        }

        // Header
        addCentered(sellerName.ifBlank { strings.warehouseDefault }, makeTextPaint(config.headerFontSize.toFloat(), bold = true), gapAfter = 4f)
        val receiptTitle = if (config.showReceiptNumber) {
            "${strings.receiptTitle}  •  #${ArabicNumerals.localizeDigits(receiptNumber, eastern)}"
        } else {
            strings.receiptTitle
        }
        addCentered(receiptTitle, makeTextPaint(16f), gapAfter = 4f)
        if (config.showDate) {
            addCentered("${strings.dateTimeLabel}: $dateTimeStr", makeTextPaint(14f), gapAfter = 6f)
        }
        if (config.showSeller && customerName.isNotBlank()) {
            addRightAligned("${strings.sellerLabel}: $customerName", makeTextPaint(16f, bold = true), gapAfter = 4f)
        }

        addDivider()

        // Items
        val itemTitlePaint = makeTextPaint(16f, bold = true)
        val itemPricePaint = makeTextPaint(16f, bold = true)
        val itemMetaPaint = makeTextPaint(14f)
        items.forEachIndexed { index, item ->
            val name = item.customName.ifBlank { strings.customMaterial }
            val unitStr = if (item.unit == "piece") strings.unitPieceShort else strings.unitKgShort
            val qtyStr = ArabicNumerals.formatQuantity(item.kg, useEasternDigits = eastern)
            addRow(
                rightText = "${ArabicNumerals.localizeDigits(index + 1, eastern)}. $name",
                leftText = "${ArabicNumerals.formatMoney(item.totalAmount, eastern)} ${strings.currencyShort}",
                rightPaint = itemTitlePaint,
                leftPaint = itemPricePaint,
                gapAfter = 2f
            )
            addRightAligned(
                "$qtyStr $unitStr × ${ArabicNumerals.formatMoney(item.numericPrice, eastern)} ${strings.currency}",
                itemMetaPaint,
                gapAfter = 8f
            )
        }

        addDivider()

        // Totals
        val totalWeightKg = items.filter { it.unit == "kg" }.sumOf { it.numericWeight }
        val totalPieces = items.filter { it.unit == "piece" }.sumOf { it.numericWeight }
        val summaryPaint = makeTextPaint(15f)
        if (config.showWeight && totalWeightKg > 0) {
            addRow("${strings.totalWeight}:", "${ArabicNumerals.formatQuantity(totalWeightKg, eastern)} ${strings.unitKgShort}", summaryPaint, makeTextPaint(15f, bold = true), gapAfter = 4f)
        }
        if (config.showPieces && totalPieces > 0) {
            addRow("${strings.totalPieces}:", "${ArabicNumerals.formatQuantity(totalPieces, eastern)} ${strings.unitPieceShort}", summaryPaint, makeTextPaint(15f, bold = true), gapAfter = 4f)
        }

        addRow(
            rightText = "${strings.grandTotal}:",
            leftText = "${ArabicNumerals.formatMoney(totalAmount, eastern)} ${strings.currency}",
            rightPaint = makeTextPaint(19f, bold = true),
            leftPaint = makeTextPaint(20f, bold = true),
            gapAfter = 6f
        )

        if (config.customFooter.isNotBlank()) {
            addDivider(gapBefore = 6f, gapAfter = 8f)
            addCentered(config.customFooter, makeTextPaint(14f), gapAfter = 6f)
        }

        val totalHeight = (y + 24f).toInt().coerceAtLeast(120)
        val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        ops.forEach { it(canvas) }
        return bitmap
    }

    private fun decodeBitmapToEscPos(bitmap: Bitmap): ByteArray {
        val width = bitmap.width
        val height = bitmap.height
        val widthBytes = (width + 7) / 8

        val byteStream = ByteArrayOutputStream(widthBytes * height + 8)
        // GS v 0 0 (normal raster mode)
        byteStream.write(0x1D)
        byteStream.write(0x76)
        byteStream.write(0x30)
        byteStream.write(0x00)
        byteStream.write(widthBytes and 0xFF)
        byteStream.write((widthBytes shr 8) and 0xFF)
        byteStream.write(height and 0xFF)
        byteStream.write((height shr 8) and 0xFF)

        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (y in 0 until height) {
            val rowOffset = y * width
            for (xByte in 0 until widthBytes) {
                var slice = 0
                for (b in 0 until 8) {
                    val x = xByte * 8 + b
                    if (x < width) {
                        val pixel = pixels[rowOffset + x]
                        val r = (pixel shr 16) and 0xFF
                        val g = (pixel shr 8) and 0xFF
                        val bl = pixel and 0xFF
                        val luminance = (r * 299 + g * 587 + bl * 114) / 1000
                        if (luminance < 140) {
                            slice = slice or (1 shl (7 - b))
                        }
                    }
                }
                byteStream.write(slice)
            }
        }

        return byteStream.toByteArray()
    }

    private inline fun buildByteArray(builderAction: ByteArrayOutputStream.() -> Unit): ByteArray {
        val stream = ByteArrayOutputStream()
        stream.builderAction()
        return stream.toByteArray()
    }
}
