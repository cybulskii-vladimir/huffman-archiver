package huffman

import java.io.InputStream
import java.io.OutputStream
import java.util.PriorityQueue

// COMPRESSION AUX FUNCS

private data class Node(
    val byteValue: Int? = null,
    val frequency: Int,
    val left: Node? = null,
    val right: Node? = null,
) : Comparable<Node> {
    override fun compareTo(other: Node) = compareValuesBy(this, other) { it.frequency }
}

/* This makes a huffman tree graph with nodes from a byte frequency map
   using a PriorityQueue */
private fun makeHuffmanTree(frequencyMap: Map<Int, Int>): Node? {
    if (frequencyMap.isEmpty()) {
        return null
    }
    val queue = PriorityQueue<Node>()
    for ((byte, freq) in frequencyMap) {
        queue.add(Node(byteValue = byte, frequency = freq))
    }

    while (queue.size > 1) {
        val leftChild = queue.poll()
        val rightChild = queue.poll()
        val parent = Node(frequency = leftChild.frequency + rightChild.frequency, left = leftChild, right = rightChild)
        queue.add(parent)
    }
    return queue.poll()
}

private fun findBitLength(
    node: Node,
    depth: Int,
    result: MutableMap<Int, Int>,
) {
    if (node.byteValue != null) {
        result[node.byteValue] = depth
    } else {
        node.left?.let { findBitLength(it, depth + 1, result) }
        node.right?.let { findBitLength(it, depth + 1, result) }
    }
}

private fun getBitLengthMap(root: Node?): Map<Int, Int> {
    val bitLenMap = mutableMapOf<Int, Int>()
    if (root != null) {
        if (root.byteValue != null) {
            bitLenMap[root.byteValue] = 1
        } else {
            findBitLength(root, 0, bitLenMap)
        }
    }
    return bitLenMap
}

private data class HuffmanCode(val bits: Int, val len: Int)

// This generates huffman codes for bytes from lengths of said codes
private fun generateCodes(bitLenMap: Map<Int, Int>): Map<Int, HuffmanCode> {
    val sortedBytes = bitLenMap.toList().sortedWith(compareBy({ it.second }, { it.first }))
    val codes = mutableMapOf<Int, HuffmanCode>()
    var curCode = 0
    var lastLen = sortedBytes.firstOrNull()?.second ?: 0

    for ((byte, len) in sortedBytes) {
        curCode = curCode shl (len - lastLen)
        codes[byte] = HuffmanCode(curCode, len)

        curCode++
        lastLen = len
    }
    return codes
}

private class BitWriter(private val output: OutputStream) {
    private var bitBuffer = 0
    private var bufferSize = 0

    fun write(code: HuffmanCode) {
        bitBuffer = (bitBuffer shl code.len) or code.bits
        bufferSize += code.len

        while (bufferSize >= 8) {
            val byteToWrite = (bitBuffer shr (bufferSize - 8)) and 0xFF
            output.write(byteToWrite)
            bufferSize -= 8
        }
    }

    fun flushBuffer() {
        if (bufferSize > 0) {
            val finalByte = (bitBuffer shl (8 - bufferSize)) and 0xFF
            output.write(finalByte)
            bitBuffer = 0
            bufferSize = 0
        }
    }
}

// COMPRESSION

public fun compress(
    input: ByteArray,
    output: OutputStream,
) {
    val size = input.size
    output.write((size shr 24) and 0xFF)
    output.write((size shr 16) and 0xFF)
    output.write((size shr 8) and 0xFF)
    output.write(size and 0xFF)

    val frequencyMap = input.map { it.toInt() and 0xFF }.groupingBy { it }.eachCount()
    val root = makeHuffmanTree(frequencyMap)
    val bitLengthMap = getBitLengthMap(root)

    for (i in 0..255) {
        val len = bitLengthMap[i] ?: 0
        output.write(len)
    }

    val huffmanCodes = generateCodes(bitLengthMap)
    val writer = BitWriter(output)
    for (byte in input) {
        val code = huffmanCodes[byte.toInt() and 0xFF]
        if (code != null) {
            writer.write(code)
        }
    }
    writer.flushBuffer()
}

// COMPRESSION AUX FUNCS

private class MutableNode {
    var byteValue: Int? = null
    var left: MutableNode? = null
    var right: MutableNode? = null
}

private fun rebuildTreeFromCodes(codes: Map<Int, HuffmanCode>): MutableNode {
    val root = MutableNode()
    for ((byte, code) in codes) {
        var current = root
        for (i in code.len - 1 downTo 0) {
            val bit = (code.bits shr i) and 1

            if (bit == 0) {
                val next = current.left ?: MutableNode()
                current.left = next
                current = next
            } else {
                val next = current.right ?: MutableNode()
                current.right = next
                current = next
            }
        }
        current.byteValue = byte
    }
    return root
}

private class BitReader(private val input: InputStream) {
    private var bitBuffer = 0
    private var bufferSize = 0

    fun readBit(): Int {
        if (bufferSize == 0) {
            val nextByte = input.read()
            if (nextByte == -1) {
                throw java.io.EOFException("Unexpected end of input stream while reading bits")
            }
            bitBuffer = nextByte
            bufferSize = 8
        }
        val bit = (bitBuffer shr (bufferSize - 1)) and 1
        bufferSize--
        return bit
    }
}

// DECOMPRESSION

public fun decompress(
    input: InputStream,
    output: OutputStream,
) {
    var originalSize = 0
    for (i in 1..4) {
        val b = input.read()
        if (b == -1) throw CorruptedBitstreamException("Truncated header: missing size bytes")
        originalSize = (originalSize shl 8) or (b and 0xFF)
    }

    val bitLengthMap = mutableMapOf<Int, Int>()
    for (i in 0..255) {
        val len = input.read()
        if (len == -1) throw CorruptedBitstreamException("Truncated header: missing length table")
        if (len > 0) bitLengthMap[i] = len
    }

    val codes = generateCodes(bitLengthMap)
    val root = rebuildTreeFromCodes(codes)
    val reader = BitReader(input)
    var bytesDecoded = 0

    while (bytesDecoded < originalSize) {
        var currentNode = root
        while (currentNode.byteValue == null) {
            val bit =
                try {
                    reader.readBit()
                } catch (e: java.io.EOFException) {
                    throw CorruptedBitstreamException("Truncated bitstream: reached EOF before finding leaf")
                }

            currentNode =
                if (bit == 0) {
                    currentNode.left ?: throw CorruptedBitstreamException("Invalid bitstream: path not in tree")
                } else {
                    currentNode.right ?: throw CorruptedBitstreamException("Invalid bitstream: path not in tree")
                }
        }

        val outByte = currentNode.byteValue ?: 0
        output.write(outByte)
        bytesDecoded++
    }
}

// EXCEPTIONS

public class CorruptedBitstreamException(message: String) : Exception(message)
