import java.io.File

/* AUX FUNCS */

fun printHelp() {
	println("Huffman Archiver Syntax:")
	println(" --archive or -a   <input_file_path> <output_archive_path>")
	println(" --unarchive or -u <input_archive_path> <output_file_path>")
	println(" --help or -h      Shows this syntax message")
}

fun runArchive(inputPath: String, outputPath: String) {
	val inputFile = File(inputPath)
	if (!inputFile.exists()) {
		throw NoInputFileException("Input file does not exist: $inputPath")
	}

	val inputData = inputFile.readBytes()
	val outputFile = File(outputPath)

	outputFile.outputStream().buffered().use { output ->
		compress(inputData, output)
	}
	println("Archived $inputPath to $outputPath")
}

fun runUnarchive(inputPath: String, outputPath: String) {
	val inputFile = File(inputPath)
	if (!inputFile.exists()) {
		throw NoInputFileException("Input file does not exist: $inputPath")
	}

	val outputFile = File(outputPath)
	inputFile.inputStream().buffered().use { input ->
		outputFile.outputStream().buffered().use { output ->
			decompress(input, output)
		}
	}
	println("Unarchived $inputPath to $outputPath")
}

/* MAIN */
