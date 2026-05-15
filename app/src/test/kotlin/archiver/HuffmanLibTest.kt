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
    fun `test throws on truncated header`() {
        val incompleteHeader = ByteArray(10) { 0 }
        val input = ByteArrayInputStream(incompleteHeader)

        assertThrows<Exception> {
            decompress(input, ByteArrayOutputStream())
        }
    }

    @Test
    fun `test throws on invalid tree path`() {
        // valid header for 1 byte of data
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0, 0, 0, 1)) // Size 1

        // bit-length map where only 'A' exists
        val lengths = IntArray(256) { 0 }
        lengths['A'.toInt()] = 1
        lengths.forEach { out.write(it) }

        // write a '1' bit even though 'A' is code '0'
        // this forces the decoder to look for a 'right' child that doesn't exist
        out.write(0b10000000.toInt())

        val input = ByteArrayInputStream(out.toByteArray())
        assertThrows<CorruptedBitstreamException> {
            decompress(input, ByteArrayOutputStream())
        }
    }

    @Test
    fun `test throws on truncated bitstream data`() {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0, 0, 0, 10))

        val lengths = IntArray(256) { 0 }
        lengths['A'.toInt()] = 1
        lengths.forEach { out.write(it) }

        // only provide enough bits for 1 'A' instead of promised 10 bytes
        out.write(0b00000000.toInt())

        val input = ByteArrayInputStream(out.toByteArray())
        assertThrows<CorruptedBitstreamException> {
            decompress(input, ByteArrayOutputStream())
        }
    }

}
