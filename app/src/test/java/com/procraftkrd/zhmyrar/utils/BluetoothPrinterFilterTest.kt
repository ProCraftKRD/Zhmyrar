package com.procraftkrd.zhmyrar.utils

import android.bluetooth.BluetoothClass
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothPrinterFilterTest {

    @Test
    fun `accepts Bluetooth IMAGING printer class`() {
        assertTrue(
            BluetoothPrinterManager.isLikelyPrinter(
                name = "BT-Device-99",
                majorDeviceClass = BluetoothClass.Device.Major.IMAGING,
                deviceClass = 0x0680,
                hasSppUuid = true
            )
        )
    }

    @Test
    fun `accepts known thermal printer names even when UNCATEGORIZED`() {
        listOf("MTP-II", "RPP02N", "XP-58IIH", "ZJ-5802", "GOOJPRT PT-210", "POS-80").forEach { name ->
            assertTrue(
                "Expected $name to be accepted as a printer",
                BluetoothPrinterManager.isLikelyPrinter(
                    name = name,
                    majorDeviceClass = BluetoothClass.Device.Major.UNCATEGORIZED,
                    deviceClass = BluetoothClass.Device.Major.UNCATEGORIZED,
                    hasSppUuid = false
                )
            )
        }
    }

    @Test
    fun `rejects audio headsets cars phones watches and computers`() {
        assertFalse(
            BluetoothPrinterManager.isLikelyPrinter(
                name = "Redmi Buds 5",
                majorDeviceClass = BluetoothClass.Device.Major.AUDIO_VIDEO,
                deviceClass = 0x0404,
                hasSppUuid = true
            )
        )
        assertFalse(
            BluetoothPrinterManager.isLikelyPrinter(
                name = "Toyota Audio",
                majorDeviceClass = BluetoothClass.Device.Major.AUDIO_VIDEO,
                deviceClass = 0x0420,
                hasSppUuid = true
            )
        )
        assertFalse(
            BluetoothPrinterManager.isLikelyPrinter(
                name = "Xiaomi 14",
                majorDeviceClass = BluetoothClass.Device.Major.PHONE,
                deviceClass = 0x020C,
                hasSppUuid = true
            )
        )
        assertFalse(
            BluetoothPrinterManager.isLikelyPrinter(
                name = "Galaxy Watch",
                majorDeviceClass = BluetoothClass.Device.Major.WEARABLE,
                deviceClass = 0x0704,
                hasSppUuid = true
            )
        )
    }
}
