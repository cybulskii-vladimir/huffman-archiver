package huffman

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class HuffmanLibTest {
    @Test
    fun `test compress and decompress gives original data back`() {
        val originalText = "Huffman coding is elegant!"
        val originalBytes = originalText.toByteArray()

        // Compress into memory
        val compressedOut = ByteArrayOutputStream()
        compress(originalBytes, compressedOut)
        val compressedData = compressedOut.toByteArray()

        // Decompress from memory
        val compressedIn = ByteArrayInputStream(compressedData)
        val decompressedOut = ByteArrayOutputStream()
        decompress(compressedIn, decompressedOut)
        val resultBytes = decompressedOut.toByteArray()

        // Verification
        assertArrayEquals(originalBytes, resultBytes)
        assertEquals(originalText, String(resultBytes))
    }

    @Test
    fun `test empty file results in 260 byte header`() {
        val emptyBytes = ByteArray(0)
        val out = ByteArrayOutputStream()

        compress(emptyBytes, out)

        // 4 bytes for size + 256 bytes for bit lengths
        assertEquals(260, out.size())
    }

    @Test
    fun `test decompress throws on corrupted data`() {
        //this doesn't follow huffman structure
        val garbage = ByteArray(300) { 0xFF.toByte() }

        val input = ByteArrayInputStream(garbage)
        val output = ByteArrayOutputStream()

        assertThrows<CorruptedBitstreamException> {
            decompress(input, output)
        }
    }
}
