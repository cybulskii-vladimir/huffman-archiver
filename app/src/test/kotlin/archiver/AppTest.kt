import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class AppTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `test end to end CLI compression and decompression`() {
        // paths
        val inputFile = tempDir.resolve("input.txt").toFile()
        val archiveFile = tempDir.resolve("test.huff").toFile()
        val recoveredFile = tempDir.resolve("recovered.txt").toFile()

        val content = "Testing the CLI app with specific arguments!"
        inputFile.writeText(content)

        // run archive via main
        main(arrayOf("-a", inputFile.absolutePath, archiveFile.absolutePath))
        assertTrue(archiveFile.exists(), "Archive file should be created")

        // run unarchive via main
        main(arrayOf("-u", archiveFile.absolutePath, recoveredFile.absolutePath))
        assertTrue(recoveredFile.exists(), "Recovered file should be created")

        // assert that content matches
        assertEquals(content, recoveredFile.readText())
    }

    @Test
    fun `test help flag does not crash`() {
        assertDoesNotThrow {
            main(arrayOf("-h"))
        }
    }

    @Test
    fun `test missing file throws error message`() {
        val archiveFile = tempDir.resolve("nonexistent.huff").toFile()
        val recoveredFile = tempDir.resolve("out.txt").toFile()

        assertDoesNotThrow {
            main(arrayOf("-u", archiveFile.absolutePath, recoveredFile.absolutePath))
        }
        assertFalse(recoveredFile.exists())
    }
}
