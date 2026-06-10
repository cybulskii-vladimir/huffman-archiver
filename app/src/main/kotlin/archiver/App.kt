import huffman.CorruptedBitstreamException
import huffman.NoInputFileException
import huffman.compress
import huffman.decompress
import java.io.File

// AUX FUNCS

fun printHelp() {
    println("Huffman Archiver Syntax:")
    println(" --archive or -a   <input_file_path> <output_archive_path>")
    println(" --unarchive or -u <input_archive_path> <output_file_path>")
    println(" --help or -h      Shows this syntax message")
}

fun runArchive(
    inputPath: String,
    outputPath: String,
) {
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

fun runUnarchive(
    inputPath: String,
    outputPath: String,
) {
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

// EXCEPTION

class NoInputFileException(message: String) : Exception(message)

// MAIN

fun main(args: Array<String>) {
    if (args.isEmpty() || args[0] == "--help" || args[0] == "-h") {
        printHelp()
        return
    }

    if (args.size < 3) {
        println("Error: Missing arguments.")
        printHelp()
        return
    }

    val mode = args[0]
    val inputPath = args[1]
    val outputPath = args[2]

    try {
        when (mode) {
            "--archive", "-a" -> runArchive(inputPath, outputPath)
            "--unarchive", "-u" -> runUnarchive(inputPath, outputPath)
            else -> {
                println("Unknown mode: $mode")
                printHelp()
            }
        }
    } catch (e: NoInputFileException) {
        println("File Error: ${e.message}")
    } catch (e: CorruptedBitstreamException) {
        println("Decompression Error: The archive appears to be corrupted.")
    } catch (e: Exception) {
        val action = mode.trimStart('-').ifEmpty { "process" }
        println("An unexpected error occurred during $action: ${e.message}")
    }
}
