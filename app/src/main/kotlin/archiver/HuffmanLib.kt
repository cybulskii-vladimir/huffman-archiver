package huffman

import java.util.PriorityQueue

/* COMPRESSION AUX FUNCS */

private data class Node(
	val byteValue: Int? = null,
	val frequency: Int,
	val left: Node? = null,
	val right: Node? = null
) : Comparable<Node> {
	override fun compareTo(other: Node) = compareValuesBy(this, other) { it.frequency }
}

/* This makes a huffman tree graph with nodes from a byte frequency map
   using a PriorityQueue */
private fun makeHuffmanTree(frequencyMap: Map<Int, Int>) : Node? {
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

private fun findBitLength(node: Node, depth: Int, result: MutableMap<Int, Int>) {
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
