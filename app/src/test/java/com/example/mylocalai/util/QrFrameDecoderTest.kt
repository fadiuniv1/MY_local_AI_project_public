package com.example.mylocalai.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.nio.ByteBuffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Feeds a real generated QR image (as CameraX YUV_420_888 luminance bytes)
 * through the exact decoder used by PairingScannerActivity.
 */
class QrFrameDecoderTest {

    private val payload = """{"v":1,"bridge":"http://100.64.0.1:8081","portal":"http://100.67.1.2:8888","pair":"AB2CD3EF"}"""

    private fun renderQrYPlane(
        text: String,
        modulePx: Int = 4,
        quietZone: Int = 4,
        rowPadding: Int = 16,
        pixelStride: Int = 1,
    ): Triple<ByteArray, Int, Int> {
        val matrix = QRCodeWriter().encode(
            text,
            BarcodeFormat.QR_CODE,
            0,
            0,
            mapOf(EncodeHintType.MARGIN to quietZone),
        )
        val width = matrix.width * modulePx
        val height = matrix.height * modulePx
        val rowStride = width * pixelStride + rowPadding
        val y = ByteArray(rowStride * height + 8) // 245 = white background
        for (i in y.indices) y[i] = 245.toByte()
        for (my in 0 until matrix.height) {
            for (mx in 0 until matrix.width) {
                val lum: Byte = (if (matrix.get(mx, my)) 16 else 245).toByte()
                for (dy in 0 until modulePx) {
                    val row = (my * modulePx + dy) * rowStride
                    for (dx in 0 until modulePx) {
                        y[row + (mx * modulePx + dx) * pixelStride] = lum
                    }
                }
            }
        }
        return Triple(y, width, height)
    }

    @Test
    fun decodesRealQrFromPaddedYPlane() {
        val (y, width, height) = renderQrYPlane(payload)
        val rowStride = width + 16
        // CameraX buffer position may be non-zero; the decoder must not depend on it.
        val buffer = ByteBuffer.wrap(y).apply { position(5) }
        val decoded = QrFrameDecoder.decodeYPlane(buffer, width, height, rowStride)
        assertEquals(payload, decoded)
        val info = PairingQrParser.parseQr(decoded)
        assertNotNull(info)
        assertEquals("http://100.64.0.1:8081", info!!.bridge)
        assertEquals("http://100.67.1.2:8888", info.portal)
        assertEquals("AB2CD3EF", info.code)
    }

    @Test
    fun decodesRealQrWithInterleavedPixelStride() {
        val pixelStride = 2
        val (y, width, height) = renderQrYPlane(payload, pixelStride = pixelStride, rowPadding = 12)
        val rowStride = width * pixelStride + 12
        val decoded = QrFrameDecoder.decodeYPlane(ByteBuffer.wrap(y), width, height, rowStride, pixelStride)
        assertEquals(payload, decoded)
    }

    @Test
    fun ignoresEmptyAndTruncatedFrames() {
        val blank = ByteArray(640 * 480)
        assertNull(QrFrameDecoder.decodeYPlane(ByteBuffer.wrap(blank), 640, 480, 640))
        assertNull(QrFrameDecoder.decodeYPlane(ByteBuffer.wrap(blank), 640, 480, 600))
        assertNull(QrFrameDecoder.decodeYPlane(ByteBuffer.wrap(blank), 0, 480, 640))
        val (y, width, height) = renderQrYPlane(payload)
        assertNull(QrFrameDecoder.decodeYPlane(ByteBuffer.wrap(y), width, height, width + 16, 3))
    }
}
