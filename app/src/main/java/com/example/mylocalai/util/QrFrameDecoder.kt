package com.example.mylocalai.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.common.HybridBinarizer
import java.nio.ByteBuffer

/**
 * Decodes QR codes from CameraX YUV_420_888 frames using only the luminance (Y) plane.
 *
 * CameraX exposes three planes; plane 0 holds one Y byte per pixel with
 * [rowStride] and [pixelStride]. Reading three bytes per pixel from that plane
 * (as if it were packed RGB) corrupts the image, so ZXing reads the Y plane
 * directly with the real strides.
 */
object QrFrameDecoder {

    fun decodeYPlane(
        buffer: ByteBuffer,
        width: Int,
        height: Int,
        rowStride: Int,
        pixelStride: Int = 1,
    ): String? {
        if (width <= 0 || height <= 0 || rowStride < width || pixelStride < 1) return null
        val lastByte = (height - 1) * rowStride + (width - 1) * pixelStride
        val copy = buffer.duplicate().apply { rewind() }
        if (lastByte >= copy.remaining()) return null

        val y = ByteArray(lastByte + 1)
        copy.get(y)
        val source = YLuminanceSource(y, width, height, rowStride, pixelStride)
        return runCatching {
            MultiFormatReader().apply {
                setHints(
                    mapOf(
                        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                        DecodeHintType.TRY_HARDER to true,
                    ),
                )
            }.decode(BinaryBitmap(HybridBinarizer(source))).text
        }.getOrNull()
    }

    private class YLuminanceSource(
        private val y: ByteArray,
        width: Int,
        height: Int,
        private val rowStride: Int,
        private val pixelStride: Int,
    ) : LuminanceSource(width, height) {

        override fun getRow(row: Int, rowBuf: ByteArray?): ByteArray {
            if (row < 0 || row >= height) throw IllegalArgumentException("Row out of bounds: $row")
            val out = rowBuf ?: ByteArray(width)
            val start = row * rowStride
            for (x in 0 until width) out[x] = y[start + x * pixelStride]
            return out
        }

        override fun getMatrix(): ByteArray {
            val out = ByteArray(width * height)
            for (row in 0 until height) {
                val start = row * rowStride
                val dst = row * width
                for (x in 0 until width) out[dst + x] = y[start + x * pixelStride]
            }
            return out
        }
    }
}
